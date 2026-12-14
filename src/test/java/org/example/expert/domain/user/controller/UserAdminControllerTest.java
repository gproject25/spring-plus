package org.example.expert.domain.user.controller;

import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import org.example.expert.domain.user.dto.request.UserRoleChangeRequest;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.domain.user.service.UserAdminService;
import org.example.expert.global.config.SecurityConfig;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.AuthUser;
import org.example.expert.global.security.SecurityResponseWriter;
import org.example.expert.global.security.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(UserAdminController.class)
@Import({SecurityConfig.class, SecurityResponseWriter.class})
class UserAdminControllerTest {

	private static final AuthUser ADMIN = new AuthUser(1L, "admin", "admin@gmail.com", UserRole.ADMIN);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private UserAdminService userAdminService;

	@MockBean
	private JwtUtil jwtUtil;

	@Test
	void 유저_권한_변경_성공() throws Exception {
		// given
		long userId = 1L;
		Map<String, String> body = Map.of("role", "ADMIN");

		// when
		ResultActions result = mockMvc.perform(patch("/admin/users/{userId}", userId)
			.with(loginAs(ADMIN))
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(body)));

		// then
		result.andExpect(status().isOk());
		verify(userAdminService).changeUserRole(eq(userId), any(UserRoleChangeRequest.class));
	}

	@Test
	void 유효하지_않은_권한이면_400을_반환한다() throws Exception {
		// given
		long userId = 1L;
		ErrorCode errorCode = ErrorCode.INVALID_USER_ROLE;
		Map<String, String> body = Map.of("role", "WRONG");

		willThrow(new BusinessException(errorCode))
			.given(userAdminService).changeUserRole(eq(userId), any(UserRoleChangeRequest.class));

		// when
		ResultActions result = mockMvc.perform(patch("/admin/users/{userId}", userId)
			.with(loginAs(ADMIN))
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(body)));

		// then
		result.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value(errorCode.getCode()))
			.andExpect(jsonPath("$.message").value(errorCode.getMessage()));
	}

	@Test
	void 유저가_존재하지_않으면_404를_반환한다() throws Exception {
		// given
		long userId = 999L;
		ErrorCode errorCode = ErrorCode.USER_NOT_FOUND;
		Map<String, String> body = Map.of("role", "ADMIN");

		willThrow(new BusinessException(errorCode))
			.given(userAdminService).changeUserRole(eq(userId), any(UserRoleChangeRequest.class));

		// when
		ResultActions result = mockMvc.perform(patch("/admin/users/{userId}", userId)
			.with(loginAs(ADMIN))
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(body)));

		// then
		result.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value(errorCode.getCode()))
			.andExpect(jsonPath("$.message").value(errorCode.getMessage()));
	}

	private RequestPostProcessor loginAs(AuthUser authUser) {
		return authentication(UsernamePasswordAuthenticationToken.authenticated(
			authUser, null,
			List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getUserRole().name()))));
	}
}