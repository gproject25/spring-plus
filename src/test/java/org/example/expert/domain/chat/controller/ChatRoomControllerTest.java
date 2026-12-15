package org.example.expert.domain.chat.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.example.expert.domain.chat.service.ChatRoomService;
import org.example.expert.global.config.SecurityConfig;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.SecurityResponseWriter;
import org.example.expert.global.security.jwt.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChatRoomController.class)
@Import({SecurityConfig.class, SecurityResponseWriter.class})
class ChatRoomControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ChatRoomService chatRoomService;

	@MockBean
	private JwtUtil jwtUtil;

	@ParameterizedTest
	@ValueSource(ints = {0, 101})
	@DisplayName("size가 범위를 벗어나면 필드명이 size인 검증 에러를 반환한다")
	void getMessages_invalidSize(int size) throws Exception {
		mockMvc.perform(get("/chat/rooms/1/messages").param("size", String.valueOf(size)).with(user("user")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value(ErrorCode.INVALID_INPUT.getCode()))
			.andExpect(jsonPath("$.validationErrors[0].field").value("size"));
	}
}
