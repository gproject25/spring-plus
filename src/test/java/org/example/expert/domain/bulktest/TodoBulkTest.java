package org.example.expert.domain.bulktest;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.example.expert.global.security.password.PasswordEncoder;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.StopWatch;

// @Disabled("대용량 할 일 데이터 생성용")
@SpringBootTest
@ActiveProfiles("perf")
public class TodoBulkTest {

	private static final int TOTAL_TODO = 1000000;
	private static final int BATCH_SIZE = 10000;
	private static final long USER_ID = 1L;
	private static final String[] WEATHERS = {"흐림", "맑음", "비", "구름"};

	private static final String INSERT_SQL = """
		INSERT INTO todos (title, contents, weather, user_id, created_at, modified_at)
		VALUES (?, ?, ?, ?, NOW(), NOW())
		""";

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	@DisplayName("100만 Todo를 생성한다")
	void generateTodos() {

		// User 생성
		jdbcTemplate.update(
			"INSERT INTO users (nickname, email, password, user_role, created_at, modified_at) VALUES (?, ?, ?, ?, NOW(), NOW())",
			"testuser", "todo@bulk.test", passwordEncoder.encode("User1234@"), "USER");
		Long userId = jdbcTemplate.queryForObject(
			"SELECT id FROM users WHERE email = ?", Long.class, "todo@bulk.test");

		StopWatch stopWatch = new StopWatch();
		stopWatch.start("100만 Todos 생성 (Bulk Insert) - 시작");

		for(int start = 0; start< TOTAL_TODO; start += BATCH_SIZE) {
			int offset = start;

			jdbcTemplate.batchUpdate(INSERT_SQL, new BatchPreparedStatementSetter() {
				@Override
				public void setValues(PreparedStatement ps, int i) throws SQLException {
					int n = offset + i;
					ps.setString(1, "할 일 " + n);
					ps.setString(2, "내용 " + n);
					ps.setString(3, WEATHERS[n % WEATHERS.length]);
					ps.setLong(4, userId);
				}

				@Override
				public int getBatchSize() {
					return Math.min(BATCH_SIZE, TOTAL_TODO - offset);
				}
			});
		}

		stopWatch.stop();
		System.out.println(stopWatch.prettyPrint());
		System.out.println("100만 Todo 생성 (Bulk Insert) - 종료");

	}

}
