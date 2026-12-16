## 채팅 서버 연결

채팅 서버에 연결합니다. SockJS 로 접속한 뒤 STOMP `CONNECT` 프레임의 헤더로 토큰을 보내 인증합니다.

---

| 항목 | 내용 |
|------|------|
| 구분 | `CONNECT` |
| 연결 주소 | `/ws` (SockJS) |
| 인증 | 필요 |

### Request

**STOMP Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |

```javascript
const stompClient = Stomp.over(new SockJS('/ws'));

stompClient.connect(
  { Authorization: 'Bearer eyJhbGciOiJIUzI1NiJ9...' },
  () => console.log('연결 성공'),
  error => console.log('연결 실패', error)
);
```

> SockJS 를 사용하지 않는 클라이언트는 `ws://{host}/ws/websocket` 으로 연결합니다.

### Response

연결에 성공하면 `CONNECTED` 프레임을 받습니다.

```
CONNECTED
version:1.2
heart-beat:0,0
```

> 연결할 때마다 익명 닉네임(`익명-` + 4자리 숫자)이 새로 부여되며, 이 연결에서 보내는 메시지의 `sender` 로 사용됩니다.

### Error

토큰이 없거나, 유효하지 않거나, 만료된 경우 `ERROR` 프레임을 받고 연결이 종료됩니다. 에러 코드는 포함되지 않습니다.
다음 경우에도 동일하게 연결이 종료됩니다.

- 인증 없이 구독하거나 메시지를 보내는 경우
- `/pub/` 이외의 주소로 메시지를 보내는 경우
- 아래 주소 이외의 주소를 구독하는 경우 (`/sub/**` 같은 와일드카드 포함)
  - `/sub/chat/{roomId}`
  - `/sub/chat/{roomId}/typing`
  - `/user/queue/errors`

```
ERROR
message:유효하지 않은 토큰입니다.
```
