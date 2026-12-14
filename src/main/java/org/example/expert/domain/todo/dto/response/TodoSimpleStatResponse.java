package org.example.expert.domain.todo.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public class TodoSimpleStatResponse {
	private final String title;
	private final int managerCount;
	private final int commentCount;
	private final List<String> managers;

	public TodoSimpleStatResponse(String title, int managerCount, int commentCount, List<String> managers) {
		this.title = title;
		this.managerCount = managerCount;
		this.commentCount = commentCount;
		this.managers = managers;
	}

}
