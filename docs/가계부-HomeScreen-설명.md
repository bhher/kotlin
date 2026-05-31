# 가계부 — HomeScreen 전체 설명

**모듈:** `sample-apps/app-expense`, `sample-apps/app-expense-room`  
**파일:** `ui/HomeScreen.kt`  
**역할:** 가계부의 **메인 화면** — 월 이동, 검색, 요약, 차트, 목록을 한 화면에 표시

> 한 문장 요약: **ViewModel의 `uiState`를 구독해 이번 달 수입·지출·잔액·차트·내역을 보여주고, 등록/수정/삭제 화면으로 연결하는 화면**

---

## 목차

1. [전체 구조](#1-전체-구조)
2. [import 개요](#2-import-개요)
3. [HomeScreen — 상태 구독](#3-homescreen--상태-구독)
4. [Scaffold — TopBar · FAB](#4-scaffold--topbar--fab)
5. [월 이동 Row](#5-월-이동-row)
6. [검색 입력창](#6-검색-입력창)
7. [SummaryRow · SummaryCard](#7-summaryrow--summarycard)
8. [CategoryChart 연결](#8-categorychart-연결)
9. [내역 목록 (LazyColumn)](#9-내역-목록-lazycolumn)
10. [ExpenseListItem — 항목 카드](#10-expenselistitem--항목-카드)
11. [데이터 흐름](#11-데이터-흐름)
12. [핵심 개념 정리](#12-핵심-개념-정리)

---

## 1. 전체 구조

```
HomeScreen (Scaffold)
├── topBar     : "가계부"
├── FAB        : 등록(+) → navigate("add")
└── Column
    ├── Row        : ◀ 2026년 5월 ▶  (월 이동)
    ├── 검색창      : OutlinedTextField
    ├── SummaryRow : 수입 / 지출 / 잔액 카드 3개
    ├── CategoryChart : 카테고리별 막대 차트
    └── LazyColumn : ExpenseListItem 목록 (수정/삭제)
```

| 보조 Composable | 역할 |
|----------------|------|
| `SummaryRow` / `SummaryCard` | 수입·지출·잔액 요약 |
| `ExpenseListItem` | 내역 한 건(카드) |

---

## 2. import 개요

| 그룹 | 예 | 용도 |
|------|-----|------|
| layout | `Column`, `Row`, `padding` | 배치 |
| lazy | `LazyColumn`, `items` | 목록 |
| icons | `Add`, `Edit`, `Delete` | 버튼 아이콘 |
| material3 | `Scaffold`, `TopAppBar`, `Card`, `FAB` | UI 컴포넌트 |
| runtime | `collectAsState`, `getValue` | 상태 구독 |
| navigation | `NavController` | 화면 이동 |
| model/util | `Expense`, `ExpenseType`, `formatAmount` | 데이터·포맷 |

`SimpleDateFormat`, `Date`, `Locale` → 날짜 표시용.

---

## 3. HomeScreen — 상태 구독

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    navController: NavController,
) {
    val uiState by viewModel.uiState.collectAsState()
```

| 부분 | 의미 |
|------|------|
| `@OptIn(ExperimentalMaterial3Api::class)` | `TopAppBar`가 실험적 API라 필요 |
| `viewModel` | 데이터·로직 제공 |
| `navController` | 등록/수정 화면 이동 |
| `uiState` | **이번 달 계산 결과**(목록·합계·차트·검색어 등) |
| `collectAsState()` | `StateFlow` → Compose 구독 (바뀌면 재구성) |

`uiState` 하나에 화면에 필요한 모든 값이 들어 있습니다 (`ExpenseUiState`).

---

## 4. Scaffold — TopBar · FAB

```kotlin
Scaffold(
    topBar = { TopAppBar(title = { Text("가계부 (메모리)") }) },
    floatingActionButton = {
        FloatingActionButton(onClick = { navController.navigate("add") }) {
            Icon(Icons.Default.Add, contentDescription = "등록")
        }
    },
) { innerPadding -> ... }
```

| 요소 | 역할 |
|------|------|
| `topBar` | 상단 제목 바 |
| `floatingActionButton` | 우하단 **+** 버튼 → **등록 화면**(`"add"`) |
| `innerPadding` | 바 영역을 피해 본문 배치 |

> Room 버전은 제목이 `"가계부 (Room)"` 인 점만 다릅니다.

---

## 5. 월 이동 Row

```kotlin
Row(
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
) {
    TextButton(onClick = { viewModel.previousMonth() }) { Text("◀") }
    Text(monthLabel(uiState.year, uiState.month), ...)
    TextButton(onClick = { viewModel.nextMonth() }) { Text("▶") }
}
```

| 부분 | 동작 |
|------|------|
| `◀` | `previousMonth()` → 이전 달 |
| 가운데 | `monthLabel(year, month)` → "2026년 5월" |
| `▶` | `nextMonth()` → 다음 달 |
| `SpaceBetween` | 양끝/가운데로 벌림 |

월을 바꾸면 ViewModel이 **그 달 데이터만 필터링**해서 `uiState`를 갱신합니다.

---

## 6. 검색 입력창

```kotlin
OutlinedTextField(
    value = uiState.searchQuery,
    onValueChange = { viewModel.setSearchQuery(it) },
    label = { Text("검색 (제목·카테고리·메모)") },
    singleLine = true,
)
```

| 부분 | 의미 |
|------|------|
| `value = uiState.searchQuery` | 검색어를 **ViewModel 상태**에서 가져옴 |
| `onValueChange` | 입력 → `setSearchQuery` → 목록·합계 즉시 갱신 |

검색어 상태를 `remember`가 아닌 **ViewModel**에 둔 이유: 검색이 목록·합계·차트 **필터링에 직접 영향**을 주기 때문입니다.

---

## 7. SummaryRow · SummaryCard

```kotlin
SummaryRow(
    income = uiState.totalIncome,
    expense = uiState.totalExpense,
    balance = uiState.balance,
)
```

```kotlin
@Composable
private fun SummaryRow(income: Long, expense: Long, balance: Long) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SummaryCard("수입", income, ...primaryContainer, Modifier.weight(1f))
        SummaryCard("지출", expense, ...errorContainer, Modifier.weight(1f))
        SummaryCard("잔액", balance, ...secondaryContainer, Modifier.weight(1f))
    }
}
```

| 카드 | 값 | 색 |
|------|-----|-----|
| 수입 | `totalIncome` | primaryContainer |
| 지출 | `totalExpense` | errorContainer |
| 잔액 | `balance` (= 수입 − 지출) | secondaryContainer |

`Modifier.weight(1f)` → 세 카드가 **가로를 1:1:1**로 나눠 가짐.

### SummaryCard

```kotlin
Card(colors = CardDefaults.cardColors(containerColor = containerColor)) {
    Column(Modifier.padding(12.dp)) {
        Text(label, style = labelMedium)
        Text(formatAmount(amount), fontWeight = Bold)
    }
}
```

`formatAmount(amount)` → `1,234,000원` 형태.

---

## 8. CategoryChart 연결

```kotlin
CategoryChart(categoryExpenses = uiState.categoryExpenses)
```

- `uiState.categoryExpenses`: `Map<String, Long>` (카테고리 → 지출 합계)
- 차트는 **순수 Compose 막대 그래프** (외부 라이브러리 없음)
- 자세한 내용 → [가계부-CategoryChart-설명.md](./가계부-CategoryChart-설명.md)

---

## 9. 내역 목록 (LazyColumn)

```kotlin
if (uiState.expenses.isEmpty()) {
    Text("등록된 내역이 없습니다.", ...)
} else {
    LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(uiState.expenses, key = { it.id }) { expense ->
            ExpenseListItem(
                expense = expense,
                onEdit = { navController.navigate("edit/${expense.id}") },
                onDelete = { viewModel.deleteExpense(expense) },
            )
        }
    }
}
```

| 부분 | 의미 |
|------|------|
| `isEmpty()` | 내역 없으면 안내 문구 |
| `Modifier.weight(1f)` | 남은 세로 공간을 목록이 차지 (스크롤) |
| `items(..., key = { it.id })` | 항목 식별 → 추가/삭제 시 효율적 재사용 |
| `onEdit` | `edit/{id}` 로 이동 (수정) |
| `onDelete` | `deleteExpense` 호출 (삭제) |

---

## 10. ExpenseListItem — 항목 카드

```kotlin
@Composable
fun ExpenseListItem(expense: Expense, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dateText = SimpleDateFormat("MM.dd HH:mm", Locale.KOREA).format(Date(expense.createdAt))
    val isIncome = expense.type == ExpenseType.INCOME
    // Card { Row { Column(제목/구분/메모) + 금액 + 수정 + 삭제 } }
}
```

### 레이아웃

```
┌──────────────────────────────────────────────┐
│ 점심                              -8,000원 ✏ 🗑 │
│ 지출 · 식비 · 05.29 12:30                       │
│ (메모)                                         │
└──────────────────────────────────────────────┘
```

| 요소 | 설명 |
|------|------|
| `expense.title` | 제목 (titleMedium) |
| `ExpenseType.label · category · dateText` | 구분/카테고리/날짜 |
| `memo` | 있을 때만 표시 |
| 금액 | `isIncome`면 `+`/primary, 아니면 `-`/error |
| `Edit` 아이콘 | `onEdit()` → 수정 |
| `Delete` 아이콘 | `onDelete()` → 삭제 |

`Column(Modifier.weight(1f))` → 텍스트가 가로 대부분 차지, 금액·버튼은 오른쪽.

---

## 11. 데이터 흐름

```
[월 이동 / 검색]
  → ViewModel (previousMonth / nextMonth / setSearchQuery)
  → uiState 재계산 (필터 + 합계 + 카테고리 차트)
  → collectAsState → 화면 재구성

[등록 +]      → navigate("add")
[수정 ✏]      → navigate("edit/{id}")
[삭제 🗑]      → viewModel.deleteExpense() → uiState 갱신 → 목록에서 사라짐
```

UI는 **표시만** 하고, 계산·필터·저장은 **ViewModel**이 담당합니다.

---

## 12. 핵심 개념 정리

| 개념 | HomeScreen에서의 역할 |
|------|----------------------|
| `collectAsState` | `uiState` 구독 → 자동 갱신 |
| `Scaffold` | TopBar + FAB + 본문 틀 |
| `FloatingActionButton` | 등록 화면 진입 |
| `weight(1f)` | 요약 카드 1:1:1, 목록 영역 확장 |
| `LazyColumn` + `key` | 효율적 목록 렌더링 |
| 콜백(`onEdit`/`onDelete`) | UI ↔ ViewModel/Navigation 분리 |
| `formatAmount` | 금액 `1,000원` 포맷 |
| ViewModel에 검색어 보관 | 필터링 일관성 |

---

## app-expense vs app-expense-room

`HomeScreen.kt`는 두 모듈이 **거의 동일**합니다.

| | app-expense | app-expense-room |
|---|-------------|------------------|
| 제목 | "가계부 (메모리)" | "가계부 (Room)" |
| 데이터 출처 | 메모리 Repository | **Room DB** |
| 앱 재시작 | 초기화 | **유지** |
| HomeScreen 코드 | 사실상 같음 | 사실상 같음 |

`AddEditScreen`, `ExpenseApp`(Navigation), `ExpenseViewModel`과 함께 보면 전체 구조가 이어집니다.
