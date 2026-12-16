package org.example.expert.global.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.example.expert.global.security.password.PasswordLengthValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordLengthValidator.class)
@Pattern(regexp = "^(?=.*\\d)(?=.*[A-Z]).{8,}$",
	message = "비밀번호는 8자 이상이어야 하고, 숫자와 대문자를 포함해야 합니다.")
public @interface ValidPassword {
	String message() default "비밀번호는 8자 이상이어야 하고, 숫자와 대문자를 포함해야 합니다.";
	Class<?>[] groups() default {};
	Class<? extends Payload>[] payload() default {};
}
