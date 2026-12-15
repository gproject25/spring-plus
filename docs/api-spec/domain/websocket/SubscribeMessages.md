## 메시지 수신

채팅방을 구독하여 새 메시지를 실시간으로 받습니다. 본인이 보낸 메시지도 함께 받습니다.

---

| 항목 | 내용 |
|------|------|
| 구분 | `SUBSCRIBE` |
| Destination | `/sub/chat/{roomId}` |
| 인증 | 필요 ([채팅 서버 연결](Connect.md#채팅-서버-연결) 시 인증) |

### Request

**Destination Variable**

| 이름 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `roomId` | Long | O | 구독할 채팅방 ID |

```javascript
stompClient.subscribe('/sub/chat/1', message => {
  console.log(JSON.parse(message.body));
});
```

### Message

| 필드 | 타입 | 설명 |
|------|------|------|
| `messageId` | Long | 메시지 ID |
| `roomId` | Long | 채팅방 ID |
| `sender` | String | 보낸 사람의 익명 닉네임 (`익명-` + 4자리 숫자) |
| `content` | String | 메시지 내용 |
| `sentAt` | LocalDateTime | 보낸 일시 |

```json
{
  "messageId": 48,
  "roomId": 1,
  "sender": "익명-1057",
  "content": "오늘 저녁에 운동하실 분?",
  "sentAt": "2026-12-15T20:12:00.123456"
}
```

> 구독하기 전의 메시지는 전달되지 않습니다. [지난 메시지 조회](../chatroom/GetMessages.md#지난-메시지-조회) API 로 조회합니다.

> 존재하지 않는 채팅방을 구독해도 에러를 보내지 않으며, 메시지도 전달되지 않습니다.
