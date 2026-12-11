package org.example.expert.domain.user.service;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;

import org.example.expert.domain.common.exception.InvalidRequestException;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.domain.user.repository.UserRepository;
import org.example.expert.global.security.PasswordEncoder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserService userService;

	@Test
	void 유저_단건_조회_성공() {
		// given
		long userId = 1L;
		User user = new User("닉네임", "test@test.com", "password", UserRole.USER);
		ReflectionTestUtils.setField(user, "id", userId);

		given(userRepository.findById(userId)).willReturn(Optional.of(user));

		// when
		UserResponse response = userService.getUser(userId);

		// then
		assertThat(response.getId()).isEqualTo(userId);
		assertThat(response.getNickname()).isEqualTo("닉네임");
		assertThat(response.getEmail()).isEqualTo("test@test.com");
	}

	@Test
	void 유저_단건_조회_유저가_존재하지_않아_예외가_발생() {
		// given
		long userId = 1L;
		given(userRepository.findById(userId)).willReturn(Optional.empty());

		// when & then
		InvalidRequestException exception = assertThrows(InvalidRequestException.class,
			() -> userService.getUser(userId));

		assertThat(exception.getMessage()).isEqualTo("User not found");
	}
}