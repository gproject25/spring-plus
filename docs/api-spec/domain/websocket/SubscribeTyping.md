## 입력 중 수신

채팅방에서 누가 메시지를 입력 중인지 실시간으로 받습니다. 본인의 입력 상태도 함께 받습니다.

---

| 항목 | 내용 |
|------|------|
| 구분 | `SUBSCRIBE` |
| Destination | `/sub/chat/{roomId}/typing` |
| 인증 | 필요 ([채팅 서버 연결](Connect.md#채팅-서버-연결) 시 인증) |

### Request

**Destination Variable**

| 이름 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `roomId` | Long | O | 구독할 채팅방 ID |

```javascript
stompClient.subscribe('/sub/chat/1/typing', message => {
  console.log(JSON.parse(message.body));
});
```

### Message

| 필드 | 타입 | 설명 |
|------|------|------|
| `roomId` | Long | 채팅방 ID |
| `sender` | String | 입력 중인 사람의 익명 닉네임 (`익명-` + 4자리 숫자) |
| `typing` | Boolean | 입력 중 여부 (입력 시작 `true`, 입력 종료 `false`) |

```json
{
  "roomId": 1,
  "sender": "익명-1057",
  "typing": true
}
```
