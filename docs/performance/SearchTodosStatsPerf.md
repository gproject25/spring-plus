# 할 일 통계 검색 성능 개선 (`GET /todos/stat`)
 
---

### 데이터 생성
- 할 일 검색과 같은 데이터 사용 : `generateTodos()` 로 생성한 100만 할 일 ([할 일 검색 성능 개선](SearchTodos.md) 참고)
- 성능 실험용 DB(`nbcam_perf`)와 `perf` 프로필 사용
- 생성일(`created_at`)은 최근 1년에 고르게 분산 -> 1개월 기간 검색 시 약 8만 3천 건
- 1, 2번 측정에서는 담당자/댓글 데이터를 생성하지 않아, 담당자 수/댓글 수는 모두 0 으로 조회됨 (3번 측정에서 추가)

![img.png](../images/gettodospages.png)

---

### 조회 속도 개선

검색 조건에 따라 병목이 다르기 때문에, 조건별로 다른 개선을 적용했습니다.

| 검색 조건 | 개선 내용 | 적용 전 | 적용 후 | 비고                       |
| --- | --- | --- | --- |--------------------------|
| 제목 키워드 (결과 11건) | count 쿼리 생략 (`PageableExecutionUtils`) | 497ms | 259ms | 약 48% 단축, 전체 스캔 2회 -> 1회 |
| 생성일 기간 (1개월) | `created_at` 인덱스 | 373ms | 26ms | 약 93% 단축 (약 14배)         |
| 생성일 기간 (1개월) + 담당자 수 정렬 | 서브쿼리 -> 조인 + `group by` 집계 | 570ms | 726ms | 약 27% 증가, 서브쿼리 방식 유지 |


#### 1. count 쿼리 생략
제목 키워드 검색은 `LIKE '%키워드%'` 라서 인덱스를 사용할 수 없고, 데이터 조회와 count 가 각각 100만 건을 전체 스캔합니다. 결과가 페이지 크기보다 적으면 `PageableExecutionUtils` 가 count 를 실행하지 않으므로, 전체 스캔이 2회에서 1회로 줄어 응답 시간이 497ms에서 259ms로 약 48% 줄었습니다.

할 일 검색(565ms -> 327ms)과 똑같이 238ms 가 줄었는데, 같은 100만 건을 한 번 덜 스캔한 시간입니다.

#### 2. 단일 인덱스 (`created_at`)
통계 검색에는 날씨 조건이 없고 생성일(`created_at`)로 검색하기 때문에, 할 일 검색에 추가한 `(weather, modified_at)` 복합 인덱스는 사용할 수 없습니다. 

생성일 하나로 범위 검색과 정렬을 모두 하므로 단일 인덱스를 추가했습니다. 데이터 조회는 인덱스 순서대로 20건만 읽고 멈추고, count 도 테이블을 읽지 않고 인덱스만으로 처리되어 응답 시간이 373ms에서 26ms로 약 93% 줄었습니다.

```java
@Table(
    name = "todos",
    indexes = {
        @Index(name = "idx_todos_weather_modified_at", columnList = "weather, modified_at"),
        @Index(name = "idx_todos_created_at", columnList = "created_at")
    }
)
```
#### 3. 집계 방식 비교 (서브쿼리 vs group by)
담당자 수와 댓글 수는 `todo.managers.size()`, `todo.comments.size()` 로 할 일마다 서브쿼리를 실행해 계산합니다. 
담당자 수로 정렬하면 조건에 맞는 모든 할 일(약 8만 3천 건)의 개수를 먼저 세야 하므로, 담당자와 댓글을 한 번에 조인해 `group by` 로 집계하는 방식과 비교했습니다.

결과는 570ms에서 726ms로 오히려 약 27% 느려졌습니다. 
담당자와 댓글을 함께 조인하면 할 일 한 건이 (담당자 수 x 댓글 수) 행으로 늘어나, 이를 묶는 비용이 서브쿼리보다 컸기 때문이라고 생각합니다.
서브쿼리는 `todo_id` 인덱스로 빠르게 조회되므로 기존 방식을 유지했습니다

---

![searchTodosStats-timeline.png](../images/searchTodosStats-timeline.png)


