package org.example.expert.global.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
	// common
	REQUEST_FORMAT_INVALID(HttpStatus.BAD_REQUEST, "C001", "잘못된 요청 형식입니다."),
	INVALID_INPUT(HttpStatus.BAD_REQUEST, "C002", "입력값이 올바르지 않습니다."),
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C003", "서버 내부 오류가 발생했습니다."),
	REQUEST_URL_INVALID(HttpStatus.NOT_FOUND, "C004", "URL 경로가 잘못되었습니다."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "C005", "지원하지 않는 HTTP 메서드입니다."),
	DATA_INTEGRITY_VIOLATION(HttpStatus.CONFLICT, "C006", "데이터 무결성 위반이 발생했습니다."),

	// auth
	INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "A001", "이메일 또는 비밀번호가 올바르지 않습니다."),
	INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "A002", "유효하지 않은 토큰입니다."),
	TOKEN_REQUIRED(HttpStatus.UNAUTHORIZED, "A003", "JWT 토큰이 필요합니다."),
	EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "A004", "만료된 JWT 토큰입니다."),
	UNSUPPORTED_TOKEN(HttpStatus.BAD_REQUEST, "A005", "지원되지 않는 JWT 토큰입니다."),
	ADMIN_REQUIRED(HttpStatus.FORBIDDEN, "A006", "관리자 권한이 없습니다."),
	AUTH_ANNOTATION_MISMATCH(HttpStatus.INTERNAL_SERVER_ERROR, "A007", "@Auth와 AuthUser 타입은 함께 사용되어야 합니다."),


	// users
	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "U001", "이미 가입한 이메일입니다."),
	USER_NOT_FOUND(HttpStatus.NOT_FOUND, "U002", "회원을 찾을 수 없습니다."),
	INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "U003", "비밀번호가 일치하지 않습니다."),
	DUPLICATE_PASSWORD(HttpStatus.CONFLICT, "U004", "새 비밀번호는 기존 비밀번호와 같을 수 없습니다."),
	CANNOT_CREATE_PASSWORD(HttpStatus.BAD_REQUEST, "U005", "새 비밀번호는 8자 이상이어야 하고, 숫자와 대문자를 포함해야 합니다."),
	INVALID_USER_ROLE(HttpStatus.BAD_REQUEST, "U006", "USER 또는 ADMIN만 입력할 수 있습니다."),


	// todos
	TODO_NOT_FOUND(HttpStatus.NOT_FOUND, "T001", "Todo를 찾을 수 없습니다."),

	// manager
	TODO_USER_NOT_FOUND(HttpStatus.NOT_FOUND, "M001", "일정을 만든 유저가 존재하지 않습니다."),
	NOT_TODO_OWNER(HttpStatus.FORBIDDEN, "M002", "일정을 만든 유저만 담당자를 등록/삭제할 수 있습니다."),
	MANAGER_USER_NOT_FOUND(HttpStatus.NOT_FOUND, "M003", "등록하려고 하는 담당자 유저가 존재하지 않습니다."),
	CANNOT_ASSIGN_SELF(HttpStatus.BAD_REQUEST, "M004", "일정 작성자는 본인을 담당자로 등록할 수 없습니다."),
	MANAGER_NOT_FOUND(HttpStatus.NOT_FOUND, "M005", "당담자를 찾을 수 없습니다."),
	MANAGER_NOT_IN_TODO(HttpStatus.NOT_FOUND, "M006", "해당 일정에 등록된 담당자가 아닙니다."),

	// weather
	WEATHER_API_FAILED(HttpStatus.BAD_GATEWAY, "W001", "날씨 데이터를 가져오는데 실패했습니다."),
	WEATHER_DATA_EMPTY(HttpStatus.BAD_GATEWAY, "W002", "날씨 데이터가 없습니다."),
	WEATHER_NOT_FOUND_TODAY(HttpStatus.BAD_GATEWAY, "W003", "오늘에 해당하는 날씨 데이터를 찾을 수 없습니다.")

	;

	private final HttpStatus status;
	private final String code;
	private final String message;
}
