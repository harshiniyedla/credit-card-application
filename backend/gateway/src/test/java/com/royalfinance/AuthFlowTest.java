package com.royalfinance;

import static com.royalfinance.TestBrowser.json;
import static org.assertj.core.api.Assertions.assertThat;

import com.royalfinance.entity.AuditLog;
import com.royalfinance.entity.User;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.repository.AuditLogRepository;
import com.royalfinance.repository.UserRepository;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/** Uses the running app over real HTTP, with real cookies, like a browser does. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EmbeddedDatabaseConfig.class)
@ExtendWith(OutputCaptureExtension.class)
class AuthFlowTest {

	private static final String PASSWORD = "Sample-pass-1";

	@LocalServerPort
	private int port;
	@Autowired
	private UserRepository users;
	@Autowired
	private AuditLogRepository auditLogs;

	private TestBrowser browser;
	private String email;

	@BeforeEach
	void openBrowser() {
		browser = new TestBrowser(port);
		browser.fetchCsrfToken();
		email = "user-" + UUID.randomUUID() + "@example.com";
	}

	@Test
	@DisplayName("Registration saves a customer with a BCrypt hash, never the password")
	void registers() {
		HttpResponse<String> response = browser.register(email.toUpperCase(), PASSWORD);

		assertThat(response.statusCode()).isEqualTo(201);
		assertThat(json(response).propertyNames()).containsExactlyInAnyOrder("id", "email");

		User saved = users.findByEmail(email).orElseThrow();
		assertThat(saved.getEmail()).isEqualTo(email);
		assertThat(saved.getPasswordHash()).startsWith("$2").doesNotContain(PASSWORD);
		assertThat(actionsOf(saved)).containsExactly(AuditAction.CUSTOMER_REGISTERED);
	}

	@Test
	@DisplayName("The same email cannot register twice")
	void refusesDuplicate() {
		browser.register(email, PASSWORD);
		HttpResponse<String> second = browser.register(email.toUpperCase(), PASSWORD);

		assertThat(second.statusCode()).isEqualTo(409);
		assertThat(json(second).get("code").asString()).isEqualTo("EMAIL_ALREADY_USED");
	}

	@ParameterizedTest(name = "{2} is refused: {0} / {1}")
	@CsvSource({
			"not-an-email, Sample-pass-1, email",
			"'', Sample-pass-1, email",
			"a@example.com, short1, password",
			"a@example.com, onlyletters, password",
			"a@example.com, 1234567890, password",
			"a@example.com, pässword-123, password"})
	void refusesBadInput(String badEmail, String badPassword, String field) {
		HttpResponse<String> response = browser.register(badEmail, badPassword);

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(json(response).get("code").asString()).isEqualTo("VALIDATION_FAILED");
		assertThat(json(response).get("fieldErrors").propertyNames()).containsExactly(field);
	}

	@Test
	@DisplayName("A password over 72 characters is refused, and one of exactly 72 works")
	void limitsPasswordLength() {
		assertThat(browser.register(email, "a1".repeat(36) + "x").statusCode()).isEqualTo(400);
		assertThat(browser.register(email, "a1".repeat(36)).statusCode()).isEqualTo(201);
	}

	@Test
	@DisplayName("Broken JSON gives a clear 400")
	void refusesBrokenJson() {
		HttpResponse<String> response = browser.post("/api/v1/auth/register", "{broken");

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(json(response).get("code").asString()).isEqualTo("BAD_REQUEST");
	}

	@Test
	@DisplayName("Login works, changes the session ID, and remembers the person")
	void logsIn() {
		browser.register(email, PASSWORD);
		String before = browser.sessionId();
		HttpResponse<String> login = browser.login(email.toUpperCase(), PASSWORD);

		assertThat(login.statusCode()).isEqualTo(200);
		assertThat(browser.sessionId()).isNotNull().isNotEqualTo(before);
		assertThat(json(browser.get("/api/v1/auth/me")).get("email").asString()).isEqualTo(email);
		assertThat(actionsOf(users.findByEmail(email).orElseThrow())).contains(AuditAction.LOGIN_SUCCEEDED);

		// The ID from before login must not be logged in (session fixation).
		TestBrowser attacker = new TestBrowser(port);
		attacker.useSessionId(before);
		assertThat(attacker.get("/api/v1/auth/me").statusCode()).isEqualTo(401);
	}

	@Test
	@DisplayName("The session cookie is HttpOnly and SameSite=Lax")
	void setsSafeCookie() {
		HttpResponse<String> response = new TestBrowser(port).get("/api/v1/auth/csrf");

		assertThat(response.headers().firstValue("Set-Cookie")).get().asString()
				.startsWith("RF_SESSION=").contains("HttpOnly").contains("SameSite=Lax");
	}

	@Test
	@DisplayName("Wrong password and unknown email get exactly the same answer")
	void refusesBadLogin() {
		browser.register(email, PASSWORD);
		HttpResponse<String> wrongPassword = browser.login(email, "Wrong-pass-1");
		HttpResponse<String> unknownEmail = browser.login("nobody-" + email, PASSWORD);

		for (HttpResponse<String> response : List.of(wrongPassword, unknownEmail)) {
			assertThat(response.statusCode()).isEqualTo(401);
			assertThat(json(response).get("code").asString()).isEqualTo("INVALID_LOGIN");
			assertThat(json(response).get("message").asString()).isEqualTo("Wrong email or password");
		}
		assertThat(browser.get("/api/v1/auth/me").statusCode()).isEqualTo(401);

		Long userId = users.findByEmail(email).orElseThrow().getId();
		assertThat(auditLogs.findAll()).anyMatch(row -> row.getAction() == AuditAction.LOGIN_FAILED
				&& userId.equals(row.getEntityId()) && row.getActorUserId() == null);
	}

	@Test
	@DisplayName("Logout ends the session on the server, not only in the browser")
	void logsOut() {
		registerAndLogIn();
		String oldSession = browser.sessionId();

		assertThat(browser.post("/api/v1/auth/logout", "").statusCode()).isEqualTo(204);
		assertThat(browser.get("/api/v1/auth/me").statusCode()).isEqualTo(401);

		browser.useSessionId(oldSession);
		assertThat(browser.get("/api/v1/auth/me").statusCode()).isEqualTo(401);
		assertThat(actionsOf(users.findByEmail(email).orElseThrow())).contains(AuditAction.LOGGED_OUT);
	}

	@Test
	@DisplayName("A POST without the CSRF token is refused, also with an old token after login")
	void needsCsrfToken() {
		browser.register(email, PASSWORD);
		browser.login(email, PASSWORD);

		HttpResponse<String> oldToken = browser.post("/api/v1/auth/logout", "");
		browser.forgetCsrfToken();
		HttpResponse<String> noToken = browser.login(email, PASSWORD);

		for (HttpResponse<String> response : List.of(oldToken, noToken)) {
			assertThat(response.statusCode()).isEqualTo(403);
			assertThat(json(response).get("code").asString()).isEqualTo("CSRF_TOKEN_INVALID");
		}
		assertThat(browser.get("/api/v1/auth/me").statusCode()).isEqualTo(200);
	}

	@Test
	@DisplayName("Without login, protected addresses give 401")
	void needsLogin() {
		for (String path : List.of("/api/v1/auth/me", "/api/v1/applications", "/api/v1/credit-score", "/x")) {
			HttpResponse<String> response = browser.get(path);
			assertThat(response.statusCode()).as(path).isEqualTo(401);
			assertThat(json(response).get("code").asString()).isEqualTo("NOT_LOGGED_IN");
		}
	}

	@Test
	@DisplayName("After login, an address that does not exist gives a clear 404")
	void givesNotFound() {
		registerAndLogIn();
		HttpResponse<String> response = browser.get("/api/v1/does-not-exist");

		assertThat(response.statusCode()).isEqualTo(404);
		assertThat(json(response).get("code").asString()).isEqualTo("NOT_FOUND");
	}

	@Test
	@DisplayName("Only our own frontend address is accepted by CORS")
	void checksOrigin() {
		HttpResponse<String> ours = browser.get("/api/v1/auth/csrf", "Origin: http://localhost:5173");
		HttpResponse<String> other = browser.get("/api/v1/auth/csrf", "Origin: http://evil.example");

		assertThat(ours.headers().firstValue("Access-Control-Allow-Origin")).contains("http://localhost:5173");
		assertThat(other.statusCode()).isEqualTo(403);
	}

	@Test
	@DisplayName("Passwords never appear in the log or in an error response")
	void hidesPasswords(CapturedOutput output) {
		String secret = "Secret-marker-77";
		HttpResponse<String> badEmail = browser.register("not-an-email", secret);
		browser.register(email, secret);
		browser.login(email, secret);
		browser.login(email, secret + "-wrong");

		assertThat(badEmail.body()).doesNotContain(secret);
		assertThat(output.getAll()).doesNotContain(secret);
	}

	private void registerAndLogIn() {
		browser.register(email, PASSWORD);
		assertThat(browser.login(email, PASSWORD).statusCode()).isEqualTo(200);
		browser.fetchCsrfToken();
	}

	private List<AuditAction> actionsOf(User user) {
		return auditLogs.findAll().stream()
				.filter(row -> user.getId().equals(row.getActorUserId()))
				.map(AuditLog::getAction).toList();
	}
}
