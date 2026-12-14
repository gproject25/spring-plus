package org.example.expert.domain.todo.repository;

import java.util.Optional;

import org.example.expert.domain.todo.dto.request.TodoSearchRequest;
import org.example.expert.domain.todo.dto.request.TodoStatSearchRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSimpleStatResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;

public interface TodoCustomRepository {

	Optional<Todo> findByIdWithUser(Long todoId);

	Page<TodoResponse> searchTodos(TodoSearchRequest request);

	Page<TodoSimpleStatResponse> searchSimpleStatTodos(TodoStatSearchRequest request);
}

