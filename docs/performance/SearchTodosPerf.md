# 할 일 검색 성능 개선 (`GET /todos`)

---

### 데이터 생성
- `generateTodos()` 테스트 코드 : 100만 할 일 생성
- 유저 검색과 같은 성능 실험용 DB(`nbcam_perf`)와 `perf` 프로필 사용

#### 1. 기본 설정 값
- Active Profile: perf
- 데이터베이스: nbcam_perf (application-perf.yml)
- Total Todo: 100만 Todo
- Batch Size: 10000데이터 단위로 for loop
- 작성자: 테스트 유저 1명 (`todo@bulk.test`, 없으면 생성 후 재사용)

![img.png](docs/images/todobulktest2.png)

#### 2. 데이터 생성 규칙
![img.png](docs/images/todogen.png)
- 제목 = "할 일 " + 행 번호(n)
- 내용 = "내용 " + 행 번호(n)
- 날씨 = 흐림 / 맑음 / 비 / 구름 을 순서대로 반복 (날씨별 25만 건)

#### 3. Stop Watch -> 생성 시간 측정
![generateTodos.png](docs/images/generateTodos.png)


#### 4. 100만 할 일 생성 확인
![img.png](docs/images/todobulktest1.png)

---

### 조회 속도 개선

검색 조건에 따라 병목이 다르기 때문에, 조건별로 다른 개선을 적용했습니다.

| 검색 조건 | 개선 내용 | 적용 전 | 적용 후 | 비고                                            |
| --- | --- | --- | --- |-----------------------------------------------|
| 제목 키워드 (결과 11건) | count 쿼리 생략 (`PageableExecutionUtils`) | 565ms | 327ms | 약 42% 단축, 전체 스캔 2회 -> 1회                      |
| 날씨 + 수정일 기간 (1개월) | `(weather, modified_at)` 복합 인덱스 | 726ms | 308ms | 약 58% 단축, `type: ALL` -> `range`, filesort 제거 |

#### 1. count 쿼리 생략
제목 키워드 검색은 `LIKE '%키워드%'` 라서 인덱스를 사용할 수 없고, 데이터 조회와 count 가 각각 100만 건을 전체 스캔합니다. 결과가 페이지 크기보다 적으면 `PageableExecutionUtils` 가 count 를 실행하지 않으므로, 전체 스캔이 2회에서 1회로 줄어 응답 시간이 565ms에서 327ms로 약 42% 줄었습니다.

#### 2. 복합 인덱스 (`weather`, `modified_at`)
복합 인덱스는 왼쪽부터 순서대로 사용됩니다. 그래서 `=` 조건으로 찾는 컬럼(`weather`)을 앞에, 범위 조건이나 정렬에 쓰는 컬럼(`modified_at`)을 뒤에 두었습니다. 같은 날씨 안에서 데이터가 이미 수정일 순으로 정렬돼 있어서, 범위 검색과 `ORDER BY` 를 정렬 작업(filesort) 없이 처리할 수 있습니다. 그 결과 응답 시간이 726ms에서 308ms로 약 58% 줄었습니다.

```java
@Table(
    name = "todos",
    indexes = @Index(name = "idx_todos_weather_modified_at", columnList = "weather, modified_at")
)
```

남은 시간은 대부분 count 쿼리입니다 -> 데이터 조회는 20건을 읽고 멈추지만, count 는 조건에 맞는 약 2만 건을 모두 셉니다.


제목 키워드 검색(`LIKE '%..%'`)은 앞에 `%` 가 붙어 인덱스를 사용할 수 없습니다. 더 개선하려면 FULLTEXT 인덱스(ngram)나 검색 엔진이 필요하므로, 이번에는 count 생략까지만 적용했습니다.

![img.png](docs/images/todosearchgraph.png)