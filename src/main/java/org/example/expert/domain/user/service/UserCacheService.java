package org.example.expert.domain.user.service;

import java.time.Duration;
import java.util.Set;

import org.example.expert.domain.PageResponse;
import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserCacheService {

	private final RedisTemplate<String, Object> redisTemplate;

	private static final String CACHE_USER_PREFIX = "userSearch:";
	private static final Duration USER_SEARCH_TTL = Duration.ofMinutes(10);

	// 캐시 조회 메서드
	public PageResponse<UserResponse> getUserCache(UserSearchRequest request) {
		return (PageResponse<UserResponse>) redisTemplate.opsForValue().get(createKey(request));
	}

	// 캐시 저장 메서드
	public void saveUserCache(UserSearchRequest request, PageResponse<UserResponse> result) {
		redisTemplate.opsForValue().set(createKey(request), result, USER_SEARCH_TTL);
	}

	// 캐사 삭제
	public void clearUserCache(String nickname) {
		Set<String> keys = redisTemplate.keys(CACHE_USER_PREFIX + nickname + ":*");
		if (keys != null && !keys.isEmpty()) {
			redisTemplate.delete(keys);
		}
	}

	// ================= Helper =====================
	private String createKey(UserSearchRequest request) {
		return CACHE_USER_PREFIX + request.getNickname() + ":" + request.getPage() + ":" + request.getSize()
			+ ":" + request.getSortBy() + ":" + request.getSortOrder();

		// 예) userSearch:alice:1:10:ID:ASC
	}
}
