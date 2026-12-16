# 유저 검색 성능 개선 (닉네임 일치 검색)

---

### 데이터 생성 
- `generateUsers()` 테스트 코드 : 100만 유저 생성
- 성능 실험용 DB(`nbcam_perf`)와 `perf` 프로필을 분리해 개발 DB(`ddl-auto: create`)에 영향이 없도록 설정

#### 1. 기본 설정 값
- Active Profile: perf
- 데이터베이스: nbcam_perf (application-perf.yml)
- Total User: 100만 User
- Batch Size: 10000데이터 단위로 for loop

![img_1.png](docs/images/userbulktest2.png)

#### 2. 닉네임 랜덤 생성 규칙
![img.png](docs/images/nicknamegen.png)
닉네임 = "User" + UUID 앞 8자리 + 행 번호(n)

#### 3. Stop Watch -> 생성 시간 측정
![generateUsers.png](docs/images/generateUsers.png)

#### 4. 100만 유저 생성 확인
![img.png](docs/images/userbulktest1.png)


---

### 조회 속도 개선

| 단계 | 개선 내용                                  | 평균 응답 시간 | 비고                                               |
| --- |----------------------------------------| --- |--------------------------------------------------|
| 0 | 기존 방식                                  | 769ms | `EXPLAIN type: ALL`, 약 99만 행 스캔 (데이터 + count 2회) |
| 1 | `nickname` 인덱스                         | 9ms | `type: ref`, 1행 (P95 13ms)                       |
| 2 | count 쿼리 생략 (`PageableExecutionUtils`) | 7ms | 결과가 페이지 크기보다 적으면 count 미실행                       |
| 3 | Redis 캐시 (Cache-Aside, TTL 10분)        | 7ms | 캐시 적중 시 DB 조회 X                                  |

가장 큰 성능 개선은 인덱스 적용을 통해 이루어졌으며, 평균 응답 시간이 769ms에서 9ms로 크게 단축되었습니다. 이후 캐시를 적용하여 반복 검색 시 DB에 접근하지 않도록 개선했고, 응답 시간을 7ms까지 줄일 수 있었습니다.

count 쿼리 생략 경우에는 캐시가 없는 첫 요청(Cache Miss)에서만 효과가 있습니다. 따라서 이번 측정에서는 캐시 적중률이 100%였기 때문에 추가적인 성능 개선 효과는 거의 나타나지 않았습니다.

![performanceGraph.png](docs/images/performanceGraph.png)

    그래프의 첫 구간이 높은 것은 워밍업 때문이며, 이후에는 모든 단계가 안정적으로 유지됨