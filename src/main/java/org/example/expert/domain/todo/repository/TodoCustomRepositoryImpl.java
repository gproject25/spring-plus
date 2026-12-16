package org.example.expert.domain.todo.repository;

import static org.example.expert.domain.manager.entity.QManager.*;
import static org.example.expert.domain.todo.entity.QTodo.*;
import static org.example.expert.domain.user.entity.QUser.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.example.expert.domain.todo.dto.request.TodoSearchRequest;
import org.example.expert.domain.todo.dto.request.TodoStatSearchRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSimpleStatResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TodoCustomRepositoryImpl implements TodoCustomRepository{

	private final JPAQueryFactory jpaQueryFactory;

	@Override
	public Optional<Todo> findByIdWithUser(Long todoId) {
		Todo result = jpaQueryFactory
			.selectFrom(todo)
			.join(todo.user, user).fetchJoin()
			.where(todo.id.eq(todoId))
			.fetchOne();

		return Optional.ofNullable(result);
	}

	@Override
	public Page<TodoResponse> searchTodos(TodoSearchRequest request) {

		// 1. Pageable + conditions 정의
		Pageable pageable = request.toPageable();
		BooleanExpression[] conditions = todoSearchConditions(request);

		// 2. Todos 가져오기
		List<TodoResponse> result = jpaQueryFactory
			.select(Projections.constructor(TodoResponse.class,
				todo.id,
				todo.title,
				todo.contents,
				todo.weather,
				user.id,
				user.nickname,
				user.email,
				todo.createdAt,
				todo.modifiedAt
				))
			.from(todo)
			.join(todo.user, user)
			.where(conditions)
			.orderBy(orderBy(request))
			.offset(pageable.getOffset())
			.limit(request.getSize())
			.fetch();

		// 3. 총 갯수 계산하기
		JPAQuery<Long> countQuery = jpaQueryFactory
			.select(todo.count())
			.from(todo)
			.where(conditions);

		// 4. 페이징 반환
		return PageableExecutionUtils.getPage(result, pageable, countQuery::fetchOne);
	}

	// 총 3개 Query 발생
	@Override
	public Page<TodoSimpleStatResponse> searchSimpleStatTodos(TodoStatSearchRequest request) {

		// 1. Pageable + conditions 정의
		Pageable pageable = request.toPageable();
		BooleanExpression[] conditions = todoStatSearchConditions(request);

		// 2. Todos 가져오기
		List<Tuple> rows = jpaQueryFactory
			.select(todo.id, todo.title, todo.managers.size(), todo.comments.size())
			.from(todo)
			.where(conditions)
			.orderBy(statOrderBy(request))
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		List<Long> todoIds = rows.stream()
			.map(row -> row.get(todo.id))
			.toList();

		// 3. 해당 Todo의 담당자 닉네임도 같이 출력
		Map<Long, List<String>> nicknamesByTodoId = todoIds.isEmpty()
			? Map.of()
			: jpaQueryFactory
				.select(manager.todo.id, manager.user.nickname)
				.from(manager)
				.join(manager.user)
				.where(manager.todo.id.in(todoIds))
				.orderBy(manager.id.asc())
				.fetch()
				.stream()
				.collect(Collectors.groupingBy(
					row -> row.get(manager.todo.id),
					Collectors.mapping(row -> row.get(manager.user.nickname), Collectors.toList())
			));

		// 4. tuple -> dto형식으로
		List<TodoSimpleStatResponse> result = rows.stream()
			.map(row -> new TodoSimpleStatResponse(
				row.get(todo.title),
				row.get(todo.managers.size()),
				row.get(todo.comments.size()),
				nicknamesByTodoId.getOrDefault(row.get(todo.id), List.of())
			))
			.toList();

		// 5. 총 갯수 계산하기
		JPAQuery<Long> countQuery = jpaQueryFactory
			.select(todo.count())
			.from(todo)
			.where(conditions);

		return PageableExecutionUtils.getPage(result, pageable, countQuery::fetchOne);
	}


	// ===================================== CONDITIONS ============================================

	private BooleanExpression[] todoSearchConditions(TodoSearchRequest request) {
		return new BooleanExpression[]{
			titleCondition(request.getKeyword()),
			weatherCondition(request.getWeather()),
			modifiedAtGOE(request.getStartDateTime()),
			modifiedAtLOE(request.getEndDateTime())
		};
	}

	private BooleanExpression[] todoStatSearchConditions(TodoStatSearchRequest request) {
		return new BooleanExpression[]{
			titleCondition(request.getKeyword()),
			managerNicknameCondition(request.getNickname()),
			createdAtGOE(request.getStartDateTime()),
			createdAtLOE(request.getEndDateTime())
		};
	}

	private BooleanExpression titleCondition(String keyword) {
		return keyword != null ? todo.title.contains(keyword) : null;
	}

	private BooleanExpression weatherCondition(String weather) {
		return weather != null ? todo.weather.eq(weather) : null;
	}

	private BooleanExpression managerNicknameCondition(String nickname) {
		return nickname != null ? todo.managers.any().user.nickname.contains(nickname) : null;
	}

	private BooleanExpression modifiedAtGOE(LocalDateTime start) {
		return start != null ? todo.modifiedAt.goe(start) : null;
	}

	private BooleanExpression modifiedAtLOE(LocalDateTime end) {
		return end != null ? todo.modifiedAt.loe(end) : null;
	}

	private BooleanExpression createdAtGOE(LocalDateTime start) {
		return start != null ? todo.createdAt.goe(start) : null;
	}

	private BooleanExpression createdAtLOE(LocalDateTime end) {
		return end != null ? todo.createdAt.loe(end) : null;
	}

	// =============================================================================================


	// ==================================== SORTING =============================================

	private OrderSpecifier<?>[] orderBy(TodoSearchRequest request) {
		String sortBy = request.getSortBy();

		ComparableExpressionBase<?> path = switch (sortBy) {
			case "CREATED" -> todo.createdAt;
			case "ID" -> todo.id;
			case "NICKNAME" -> user.nickname;
			default -> todo.modifiedAt;
		};

		OrderSpecifier<?> primary = request.isAscending() ? path.asc() : path.desc();

		return "ID".equals(sortBy) ? new OrderSpecifier<?>[]{primary} : new OrderSpecifier<?>[]{primary, todo.id.desc()};
	}

	private OrderSpecifier<?>[] statOrderBy(TodoStatSearchRequest request) {
		boolean asc = request.isAscending();
		String sortBy = request.getSortBy();

		OrderSpecifier<?> primary = switch (sortBy) {
			case "MODIFIED" -> order(todo.modifiedAt, asc);
			case "ID" -> order(todo.id, asc);
			case "MANAGER_COUNT" -> order(todo.managers.size(), asc);
			case "COMMENT_COUNT" -> order(todo.comments.size(), asc);
			default -> order(todo.createdAt, asc);
		};

		return "ID".equals(sortBy) ? new OrderSpecifier<?>[]{primary} : new OrderSpecifier<?>[]{primary, todo.id.desc()};
	}

	private <T extends Comparable<?>> OrderSpecifier<T> order(Expression<T> expression, boolean asc) {
		return new OrderSpecifier<>(asc ? Order.ASC : Order.DESC, expression);
	}

	// =============================================================================================

}
