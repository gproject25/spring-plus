package org.example.expert.domain.auth.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import org.example.expert.domain.auth.dto.request.SignupRequest;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.domain.user.repository.UserRepository;
import org.example.expert.global.security.password.PasswordEncoder;
import org.example.expert.global.security.jwt.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private ApplicationEventPublisher eventPublisher;
	@Mock
	private JwtUtil jwtUtil;
	@InjectMocks
	private AuthService authService;

	@Test
	@DisplayName("회원가입한 유저의 권한은 항상 USER 이다")
	void signupAlwaysCreatesUserRole() {
		given(passwordEncoder.encode(anyString())).willReturn("encoded");
		given(userRepository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

		authService.signup(new SignupRequest("엘리스", "alice@gmail.com", "User1234@"));

		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
		then(userRepository).should().save(captor.capture());
		assertThat(captor.getValue().getUserRole()).isEqualTo(UserRole.USER);
		then(jwtUtil).should().createToken(any(), eq("엘리스"), eq("alice@gmail.com"), eq(UserRole.USER));
	}
}
