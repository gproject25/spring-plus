package org.example.expert.domain.chat.dto.response;

import org.example.expert.domain.chat.entity.ChatRoom;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatRoomResponse {
	private final Long id;
	private final String name;

	public static ChatRoomResponse from(ChatRoom room) {
		return new ChatRoomResponse(
			room.getId(),
			room.getName()
		);
	}
}
