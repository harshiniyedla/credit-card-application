package com.royalfinance.config;

import com.royalfinance.message.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Creates the topic this service reads, if it does not exist yet. */
@Configuration
public class KafkaConfig {

	@Bean
	NewTopic creditScoreCalculatedTopic() {
		return TopicBuilder.name(Topics.CREDIT_SCORE_CALCULATED).partitions(1).replicas(1).build();
	}
}
