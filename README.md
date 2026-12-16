# SPRING PLUS

Todo 관리 API 에 인증·검색·실시간 채팅·대용량 데이터 처리를 더한 Spring Boot 프로젝트.

🖊️ 프로젝트 기록: [Velog](https://velog.io/@juhan913/posts)

📮 Collection: [Postman Collection](./docs/collections/README.md)

📈 대용량 데이터 정리: [Notion](https://bolder-shrimp-6f4.notion.site/437df7a8441c803abd27dd0cd2e21c11)

---

## 목차

1. [기술 스택](#기술-스택)
2. [API 명세서](#api-명세서)
3. [실시간 체팅 구조](#실시간-체팅-구조)
4. [대용량 데이터 처리](#대용량-데이터-처리)
5. [실행 방법](#실행-방법)
6. [트러블슈팅](#트러블슈팅)

---

## 기술 스택

| 구분                   | 사용 기술                                                      |
|----------------------|------------------------------------------------------------|
| Language / Framework | Java 17, Spring Boot 3.3.3                                 |
| Data                 | Spring Data JPA, QueryDSL 5, MySQL                         |
| 인증/인가                | Spring Security, JWT                                       |
| 실시간 / 캐시             | WebSocket (STOMP, SockJS), Redis (Pub/Sub, Cache)          |
| 테스트                  | JUnit 5, Mockito, Spring Boot Test, Postman (Runner 성능 측정) |

---

## API 명세서

[API-SPEC](./docs/api-spec/README.md) <- API 명세서 바로가기

6개 도메인, REST API 18개와 WebSocket(STOMP) 경로 6개로 구성

| 도메인 | API | 주요 기능 |
|------|:---:|---|
| 인증 (auth) |  2  | 회원가입, 로그인 (JWT 발급) |
| 유저 (user) |  4  | 단건 조회, 닉네임 검색, 비밀번호 변경, 권한 변경 (관리자) |
| 할 일 (todo) |  4  | 생성, 목록 검색, 일정 통계 검색, 단건 조회 |
| 댓글 (comment) |  2  | 작성, 목록 조회 |
| 담당자 (manager) |  3  | 등록, 목록 조회, 해제 |
| 채팅 (chat) |  9  | 채팅방 생성·목록, 지난 메시지 조회, 실시간 메시지·입력 중 표시 |

---

## 실시간 체팅 구조

![WS구조.png](docs/images/WS구조.png)

1. **CONNECT:** 클라이언트가 `/ws` 로 연결하면서 STOMP `CONNECT` 프레임의 `Authorization` 헤더로 JWT 를 보냅니다.
`StompAuthInterceptor` 요청을 가로채서 토큰을 검증하고, 연결마다 익명 닉네임(예: `익명-3154`)을 부여합니다.
2. **구독:** 클라이언트가 채팅방 주소 `/sub/chat/{roomId}` 를 구독하면, 각 서버의 SimpleBroker 가 자신에게 연결된 구독자를 기억하게 됩니다.
3. **메시지 전송:** 클라이언트 A 가 `/pub/chat.send` 로 메시지를 보내면 `ChatController` 가 받아 `ChatMessageService` 로 전달합니다.
4. **저장 후 이벤트 발생:** 메시지를 DB 에 저장하고, 트랜잭션이 커밋된 후에만 `ChatMessageEventListener` 가 실행됩니다.
즉, 저장에 실패하면 아무에게도 전송되지 않습니다.
5. **Redis 로 발행:** `ChatRedisPublisher` 가 메시지를 Redis 채널 `stomp:/sub/chat/{roomId}` 로 발행합니다.
6. **모든 서버로 전달:** Redis 가 이 채널을 구독 중인 모든 서버의 `ChatRedisSubscriber` 에게 메시지를 전달합니다.
7. **Broker 로 전달:** 각 서버의 `ChatRedisSubscriber` 가 메시지를 자신의 SimpleBroker 로 전달합니다 (`convertAndSend`).
8. **메시지 도착:** SimpleBroker 가 `/sub/chat/{roomId}` 를 구독 중인 클라이언트에게 메시지를 보내며. 클라이언트 A 와 B 가 서로 다른 서버에 연결되어 있어도 같은 메시지를 받습니다.

### 핵심 로직
#### 1. Stomp 설정 (WebSocketConfig)
```java
registry.addEndpoint("/ws").withSockJS();           // 연결 엔드포인트

registry.enableSimpleBroker("/sub", "/queue");      // 구독 prefix
registry.setApplicationDestinationPrefixes("/pub"); // 발행/전송 prefix
```

- 발행: `/pub/chat.send` → `@MessageMapping("/chat.send")`
- 구독: `/sub/chat/{roomId}`

#### 2. Redis 발행 (ChatRedisPublisher)

```java
// DB 커밋 후 Redis 채널 "stomp:/sub/chat/{roomId}" 로 발행
redisTemplate.convertAndSend(CHANNEL_PREFIX + destination, json);
```

#### 3. Redis 구독 -> 접속자에게 전달 (ChatRedisSubscriber)

```java
// 모든 서버가 stomp:* 채널을 구독
container.addMessageListener(subscriber, new PatternTopic(CHANNEL_PREFIX + "*"));
```

```java
// 수신한 메시지를 이 서버에 연결된 구독자에게 전달
String destination = channel.substring(CHANNEL_PREFIX.length()); // Destination = "/sub/chat/{roomId}"
messagingTemplate.convertAndSend(destination, payload); 
```

서버 1 이 메시지를 Redis 로 발행하면, Redis Channel를 구독 중인 모든 서버가 받아서 각자 연결된 클라이언트에게 전달합니다. 어느 서버에 연결돼 있든 같은 채팅방의 모든 접속자가 메시지를 받을 수 있습니다.

---

## 대용량 데이터 처리

**진행 과정 및 상세 설명은 노션 참고:** [대용량 데이터 처리](https://bolder-shrimp-6f4.notion.site/437df7a8441c803abd27dd0cd2e21c11)

### 요약:

- **데이터 생성** (100만 유저): generateUsers() 테스트 코드
      성능 실험용 DB(`nbcam_perf`)와 `perf` 프로필을 분리해 개발 DB(`ddl-auto: create`)에 영향이 없도록 설정
    ![generateUsers.png](docs/images/generateUsers.png)

- **조회 속도 개선**

| 단계 | 개선 내용                                  | 평균 응답 시간 | 비고                                               |
| --- |----------------------------------------| --- |--------------------------------------------------|
| 0 | 기존 방식                                  | 769ms | `EXPLAIN type: ALL`, 약 99만 행 스캔 (데이터 + count 2회) |
| 1 | `nickname` 인덱스                         | 9ms | `type: ref`, 1행 (P95 13ms)                       |
| 2 | count 쿼리 생략 (`PageableExecutionUtils`) | 7ms | 결과가 페이지 크기보다 적으면 count 미실행                       |
| 3 | Redis 캐시 (Cache-Aside, TTL 10분)        | 7ms | 캐시 적중 시 DB 조회 X                                  |

가장 큰 성능 개선은 인덱스 적용을 통해 이루어졌으며, 평균 응답 시간이 769ms에서 9ms로 크게 단축되었습니다. 이후 캐시를 적용하여 반복 검색 시 DB에 접근하지 않도록 개선했고, 응답 시간을 7ms까지 줄일 수 있었습니다.

count 쿼리 생략 경우에는 캐시가 없는 첫 요청(Cache Miss)에서만 효과가 있습니다. 따라서 이번 측정에서는 캐시 적중률이 100%였기 때문에 추가적인 성능 개선 효과는 거의 나타나지 않았습니다.

![performanceGraph.png](docs/images/performanceGraph.png)

    그래프의 첫 구간이 높은 것은 워밍업 때문이며, 이후에는 모든 단계가 안정적으로 유지됨

---

## 실행 방법

```bash
# Redis
docker run -d --name redis -p 6379:6379 redis
 
# MySQL (localhost:3306) 데이터베이스 생성, nbcam_perf 는 성능 실험용
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS nbcam; CREATE DATABASE IF NOT EXISTS nbcam_perf;"
 
export DB_USERNAME=...
export DB_PASSWORD=...
export JWT_SECRET_KEY=$(openssl rand -base64 32)
 
# 실행 (성능 실험은 perf 프로필)
./gradlew bootRun
./gradlew bootRun --args='--spring.profiles.active=perf'
```

---

## 트러블슈팅

진행 중 겪은 문제와 해결 과정: [트러블슈팅 TIL](https://velog.io/@juhan913/%EC%8B%A4%EC%8A%B5-Spring-Plus-%ED%8A%B8%EB%9F%AC%EB%B8%94%EC%8A%88%ED%8C%85)
