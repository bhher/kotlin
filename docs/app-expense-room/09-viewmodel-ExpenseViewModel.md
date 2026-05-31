# 09 · viewmodel/ExpenseViewModel.kt

**파일:** `viewmodel/ExpenseViewModel.kt`  
**역할:** **MVVM의 핵심** — DB 데이터 + 검색어 + 선택 월을 합쳐 화면 상태(`uiState`)를 계산하고, 등록·수정·삭제 로직 제공

---

## ExpenseUiState — 화면 상태

```kotlin
data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val balance: Long = 0,
    val categoryExpenses: Map<String, Long> = emptyMap(),
    val year: Int = ...,
    val month: Int = ...,
    val searchQuery: String = "",
)
```

화면에 필요한 **모든 값**을 한 곳에 모은 묶음입니다.

| 필드 | 쓰임 |
|------|------|
| `expenses` | 목록 (LazyColumn) |
| `totalIncome/Expense/balance` | 요약 카드 |
| `categoryExpenses` | 차트 |
| `year`, `month` | 월 라벨 |
| `searchQuery` | 검색창 |

---

## 클래스 + Repository

```kotlin
class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoomExpenseRepository(
        AppDatabase.getInstance(application).expenseDao(),
    )
```

- `AndroidViewModel` → `Application` Context로 DB 생성
- Repository를 통해서만 데이터 접근

---

## 입력 상태 3개 (내부)

```kotlin
private val searchQuery = MutableStateFlow("")
private val selectedYear = MutableStateFlow(...)
private val selectedMonth = MutableStateFlow(...)
```

검색어·선택 연·월을 각각 **Flow**로 보관 → 바뀌면 `uiState` 재계산.

---

## uiState — combine + stateIn (핵심)

```kotlin
val uiState: StateFlow<ExpenseUiState> = combine(
    repository.observeAll(),  // DB 목록
    searchQuery,
    selectedYear,
    selectedMonth,
) { all, query, year, month ->
    val filtered = all
        .filter { matchesMonth(it, year, month) && matchesSearch(it, query) }
        .sortedByDescending { it.createdAt }

    val income = filtered.filter { it.type == INCOME }.sumOf { it.amount }
    val expense = filtered.filter { it.type == EXPENSE }.sumOf { it.amount }
    val categoryMap = filtered
        .filter { it.type == EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .filter { it.value > 0 }

    ExpenseUiState(filtered, income, expense, income - expense, categoryMap, year, month, query)
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())
```

### combine

**4개 Flow 중 하나라도 바뀌면** 블록을 다시 실행합니다.

```
DB목록 / 검색어 / 연 / 월  ──combine──> ExpenseUiState
```

### 블록 안 계산

| 단계 | 코드 | 결과 |
|------|------|------|
| 필터 | `matchesMonth && matchesSearch` | 이번 달 + 검색 일치 |
| 정렬 | `sortedByDescending { createdAt }` | 최신순 |
| 수입 합 | `filter INCOME .sumOf` | `totalIncome` |
| 지출 합 | `filter EXPENSE .sumOf` | `totalExpense` |
| 카테고리 | `groupBy + mapValues + sumOf` | 차트용 Map |

### stateIn

`combine` 결과(Flow)를 **StateFlow**로 변환 → Compose가 `collectAsState`로 구독.

| 인자 | 의미 |
|------|------|
| `viewModelScope` | VM 수명 동안 |
| `WhileSubscribed(5_000)` | 구독자 없으면 5초 뒤 중단 |
| `ExpenseUiState()` | 초기 기본값 |

---

## 함수들

### 월 이동

```kotlin
fun previousMonth() { /* 1월이면 작년 12월로 */ }
fun nextMonth()     { /* 12월이면 내년 1월로 */ }
```

`selectedMonth/Year` 값만 바꾸면 `combine`이 알아서 재계산.

### 검색

```kotlin
fun setSearchQuery(query: String) { searchQuery.value = query }
```

### saveExpense — 등록 + 수정 겸용

```kotlin
fun saveExpense(id: Long?, title, amount, type, category, memo) {
    if (title.trim().isEmpty() || amount <= 0) return
    viewModelScope.launch {
        if (id == null) repository.insert(Expense(...))         // 등록
        else repository.getById(id)?.let {
            repository.update(it.copy(...))                     // 수정
        }
    }
}
```

| `id` | 동작 |
|------|------|
| `null` | **새 등록** (insert) |
| 값 있음 | 기존 항목 **수정** (update) |

검증: 제목 비었거나 금액 ≤ 0이면 저장 안 함.

### deleteExpense / getExpense

```kotlin
fun deleteExpense(expense: Expense) { viewModelScope.launch { repository.delete(expense) } }
suspend fun getExpense(id: Long): Expense? = repository.getById(id)
```

`getExpense`는 **수정 화면**에서 기존 값을 불러올 때 사용.

---

## 흐름 요약

