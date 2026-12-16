package org.example.expert.domain.bulktest;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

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

// 테스트용 데이터베이스를 사용: nbcam_perf
@Disabled("대용량 할 일 데이터 생성용")
@SpringBootTest
@ActiveProfiles("perf")
public class TodoBulkTest {

	private static final int TOTAL_TODO = 1000000;
	private static final int BATCH_SIZE = 10000;
	private static final String[] WEATHERS = {"흐림", "맑음", "비", "구름"};
	private static final String EMAIL = "todo@bulk.test";

	private static final String INSERT_SQL = """
		INSERT INTO todos (title, contents, weather, user_id, created_at, modified_at)
		VALUES (?, ?, ?, ?, ?, ?)
		""";

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	@DisplayName("100만 Todo를 생성한다")
	void generateTodos() {

		// User 생성
		Long userId = findOrCreateUser();

		LocalDateTime now = LocalDateTime.now();
		StopWatch stopWatch = new StopWatch();
		stopWatch.start("100만 Todos 생성 (Bulk Insert)");

		for(int start = 0; start< TOTAL_TODO; start += BATCH_SIZE) {
			int offset = start;

			jdbcTemplate.batchUpdate(INSERT_SQL, new BatchPreparedStatementSetter() {
				@Override
				public void setValues(PreparedStatement ps, int i) throws SQLException {
					int n = offset + i;

					// n 분 전 (1년 주기) -> 날짜가 최근 1년에 고르게 분산
					Timestamp time = Timestamp.valueOf(now.minusMinutes(n % 525600));

					ps.setString(1, "할 일 " + n);
					ps.setString(2, "내용 " + n);
					ps.setString(3, WEATHERS[n % WEATHERS.length]);
					ps.setLong(4, userId);
					ps.setTimestamp(5, time);
					ps.setTimestamp(6, time);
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

	private Long findOrCreateUser() {
		List<Long> ids = jdbcTemplate.queryForList(
			"SELECT id FROM users WHERE email = ?", Long.class, EMAIL);
		if (!ids.isEmpty()) {
			return ids.get(0);
		}

		jdbcTemplate.update(
			"INSERT INTO users (nickname, email, password, user_role, created_at, modified_at) "
				+ "VALUES (?, ?, ?, ?, NOW(), NOW())",
			"testuser", EMAIL, passwordEncoder.encode("User1234@"), "USER");
		return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, EMAIL);
	}

}
