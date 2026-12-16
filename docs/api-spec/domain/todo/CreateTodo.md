## 할 일 생성

새 할 일을 등록합니다. 작성자는 담당자로 자동 등록되고, 오늘의 날씨가 함께 저장됩니다.

---

| 항목 | 내용 |
|------|------|
| Method | `POST` |
| URI | `/todos` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |
| `Content-Type` | `application/json` |

**Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `title` | String | O | 제목 (255자 이하) |
| `contents` | String | O | 내용 (1000자 이하) |

```json
{
  "title": "운동하기",
  "contents": "헬스장에서 1시간 동안 운동하기"
}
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
  }
}
```

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G001` | 요청 본문이 올바른 JSON 형식이 아닌 경우 |
| 400 | `G002` | 필수 값이 비어 있는 경우 |
| 400 | `A005` | 지원되지 않는 형식의 토큰인 경우 |
| 401 | `A002` | 토큰이 유효하지 않은 경우 |
| 401 | `A003` | 토큰이 없거나 `Bearer ` 로 시작하지 않는 경우 |
| 401 | `A004` | 토큰이 만료된 경우 |
| 502 | `W001` | 날씨 API 에 연결할 수 없거나 정상적인 응답을 받지 못한 경우 |
| 502 | `W002` | 날씨 API 의 응답 데이터가 비어 있는 경우 |
| 502 | `W003` | 오늘에 해당하는 날씨 데이터가 없는 경우 |

```json
{
  "code": "W003",
  "message": "오늘에 해당하는 날씨 데이터를 찾을 수 없습니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```
