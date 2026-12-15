package org.example.expert.domain.chat.common;

import lombok.NoArgsConstructor;

// 구독하는 STOMP 주소 관리
@NoArgsConstructor
public final class ChatDestinations {

	public static String messages(Long roomId) {
		return "/sub/chat/" + roomId;
	}

	public static String typing(Long roomId) {
		return "/sub/chat/" + roomId + "/typing";
	}
}

