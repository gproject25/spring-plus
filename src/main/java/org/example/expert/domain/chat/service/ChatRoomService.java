package org.example.expert.domain.chat.service;

import java.util.List;

import org.example.expert.domain.chat.dto.response.ChatMessageResponse;
import org.example.expert.domain.chat.dto.response.ChatRoomResponse;
import org.example.expert.domain.chat.entity.ChatRoom;
import org.example.expert.domain.chat.repository.ChatMessageRepository;
import org.example.expert.domain.chat.repository.ChatRoomRepository;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ChatRoomService {
	private final ChatRoomRepository chatRoomRepository;
	private final ChatMessageRepository chatMessageRepository;

	@Transactional
	public ChatRoomResponse createRoom(String name) {
		return ChatRoomResponse.from(chatRoomRepository.save(new ChatRoom(name)));
	}

	public List<ChatMessageResponse> getMessages(Long roomId, Long lastMessageId, int size) {
		if(!chatRoomRepository.existsById(roomId)) {
			throw new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND);
		}

		return chatMessageRepository.findMessages(roomId, lastMessageId, PageRequest.of(0,size)).stream()
			.map(ChatMessageResponse::from)
			.toList();
	}

	public List<ChatRoomResponse> getRooms() {
		return chatRoomRepository.findAll().stream()
			.map(ChatRoomResponse::from)
			.toList();
	}
}
