package org.example.expert.domain.bulktest;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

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
// 설정 파일이 ddl-update 이므로 한번 실행하면 100만 유저가 계속 유지됨

@Disabled("100만 유저 생성") 
@SpringBootTest
@ActiveProfiles("perf")
public class UserBulkTest {

	private static final int TOTAL_USER = 1000000;
	private static final int BATCH_SIZE = 10000;

	private static final String INSERT_SQL = """
		INSERT INTO users (nickname, email, password, user_role, created_at, modified_at)
		VALUES (?, ?, ?, ?, ?, ?)
		""";

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	@DisplayName("100만 유저를 생성한다")
	void generateUsers() {
		String encodedPassword = passwordEncoder.encode("User1234@");

		StopWatch stopWatch = new StopWatch();
		stopWatch.start("100만 유저 생성 (Bulk Insert) - 시작");

		for(int start = 0; start< TOTAL_USER; start += BATCH_SIZE) {
			int offset = start;
			int size = Math.min(BATCH_SIZE, TOTAL_USER - start);
			Timestamp now = Timestamp.valueOf(LocalDateTime.now());

			jdbcTemplate.batchUpdate(INSERT_SQL, new BatchPreparedStatementSetter() {
				@Override
				public void setValues(PreparedStatement ps, int i) throws SQLException {
					int n = offset + i;
					ps.setString(1, "User" + UUID.randomUUID().toString().substring(0,8) + n);
					ps.setString(2, "user" + n + "@bulk.test");
					ps.setString(3, encodedPassword);
					ps.setString(4, "USER");
					ps.setTimestamp(5, now);
					ps.setTimestamp(6, now);
				}

				@Override
				public int getBatchSize() {
					return size;
				}
			});
		}

		stopWatch.stop();
		System.out.println(stopWatch.prettyPrint());
		System.out.println("100만 유저 생성 (Bulk Insert) - 종료");


		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
		System.out.println("users 테이블 전체 건수: " + count);
	}
}
