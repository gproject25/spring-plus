package org.example.expert.domain.chat.event;

import org.example.expert.domain.chat.dto.response.ChatMessageResponse;

public record ChatMessageSentEvent(ChatMessageResponse message) {
}
