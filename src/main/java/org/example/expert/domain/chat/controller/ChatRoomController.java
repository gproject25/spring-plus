package org.example.expert.domain.chat.controller;

import java.util.List;

import org.example.expert.domain.chat.dto.request.ChatRoomCreateRequest;
import org.example.expert.domain.chat.dto.response.ChatMessageResponse;
import org.example.expert.domain.chat.dto.response.ChatRoomResponse;
import org.example.expert.domain.chat.service.ChatRoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/chat/rooms")
@RequiredArgsConstructor
public class ChatRoomController {

	private final ChatRoomService chatRoomService;

	@PostMapping
	public ResponseEntity<ChatRoomResponse> createRoom(@Valid @RequestBody ChatRoomCreateRequest request) {
		return ResponseEntity.ok(chatRoomService.createRoom(request.getName()));
	}

	@GetMapping
	public ResponseEntity<List<ChatRoomResponse>> getRooms() {
		return ResponseEntity.ok(chatRoomService.getRooms());
	}

	@GetMapping("/{roomId}/messages")
	public ResponseEntity<List<ChatMessageResponse>> getMessages(
		@PathVariable Long roomId,
		@RequestParam(required = false) Long lastMessageId,
		@RequestParam(defaultValue = "30") @Min(1) @Max(100) int size
	) {
		return ResponseEntity.ok(chatRoomService.getMessages(roomId, lastMessageId, size));
	}
}
