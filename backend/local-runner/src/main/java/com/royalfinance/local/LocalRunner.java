package com.royalfinance.local;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Starts everything on this computer with one command: PostgreSQL, Kafka and all services.
 * For development only. Data, secrets and logs are kept in the folder .royal-finance in your user folder.
 */
public class LocalRunner {

	private static final Path FOLDER = Path.of(System.getProperty("user.home"), ".royal-finance");

	private static final List<LocalService> SERVICES = List.of(
			new LocalService("application-service", 8091, "application"),
			new LocalService("credit-rating-service", 8092, "credit_rating"),
			new LocalService("card-service", 8093, "card"),
			new LocalService("gateway", 8080, "gateway"));

	public static void main(String[] args) throws Exception {
		Files.createDirectories(FOLDER.resolve("logs"));
		checkPortsAreFree();

		System.out.println("Starting PostgreSQL...");
		LocalPostgres.start(FOLDER.resolve("postgres-data"), SERVICES.stream().map(LocalService::database).toList());

		System.out.println("Starting Kafka...");
		LocalKafka.start(FOLDER);

		Map<String, String> settings = Map.of(
				"KAFKA_SERVERS", "localhost:" + LocalKafka.PORT,
				"INTERNAL_SECRET", LocalSecret.readOrCreate(FOLDER.resolve("internal.key")),
				"ENCRYPTION_KEY", LocalSecret.readOrCreate(FOLDER.resolve("encryption.key")),
				"FINGERPRINT_KEY", LocalSecret.readOrCreate(FOLDER.resolve("fingerprint.key")));
		for (LocalService service : SERVICES) {
			System.out.println("Starting " + service.name() + "...");
			service.start(settings, FOLDER.resolve("logs"));
		}

		System.out.println();
		System.out.println("Royal Finance is ready: http://localhost:8080/swagger-ui.html");
		System.out.println("Logs: " + FOLDER.resolve("logs"));
		System.out.println("Press Ctrl+C to stop everything.");
		Thread.currentThread().join();
	}

	private static void checkPortsAreFree() {
		for (LocalService service : SERVICES) {
			stopIfUsed(service.port());
		}
		stopIfUsed(LocalKafka.PORT);
	}

	private static void stopIfUsed(int port) {
		if (isOpen(port)) {
			System.out.println("Port " + port + " is already in use. Close the other program, then try again.");
			System.exit(1);
		}
	}

	static boolean isOpen(int port) {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 500);
			return true;
		} catch (IOException closed) {
			return false;
		}
	}
}
