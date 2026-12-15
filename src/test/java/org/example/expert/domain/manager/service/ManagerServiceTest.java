package org.example.expert.domain.manager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.example.expert.domain.log.service.LogService;
import org.example.expert.domain.manager.dto.request.ManagerSaveRequest;
import org.example.expert.domain.manager.entity.Manager;
import org.example.expert.domain.manager.repository.ManagerRepository;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.config.PersistenceConfig;
import org.example.expert.global.config.QuerydslConfig;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;

@DataJpaTest
@Import({ManagerService.class, QuerydslConfig.class, PersistenceConfig.class})
class ManagerServiceTest {

	@Autowired
	private ManagerService managerService;

	@Autowired
	private ManagerRepository managerRepository;

	@Autowired
	private EntityManager em;

	@MockBean
	private LogService logService;

	private User manager;
	private Todo todo;
	private AuthUser authUser;

	@BeforeEach
	void setUp() {
		User owner = new User("엘리스", "alice@gmail.com", "password", UserRole.USER);
		manager = new User("밥", "bob@gmail.com", "password", UserRole.USER);
		em.persist(owner);
		em.persist(manager);

		todo = new Todo("운동하기", "헬스장 가기", "Sunny", owner);
		em.persist(todo);
		em.flush();

		authUser = new AuthUser(owner.getId(), owner.getNickname(), owner.getEmail(), UserRole.USER);
	}

	@Test
	@DisplayName("이미 등록된 담당자를 다시 등록하면 DUPLICATE_MANAGER 예외가 발생한다")
	void saveManager_duplicate() {
		// given
		ManagerSaveRequest request = new ManagerSaveRequest(manager.getId());
		managerService.saveManager(authUser, todo.getId(), request);

		// when & then
		assertThatThrownBy(() -> managerService.saveManager(authUser, todo.getId(), request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(ErrorCode.DUPLICATE_MANAGER);

		// 작성자 + 담당자 1명
		assertThat(managerRepository.findByTodoIdWithUser(todo.getId())).hasSize(2);
	}

	@Test
	@DisplayName("같은 할 일에 같은 유저를 중복 저장하면 DB 유니크 제약 조건에 걸린다")
	void uniqueConstraint() {
		managerRepository.saveAndFlush(new Manager(manager, todo));

		assertThatThrownBy(() -> managerRepository.saveAndFlush(new Manager(manager, todo)))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}
