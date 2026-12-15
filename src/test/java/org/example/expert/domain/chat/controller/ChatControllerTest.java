package org.example.expert.domain.chat.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.expert.domain.chat.common.ChatSenderArgumentResolver;
import org.example.expert.domain.chat.service.ChatMessageService;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.interceptor.StompAuthInterceptor;
import org.example.expert.global.security.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.support.SimpAnnotationMethodMessageHandler;
import org.springframework.messaging.support.ExecutorSubscribableChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class ChatControllerTest {

	private final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
	private final ChatMessageService chatMessageService = mock(ChatMessageService.class);
	private final List<Message<?>> sentMessages = new ArrayList<>();

	private SimpAnnotationMethodMessageHandler messageHandler;

	@BeforeEach
	void setUp() {
		MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter(objectMapper);
		SimpMessagingTemplate template = new SimpMessagingTemplate((message, timeout) -> sentMessages.add(message));
		template.setMessageConverter(converter);

		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();

		StaticApplicationContext context = new StaticApplicationContext();
		context.registerBean(ChatController.class, () -> new ChatController(chatMessageService));
		context.refresh();

		messageHandler = new SimpAnnotationMethodMessageHandler(
			new ExecutorSubscribableChannel(), new ExecutorSubscribableChannel(), template);
		messageHandler.setApplicationContext(context);
		messageHandler.setDestinationPrefixes(List.of("/pub"));
		messageHandler.setMessageConverter(converter);
		messageHandler.setValidator(validator);
		messageHandler.setCustomArgumentResolvers(List.of(new ChatSenderArgumentResolver()));
		messageHandler.afterPropertiesSet();
	}

	@Test
	@DisplayName("올바른 메시지는 에러 없이 서비스로 전달된다")
	void send_success() {
		send("/pub/chat.send", "{\"roomId\":1,\"content\":\"안녕하세요\"}");

		verify(chatMessageService).sendMessage(any(), any());
		assertThat(sentMessages).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {"{\"roomId\":1,\"content\":\" \"}", "{\"content\":\"안녕하세요\"}"})
	@DisplayName("입력값이 올바르지 않으면 INVALID_INPUT 에러를 보낸다")
	void send_invalidInput(String body) throws Exception {
		send("/pub/chat.send", body);

		assertError(ErrorCode.INVALID_INPUT);
		verifyNoInteractions(chatMessageService);
	}

	@ParameterizedTest
	@ValueSource(strings = {"/pub/chat.send", "/pub/chat.typing"})
	@DisplayName("JSON 형식이 아니면 REQUEST_FORMAT_INVALID 에러를 보낸다")
	void malformedJson(String destination) throws Exception {
		send(destination, "{bad");

		assertError(ErrorCode.REQUEST_FORMAT_INVALID);
		verifyNoInteractions(chatMessageService);
	}

	@Test
	@DisplayName("채팅방이 없으면 CHAT_ROOM_NOT_FOUND 에러를 보낸다")
	void send_roomNotFound() throws Exception {
		willThrow(new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND))
			.given(chatMessageService).sendMessage(any(), any());

		send("/pub/chat.send", "{\"roomId\":999,\"content\":\"안녕하세요\"}");

		assertError(ErrorCode.CHAT_ROOM_NOT_FOUND);
	}

	private void send(String destination, String body) {
		AuthUser authUser = new AuthUser(1L, "user", "user@test.com", UserRole.USER);

		SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.create();
		accessor.setDestination(destination);
		accessor.setSessionId("session");
		accessor.setSessionAttributes(new HashMap<>(Map.of(StompAuthInterceptor.ALIAS_ATTRIBUTE, "익명-1234")));
		accessor.setUser(UsernamePasswordAuthenticationToken.authenticated(authUser, null, List.of()));

		messageHandler.handleMessage(MessageBuilder.createMessage(
			body.getBytes(StandardCharsets.UTF_8), accessor.getMessageHeaders()));
	}

	private void assertError(ErrorCode errorCode) throws Exception {
		assertThat(sentMessages).hasSize(1);
		Message<?> message = sentMessages.get(0);
		assertThat(SimpMessageHeaderAccessor.getDestination(message.getHeaders())).endsWith("/queue/errors");

		JsonNode error = objectMapper.readTree((byte[])message.getPayload());
		assertThat(error.get("code").asText()).isEqualTo(errorCode.getCode());
	}
}
