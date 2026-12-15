package org.example.expert.domain.manager.service;

import lombok.RequiredArgsConstructor;

import org.example.expert.domain.log.entity.LogStatus;
import org.example.expert.domain.log.service.LogService;
import org.example.expert.global.security.AuthUser;
import org.example.expert.domain.manager.dto.request.ManagerSaveRequest;
import org.example.expert.domain.manager.dto.response.ManagerResponse;
import org.example.expert.domain.manager.dto.response.ManagerSaveResponse;
import org.example.expert.domain.manager.entity.Manager;
import org.example.expert.domain.manager.repository.ManagerRepository;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.todo.repository.TodoRepository;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.repository.UserRepository;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManagerService {

    private final ManagerRepository managerRepository;
    private final UserRepository userRepository;
    private final TodoRepository todoRepository;
	private final LogService logService;

	@Transactional
	public ManagerSaveResponse saveManager(AuthUser authUser, long todoId, ManagerSaveRequest request) {
		// 로그에 남기는 값
		LogStatus status = LogStatus.FAILED;
		String errorCode = null;

		try {
			// 일정을 만든 유저
			User user = User.fromAuthUser(authUser);
			Todo todo = findTodo(todoId);

			if (todo.getUser() == null) {
				throw new BusinessException(ErrorCode.TODO_USER_NOT_FOUND);
			}
			if (!ObjectUtils.nullSafeEquals(user.getId(), todo.getUser().getId())) {
				throw new BusinessException(ErrorCode.NOT_TODO_OWNER);
			}

			User managerUser = userRepository.findById(request.getManagerUserId())
				.orElseThrow(() -> new BusinessException(ErrorCode.MANAGER_USER_NOT_FOUND));

			if (ObjectUtils.nullSafeEquals(user.getId(), managerUser.getId())) {
				throw new BusinessException(ErrorCode.CANNOT_ASSIGN_SELF);
			}

			// 중복 요청 처리
			if (managerRepository.existsByTodoIdAndUserId(todo.getId(), managerUser.getId())) {
				throw new BusinessException(ErrorCode.DUPLICATE_MANAGER);
			}

			Manager newManagerUser = new Manager(managerUser, todo);
			Manager savedManagerUser = managerRepository.saveAndFlush(newManagerUser);

			status = LogStatus.SUCCESS;

			return new ManagerSaveResponse(
				savedManagerUser.getId(),
				new UserResponse(managerUser.getId(), managerUser.getNickname(), managerUser.getEmail())
			);
		} catch (BusinessException e) {
			errorCode = e.getErrorCode().getCode();
			throw e;
		} finally {
			// 성공/실패와 상관없이 저장
			logService.saveManagerLog(authUser.getId(), authUser.getNickname(), request.getManagerUserId(), todoId, status, errorCode);
		}
	}

    public List<ManagerResponse> getManagers(long todoId) {
		Todo todo = findTodo(todoId);

        List<Manager> managerList = managerRepository.findByTodoIdWithUser(todo.getId());

        List<ManagerResponse> dtoList = new ArrayList<>();
        for (Manager manager : managerList) {
            User user = manager.getUser();
            dtoList.add(new ManagerResponse(
                    manager.getId(),
                    new UserResponse(user.getId(), user.getNickname(), user.getEmail())
            ));
        }
        return dtoList;
    }

    @Transactional
    public void deleteManager(AuthUser authUser, long todoId, long managerId) {
        User user = User.fromAuthUser(authUser);

        Todo todo = findTodo(todoId);

		if (todo.getUser() == null) {
			throw new BusinessException(ErrorCode.TODO_USER_NOT_FOUND);
		}
		if (!ObjectUtils.nullSafeEquals(user.getId(), todo.getUser().getId())) {
			throw new BusinessException(ErrorCode.NOT_TODO_OWNER);
		}

        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGER_NOT_FOUND));

        if (!ObjectUtils.nullSafeEquals(todo.getId(), manager.getTodo().getId())) {
            throw new BusinessException(ErrorCode.MANAGER_NOT_IN_TODO);
        }

        managerRepository.delete(manager);
    }

	// ============  helper ==============
	private Todo findTodo(long todoId){
		return todoRepository.findById(todoId).orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));
	}
}
