package org.example.expert.domain.todo.repository;

import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long>, TodoCustomRepository {

    // @Query("SELECT t FROM Todo t LEFT JOIN FETCH t.user u ORDER BY t.modifiedAt DESC")
    // Page<Todo> findAllByOrderByModifiedAtDesc(Pageable pageable);
	//
	//
	// @Query(value = """
    //     SELECT new org.example.expert.domain.todo.dto.response.TodoResponse(
    //         t.id,
    //         t.title,
    //         t.contents,
    //         t.weather,
    //         u.id,
    //         u.nickname,
    //         u.email,
    //         t.createdAt,
    //         t.modifiedAt
    //     )
    //     FROM Todo t
    //     JOIN t.user u
    //     WHERE (:weather IS NULL OR t.weather = :weather)
    //       AND (:keyword IS NULL OR t.title LIKE CONCAT ('%', :keyword, '%'))
    //       AND (:startDate IS NULL OR t.modifiedAt >= :startDate)
    //       AND (:endDate IS NULL OR t.modifiedAt <= :endDate)
    //     """,
	// 	countQuery = """
    //     SELECT COUNT(t) FROM Todo t
    //     WHERE (:weather IS NULL OR t.weather = :weather)
    //       AND (:keyword IS NULL OR t.title LIKE CONCAT ('%', :keyword, '%'))
    //       AND (:startDate IS NULL OR t.modifiedAt >= :startDate)
    //       AND (:endDate IS NULL OR t.modifiedAt <= :endDate)
    //     """)
	// Page<TodoResponse> searchTodos(
	// 	Pageable pageable,
	// 	@Param("weather") String weather,
	// 	@Param("keyword") String keyword,
	// 	@Param("startDate") LocalDateTime startDate,
	// 	@Param("endDate") LocalDateTime endDate);

    // @Query("SELECT t FROM Todo t " +
    //         "LEFT JOIN t.user " +
    //         "WHERE t.id = :todoId")
    // Optional<Todo> findByIdWithUser(@Param("todoId") Long todoId);
}
