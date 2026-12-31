package com.royalfinance.local;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import kafka.Kafka;
import kafka.tools.StorageTool;
import org.apache.kafka.common.Uuid;

/** A real Kafka broker without Docker, for this computer only. */
final class LocalKafka {

	static final int PORT = 9092;
	private static final int CONTROLLER_PORT = 9093;
	private static final int START_SECONDS = 60;

	private LocalKafka() {
	}

	static void start(Path folder) throws IOException, InterruptedException {
		Path data = folder.resolve("kafka-data");
		Path settings = folder.resolve("kafka.properties");
		Files.write(settings, List.of(
				"process.roles=broker,controller",
				"node.id=1",
				"controller.quorum.voters=1@localhost:" + CONTROLLER_PORT,
				"listeners=PLAINTEXT://localhost:" + PORT + ",CONTROLLER://localhost:" + CONTROLLER_PORT,
				"controller.listener.names=CONTROLLER",
				"listener.security.protocol.map=PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT",
				// A backslash has a special meaning in this file, so use / in the path.
				"log.dirs=" + data.toString().replace('\\', '/'),
				// One broker, so one copy of everything.
				"offsets.topic.replication.factor=1",
				"offsets.topic.num.partitions=1",
				"share.coordinator.state.topic.replication.factor=1",
				"share.coordinator.state.topic.min.isr=1",
				"transaction.state.log.replication.factor=1",
				"transaction.state.log.min.isr=1",
				"group.initial.rebalance.delay.ms=0"));

		if (Files.notExists(data.resolve("meta.properties"))) {
			String[] format = {"format", "-t", Uuid.randomUuid().toString(), "-c", settings.toString()};
			StorageTool.execute(format, System.out);
		}

		Thread broker = new Thread(() -> Kafka.main(new String[] {settings.toString()}), "kafka");
		broker.setDaemon(true);
		broker.start();
		for (int second = 0; second < START_SECONDS && !LocalRunner.isOpen(PORT); second++) {
			Thread.sleep(1000);
		}
	}
}
