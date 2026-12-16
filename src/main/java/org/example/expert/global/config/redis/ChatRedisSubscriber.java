package org.example.expert.global.config.redis;

import java.nio.charset.StandardCharsets;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


// Redis에서 메시지를 받고 연결된 WebSocket 클라이언트들로 전송
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatRedisSubscriber implements MessageListener {

	private final SimpMessagingTemplate messagingTemplate;
	private final ObjectMapper objectMapper;

	@Override
	public void onMessage(Message message, byte[] pattern) {
		String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
		String destination = channel.substring(ChatStompConstants.CHANNEL_PREFIX.length());

		try {
			JsonNode payload = objectMapper.readTree(message.getBody());

			// 구독자에게 메시지 전송
			messagingTemplate.convertAndSend(destination, payload);
		} catch (Exception e) {
			log.error("Redis -> STOMP 전달 실패. channel={}", channel, e);
		}
	}
}
