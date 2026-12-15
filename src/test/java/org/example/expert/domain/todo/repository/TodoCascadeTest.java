package org.example.expert.domain.todo.repository;

import jakarta.persistence.EntityManager;

import org.example.expert.domain.comment.service.CommentService;
import org.example.expert.domain.manager.entity.Manager;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.config.PersistenceConfig;
import org.example.expert.global.config.QuerydslConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({CommentService.class, QuerydslConfig.class, PersistenceConfig.class})
class TodoCascadeTest {

	@Autowired
	private TodoRepository todoRepository;

	@Autowired
	private EntityManager em;

	@Test
	@DisplayName("할 일을 저장하면 작성자가 담당자로 자동 등록된다")
	void saveTodo_registersCreatorAsManager() {
		// given
		User user = new User("엘리스", "alice@gmail.com", "password", UserRole.USER);
		em.persist(user);

		Todo todo = new Todo("운동하기", "헬스장에서 1시간 동안 운동하기", "흐림", user);

		// when
		todoRepository.save(todo);
		em.flush();
		em.clear();

		List<Manager> managers = em.createQuery(
				"SELECT m FROM Manager m JOIN FETCH m.user WHERE m.todo.id = :todoId", Manager.class)
			.setParameter("todoId", todo.getId())
			.getResultList();

		// then
		assertThat(managers).hasSize(1);
		assertThat(managers.get(0).getUser().getId()).isEqualTo(user.getId());
	}
}