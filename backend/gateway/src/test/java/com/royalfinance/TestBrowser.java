package com.royalfinance;

import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Behaves like a small browser: it keeps cookies and sends the CSRF header. */
class TestBrowser {

	private static final JsonMapper JSON = JsonMapper.builder().build();

	private final CookieManager cookies = new CookieManager();
	private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
	private final String baseUrl;
	private String csrfToken;

	TestBrowser(int port) {
		this.baseUrl = "http://localhost:" + port;
	}

	void fetchCsrfToken() {
		csrfToken = json(get("/api/v1/auth/csrf")).get("token").asString();
	}

	void forgetCsrfToken() {
		csrfToken = null;
	}

	HttpResponse<String> get(String path, String... headers) {
		return send(request(path, headers).GET());
	}

	HttpResponse<String> post(String path, String body, String... headers) {
		return sendBody("POST", path, body, headers);
	}

	HttpResponse<String> put(String path, String body) {
		return sendBody("PUT", path, body);
	}

	private HttpResponse<String> sendBody(String method, String path, String body, String... headers) {
		HttpRequest.Builder request = request(path, headers).header("Content-Type", "application/json");
		if (csrfToken != null) {
			request.header("X-CSRF-TOKEN", csrfToken);
		}
		return send(request.method(method, HttpRequest.BodyPublishers.ofString(body)));
	}

	HttpResponse<String> register(String email, String password) {
		return post("/api/v1/auth/register", credentials(email, password));
	}

	HttpResponse<String> login(String email, String password) {
		return post("/api/v1/auth/login", credentials(email, password));
	}

	/** A new customer, logged in and ready to send requests. */
	static TestBrowser newCustomer(int port) {
		TestBrowser browser = new TestBrowser(port);
		String email = "user-" + UUID.randomUUID() + "@example.com";
		browser.fetchCsrfToken();
		browser.register(email, "Sample-pass-1");
		browser.login(email, "Sample-pass-1");
		browser.fetchCsrfToken();
		return browser;
	}

	String sessionId() {
		return cookies.getCookieStore().getCookies().stream()
				.filter(cookie -> cookie.getName().equals("RF_SESSION"))
				.map(HttpCookie::getValue).findFirst().orElse(null);
	}

	/** Puts a stolen or old session ID into this browser. */
	void useSessionId(String id) {
		cookies.getCookieStore().removeAll();
		HttpCookie cookie = new HttpCookie("RF_SESSION", id);
		cookie.setPath("/");
		cookie.setVersion(0);
		cookies.getCookieStore().add(URI.create(baseUrl), cookie);
	}

	static JsonNode json(HttpResponse<String> response) {
		return JSON.readTree(response.body());
	}

	private static String credentials(String email, String password) {
		return JSON.createObjectNode().put("email", email).put("password", password).toString();
	}

	private HttpRequest.Builder request(String path, String... headers) {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path));
		for (String header : List.of(headers)) {
			String[] parts = header.split(": ", 2);
			request.header(parts[0], parts[1]);
		}
		return request;
	}

	private HttpResponse<String> send(HttpRequest.Builder request) {
		try {
			return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
		} catch (IOException ex) {
			throw new IllegalStateException(ex);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(ex);
		}
	}
}
