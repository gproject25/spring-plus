## 유저 검색

닉네임이 정확히 일치하는 유저를 페이지 단위로 조회합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `GET` |
| URI | `/users` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |

**Query Parameter**

| 이름 | 타입 | 필수 | 기본값 | 설명 |
|------|------|------|------|------|
| `nickname` | String | X | - | 검색할 닉네임 (완전 일치, 생략 시 전체 조회) |
| `page` | Integer | X | `1` | 페이지 번호 (1 이상) |
| `size` | Integer | X | `10` | 페이지당 개수 (1 ~ 100) |
| `sortBy` | String | X | `ID` | 정렬 기준 (`ID`, `NICKNAME`, `CREATED`, `MODIFIED`) |
| `sortOrder` | String | X | `ASC` | 정렬 방향 (`ASC`, `DESC`) |

```
GET /users?nickname=엘리스&page=1&size=10&sortBy=CREATED&sortOrder=DESC
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `content` | Array | 유저 목록 (결과가 없으면 빈 배열) |
| `content[].id` | Long | 유저 ID |
| `content[].nickname` | String | 닉네임 |
| `content[].email` | String | 이메일 |
| `page` | Integer | 현재 페이지 번호 (1부터 시작) |
| `size` | Integer | 페이지당 개수 |
| `totalElements` | Long | 전체 유저 수 |
| `totalPages` | Integer | 전체 페이지 수 |

```json
{
  "content": [
    {
      "id": 1,
      "nickname": "엘리스",
      "email": "alice@gmail.com"
    }
  ],
  "page": 1,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

> 검색 결과는 10분간 캐시됩니다. 같은 닉네임으로 새 유저가 가입하면 해당 닉네임의 캐시는 삭제됩니다.

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G002` | `page`, `size` 가 숫자가 아니거나 범위를 벗어난 경우 |
| 400 | `G002` | `sortBy`, `sortOrder` 가 허용된 값이 아닌 경우 |
| 400 | `A005` | 지원되지 않는 형식의 토큰인 경우 |
| 401 | `A002` | 토큰이 유효하지 않은 경우 |
| 401 | `A003` | 토큰이 없거나 `Bearer ` 로 시작하지 않는 경우 |
| 401 | `A004` | 토큰이 만료된 경우 |

```json
{
  "code": "G002",
  "message": "입력값이 올바르지 않습니다.",
  "timestamp": "2026-12-15T20:12:00.123456",
  "validationErrors": [
    {
      "field": "size",
      "message": "개수는 100개 이하여야 합니다."
    }
  ]
}
```
