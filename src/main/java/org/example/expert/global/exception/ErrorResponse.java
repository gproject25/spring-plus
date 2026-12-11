package org.example.expert.global.exception;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
	"code",
	"message",
	"timestamp",
	"validationErrors"
})
public class ErrorResponse {
	private final String code;
	private final String message;
	private final LocalDateTime timestamp;

	//Bean Validation 검증용
	private final List<ValidationErrorResponse> validationErrors;

	public ErrorResponse(ErrorCode errorCode) {
		this.code = errorCode.getCode();
		this.message = errorCode.getMessage();
		this.timestamp = LocalDateTime.now();
		this.validationErrors = null;
	}

	public ErrorResponse(ErrorCode errorCode, List<ValidationErrorResponse> validationErrors) {
		this.code = errorCode.getCode();
		this.message = errorCode.getMessage();
		this.timestamp = LocalDateTime.now();
		this.validationErrors = validationErrors;
	}
}
