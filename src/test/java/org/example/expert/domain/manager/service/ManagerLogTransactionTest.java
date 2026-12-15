package org.example.expert.domain.manager.service;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.example.expert.domain.log.entity.Log;
import org.example.expert.domain.log.entity.LogStatus;
import org.example.expert.domain.log.repository.LogRepository;
import org.example.expert.domain.manager.dto.request.ManagerSaveRequest;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.security.AuthUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ManagerLogTransactionTest {

	@Autowired
	private ManagerService managerService;
	@Autowired
	private LogRepository logRepository;

	@Test
	void 담당자_등록이_실패해도_로그는_남는다() {
		// given
		logRepository.deleteAllInBatch();
		AuthUser authUser = new AuthUser(1L, "user", "user@test.com", UserRole.USER);
		long notExistTodoId = 999_999L;

		// when
		assertThatThrownBy(() ->
			managerService.saveManager(authUser, notExistTodoId, new ManagerSaveRequest(2L)))
			.isInstanceOf(BusinessException.class);

		// then
		List<Log> logs = logRepository.findAll();
		assertThat(logs).hasSize(1);
		assertThat(logs.get(0).getStatus()).isEqualTo(LogStatus.FAILED);
	}
}
