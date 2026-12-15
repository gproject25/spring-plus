## 에러 수신

본인이 보낸 요청(`SEND`)을 처리하다 발생한 에러를 받습니다. 다른 유저에게는 전달되지 않습니다.

---

| 항목 | 내용 |
|------|------|
| 구분 | `SUBSCRIBE` |
| Destination | `/user/queue/errors` |
| 인증 | 필요 ([채팅 서버 연결](Connect.md#채팅-서버-연결) 시 인증) |

### Request

```javascript
stompClient.subscribe('/user/queue/errors', message => {
  console.log(JSON.parse(message.body));
});
```

> 구독하기 전에 발생한 에러는 받을 수 없으므로, 연결 직후에 구독합니다.

### Message

| 필드 | 타입 | 설명 |
|------|------|------|
| `code` | String | 에러 코드 |
| `message` | String | 에러 메시지 |
| `timestamp` | LocalDateTime | 에러 발생 일시 |

```json
{
  "code": "CR001",
  "message": "채팅방을 찾을 수 없습니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```

**에러 코드**

| 에러 코드 | 상황 |
|---------|------|
| `CR001` | 메시지를 보낸 채팅방이 없는 경우 |
| `G001` | 요청 본문이 올바른 JSON 형식이 아닌 경우 |
| `G002` | 필수 값이 없거나 입력값이 올바르지 않은 경우 |
| `G003` | 서버 내부 오류가 발생한 경우 |

> 연결(`CONNECT`) 시 발생한 인증 에러는 여기로 전달되지 않고 `ERROR` 프레임으로 전달됩니다. ([채팅 서버 연결](Connect.md#채팅-서버-연결))
