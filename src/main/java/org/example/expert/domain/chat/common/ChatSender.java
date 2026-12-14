package org.example.expert.domain.chat.common;

import org.example.expert.global.security.AuthUser;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ChatSender {
	private final AuthUser authUser;
	private final String alias;
}
