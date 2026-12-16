## 로그인

이메일과 비밀번호를 확인하고, 액세스 토큰을 발급합니다.

---

| 항목 | 내용 |
|------|------|
| Method | `POST` |
| URI | `/auth/signin` |
| 인증 | 불필요 |

### Request

**Headers**

| 이름 | 값 |
|------|------|
| `Content-Type` | `application/json` |

**Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `email` | String | O | 가입한 이메일 (이메일 형식) |
| `password` | String | O | 비밀번호 |

```json
{
  "email": "alice@gmail.com",
  "password": "Password123!"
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
| 400 | `G002` | 필수 값이 비어 있거나 이메일 형식이 올바르지 않은 경우 |
| 401 | `A001` | 가입하지 않은 이메일이거나 비밀번호가 일치하지 않는 경우 |

```json
{
  "code": "A001",
  "message": "이메일 또는 비밀번호가 올바르지 않습니다.",
  "timestamp": "2026-12-15T20:12:00.123456"
}
```
