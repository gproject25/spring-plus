package org.example.expert.domain.user.service;

import lombok.RequiredArgsConstructor;

import org.example.expert.domain.PageResponse;
import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.global.exception.BusinessException;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.PasswordEncoder;
import org.example.expert.domain.user.dto.request.UserChangePasswordRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse getUser(long userId) {
        User user = findUser(userId);
        return new UserResponse(user.getId(), user.getNickname(), user.getEmail());
    }

    @Transactional
    public void changePassword(long userId, UserChangePasswordRequest userChangePasswordRequest) {
		User user = findUser(userId);

		if (!passwordEncoder.matches(userChangePasswordRequest.getOldPassword(), user.getPassword())) {
			throw new BusinessException(ErrorCode.INVALID_PASSWORD);
		}

		validateNewPassword(userChangePasswordRequest);

		if (passwordEncoder.matches(userChangePasswordRequest.getNewPassword(), user.getPassword())) {
			throw new BusinessException(ErrorCode.DUPLICATE_PASSWORD);
		}

        user.changePassword(passwordEncoder.encode(userChangePasswordRequest.getNewPassword()));
    }

	public PageResponse<UserResponse> searchUsers(UserSearchRequest request) {
		return PageResponse.from(userRepository.searchUsers(request));
	}

	// ============  helper ==============
	private User findUser(long userId) {
		return userRepository.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
	}

    private static void validateNewPassword(UserChangePasswordRequest userChangePasswordRequest) {
        if (userChangePasswordRequest.getNewPassword().length() < 8 ||
                !userChangePasswordRequest.getNewPassword().matches(".*\\d.*") ||
                !userChangePasswordRequest.getNewPassword().matches(".*[A-Z].*")) {
            throw new BusinessException(ErrorCode.CANNOT_CREATE_PASSWORD);
        }
    }
}
