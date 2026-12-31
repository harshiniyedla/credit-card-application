package com.royalfinance;

import static com.royalfinance.TestBrowser.json;
import static com.royalfinance.TestBrowser.newCustomer;
import static org.assertj.core.api.Assertions.assertThat;

import com.royalfinance.security.InternalHeaders;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Puts a tiny fake service behind the gateway to see exactly what the gateway passes on. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EmbeddedDatabaseConfig.class)
class RoutingTest {

	private static final AtomicReference<Headers> RECEIVED = new AtomicReference<>();
	private static final AtomicReference<String> RECEIVED_REQUEST = new AtomicReference<>();
	private static HttpServer service;

	@LocalServerPort
	private int port;

	@DynamicPropertySource
	static void startFakeService(DynamicPropertyRegistry registry) throws IOException {
		service = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		service.createContext("/", exchange -> {
			RECEIVED.set(exchange.getRequestHeaders());
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			RECEIVED_REQUEST.set(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + body);
			byte[] answer = "{\"from\":\"service\"}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "application/json");
			exchange.sendResponseHeaders(201, answer.length);
			exchange.getResponseBody().write(answer);
			exchange.close();
		});
		service.start();
		registry.add("app.services.application", () -> "http://127.0.0.1:" + service.getAddress().getPort());
		// Nothing listens here, so this service looks like it is down.
		registry.add("app.services.credit-rating", () -> "http://127.0.0.1:1");
	}

	@AfterAll
	static void stopFakeService() {
		service.stop(0);
	}

	@Test
	@DisplayName("Requests reach the service with the real user ID and the shared secret, but no session cookie")
	void passesRequestOn() {
		TestBrowser maya = newCustomer(port);
		long mayaId = json(maya.get("/api/v1/auth/me")).get("id").asLong();
		HttpResponse<String> response = maya.post("/api/v1/applications?x=1", "{\"a\":1}");

		assertThat(response.statusCode()).isEqualTo(201);
		assertThat(json(response).get("from").asString()).isEqualTo("service");
		assertThat(RECEIVED_REQUEST.get()).isEqualTo("POST /api/v1/applications?x=1 {\"a\":1}");
		assertThat(RECEIVED.get().get(InternalHeaders.USER_ID)).containsExactly(String.valueOf(mayaId));
		assertThat(RECEIVED.get().get(InternalHeaders.SECRET)).containsExactly(TestSecrets.INTERNAL_SECRET);
		assertThat(RECEIVED.get().containsKey("Cookie")).isFalse();
	}

	@Test
	@DisplayName("A customer cannot pretend to be someone else by sending the header")
	void replacesFakeUserId() {
		TestBrowser maya = newCustomer(port);
		long mayaId = json(maya.get("/api/v1/auth/me")).get("id").asLong();
		maya.get("/api/v1/customers/me", InternalHeaders.USER_ID + ": 1", "x-user-id: 2");

		assertThat(RECEIVED.get().get(InternalHeaders.USER_ID)).containsExactly(String.valueOf(mayaId));
	}

	@Test
	@DisplayName("Without login or CSRF token, the service is never reached")
	void stopsAtTheDoor() {
		RECEIVED.set(null);
		TestBrowser visitor = new TestBrowser(port);
		assertThat(visitor.get("/api/v1/applications").statusCode()).isEqualTo(401);

		TestBrowser maya = newCustomer(port);
		maya.forgetCsrfToken();
		assertThat(maya.post("/api/v1/applications", "{}").statusCode()).isEqualTo(403);
		assertThat(RECEIVED.get()).isNull();
	}

	@Test
	@DisplayName("A service that is down gives a clear 503")
	void explainsServiceDown() {
		HttpResponse<String> response = newCustomer(port).get("/api/v1/credit-score");

		assertThat(response.statusCode()).isEqualTo(503);
		assertThat(json(response).get("code").asString()).isEqualTo("SERVICE_UNAVAILABLE");
	}
}
