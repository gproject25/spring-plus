## 댓글 목록 조회

할 일에 작성된 모든 댓글을 조회합니다. 페이징은 지원하지 않습니다.

---

| 항목 | 내용 |
|------|------|
| Method | `GET` |
| URI | `/todos/{todoId}/comments` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |

**Path Variable**

| 이름 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `todoId` | Long | O | 댓글을 조회할 할 일 ID |

```
GET /todos/1/comments
```

### Response

**200 OK**

댓글 배열을 반환합니다.

| 필드 | 타입 | 설명 |
|------|------|------|
| `[].id` | Long | 댓글 ID |
| `[].contents` | String | 댓글 내용 |
| `[].user.id` | Long | 작성자 ID |
| `[].user.nickname` | String | 작성자 닉네임 |
| `[].user.email` | String | 작성자 이메일 |

```json
[
  {
    "id": 1,
    "contents": "오늘도 화이팅!",
    "user": {
      "id": 1,
      "nickname": "엘리스",
      "email": "alice@gmail.com"
    }
  }
]
```

> 댓글이 없거나 해당 ID의 할 일이 없으면 빈 배열(`[]`)을 반환합니다.

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G001` | `todoId` 가 숫자가 아닌 경우 |
| 400 | `A005` | 지원되지 않는 형식의 토큰인 경우 |
| 401 | `A002` | 토큰이 유효하지 않은 경우 |
| 401 | `A003` | 토큰이 없거나 `Bearer ` 로 시작하지 않는 경우 |
| 401 | `A004` | 토큰이 만료된 경우 |

```json
{
  "code": "A003",
  "message": "JWT 토큰이 필요합니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```
