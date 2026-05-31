# app-expense-room — 파일별 설명 모음

**모듈:** `sample-apps/app-expense-room`  
**주제:** Room + MVVM + Navigation + Flow 가계부 (지출 관리)

가계부 앱을 **파일 하나당 문서 하나**로 정리했습니다. 아래 순서(데이터 → 로직 → 화면)로 읽으면 흐름이 이어집니다.

> 📑 **한 번에 보기:** [00-전체-합본-01-13.md](./00-전체-합본-01-13.md) — 01~13 전체 문서를 한 파일로 합친 버전 (개별 문서는 그대로 유지)

---

## 읽는 순서

| # | 문서 | 파일 | 계층 |
|---|------|------|------|
| 01 | [01-build-gradle.md](./01-build-gradle.md) | `build.gradle.kts` | 빌드 설정 |
| 02 | [02-MainActivity.md](./02-MainActivity.md) | `MainActivity.kt` | 진입점 |
| 03 | [03-model-Expense.md](./03-model-Expense.md) | `model/Expense.kt` | 모델 |
| 04 | [04-data-ExpenseEntity.md](./04-data-ExpenseEntity.md) | `data/ExpenseEntity.kt` | Room Entity |
| 05 | [05-data-ExpenseDao.md](./05-data-ExpenseDao.md) | `data/ExpenseDao.kt` | Room DAO |
| 06 | [06-data-AppDatabase.md](./06-data-AppDatabase.md) | `data/AppDatabase.kt` | Room DB |
| 07 | [07-data-RoomExpenseRepository.md](./07-data-RoomExpenseRepository.md) | `data/RoomExpenseRepository.kt` | Repository |
| 08 | [08-util-ExpenseUtils.md](./08-util-ExpenseUtils.md) | `util/ExpenseUtils.kt` | 유틸 |
| 09 | [09-viewmodel-ExpenseViewModel.md](./09-viewmodel-ExpenseViewModel.md) | `viewmodel/ExpenseViewModel.kt` | ViewModel |
| 10 | [10-ui-ExpenseApp.md](./10-ui-ExpenseApp.md) | `ui/ExpenseApp.kt` | Navigation |
| 11 | [11-ui-HomeScreen.md](./11-ui-HomeScreen.md) | `ui/HomeScreen.kt` | 메인 화면 |
| 12 | [12-ui-AddEditScreen.md](./12-ui-AddEditScreen.md) | `ui/AddEditScreen.kt` | 등록/수정 |
| 13 | [13-ui-CategoryChart.md](./13-ui-CategoryChart.md) | `ui/CategoryChart.kt` | 차트 |

---

## 전체 아키텍처 (MVVM)

```
ui/ (Compose)  ──구독(collectAsState)──>  ExpenseViewModel
  HomeScreen                                   │ combine + stateIn
  AddEditScreen                                ▼
  CategoryChart                          RoomExpenseRepository
  ExpenseApp(Nav)                              │ Expense ↔ Entity 변환
                                               ▼
                                          ExpenseDao (Room)
                                               │
                                               ▼
                                       SQLite (expenses.db)
```

- **UI**는 표시 + 사용자 입력만
- **ViewModel**이 필터·합계·차트 계산
- **Repository**가 `Expense`(모델) ↔ `ExpenseEntity`(DB) 변환
- **Room**이 실제 저장

---

## 메모리 버전(app-expense)과 차이

| | app-expense | app-expense-room |
|---|-------------|------------------|
| 저장 | 메모리 | **SQLite (Room)** |
| 재시작 후 | 초기화 | **유지** |
| Repository | `InMemoryExpenseRepository` | `RoomExpenseRepository` + DAO |
| ViewModel | `ViewModel` | **`AndroidViewModel`** |
| 나머지 UI | 거의 동일 | 거의 동일 |

---

## 기능 요구사항 대응

| 요구사항 | 구현 위치 |
|---------|-----------|
| 수입/지출 등록 | `AddEditScreen`, `saveExpense` |
| 카테고리 분류 | `ExpenseCategories`, `FilterChip` |
| 월별 조회 | `previousMonth/nextMonth`, `matchesMonth` |
| 총 지출 계산 | `ExpenseViewModel` combine 블록 |
| 차트 표시 | `CategoryChart` |
| 수정/삭제 | `saveExpense(id)`, `deleteExpense` |
| 검색 | `setSearchQuery`, `matchesSearch` |
