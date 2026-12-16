package org.example.expert.domain.chat.event;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.example.expert.global.config.redis.ChatRedisPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;


// 메시지 저장이 커밋 후 -> publish/Redis로 전송
@Component
@RequiredArgsConstructor
public class ChatMessageEventListener {
	private final ChatRedisPublisher redisPublisher;

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onMessageSent(ChatMessageSentEvent event) {
		redisPublisher.publish(ChatStompConstants.messages(event.message().getRoomId()), event.message());
	}
}
