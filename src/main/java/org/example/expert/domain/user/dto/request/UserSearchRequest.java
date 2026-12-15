package org.example.expert.domain.user.dto.request;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class UserSearchRequest {
	private static final String DEFAULT_SORT_BY = "ID";
	private static final String DEFAULT_SORT_ORDER = "ASC";
	private static final int DEFAULT_PAGE = 1;
	private static final int DEFAULT_SIZE = 10;

	@Min(value = 1, message = "페이지는 {value} 이상이어야 합니다.")
	private final Integer page;

	@Min(value = 1, message = "개수는 {value}개 이상이어야 합니다.")
	@Max(value = 100, message = "개수는 {value}개 이하여야 합니다.")
	private final Integer size;

	@Pattern(regexp = "MODIFIED|CREATED|ID|NICKNAME", message = "정렬 기준은 MODIFIED, CREATED, ID, NICKNAME만 가능합니다.")
	private final String sortBy;

	@Pattern(regexp = "DESC|ASC", message = "정렬은 DESC/ASC만 가능합니다.")
	private final String sortOrder;

	private final String nickname;

	public UserSearchRequest(Integer page, Integer size, String sortBy, String sortOrder, String nickname) {
		this.page = (page == null) ? DEFAULT_PAGE : page;
		this.size = (size == null) ? DEFAULT_SIZE : size;
		this.sortBy = (sortBy == null || sortBy.isBlank()) ? DEFAULT_SORT_BY : sortBy.trim();
		this.sortOrder = (sortOrder == null || sortOrder.isBlank()) ? DEFAULT_SORT_ORDER : sortOrder.trim();
		this.nickname = (nickname == null || nickname.isBlank()) ? null : nickname.trim();
	}

	public Pageable toPageable(){
		return PageRequest.of(page - 1, size);
	}

	public boolean isAscending() {
		return "ASC".equals(sortOrder);
	}
}
