package com.royalfinance.local;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** A real PostgreSQL without Docker. It has no password and accepts connections from this computer only. */
final class LocalPostgres {

	static final int PORT = 5433;

	private LocalPostgres() {
	}

	static void start(Path dataFolder, List<String> databases) throws IOException, SQLException {
		// If the runner was closed suddenly last time, the database may still be running. Then use it again.
		if (!LocalRunner.isOpen(PORT)) {
			Files.createDirectories(dataFolder);
			EmbeddedPostgres.builder().setPort(PORT).setDataDirectory(dataFolder).setCleanDataDirectory(false).start();
		}
		createMissing(databases);
	}

	/** One database per service, so no service can read another service's tables by accident. */
	private static void createMissing(List<String> databases) throws SQLException {
		String url = "jdbc:postgresql://localhost:" + PORT + "/postgres";
		try (Connection connection = DriverManager.getConnection(url, "postgres", "");
				Statement statement = connection.createStatement()) {
			for (String name : databases) {
				boolean exists = statement.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + name + "'").next();
				if (!exists) {
					statement.execute("CREATE DATABASE " + name);
				}
			}
		}
	}
}
