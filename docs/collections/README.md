# Postman Collections

| 파일                                      | 버전                     |
|-----------------------------------------|------------------------|
| `Spring-Plus.postman_collection_4.json` | **(Latest)** Version.4 |
| `Spring-Plus.postman_collection_3.json` | Version.3              |
| `Spring-Plus.postman_collection_2.json` | Version.2              |
| `Spring-Plus.postman_collection_1.json` | Version.1              |

## 사용 방법

1. Postman -> **Import** -> `Spring-Plus.postman_collection_*.json (Latest)` 선택
2. Environment 를 만들고 아래 변수를 추가한 뒤 선택합니다

   | 변수 | 값 |
      |------|------|
   | `baseUrl` | `http://localhost:8080` |
   | `token` | 비워 두면 로그인 요청 실행 시 자동 저장 |
   | `bulkNickname` | 비워 두면 **Signin (Bulk Test)** 실행 시 자동 저장 |

3. **Signin** 요청을 먼저 실행하면 토큰이 `token` 변수에 저장되고, BulkTest에서는 `{{token}}` 으로 인증합니다

## 성능 측정 (Bulk Test)

- `perf` 프로필로 서버를 실행한 상태에서 사용합니다 (유저 100만 건 테스트 코드 실행, `nbcam_perf` DB)
- Runner -> Performance, 가상 유저 1명, 1분
- 실행 전, Setup 에 **Signin (Bulk Test)** 요청만 넣어 테스트 전에 토큰과 검색할 닉네임(`bulkNickname`)을 저장합니다