package org.example.expert.domain.chat.controller;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.example.expert.domain.chat.common.ChatSender;
import org.example.expert.domain.chat.dto.request.ChatMessageRequest;
import org.example.expert.domain.chat.dto.request.TypingRequest;
import org.example.expert.domain.chat.service.ChatMessageService;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.exception.ErrorResponse;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {

	private final ChatMessageService chatMessageService;

	@MessageMapping("/chat.send")
	public void send(@Payload @Validated ChatMessageRequest request, ChatSender sender) {
		chatMessageService.sendMessage(sender, request);
	}

	@MessageMapping("/chat.typing")
	public void typing(@Payload @Validated TypingRequest request, ChatSender sender) {
		chatMessageService.sendTyping(sender, request);
	}

	// ===== 에러는 보낸 사람에게만: /user/queue/errors =====
	@MessageExceptionHandler(BusinessException.class)
	@SendToUser(ChatStompConstants.ERROR_QUEUE)
	public ErrorResponse handleBusinessException(BusinessException e) {
		return new ErrorResponse(e.getErrorCode());
	}

	@MessageExceptionHandler(MethodArgumentNotValidException.class)
	@SendToUser(ChatStompConstants.ERROR_QUEUE)
	public ErrorResponse handleValidationException(MethodArgumentNotValidException e) {
		return new ErrorResponse(ErrorCode.INVALID_INPUT);
	}

	// JSON 파싱 실패 등 메시지 형식 오류
	@MessageExceptionHandler(MessageConversionException.class)
	@SendToUser(ChatStompConstants.ERROR_QUEUE)
	public ErrorResponse handleMessageConversionException(MessageConversionException e) {
		return new ErrorResponse(ErrorCode.REQUEST_FORMAT_INVALID);
	}

	@MessageExceptionHandler(Exception.class)
	@SendToUser(ChatStompConstants.ERROR_QUEUE)
	public ErrorResponse handleException(Exception e) {
		log.error("[WS - ERROR]", e);
		return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR);
	}
}
