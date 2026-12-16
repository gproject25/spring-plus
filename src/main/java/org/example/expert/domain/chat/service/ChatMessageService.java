package org.example.expert.domain.chat.service;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.example.expert.domain.chat.common.ChatSender;
import org.example.expert.domain.chat.dto.request.ChatMessageRequest;
import org.example.expert.domain.chat.dto.request.TypingRequest;
import org.example.expert.domain.chat.dto.response.ChatMessageResponse;
import org.example.expert.domain.chat.dto.response.TypingResponse;
import org.example.expert.domain.chat.entity.ChatMessage;
import org.example.expert.domain.chat.entity.ChatRoom;
import org.example.expert.domain.chat.event.ChatMessageSentEvent;
import org.example.expert.domain.chat.repository.ChatMessageRepository;
import org.example.expert.domain.chat.repository.ChatRoomRepository;
import org.example.expert.domain.user.entity.User;
import org.example.expert.global.config.redis.ChatRedisPublisher;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ChatMessageService {
	private final ChatMessageRepository chatMessageRepository;
	private final ChatRoomRepository chatRoomRepository;
	private final ApplicationEventPublisher eventPublisher;
	private final ChatRedisPublisher redisPublisher;

	@Transactional
	public void sendMessage(ChatSender sender, ChatMessageRequest request) {

		// 1. 채팅방 조회
		ChatRoom chatRoom = chatRoomRepository.findById(request.getRoomId()).orElseThrow(
			() -> new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND));

		// 2. 현재 사용자 정보 꺼내오기
		User user = User.fromAuthUser(sender.getAuthUser());

		// 3. 메시지 저장
		ChatMessage chatMessage = new ChatMessage(chatRoom, user, sender.getAlias(), request.getContent());
		chatMessageRepository.save(chatMessage);

		// 4. 커밋 후 리스너 가 전송
		eventPublisher.publishEvent(new ChatMessageSentEvent(ChatMessageResponse.from(chatMessage)));
	}

	public void sendTyping(ChatSender sender, TypingRequest request) {
		redisPublisher.publish(
			ChatStompConstants.typing(request.getRoomId()),
			new TypingResponse(request.getRoomId(), sender.getAlias(), request.isTyping()));
	}
}
