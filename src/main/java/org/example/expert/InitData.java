package org.example.expert;

import java.util.ArrayList;
import java.util.List;

import org.example.expert.domain.comment.entity.Comment;
import org.example.expert.domain.comment.repository.CommentRepository;
import org.example.expert.domain.manager.entity.Manager;
import org.example.expert.domain.manager.repository.ManagerRepository;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.todo.repository.TodoRepository;
import org.example.expert.domain.user.entity.User;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.domain.user.repository.UserRepository;
import org.example.expert.global.security.password.PasswordEncoder;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Profile("!perf")
@Component
@RequiredArgsConstructor
public class InitData {

	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final TodoRepository todoRepository;
	private final CommentRepository commentRepository;
	private final ManagerRepository managerRepository;

	@PostConstruct
	@Transactional
	public void init() {
		List<User> users = initUser();
		List<Todo> todos = initTodo(users);
		initComment(users,todos);
		initManager(users,todos);
	}

	private List<User> initUser() {

		List<User> users = new ArrayList<>();

		users.add(new User("관리자", "admin@gmail.com", passwordEncoder.encode("Admin1234@"), UserRole.ADMIN));

		users.add(new User("엘리스","alice@gmail.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("밥", "bob@naver.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("찰리", "charlie@gmail.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("김르타","kim@naver.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("쌔미", "sammy@gmail.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("댄", "dan@gmail.com", passwordEncoder.encode("User1234@"), UserRole.USER));
		users.add(new User("박유저", "park@naver.com", passwordEncoder.encode("User1234@"), UserRole.USER));

		userRepository.saveAll(users);

		return users;
	}

	private List<Todo> initTodo(List<User> users) {
		List<Todo> todos = new ArrayList<>();

		User alice = users.get(1);
		User bob = users.get(2);
		User charlie = users.get(3);

		todos.add(new Todo("스프링 공부하기", "Spring Boot와 Spring Security 개념 복습하기", "맑음", alice));
		todos.add(new Todo("운동하기", "헬스장에서 1시간 동안 운동하기", "흐림", alice));

		todos.add(new Todo("장보기", "마트에서 필요한 식재료 구매하기", "비", bob));
		todos.add(new Todo("방 청소하기", "책상 정리하고 바닥 청소하기", "맑음", bob));

		todos.add(new Todo("알고리즘 문제 풀기", "프로그래머스 코딩 테스트 문제 풀기", "맑음", charlie));
		todos.add(new Todo("팀 프로젝트", "상품 조회 API 테스트 코드 작성하기", "구름", charlie));

		todoRepository.saveAll(todos);

		return todos;
	}

	private void initComment(List<User> users, List<Todo> todos) {
		List<Comment> comments = new ArrayList<>();

		User alice = users.get(1);
		User bob = users.get(2);
		User charlie = users.get(3);

		Todo todo1 = todos.get(0);
		Todo todo2 = todos.get(1);
		Todo todo3 = todos.get(2);
		Todo todo4 = todos.get(3);
		Todo todo5 = todos.get(4);

		comments.add(new Comment("오늘은 어떤 내용을 공부하셨나요?", bob, todo1));
		comments.add(new Comment("Spring Security 인증과 인가 부분을 복습했습니다!", alice, todo1));
		comments.add(new Comment("꾸준히 공부하는 모습이 좋네요!", charlie, todo1));

		comments.add(new Comment("오늘도 운동 화이팅입니다!", alice, todo2));
		comments.add(new Comment("운동을 마치고 나니 개운하네요.", bob, todo2));

		comments.add(new Comment("장보기 목록을 미리 작성하면 편해요!", charlie, todo3));
		comments.add(new Comment("좋은 팁 감사합니다!", bob, todo3));

		comments.add(new Comment("방이 깔끔해지면 기분도 좋아지죠!", alice, todo4));

		comments.add(new Comment("어떤 알고리즘 문제를 풀었나요?", bob, todo5));
		comments.add(new Comment("스택을 활용하는 문제를 풀었습니다!", charlie, todo5));

		commentRepository.saveAll(comments);
	}

	private void initManager(List<User> users, List<Todo> todos) {
		List<Manager> managers = new ArrayList<>();

		User alice = users.get(1);
		User bob = users.get(2);
		User charlie = users.get(3);

		Todo todo1 = todos.get(0);
		Todo todo4 = todos.get(3);

		managers.add(new Manager(bob, todo1));
		managers.add(new Manager(alice, todo4));
		managers.add(new Manager(charlie, todo1));

		managerRepository.saveAll(managers);

	}

}
