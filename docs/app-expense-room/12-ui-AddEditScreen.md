# 12 · ui/AddEditScreen.kt

**파일:** `ui/AddEditScreen.kt`  
**역할:** **등록/수정 겸용** 화면 — `expenseId`가 null이면 등록, 있으면 수정

---

## 함수 시그니처

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    expenseId: Long?,            // null = 등록, 값 = 수정
    viewModel: ExpenseViewModel,
    navController: NavController,
)
```

---

## 입력 상태

```kotlin
var title by remember { mutableStateOf("") }
var amountText by remember { mutableStateOf("") }
var type by remember { mutableStateOf(ExpenseType.EXPENSE) }
var category by remember { mutableStateOf(ExpenseCategories.expense.first()) }
var memo by remember { mutableStateOf("") }
```

화면 로컬 상태 (저장 전까지 `remember`).

---

## LaunchedEffect 2개

### ① 수정 시 기존 값 로딩

```kotlin
LaunchedEffect(expenseId) {
    if (expenseId != null) {
        viewModel.getExpense(expenseId)?.let { expense ->
            title = expense.title
            amountText = expense.amount.toString()
            type = expense.type
            category = expense.category
            memo = expense.memo
        }
    }
}
```

- `expenseId`가 있으면 DB에서 불러와 입력칸 **채우기**
- 등록(null)이면 빈 화면

### ② 타입 변경 시 카테고리 보정

```kotlin
LaunchedEffect(type) {
    val categories = ExpenseCategories.forType(type)
    if (category !in categories) {
        category = categories.first()
    }
}
```

- 수입 ↔ 지출 전환 시 **현재 카테고리가 목록에 없으면** 첫 번째로 변경
- (예: 지출 "식비" → 수입 전환 → 수입엔 식비 없음 → "급여"로)

---

## UI 구성

| 요소 | 코드 | 설명 |
|------|------|------|
| 수입/지출 칩 | `FilterChip` × 2 | `type` 선택 |
| 제목 | `OutlinedTextField` | `title` |
| 금액 | `OutlinedTextField` + `filter { isDigit() }` | 숫자만 |
| 카테고리 칩 | `forType(type).forEach { FilterChip }` | 타입별 목록 |
| 메모 | `OutlinedTextField(minLines = 2)` | `memo` |
| 저장 버튼 | `Button` | 저장/수정 |

### 금액 입력 제한

```kotlin
onValueChange = { amountText = it.filter { c -> c.isDigit() } }
```

숫자만 허용 (문자 제거).

### 저장 버튼

```kotlin
Button(onClick = {
    val amount = amountText.toLongOrNull() ?: return@Button
    viewModel.saveExpense(expenseId, title, amount, type, category, memo)
    navController.popBackStack()
}) {
    Text(if (expenseId == null) "저장" else "수정")
}
```

| 단계 | 동작 |
|------|------|
| `toLongOrNull()` | 금액 문자열 → 숫자 (실패 시 중단) |
| `saveExpense(expenseId, ...)` | id 유무로 등록/수정 분기 (ViewModel) |
| `popBackStack()` | 홈으로 복귀 |
| 버튼 글자 | 등록="저장", 수정="수정" |

---

## 등록 vs 수정 한눈에

| | 등록 | 수정 |
|---|------|------|
| `expenseId` | `null` | 항목 id |
| 진입 | FAB(+) | 목록 ✏ |
| 초기값 | 비어 있음 | 기존 값 로딩 |
| 저장 | `insert` | `update` |
| 버튼 | "저장" | "수정" |

---

## 다음 문서

→ [13-ui-CategoryChart.md](./13-ui-CategoryChart.md)
