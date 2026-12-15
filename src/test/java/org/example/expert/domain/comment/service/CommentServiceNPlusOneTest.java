package org.example.expert.domain.comment.service;

import jakarta.persistence.EntityManager;
import org.example.expert.domain.comment.dto.response.CommentResponse;
import org.example.expert.domain.comment.entity.Comment;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.config.PersistenceConfig;
import org.example.expert.global.config.QuerydslConfig;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({CommentService.class, QuerydslConfig.class, PersistenceConfig.class})
class CommentServiceNPlusOneTest {

	@Autowired
	private CommentService commentService;

	@Autowired
	private EntityManager em;

	private Statistics statistics;
	private Long todoId;

	@BeforeEach
	void setUp() {
		statistics = em.getEntityManagerFactory()
			.unwrap(SessionFactory.class)
			.getStatistics();

		User owner = new User("owner","owner@gmail.com", "password", UserRole.USER);
		em.persist(owner);

		Todo todo = new Todo("운동하기", "헬스장에서 1시간 동안 운동하기", "흐림", owner);
		em.persist(todo);
		todoId = todo.getId();

		for (int i = 1; i <= 3; i++) {
			User writer = new User("user" + i, "user" + i + "@gmail.com", "password", UserRole.USER);
			em.persist(writer);
			em.persist(new Comment("댓글 " + i, writer, todo));
		}

		em.flush();
		em.clear();
		statistics.clear();
	}

	@Test
	@DisplayName("댓글 목록 조회 시 작성자 정보까지 쿼리 1번으로 가져온다")
	void getComments_noNPlusOne() {
		// give & when
		List<CommentResponse> result = commentService.getComments(todoId);

		// then
		assertThat(result).hasSize(3);
		assertThat(result)
			.extracting(r -> r.getUser().nickname())
			.containsExactlyInAnyOrder("user1", "user2", "user3");

		assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
	}
}