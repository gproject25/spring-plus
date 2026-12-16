package org.example.expert.domain.chat.common;

import java.util.List;
import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

// 채팅 STOMP 주소 + 상수 관리
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ChatStompConstants {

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

	// 와일드카드(/sub/**) 구독을 막기 위해 정확히 일치하는 주소만 허용
	private static final List<Pattern> SUBSCRIBABLE_DESTINATIONS = List.of(
		Pattern.compile(CHAT_ROOM_PREFIX + "\\d+"),                      // /sub/chat/{roomId}
		Pattern.compile(CHAT_ROOM_PREFIX + "\\d+" + TYPING_SUFFIX),      // /sub/chat/{roomId}/typing
		Pattern.compile(Pattern.quote(USER_PREFIX + ERROR_QUEUE))        // /user/queue/errors
	);

	public static String messages(Long roomId) {
		return CHAT_ROOM_PREFIX + roomId;
	}

	public static String typing(Long roomId) {
		return messages(roomId) + TYPING_SUFFIX;
	}

	public static boolean isSubscribable(String destination) {
		return destination != null && SUBSCRIBABLE_DESTINATIONS.stream()
			.anyMatch(p -> p.matcher(destination).matches());
	}

	public static boolean isAppDestination(String destination) {
		return destination != null && destination.startsWith(APP_PREFIX + "/");
	}
}

