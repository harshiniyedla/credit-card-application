package com.royalfinance.local;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.Map;

/** One of our Spring Boot programs, started as its own process. */
record LocalService(String name, int port, String database) {

	private static final int START_SECONDS = 120;

	void start(Map<String, String> settings, Path logFolder) throws IOException, InterruptedException {
		String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
		File log = logFolder.resolve(name + ".log").toFile();

		// Small memory limits, because several programs run at the same time.
		ProcessBuilder builder = new ProcessBuilder(java, "-Xmx192m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1",
				"-jar", Path.of(name, "target", name + ".jar").toString());
		builder.environment().putAll(settings);
		builder.environment().put("DB_URL", "jdbc:postgresql://localhost:" + LocalPostgres.PORT + "/" + database);
		builder.environment().put("DB_USERNAME", "postgres");
		builder.environment().put("SERVER_PORT", String.valueOf(port));
		// Only this computer can connect, not others on the same Wi-Fi.
		builder.environment().put("SERVER_ADDRESS", "127.0.0.1");
		Process process = builder.redirectErrorStream(true).redirectOutput(log).start();
		Runtime.getRuntime().addShutdownHook(new Thread(process::destroy));

		waitUntilReady(process, log);
	}

	private void waitUntilReady(Process process, File log) throws InterruptedException {
		for (int second = 0; second < START_SECONDS && process.isAlive(); second++) {
			if (isHealthy()) {
				return;
			}
			Thread.sleep(1000);
		}
		System.out.println(name + " did not start. The reason is in " + log);
		System.exit(1);
	}

	private boolean isHealthy() throws InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/actuator/health")).build();
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
		} catch (IOException notReadyYet) {
			return false;
		}
	}
}
