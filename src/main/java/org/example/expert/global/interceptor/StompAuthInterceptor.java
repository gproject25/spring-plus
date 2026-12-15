package org.example.expert.global.interceptor;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.example.expert.global.security.AuthUser;
import org.example.expert.global.security.jwt.JwtUtil;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * STOMP CONNECT 프레임의 Authorization 헤더로 JWT 인증
 * - 인증 정보 -> Authentication + AuthUser
 * - 연결마다 익명 닉네임을 부여해 세션에 저장
 */
@Component
@RequiredArgsConstructor
public class StompAuthInterceptor implements ChannelInterceptor {

	public static final String ALIAS_ATTRIBUTE = "chatAlias";
	private final JwtUtil jwtUtil;

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		// 메시지 가로채기
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

		// CONNECT 가 아닌 프레임은 인증 없이 통과
		if(accessor == null || !StompCommand.CONNECT.equals(accessor.getCommand())) {
			return message;
		}

		// 토큰 검증
		String token = jwtUtil.resolveToken(accessor.getFirstNativeHeader("Authorization"));
		if(token == null || jwtUtil.validateToken(token) != null) {
			throw new MessagingException("유효하지 않은 토큰입니다.");
		}

		// 인증 정보 저장
		AuthUser authUser = jwtUtil.getAuthUser(token);
		accessor.setUser(UsernamePasswordAuthenticationToken.authenticated(
			authUser, null,
			List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getUserRole().name()))));

		// 익명 닉네임 설정
		accessor.getSessionAttributes().put(ALIAS_ATTRIBUTE,"익명-" + ThreadLocalRandom.current().nextInt(1000,10000));

		return message;
	}

}
