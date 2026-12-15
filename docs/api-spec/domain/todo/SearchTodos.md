## 할 일 목록 검색

조건에 맞는 할 일을 페이지 단위로 조회합니다. 여러 조건을 함께 보내면 모두 만족하는 할 일만 조회합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `GET` |
| URI | `/todos` |
| 인증 | 필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Authorization` | `Bearer {액세스 토큰}` |

**Query Parameter**

| 이름 | 타입 | 필수 | 기본값 | 설명 |
|------|------|------|------|------|
| `keyword` | String | X | - | 제목 검색어 (부분 일치) |
| `weather` | String | X | - | 날씨 (완전 일치) |
| `startDate` | LocalDate | X | - | 수정일 검색 시작일 (`yyyy-MM-dd`, 해당일 포함) |
| `endDate` | LocalDate | X | - | 수정일 검색 종료일 (`yyyy-MM-dd`, 해당일 포함) |
| `page` | Integer | X | `1` | 페이지 번호 (1 이상) |
| `size` | Integer | X | `10` | 페이지당 개수 (1 ~ 100) |
| `sortBy` | String | X | `MODIFIED` | 정렬 기준 (`MODIFIED`, `CREATED`, `ID`, `NICKNAME`) |
| `sortOrder` | String | X | `DESC` | 정렬 방향 (`DESC`, `ASC`) |

```
GET /todos?keyword=운동&weather=Sunny&startDate=2026-12-01&endDate=2026-12-31&page=1&size=10
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `content` | Array | 할 일 목록 (결과가 없으면 빈 배열) |
| `content[].id` | Long | 할 일 ID |
| `content[].title` | String | 제목 |
| `content[].contents` | String | 내용 |
| `content[].weather` | String | 생성일의 날씨 |
| `content[].user.id` | Long | 작성자 ID |
| `content[].user.nickname` | String | 작성자 닉네임 |
| `content[].user.email` | String | 작성자 이메일 |
| `content[].createdAt` | LocalDateTime | 생성일시 |
| `content[].modifiedAt` | LocalDateTime | 수정일시 |
| `page` | Integer | 현재 페이지 번호 (1부터 시작) |
| `size` | Integer | 페이지당 개수 |
| `totalElements` | Long | 검색된 전체 할 일 수 |
| `totalPages` | Integer | 전체 페이지 수 |

```json
{
  "content": [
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
  ],
  "page": 1,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G002` | `page`, `size` 가 숫자가 아니거나 범위를 벗어난 경우 |
| 400 | `G002` | `sortBy`, `sortOrder` 가 허용된 값이 아닌 경우 |
| 400 | `G002` | 날짜 형식이 올바르지 않거나 시작일이 종료일보다 늦은 경우 |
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
      "field": "startDate",
      "message": "날짜는 yyyy-MM-dd 형식으로 입력해 주세요."
    }
  ]
}
```
