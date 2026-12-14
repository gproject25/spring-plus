package org.example.expert.domain.todo.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class TodoSearchRequest {

	private static final String DEFAULT_SORT_BY = "MODIFIED";
	private static final String DEFAULT_SORT_ORDER = "DESC";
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

	private final String weather;

	private final String keyword;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private final LocalDate startDate;
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private final LocalDate endDate;

	@AssertTrue(message = "시작일은 종료일보다 늦을 수 없습니다.")
	private boolean isValidPeriod() {
		return startDate == null || endDate == null || !startDate.isAfter(endDate);
	}

	public TodoSearchRequest(Integer page, Integer size, String sortBy, String sortOrder, String weather, String keyword, LocalDate startDate, LocalDate endDate){
		this.page = (page == null) ? DEFAULT_PAGE : page;
		this.size = (size == null) ? DEFAULT_SIZE : size;
		this.sortBy = (sortBy == null || sortBy.isBlank()) ? DEFAULT_SORT_BY : sortBy.trim();
		this.sortOrder = (sortOrder == null || sortOrder.isBlank()) ? DEFAULT_SORT_ORDER : sortOrder.trim();
		this.weather = (weather == null || weather.isBlank()) ? null : weather.trim();
		this.keyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
		this.startDate = startDate;
		this.endDate = endDate;

	}

	public Pageable toPageable(){
		return PageRequest.of(page - 1, size, toSort());
	}

	public LocalDateTime getStartDateTime() {
		return startDate != null ? startDate.atStartOfDay() : null;
	}

	public LocalDateTime getEndDateTime() {
		return endDate != null ? endDate.atTime(LocalTime.MAX) : null;
	}

	private Sort toSort(){
		Sort.Direction direction = Sort.Direction.fromString(sortOrder);
		String property = switch (sortBy) {
			case "CREATED" -> "createdAt";
			case "ID" -> "id";
			case "NICKNAME" -> "user.nickname";
			default -> "modifiedAt";
		};

		Sort sort = Sort.by(direction, property);
		return property.equals("id") ? sort : sort.and(Sort.by(Sort.Direction.DESC, "id"));
	}
}