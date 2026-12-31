package com.royalfinance;

import com.royalfinance.security.InternalHeaders;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ThreadLocalRandom;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Sends requests like the gateway does: with a user ID and the shared secret. */
public record ServiceClient(int port, String userId, String secret) {

	private static final HttpClient CLIENT = HttpClient.newHttpClient();
	private static final JsonMapper JSON = JsonMapper.builder().build();

	public static ServiceClient newCustomer(int port) {
		long userId = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
		return new ServiceClient(port, String.valueOf(userId), TestSecrets.INTERNAL_SECRET);
	}

	public HttpResponse<String> get(String path) {
		return send("GET", path, "");
	}

	public HttpResponse<String> post(String path, String body) {
		return send("POST", path, body);
	}

	public HttpResponse<String> put(String path, String body) {
		return send("PUT", path, body);
	}

	public static JsonNode json(HttpResponse<String> response) {
		return JSON.readTree(response.body());
	}

	private HttpResponse<String> send(String method, String path, String body) {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
				.header("Content-Type", "application/json")
				.header(InternalHeaders.USER_ID, userId)
				.header(InternalHeaders.SECRET, secret)
				.method(method, HttpRequest.BodyPublishers.ofString(body)).build();
		try {
			return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException ex) {
			throw new IllegalStateException(ex);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(ex);
		}
	}
}
