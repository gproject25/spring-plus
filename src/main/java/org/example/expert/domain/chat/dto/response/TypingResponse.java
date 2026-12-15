package org.example.expert.domain.chat.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class TypingResponse {
	private final Long roomId;
	private final String sender;
	private final boolean typing;
}
