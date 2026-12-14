package org.example.expert.domain.todo.controller;

import org.example.expert.global.config.SecurityConfig;
import org.example.expert.global.security.AuthUser;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.service.TodoService;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.SecurityResponseWriter;
import org.example.expert.global.security.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
@Import({SecurityConfig.class, SecurityResponseWriter.class})
class TodoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TodoService todoService;

	@MockBean
	private JwtUtil jwtUtil;

	@Test
	void todo_단건_조회에_성공한다() throws Exception {
		// given
		long todoId = 1L;
		String title = "title";
		AuthUser authUser = new AuthUser(1L, "user", "email", UserRole.USER);
		User user = User.fromAuthUser(authUser);
		UserResponse userResponse = new UserResponse(user.getId(), user.getNickname(), user.getEmail());
		TodoResponse response = new TodoResponse(
			todoId,
			title,
			"contents",
			"Sunny",
			userResponse,
			LocalDateTime.now(),
			LocalDateTime.now()
		);

		// when
		when(todoService.getTodo(todoId)).thenReturn(response);

		// then
		mockMvc.perform(get("/todos/{todoId}", todoId).with(loginAs(authUser)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(todoId))
			.andExpect(jsonPath("$.title").value(title));
	}

	@Test
	void todo_단건_조회_시_todo가_존재하지_않아_예외가_발생한다() throws Exception {
		// given
		long todoId = 1L;
		ErrorCode errorCode = ErrorCode.TODO_NOT_FOUND;
		AuthUser authUser = new AuthUser(1L, "user", "email", UserRole.USER);

		given(todoService.getTodo(todoId))
			.willThrow(new BusinessException(errorCode));

		// when
		ResultActions result = mockMvc.perform(get("/todos/{todoId}", todoId).with(loginAs(authUser)));

		// then
		result.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value(errorCode.getCode()))
			.andExpect(jsonPath("$.message").value(errorCode.getMessage()))
			.andExpect(jsonPath("$.timestamp").exists());

		verify(todoService).getTodo(todoId);
	}

	private RequestPostProcessor loginAs(AuthUser authUser) {
		return authentication(UsernamePasswordAuthenticationToken.authenticated(
			authUser, null,
			List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getUserRole().name()))));
	}
}