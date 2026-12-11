package org.example.expert.domain.todo.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import org.example.expert.global.security.auth.AuthUser;
import org.example.expert.domain.todo.dto.request.TodoSaveRequest;
import org.example.expert.domain.todo.dto.response.TodoSaveResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.todo.repository.TodoRepository;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.client.WeatherClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

	@Mock
	private TodoRepository todoRepository;

	@Mock
	private WeatherClient weatherClient;

	@InjectMocks
	private TodoService todoService;


	@Test
	void 일정_저장_성공() {
		// given
		AuthUser authUser = new AuthUser(1L, "닉네임","test@test.com", UserRole.USER);
		TodoSaveRequest request = new TodoSaveRequest("제목", "내용");

		given(weatherClient.getTodayWeather()).willReturn("Sunny");
		given(todoRepository.save(any(Todo.class))).willAnswer(invocation -> {
			Todo todo = invocation.getArgument(0);
			ReflectionTestUtils.setField(todo, "id", 1L);
			return todo;
		});

		// when
		TodoSaveResponse response = todoService.saveTodo(authUser, request);

		// then
		assertThat(response.getId()).isEqualTo(1L);
		assertThat(response.getTitle()).isEqualTo("제목");
		assertThat(response.getContents()).isEqualTo("내용");
		assertThat(response.getWeather()).isEqualTo("Sunny");
		assertThat(response.getUser().getId()).isEqualTo(1L);
		assertThat(response.getUser().getEmail()).isEqualTo("test@test.com");

		verify(todoRepository).save(any(Todo.class));
	}
}
