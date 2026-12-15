package org.example.expert.domain.user.service;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class UserCacheServiceTest {

	@Mock
	private RedisTemplate<String, Object> redisTemplate;

	@Mock
	private ValueOperations<String, Object> valueOperations;

	@InjectMocks
	private UserCacheService userCacheService;

	@Test
	@DisplayName("정렬 조건이 다르면 서로 다른 캐시 키를 사용한다")
	void getUserCache_usesSortInKey() {
		// given
		given(redisTemplate.opsForValue()).willReturn(valueOperations);

		// when
		userCacheService.getUserCache(new UserSearchRequest(1, 10, "ID", "ASC", "alice"));
		userCacheService.getUserCache(new UserSearchRequest(1, 10, "CREATED", "DESC", "alice"));

		// then
		verify(valueOperations).get("userSearch:alice:1:10:ID:ASC");
		verify(valueOperations).get("userSearch:alice:1:10:CREATED:DESC");
	}
}
