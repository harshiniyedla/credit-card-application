package com.royalfinance;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** The audit table is the same in every service, so one test is enough. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class AuditHistoryTest {

	@Autowired
	private JdbcTemplate jdbc;

	@ParameterizedTest
	@ValueSource(strings = {"UPDATE audit_logs SET action = 'CHANGED'", "DELETE FROM audit_logs"})
	void cannotBeChanged(String sql) {
		jdbc.update("INSERT INTO audit_logs (action, entity_type, outcome) VALUES ('TEST', 'NONE', 'SUCCESS')");

		assertThatThrownBy(() -> jdbc.update(sql)).isInstanceOf(DataAccessException.class)
				.hasMessageContaining("cannot be changed or deleted");
	}
}
