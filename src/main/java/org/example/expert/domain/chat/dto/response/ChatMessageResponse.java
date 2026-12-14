package org.example.expert.domain.chat.dto.response;

import java.time.LocalDateTime;

import org.example.expert.domain.chat.entity.ChatMessage;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatMessageResponse {
	private final Long messageId;
	private final Long roomId;
	private final String sender;
	private final String content;
	private final LocalDateTime sentAt;

	public static ChatMessageResponse from(ChatMessage message) {
		return new ChatMessageResponse(
			message.getId(),
			message.getChatRoom().getId(),
			message.getAlias(),
			message.getContent(),
			message.getCreatedAt()
		);
	}
}
