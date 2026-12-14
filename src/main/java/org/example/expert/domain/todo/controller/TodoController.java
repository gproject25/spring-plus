package org.example.expert.domain.todo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.expert.domain.PageResponse;
import org.example.expert.domain.todo.dto.request.TodoStatSearchRequest;
import org.example.expert.domain.todo.dto.response.TodoSimpleStatResponse;
import org.example.expert.global.annotation.Auth;
import org.example.expert.global.security.AuthUser;
import org.example.expert.domain.todo.dto.request.TodoSaveRequest;
import org.example.expert.domain.todo.dto.request.TodoSearchRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSaveResponse;
import org.example.expert.domain.todo.service.TodoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @PostMapping("/todos")
    public ResponseEntity<TodoSaveResponse> saveTodo(
            @Auth AuthUser authUser,
            @Valid @RequestBody TodoSaveRequest todoSaveRequest
    ) {
        return ResponseEntity.ok(todoService.saveTodo(authUser, todoSaveRequest));
    }

    @GetMapping("/todos")
    public ResponseEntity<PageResponse<TodoResponse>> getTodos(@Valid @ModelAttribute TodoSearchRequest request) {
        return ResponseEntity.ok(todoService.getTodos(request));
    }

	@GetMapping("/todos/stat")
	public ResponseEntity<PageResponse<TodoSimpleStatResponse>> getTodosSimpleStat(@Valid @ModelAttribute TodoStatSearchRequest request) {
		return ResponseEntity.ok(todoService.getTodosSimpleStat(request));
	}

    @GetMapping("/todos/{todoId}")
    public ResponseEntity<TodoResponse> getTodo(@PathVariable long todoId) {
        return ResponseEntity.ok(todoService.getTodo(todoId));
    }
}
