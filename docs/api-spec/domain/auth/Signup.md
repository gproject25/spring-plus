## 회원가입

새 유저를 등록하고, 바로 사용할 수 있는 액세스 토큰을 발급합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `POST` |
| URI | `/auth/signup` |
| 인증 | 불필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Content-Type` | `application/json` |

**Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `nickname` | String | O | 닉네임 |
| `email` | String | O | 이메일 (이메일 형식, 중복 불가) |
| `password` | String | O | 비밀번호 (8자 이상, 숫자와 영문 대문자 포함) |
| `userRole` | String | O | 권한 (`USER` 또는 `ADMIN`) |

```json
{
  "nickname": "엘리스",
  "email": "alice@gmail.com",
  "password": "Password123!",
  "userRole": "USER"
}
```

### Response

**200 OK**

| 필드 | 타입 | 설명 |
|------|------|------|
| `bearerToken` | String | 액세스 토큰 (`Bearer ` 접두사 포함, 유효 시간 60분) |

```json
{
  "bearerToken": "Bearer eyJhbGciOiJIUzI1NiJ9..."
}
```

### Error

| HTTP | 에러 코드 | 상황 |
|------|---------|------|
| 400 | `G001` | 요청 본문이 올바른 JSON 형식이 아닌 경우 |
| 400 | `G002` | 필수 값이 비어 있거나 이메일, 비밀번호 형식이 올바르지 않은 경우 |
| 400 | `U006` | `userRole` 이 `USER`, `ADMIN` 이 아닌 경우 |
| 409 | `U001` | 이미 가입한 이메일인 경우 |

```json
{
  "code": "U001",
  "message": "이미 가입한 이메일입니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```
