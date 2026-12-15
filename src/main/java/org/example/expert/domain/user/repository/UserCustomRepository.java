package org.example.expert.domain.user.repository;

import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.springframework.data.domain.Page;

import jakarta.validation.Valid;

public interface UserCustomRepository {
	Page<UserResponse> searchUsers(UserSearchRequest request);
}
