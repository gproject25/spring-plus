package org.example.expert.domain.auth.dto.request;

import org.example.expert.global.annotation.ValidPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

	@NotBlank
	private String nickname;
    @NotBlank @Email
    private String email;
    @NotBlank
	@ValidPassword
    private String password;
    @NotBlank
    private String userRole;
}
