package org.example.expert.domain.log.entity;

import org.example.expert.domain.Timestamped;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "logs")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Log extends Timestamped {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private Long requestedBy;
	private String requesterName;
	private Long managerId;
	private Long todoId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private LogStatus status;

	private String errorCode;

	public Log(Long requestedBy, String requesterName, Long managerId, Long todoId, LogStatus status, String errorCode) {
		this.requestedBy = requestedBy;
		this.requesterName = requesterName;
		this.managerId = managerId;
		this.todoId = todoId;
		this.status = status;
		this.errorCode = errorCode;
	}
}
