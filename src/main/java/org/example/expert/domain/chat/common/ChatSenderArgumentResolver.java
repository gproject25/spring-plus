package org.example.expert.domain.chat.common;

import java.security.Principal;
import java.util.Map;

import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.interceptor.StompAuthInterceptor;
import org.example.expert.global.security.AuthUser;
import org.springframework.core.MethodParameter;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.invocation.HandlerMethodArgumentResolver;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.core.Authentication;


// MessageMapping -> ChatSender 파라미터를 채워줌
public class ChatSenderArgumentResolver implements HandlerMethodArgumentResolver {
	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return ChatSender.class.equals(parameter.getParameterType());
	}

	@Override
	public Object resolveArgument(MethodParameter parameter, Message<?> message) {
		Principal principal = SimpMessageHeaderAccessor.getUser(message.getHeaders());
		Map<String, Object> attributes = SimpMessageHeaderAccessor.getSessionAttributes(message.getHeaders());

		if (!(principal instanceof Authentication authentication)
			|| !(authentication.getPrincipal() instanceof AuthUser authUser)
			|| attributes == null) {
			throw new BusinessException(ErrorCode.TOKEN_REQUIRED);
		}

		String alias = (String) attributes.get(StompAuthInterceptor.ALIAS_ATTRIBUTE);
		return new ChatSender(authUser, alias);
	}
}
