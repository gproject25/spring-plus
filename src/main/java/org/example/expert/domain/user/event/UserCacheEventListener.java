package org.example.expert.domain.user.event;

import org.example.expert.domain.user.service.UserCacheService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;

// 커밋 전에 지우면 이전 목록이 다시 캐시될 수 있으므로, 회원가입이 커밋된 후 삭제
@Component
@RequiredArgsConstructor
public class UserCacheEventListener {
	private final UserCacheService userCacheService;

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onUserSignedUp(UserSignedUpEvent event) {
		userCacheService.clearUserCache(event.nickname());
	}
}
