package org.example.expert.global.config;

import java.util.List;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.example.expert.domain.chat.common.ChatSenderArgumentResolver;
import org.example.expert.global.interceptor.StompAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.handler.invocation.HandlerMethodArgumentResolver;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	private final StompAuthInterceptor stompAuthInterceptor;

	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry) {
		registry.enableSimpleBroker(ChatStompConstants.BROKER_PREFIX, ChatStompConstants.USER_QUEUE_PREFIX);       // 서버 -> 클라이언트
		registry.setApplicationDestinationPrefixes(ChatStompConstants.APP_PREFIX);  // 클라이언트 -> 서버
		registry.setUserDestinationPrefix(ChatStompConstants.USER_PREFIX);          // 개인 메시지 (에러)
	}

	// 처음 연결하는 주소: ws://localhost:8080/ws
	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint(("/ws"))
			.setAllowedOriginPatterns("*")
			.withSockJS();
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(stompAuthInterceptor);
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
		argumentResolvers.add(new ChatSenderArgumentResolver());
	}
}
