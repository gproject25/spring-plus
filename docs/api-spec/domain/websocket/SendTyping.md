## 입력 중 표시

메시지 입력을 시작하거나 멈췄음을 채팅방에 알립니다. 이 정보는 저장되지 않습니다.

---

| 항목 | 내용 |
|------|------|
| 구분 | `SEND` |
| Destination | `/pub/chat.typing` |
| 인증 | 필요 ([채팅 서버 연결](Connect.md#채팅-서버-연결) 시 인증) |

### Request

**Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `roomId` | Long | O | 채팅방 ID |
| `typing` | Boolean | O | 입력 중 여부 (입력 시작 `true`, 입력 종료 `false`) |

```json
{
  "roomId": 1,
  "typing": true
}
```

### Response

직접적인 응답은 없습니다. 입력 상태는 `/sub/chat/{roomId}/typing` 구독으로 전달됩니다. ([입력 중 수신](SubscribeTyping.md#입력-중-수신))

### Error

에러는 `/user/queue/errors` 구독으로 받습니다. ([에러 수신](SubscribeErrors.md#에러-수신))

| 에러 코드 | 상황 |
|---------|------|
| `G001` | 요청 본문이 올바른 JSON 형식이 아닌 경우 |

```json
{
  "code": "G001",
  "message": "잘못된 요청 형식입니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```

> `roomId` 가 없거나 존재하지 않는 채팅방이어도 에러를 보내지 않습니다.
