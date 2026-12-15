package org.example.expert.domain.user.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.config.PersistenceConfig;
import org.example.expert.global.config.QuerydslConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

@DataJpaTest
@Import({QuerydslConfig.class, PersistenceConfig.class})
class UserSearchRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	@DisplayName("닉네임 없이 검색해도 count 쿼리가 실행되어 전체 유저 수를 반환한다")
	void searchUsers_withoutNickname_countsAllUsers() {
		// given
		for (int i = 1; i <= 3; i++) {
			userRepository.save(new User("유저" + i, "user" + i + "@test.com", "password", UserRole.USER));
		}

		// when: 첫 페이지가 가득 차야 count 쿼리가 실행된다
		Page<UserResponse> result = userRepository.searchUsers(new UserSearchRequest(1, 2, null, null, null));

		// then
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(3);
	}
}
