package org.example.expert.domain.user.repository;

import static org.example.expert.domain.user.entity.QUser.*;

import java.util.List;

import org.example.expert.domain.user.dto.request.UserSearchRequest;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserCustomRepositoryImpl implements UserCustomRepository{

	private final JPAQueryFactory jpaQueryFactory;

	@Override
	public Page<UserResponse> searchUsers(UserSearchRequest request) {
		Pageable pageable = request.toPageable();

		List<UserResponse> result = jpaQueryFactory
			.select(Projections.constructor(UserResponse.class,
				user.id,
				user.nickname,
				user.email
			))
			.from(user)
			.where(nicknameCondition(request.getNickname()))
			.orderBy(orderBy(request))
			.offset(pageable.getOffset())
			.limit(request.getSize())
			.fetch();

		JPAQuery<Long> countQuery = jpaQueryFactory
			.select(user.count())
			.from(user)
			.where(nicknameCondition(request.getNickname()));

		return PageableExecutionUtils.getPage(result, pageable, countQuery::fetchOne);
	}


	// ===================================== CONDITIONS ============================================

	private BooleanExpression nicknameCondition(String nickname) {
		return nickname != null ? user.nickname.eq(nickname) : null;
	}

	// =============================================================================================



	// ======================================= SORTING =============================================

	private OrderSpecifier<?>[] orderBy(UserSearchRequest request) {
		String sortBy = request.getSortBy();

		ComparableExpressionBase<?> path = switch (sortBy) {
			case "CREATED" -> user.createdAt;
			case "MODIFIED" -> user.modifiedAt;
			case "NICKNAME" -> user.nickname;
			default -> user.id;
		};

		OrderSpecifier<?> primary = request.isAscending() ? path.asc() : path.desc();

		return path == user.id
			? new OrderSpecifier<?>[]{primary}
			: new OrderSpecifier<?>[]{primary, user.id.asc()};
	}

	// =============================================================================================
}
