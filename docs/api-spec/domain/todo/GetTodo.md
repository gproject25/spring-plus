## 할 일 단건 조회

할 일 ID로 할 일 하나의 정보를 조회합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `GET` |
| URI | `/todos/{todoId}` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |

**Path Variable**

| 이름 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `todoId` | Long | O | 조회할 할 일 ID |

```
GET /todos/1
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 할 일 ID |
| `title` | String | 제목 |
| `contents` | String | 내용 |
| `weather` | String | 생성일의 날씨 |
| `user.id` | Long | 작성자 ID |
| `user.nickname` | String | 작성자 닉네임 |
| `user.email` | String | 작성자 이메일 |
| `createdAt` | LocalDateTime | 생성일시 |
| `modifiedAt` | LocalDateTime | 수정일시 |

```json
{
  "id": 1,
  "title": "운동하기",
  "contents": "헬스장에서 1시간 동안 운동하기",
  "weather": "Sunny",
  "user": {
    "id": 1,
    "nickname": "엘리스",
    "email": "alice@gmail.com"
  },
  "createdAt": "2026-12-15T20:12:00.123456",
  "modifiedAt": "2026-12-15T20:12:00.123456"
}
```

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G001` | `todoId` 가 숫자가 아닌 경우 |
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
