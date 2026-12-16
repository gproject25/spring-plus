## 일정 통계 검색

조건에 맞는 일정의 제목, 담당자 수, 댓글 수를 페이지 단위로 조회합니다. 여러 조건을 함께 보내면 모두 만족하는 일정만 조회합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `GET` |
| URI | `/todos/stat` |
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
| `nickname` | String | X | - | 담당자 닉네임 (부분 일치) |
| `startDate` | LocalDate | X | - | 생성일 검색 시작일 (`yyyy-MM-dd`, 해당일 포함) |
| `endDate` | LocalDate | X | - | 생성일 검색 종료일 (`yyyy-MM-dd`, 해당일 포함) |
| `page` | Integer | X | `1` | 페이지 번호 (1 이상) |
| `size` | Integer | X | `10` | 페이지당 개수 (1 ~ 100) |
| `sortBy` | String | X | `CREATED` | 정렬 기준 (`CREATED`, `MODIFIED`, `ID`, `MANAGER_COUNT`, `COMMENT_COUNT`) |
| `sortOrder` | String | X | `DESC` | 정렬 방향 (`DESC`, `ASC`) |

```
GET /todos/stat?keyword=운동&nickname=엘리스&sortBy=COMMENT_COUNT&sortOrder=DESC
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `content` | Array | 일정 통계 목록 (결과가 없으면 빈 배열) |
| `content[].title` | String | 제목 |
| `content[].managerCount` | Integer | 담당자 수 |
| `content[].commentCount` | Integer | 댓글 수 |
| `content[].managers` | Array\<String\> | 담당자 닉네임 목록 (등록된 순서) |
| `page` | Integer | 현재 페이지 번호 (1부터 시작) |
| `size` | Integer | 페이지당 개수 |
| `totalElements` | Long | 검색된 전체 일정 수 |
| `totalPages` | Integer | 전체 페이지 수 |

```json
{
  "content": [
    {
      "title": "운동하기",
      "managerCount": 2,
      "commentCount": 5,
      "managers": ["엘리스", "밥"]
    }
  ],
  "page": 1,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

> `nickname` 으로 검색해도 `managerCount` 와 `managers` 에는 해당 일정의 모든 담당자가 포함됩니다.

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
      "field": "validPeriod",
      "message": "시작일은 종료일보다 늦을 수 없습니다."
    }
  ]
}
```
