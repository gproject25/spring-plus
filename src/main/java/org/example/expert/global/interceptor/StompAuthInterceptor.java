package org.example.expert.global.interceptor;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.example.expert.domain.chat.common.ChatPrefix;
import org.example.expert.global.security.AuthUser;
import org.example.expert.global.security.jwt.JwtUtil;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * STOMP CONNECT 프레임의 Authorization 헤더로 JWT 인증
 * - 인증 정보 -> Authentication + AuthUser
 * - 연결마다 익명 닉네임을 부여해 세션에 저장
 * - 인증되지 않은 프레임과 /pub 이외의 주소로 보내는 메시지는 거부
 */
@Component
@RequiredArgsConstructor
public class StompAuthInterceptor implements ChannelInterceptor {

	private final JwtUtil jwtUtil;

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		// 메시지 가로채기
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

		if(accessor == null || accessor.getCommand() == null) {
			return message;
		}

		StompCommand command = accessor.getCommand();

		// STOMP 프레임도 CONNECT 와 동일한 연결 요청
		if(command == StompCommand.CONNECT || command == StompCommand.STOMP) {
			authenticate(accessor);
			return message;
		}

		if (command == StompCommand.SUBSCRIBE && !ChatPrefix.isSubscribable(accessor.getDestination())) {
			throw new MessagingException("구독할 수 없는 주소입니다.");
		}

		// 연결 종료는 인증 여부와 관계없이 통과 (세션 정리)
		if(command == StompCommand.DISCONNECT) {
			return message;
		}

		if(!isAuthenticated(accessor)) {
			throw new MessagingException("인증되지 않은 연결입니다.");
		}

		// 클라이언트가 Broker 주소(/sub, /queue)로 직접 보내는 메시지 차단
		// SEND 외에 MESSAGE 프레임도 같은 타입으로 처리되므로 command 가 아닌 타입으로 확인
		if(accessor.getMessageType() == SimpMessageType.MESSAGE && !isAppDestination(accessor.getDestination())) {
			throw new MessagingException("메시지를 보낼 수 없는 주소입니다.");
		}

		return message;
	}


	// =============== Helper ========================

	private void authenticate(StompHeaderAccessor accessor) {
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
		accessor.getSessionAttributes().put(ChatPrefix.ALIAS_ATTRIBUTE,"익명-" + ThreadLocalRandom.current().nextInt(1000,10000));
	}

	private boolean isAuthenticated(StompHeaderAccessor accessor) {
		return accessor.getUser() instanceof Authentication authentication
			&& authentication.getPrincipal() instanceof AuthUser;
	}

	private boolean isAppDestination(String destination) {
		return destination != null && destination.startsWith(ChatPrefix.APP_PREFIX + "/");
	}

}
