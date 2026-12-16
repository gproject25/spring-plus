# API 명세서

---

### Auth + User
| Method | URI                                         | 설명                                        |
|--------|---------------------------------------------|-------------------------------------------|
| POST   | `/auth/signup`                              | [회원가입](domain/auth/Signup.md#회원가입)            |
| POST   | `/auth/signin`                              | [로그인](domain/auth/Signin.md#로그인)              |
| GET    | `/users/{userId}`                           | [유저 단건 조회](domain/user/GetUser.md#유저-단건-조회)    |
| GET    | `/users`                                    | [유저 검색 (닉네임 기준)](domain/user/SearchUsers.md#유저-검색)    |
| PATCH  | `/users`                                    | [비밀번호 변경](domain/user/ChangePassword.md#비밀번호-변경)         |
| PATCH  | `/admin/users/{userId}`                     | [유저 권한 변경 (관리자)](domain/user/ChangeUserRole.md#유저-권한-변경) |

### Todo
| Method | URI                                         | 설명                                        |
|--------|---------------------------------------------|-------------------------------------------|
| POST   | `/todos`                                    | [할 일 생성](domain/todo/CreateTodo.md#할-일-생성)           |
| GET    | `/todos`                                    | [할 일 목록 검색](domain/todo/SearchTodos.md#할-일-목록-검색)     |
| GET    | `/todos/stat`                               | [일정 통계 검색](domain/todo/SearchTodoStats.md#일정-통계-검색)       |
| GET    | `/todos/{todoId}`                           | [할 일 단건 조회](domain/todo/GetTodo.md#할-일-단건-조회)     |

### Comment
| Method | URI                                         | 설명                                        |
|--------|---------------------------------------------|-------------------------------------------|
| POST   | `/todos/{todoId}/comments`                  | [댓글 작성](domain/comment/CreateComment.md#댓글-작성)          |
| GET    | `/todos/{todoId}/comments`                  | [댓글 목록 조회](domain/comment/GetComments.md#댓글-목록-조회)    |

### Manager
| Method | URI                                         | 설명                                        |
|--------|---------------------------------------------|-------------------------------------------|
| POST   | `/todos/{todoId}/managers`                  | [담당자 등록](domain/manager/CreateManager.md#담당자-등록)        |
| GET    | `/todos/{todoId}/managers`                  | [담당자 목록 조회](domain/manager/GetManagers.md#담당자-목록-조회)  |
| DELETE | `/todos/{todoId}/managers/{managerId}`      | [담당자 해제](domain/manager/DeleteManager.md#담당자-해제)        |


### Chatroom
| Method | URI                                         | 설명                                        |
|--------|---------------------------------------------|-------------------------------------------|
| POST   | `/chat/rooms`                               | [채팅방 생성](domain/chatroom/CreateChatRoom.md#채팅방-생성)           |
| GET    | `/chat/rooms`                               | [채팅방 목록 조회](domain/chatroom/GetChatRooms.md#채팅방-목록-조회)     |
| GET    | `/chat/rooms/{roomId}/messages`             | [지난 메시지 조회](domain/chatroom/GetMessages.md#지난-메시지-조회)     |

### WebSocket (STOMP)

| 구분        | Destination                      | 설명                                         |
|-----------|----------------------------------|--------------------------------------------|
| CONNECT   | `/ws`                            | [채팅 서버 연결](domain/websocket/Connect.md#채팅-서버-연결)        |
| SEND      | `/pub/chat.send`                 | [메시지 전송](domain/websocket/SendMessage.md#메시지-전송)            |
| SEND      | `/pub/chat.typing`               | [입력 중 표시](domain/websocket/SendTyping.md#입력-중-표시)           |
| SUBSCRIBE | `/sub/chat/{roomId}`             | [메시지 수신](domain/websocket/SubscribeMessages.md#메시지-수신)            |
| SUBSCRIBE | `/sub/chat/{roomId}/typing`      | [입력 중 수신](domain/websocket/SubscribeTyping.md#입력-중-수신)           |
| SUBSCRIBE | `/user/queue/errors`             | [에러 수신](domain/websocket/SubscribeErrors.md#에러-수신)              |

---

## 에러 코드

| ID    | 도메인 | 에러 코드                    | HTTP | 메시지                                              |
|-------|-------|----------------------------|------|---------------------------------------------------|
| G001  | 공통   | `REQUEST_FORMAT_INVALID`   | 400  | 잘못된 요청 형식입니다.                                  |
| G002  | 공통   | `INVALID_INPUT`            | 400  | 입력값이 올바르지 않습니다.                                |
| G003  | 공통   | `INTERNAL_SERVER_ERROR`    | 500  | 서버 내부 오류가 발생했습니다.                              |
| G004  | 공통   | `REQUEST_URL_INVALID`      | 404  | URL 경로가 잘못되었습니다.                                 |
| G005  | 공통   | `METHOD_NOT_ALLOWED`       | 405  | 지원하지 않는 HTTP 메서드입니다.                            |
| G006  | 공통   | `DATA_INTEGRITY_VIOLATION` | 409  | 데이터 무결성 위반이 발생했습니다.                            |
| A001  | 인증   | `INVALID_CREDENTIALS`      | 401  | 이메일 또는 비밀번호가 올바르지 않습니다.                        |
| A002  | 인증   | `INVALID_TOKEN`            | 401  | 유효하지 않은 토큰입니다.                                  |
| A003  | 인증   | `TOKEN_REQUIRED`           | 401  | JWT 토큰이 필요합니다.                                   |
| A004  | 인증   | `EXPIRED_TOKEN`            | 401  | 만료된 JWT 토큰입니다.                                   |
| A005  | 인증   | `UNSUPPORTED_TOKEN`        | 400  | 지원되지 않는 JWT 토큰입니다.                               |
| A006  | 인증   | `ACCESS_DENIED`            | 403  | 접근 권한이 없습니다.                                    |
| U001  | 유저   | `DUPLICATE_EMAIL`          | 409  | 이미 가입한 이메일입니다.                                  |
| U002  | 유저   | `USER_NOT_FOUND`           | 404  | 회원을 찾을 수 없습니다.                                  |
| U003  | 유저   | `INVALID_PASSWORD`         | 400  | 비밀번호가 일치하지 않습니다.                                |
| U004  | 유저   | `DUPLICATE_PASSWORD`       | 409  | 새 비밀번호는 기존 비밀번호와 같을 수 없습니다.                      |
| U006  | 유저   | `INVALID_USER_ROLE`        | 400  | USER 또는 ADMIN만 입력할 수 있습니다.                       |
| T001  | 할 일  | `TODO_NOT_FOUND`           | 404  | Todo를 찾을 수 없습니다.                                 |
| M001  | 담당자 | `TODO_USER_NOT_FOUND`      | 404  | 일정을 만든 유저가 존재하지 않습니다.                            |
| M002  | 담당자 | `NOT_TODO_OWNER`           | 403  | 일정을 만든 유저만 담당자를 등록/삭제할 수 있습니다.                    |
| M003  | 담당자 | `MANAGER_USER_NOT_FOUND`   | 404  | 등록하려고 하는 담당자 유저가 존재하지 않습니다.                       |
| M004  | 담당자 | `CANNOT_ASSIGN_SELF`       | 400  | 일정 작성자는 본인을 담당자로 등록할 수 없습니다.                      |
| M005  | 담당자 | `MANAGER_NOT_FOUND`        | 404  | 담당자를 찾을 수 없습니다.                                  |
| M006  | 담당자 | `MANAGER_NOT_IN_TODO`      | 404  | 해당 일정에 등록된 담당자가 아닙니다.                            |
| M007  | 담당자 | `DUPLICATE_MANAGER`        | 409  | 이미 등록된 담당자입니다.                                  |
| W001  | 날씨   | `WEATHER_API_FAILED`       | 502  | 날씨 데이터를 가져오는데 실패했습니다.                            |
| W002  | 날씨   | `WEATHER_DATA_EMPTY`       | 502  | 날씨 데이터가 없습니다.                                   |
| W003  | 날씨   | `WEATHER_NOT_FOUND_TODAY`  | 502  | 오늘에 해당하는 날씨 데이터를 찾을 수 없습니다.                       |
| CR001 | 채팅방 | `CHAT_ROOM_NOT_FOUND`      | 404  | 채팅방을 찾을 수 없습니다.                                  |