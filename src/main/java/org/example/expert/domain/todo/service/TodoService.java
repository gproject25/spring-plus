package org.example.expert.domain.todo.service;

import lombok.RequiredArgsConstructor;

import org.example.expert.domain.PageResponse;
import org.example.expert.domain.todo.dto.request.TodoStatSearchRequest;
import org.example.expert.domain.todo.dto.request.TodoSearchRequest;
import org.example.expert.domain.todo.dto.response.TodoSimpleStatResponse;
import org.example.expert.global.client.WeatherClient;
import org.example.expert.global.security.AuthUser;
import org.example.expert.domain.todo.dto.request.TodoSaveRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSaveResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.todo.repository.TodoRepository;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todoRepository;
    private final WeatherClient weatherClient;
	private final TransactionTemplate transactionTemplate;

	// 날씨 API 응답을 기다리는 동안 DB 커넥션을 점유하지 않도록 트랜잭션 없이 실행
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TodoSaveResponse saveTodo(AuthUser authUser, TodoSaveRequest request) {
        User user = User.fromAuthUser(authUser);

        String weather = weatherClient.getTodayWeather();

		// 쓰기 작업만 Transaction 안으로
		Todo savedTodo = transactionTemplate.execute(status ->
			todoRepository.save(new Todo(request.getTitle(), request.getContents(), weather, user))
		);

        return new TodoSaveResponse(
                savedTodo.getId(),
                savedTodo.getTitle(),
                savedTodo.getContents(),
                weather,
                new UserResponse(user.getId(), user.getNickname(), user.getEmail())
        );
    }



    public PageResponse<TodoResponse> getTodos(TodoSearchRequest request) {
		return PageResponse.from(todoRepository.searchTodos(request));
    }

	public PageResponse<TodoSimpleStatResponse> getTodosSimpleStat(TodoStatSearchRequest request) {
		return PageResponse.from(todoRepository.searchSimpleStatTodos(request));
	}

    public TodoResponse getTodo(long todoId) {
        Todo todo = todoRepository.findByIdWithUser(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));

        User user = todo.getUser();

        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getContents(),
                todo.getWeather(),
                new UserResponse(user.getId(), user.getNickname(), user.getEmail()),
                todo.getCreatedAt(),
                todo.getModifiedAt()
        );
    }
}
