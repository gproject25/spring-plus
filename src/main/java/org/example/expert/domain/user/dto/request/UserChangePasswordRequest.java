package org.example.expert.domain.user.dto.request;

import org.example.expert.global.annotation.ValidPassword;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserChangePasswordRequest {
    @NotBlank
    private String oldPassword;
    @NotBlank
	@ValidPassword
    private String newPassword;
}
