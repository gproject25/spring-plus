package org.example.expert.domain.auth.dto.request;

import org.example.expert.global.annotation.ValidPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

	@NotBlank
	@Size(max = 255)
	private String nickname;
    @NotBlank @Email
    @Size(max = 255)
    private String email;
    @NotBlank
	@ValidPassword
    private String password;
}
