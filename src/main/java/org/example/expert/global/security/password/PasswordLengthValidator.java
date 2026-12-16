package org.example.expert.global.security.password;

import org.example.expert.global.annotation.ValidPassword;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// BCrypt 가 처리할 수 있는 길이인지 검증 (글자 수가 아닌 바이트 기준)
public class PasswordLengthValidator implements ConstraintValidator<ValidPassword, String> {

	@Override
	public boolean isValid(String password, ConstraintValidatorContext context) {
		if (password == null || !PasswordEncoder.isTooLong(password)) {
			return true;
		}

		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(
			"비밀번호는 " + PasswordEncoder.MAX_PASSWORD_BYTES + "바이트 이하여야 합니다. (한글은 글자당 3바이트)")
			.addConstraintViolation();
		return false;
	}
}
