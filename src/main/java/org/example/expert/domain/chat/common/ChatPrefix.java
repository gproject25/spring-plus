package org.example.expert.domain.chat.common;

import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

// 구독하는 STOMP 주소 관리
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ChatPrefix {

	// 클라이언트 -> 서버 (@MessageMapping)
	public static final String APP_PREFIX = "/pub";

	// 서버 -> 클라이언트 (Broker)
	public static final String BROKER_PREFIX = "/sub";
	public static final String USER_QUEUE_PREFIX = "/queue";
	public static final String USER_PREFIX = "/user";

	// Redis
	public static final String CHANNEL_PREFIX = "stomp:";

	// 익명 값
	public static final String ALIAS_ATTRIBUTE = "chatAlias";

	// 에러 메시지 주소
	public static final String ERROR_QUEUE = USER_QUEUE_PREFIX + "/errors";

	private static final String CHAT_ROOM_PREFIX = BROKER_PREFIX + "/chat/";
	private static final String TYPING_SUFFIX = "/typing";

	// 와일드카드(/sub/**) 구독을 막기 위해 정확히 일치하는 주소만 허용, 구독 주소 추가 시 함께 수정
	private static final Pattern SUBSCRIBABLE_DESTINATION = Pattern.compile(
		CHAT_ROOM_PREFIX + "\\d+(" + TYPING_SUFFIX + ")?|" + USER_PREFIX + ERROR_QUEUE);

	public static String messages(Long roomId) {
		return CHAT_ROOM_PREFIX + roomId;
	}

	public static String typing(Long roomId) {
		return messages(roomId) + TYPING_SUFFIX;
	}

	public static boolean isSubscribable(String destination) {
		return destination != null && SUBSCRIBABLE_DESTINATION.matcher(destination).matches();
	}
}

