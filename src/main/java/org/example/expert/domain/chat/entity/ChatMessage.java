package org.example.expert.domain.chat.entity;

import org.example.expert.domain.Timestamped;
import org.example.expert.domain.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
	name = "messages",
	indexes = @Index(name = "idx_messages_room_id_id", columnList = "chat_room_id, id")
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatMessage extends Timestamped {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "chat_room_id", nullable = false)
	private ChatRoom chatRoom;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = false)
	private User sender;

	@Column(nullable = false)
	private String alias;

	@Column(nullable = false, length = 1000)
	private String content;

	public ChatMessage(ChatRoom chatRoom, User sender, String alias, String content) {
		this.chatRoom = chatRoom;
		this.sender = sender;
		this.alias = alias;
		this.content = content;
	}

}
