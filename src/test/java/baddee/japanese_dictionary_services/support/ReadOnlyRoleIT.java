package baddee.japanese_dictionary_services.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** Proves the integration tests run as the read-only role of production (D23), not the owner. */
class ReadOnlyRoleIT extends IntegrationTest {

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void appConnectsAsTheReaderAndCannotWrite() {
		assertThat(jdbc.queryForObject("select current_user", String.class)).isEqualTo("dictionary_reader");
		assertThatThrownBy(() -> jdbc.execute("delete from name_entry"))
				.rootCause().hasMessageContaining("permission denied");
	}
}
