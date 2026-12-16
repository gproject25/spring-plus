package org.example.expert.global.config.redis;

import org.example.expert.domain.chat.common.ChatStompConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ChatRedisPublisher {

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;


	// destination 예시: /sub/chat/1
	public void publish(String destination, Object payload) {
		try{
			// redis channel으로 stomp:/sub/chat/1을 publish
			redisTemplate.convertAndSend(ChatStompConstants.CHANNEL_PREFIX + destination, objectMapper.writeValueAsString(payload));
		} catch(JsonProcessingException e){
			throw new IllegalStateException("Redis 메시지 직렬화 실패: " + destination, e);
		}
	}
}