```
[검색/월 변경/DB 변경]
  → combine 재실행 → uiState 갱신 → 화면 자동 재구성

[저장/삭제]
  → repository(insert/update/delete) → DB 변경 → observeAll Flow → combine → uiState
```

---

## 부록 — 흐름 중심 다시 보기

> 위 내용을 **데이터 흐름** 관점에서 한 번 더 정리합니다. (Room + StateFlow + MVVM + 검색 + 월별 필터 + 통계가 모두 들어간 핵심 로직)

### 전체 그림

```
UI(HomeScreen)
    ↓ 구독(collectAsState) / 호출
ExpenseViewModel
    ↓
Repository
    ↓
Room Database
```

화면 ← ViewModel ← Repository ← Room DB 순서로 연결됩니다.

### 1) ExpenseUiState — 화면 데이터 한 묶음

| 필드 | 예 | 쓰임 |
|------|-----|------|
| `expenses` | 식비 10000, 교통 5000 | 목록 |
| `totalIncome` | 월급 300만 + 용돈 20만 = 320만 | 요약 |
| `totalExpense` | 총 지출 | 요약 |
| `balance` | 수입 − 지출 | 요약 |
| `categoryExpenses` | `{식비:100000, 교통:30000}` | **차트** |
| `year`, `month` | 2026년 5월 | 월 라벨 |
| `searchQuery` | "카페" | 검색창 |

### 2) Repository 연결

```kotlin
private val repository = RoomExpenseRepository(
    AppDatabase.getInstance(application).expenseDao()
)
```

```
ViewModel → Repository → ExpenseDao → Room DB
```

### 3) 입력 상태 (MutableStateFlow)

| 상태 | 예 |
|------|-----|
| `searchQuery` | `""`=전체, `"식비"`=식비 검색 |
| `selectedYear` | 현재 연도 |
| `selectedMonth` | 현재 월 |

### 4) combine — 가장 중요한 부분

```kotlin
combine(repository.observeAll(), searchQuery, selectedYear, selectedMonth) { ... }
```

**이 4개 중 하나라도 바뀌면 자동 재계산** → UI 자동 갱신.

| 입력 | 바뀌는 경우 |
|------|------------|
| `observeAll()` | DB 추가/삭제/수정 |
| `searchQuery` | 검색어 변경 |
| `selectedYear` | 연도 변경 |
| `selectedMonth` | 월 변경 |

```
무언가 바뀜 → 자동 계산 → UI 자동 갱신   (Compose와 궁합 ↑)
```

### 5) 월 + 검색 필터

```kotlin
val filtered = all.filter { matchesMonth(it, year, month) && matchesSearch(it, query) }
```

```
2026년 5월 + "카페"  →  2026년 5월 카페 데이터만
```

### 6) 최신순 정렬

```kotlin
.sortedByDescending { it.createdAt }   // 오늘 → 어제 → 지난주
```

### 7~8) 수입/지출 합계

```kotlin
val income  = filtered.filter { it.type == INCOME  }.sumOf { it.amount }   // 320만
val expense = filtered.filter { it.type == EXPENSE }.sumOf { it.amount }
```

### 9) 카테고리별 합계 (차트용)

```kotlin
filtered
    .filter { it.type == EXPENSE }       // 지출만
    .groupBy { it.category }             // 식비→[10000,5000], 교통→[3000]
    .mapValues { (_, list) -> list.sumOf { it.amount } }  // 식비→15000, 교통→3000
    .filter { it.value > 0 }
```

### 10~11) UiState 생성 + stateIn

```kotlin
ExpenseUiState(...)
  .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())
```

`stateIn` 장점: 화면 회전 대응, Compose 자동 recomposition, 메모리 효율.

### 12~14) 검색 / 월 이동

| 함수 | 동작 |
|------|------|
| `setSearchQuery("카페")` | 검색 → UI 자동 업데이트 |
| `previousMonth()` | 2026년 1월 → **2025년 12월** (연도 자동 변경) |
| `nextMonth()` | 반대로 이동 |

### 15) saveExpense — CRUD 핵심

```kotlin
if (trimmedTitle.isEmpty() || amount <= 0) return   // 빈 제목·0원 방지
if (id == null) repository.insert(...)              // 추가 모드
else repository.getById(id)?.let {                  // 수정 모드
    repository.update(it.copy(...))                 // 복사 후 수정
}
```

### 16~17) 삭제 / 상세 조회

```kotlin
fun deleteExpense(expense)        // Room DB 삭제
suspend fun getExpense(id)        // 수정 화면에서 기존 값(제목·금액·메모) 불러오기
```

### 프로젝트 수준 평가

```
MVVM + Room + StateFlow + Compose + 검색 + 월 필터 + 통계 + 차트 + CRUD
```

가계부 앱의 핵심 로직이 거의 다 들어가 있어 **포트폴리오 수준**으로 충분합니다.

---

## 다음 문서

→ [10-ui-ExpenseApp.md](./10-ui-ExpenseApp.md)
