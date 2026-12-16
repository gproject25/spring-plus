## 댓글 작성

할 일에 댓글을 작성합니다. 로그인한 유저라면 누구나 작성할 수 있습니다.

---

| 항목 | 내용 |
|------|------|
| Method | `POST` |
| URI | `/todos/{todoId}/comments` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |
| `Content-Type` | `application/json` |

**Path Variable**

| 이름 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `todoId` | Long | O | 댓글을 작성할 할 일 ID |

**Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `contents` | String | O | 댓글 내용 (1000자 이하) |

```json
{
  "contents": "오늘도 화이팅!"
}
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 댓글 ID |
| `contents` | String | 댓글 내용 |
| `user.id` | Long | 작성자 ID |
| `user.nickname` | String | 작성자 닉네임 |
| `user.email` | String | 작성자 이메일 |

```json
{
  "id": 1,
  "contents": "오늘도 화이팅!",
  "user": {
    "id": 1,
    "nickname": "엘리스",
    "email": "alice@gmail.com"
  }
}
```

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G001` | 요청 본문이 올바른 JSON 형식이 아니거나 `todoId` 가 숫자가 아닌 경우 |
| 400 | `G002` | 댓글 내용이 비어 있는 경우 |
| 400 | `A005` | 지원되지 않는 형식의 토큰인 경우 |
| 401 | `A002` | 토큰이 유효하지 않은 경우 |
| 401 | `A003` | 토큰이 없거나 `Bearer ` 로 시작하지 않는 경우 |
| 401 | `A004` | 토큰이 만료된 경우 |
| 404 | `T001` | 해당 ID의 할 일이 없는 경우 |

```json
{
  "code": "T001",
  "message": "Todo를 찾을 수 없습니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```
