package org.example.expert.domain.user.service;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import org.example.expert.domain.PageResponse;
import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Redis 장애가 요청 실패로 이어지지 않도록, 캐시 오류는 로그만 남기고 넘어감
@Slf4j
@Service
@RequiredArgsConstructor
public class UserCacheService {

	private final RedisTemplate<String, Object> redisTemplate;

	private static final String CACHE_USER_PREFIX = "userSearch:";
	// 닉네임 조건이 없는 검색 (닉네임은 빈 값일 수 없으므로 겹치지 않음)
	private static final String ALL_USERS = "";
	private static final Duration USER_SEARCH_TTL = Duration.ofMinutes(10);

	// 캐시 조회 메서드
	public PageResponse<UserResponse> getUserCache(UserSearchRequest request) {
		try {
			return (PageResponse<UserResponse>) redisTemplate.opsForValue().get(createKey(request));
		} catch (DataAccessException e) {
			log.warn("유저 검색 캐시 조회 실패: {}", e.getMessage());
			return null;
		}
	}

	// 캐시 저장 메서드
	public void saveUserCache(UserSearchRequest request, PageResponse<UserResponse> result) {
		try {
			redisTemplate.opsForValue().set(createKey(request), result, USER_SEARCH_TTL);
		} catch (DataAccessException e) {
			log.warn("유저 검색 캐시 저장 실패: {}", e.getMessage());
		}
	}

	// 캐시 삭제: 해당 닉네임 검색 + 닉네임 없는 전체 목록
	public void clearUserCache(String nickname) {
		try {
			Set<String> keys = new HashSet<>();
			addKeys(keys, nickname);
			addKeys(keys, ALL_USERS);
			if (!keys.isEmpty()) {
				redisTemplate.delete(keys);
			}
		} catch (DataAccessException e) {
			log.warn("유저 검색 캐시 삭제 실패: {}", e.getMessage());
		}
	}

	// ================= Helper =====================
	private void addKeys(Set<String> keys, String nickname) {
		Set<String> found = redisTemplate.keys(CACHE_USER_PREFIX + nickname + ":*");
		if (found != null) {
			keys.addAll(found);
		}
	}

	private String createKey(UserSearchRequest request) {
		String nickname = request.getNickname() == null ? ALL_USERS : request.getNickname();
		return CACHE_USER_PREFIX + nickname + ":" + request.getPage() + ":" + request.getSize()
			+ ":" + request.getSortBy() + ":" + request.getSortOrder();

		// 예) userSearch:alice:1:10:ID:ASC
	}
}
