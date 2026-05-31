# 11 · ui/HomeScreen.kt

**파일:** `ui/HomeScreen.kt`  
**역할:** 메인 화면 — 월 이동, 검색, 요약, 차트, 내역 목록

---

## 구조

```
Scaffold
├── topBar : "가계부 (Room)"
├── FAB    : + → navigate("add")
└── Column
    ├── Row        : ◀ 2026년 5월 ▶
    ├── 검색창
    ├── SummaryRow : 수입/지출/잔액
    ├── CategoryChart
    └── LazyColumn : ExpenseListItem (수정/삭제)
```

---

## HomeScreen 본문

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: ExpenseViewModel, navController: NavController) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(topBar = {...}, floatingActionButton = {...}) { innerPadding -> ... }
}
```

| 부분 | 의미 |
|------|------|
| `collectAsState()` | `uiState` 구독 → 변경 시 재구성 |
| `topBar` | 제목 "가계부 (Room)" |
| FAB | `navigate("add")` → 등록 |

### 월 이동

```kotlin
TextButton(onClick = { viewModel.previousMonth() }) { Text("◀") }
Text(monthLabel(uiState.year, uiState.month))
TextButton(onClick = { viewModel.nextMonth() }) { Text("▶") }
```

### 검색

```kotlin
OutlinedTextField(
    value = uiState.searchQuery,
    onValueChange = { viewModel.setSearchQuery(it) },
)
```

검색어를 ViewModel에 보관 → 목록·합계·차트에 즉시 반영.

### 목록

```kotlin
items(uiState.expenses, key = { it.id }) { expense ->
    ExpenseListItem(
        expense = expense,
        onEdit = { navController.navigate("edit/${expense.id}") },
        onDelete = { viewModel.deleteExpense(expense) },
    )
}
```

---

## 보조 Composable

### SummaryRow / SummaryCard

```kotlin
SummaryCard("수입", income, primaryContainer, Modifier.weight(1f))
SummaryCard("지출", expense, errorContainer, Modifier.weight(1f))
SummaryCard("잔액", balance, secondaryContainer, Modifier.weight(1f))
```

`weight(1f)` 3개 → 가로 1:1:1 분할. `formatAmount`로 `1,000원` 표시.

### ExpenseListItem

```
┌────────────────────────────────────┐
│ 점심                  -8,000원 ✏ 🗑 │
│ 지출 · 식비 · 05.29 12:30            │
│ (메모)                              │
└────────────────────────────────────┘
```

| 요소 | 설명 |
|------|------|
| 금액 색 | 수입=primary(+), 지출=error(-) |
| `Edit` | `onEdit()` → 수정 화면 |
| `Delete` | `onDelete()` → 삭제 |
| `weight(1f)` | 텍스트가 가로 대부분 차지 |

---

## app-expense와 차이

거의 동일하고, **제목만** `"가계부 (Room)"` vs `"가계부 (메모리)"`. 데이터 출처(Room/메모리)는 ViewModel·Repository에서 갈립니다.

> 더 자세한 화면 설명은 [가계부-HomeScreen-설명.md](../가계부-HomeScreen-설명.md) 참고.

---

## 다음 문서

→ [12-ui-AddEditScreen.md](./12-ui-AddEditScreen.md)
