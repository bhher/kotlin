# 08 · util/ExpenseUtils.kt

**파일:** `util/ExpenseUtils.kt`  
**역할:** 월 필터·검색·금액 포맷 등 **공용 헬퍼 함수** 모음

---

## 전체 코드

```kotlin
fun matchesMonth(expense: Expense, year: Int, month: Int): Boolean {
    val cal = Calendar.getInstance().apply { timeInMillis = expense.createdAt }
    return cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) + 1 == month
}

fun matchesSearch(expense: Expense, query: String): Boolean {
    if (query.isBlank()) return true
    val q = query.trim().lowercase()
    return expense.title.lowercase().contains(q) ||
        expense.memo.lowercase().contains(q) ||
        expense.category.lowercase().contains(q)
}

fun formatAmount(amount: Long): String = "%,d원".format(amount)

fun monthLabel(year: Int, month: Int): String = "${year}년 ${month}월"
```

---

## 함수별 설명

### matchesMonth — 월 필터

```kotlin
matchesMonth(expense, 2026, 5)  // 이 expense가 2026년 5월인가?
```

| 부분 | 의미 |
|------|------|
| `Calendar ... timeInMillis = createdAt` | 밀리초 → 날짜 |
| `Calendar.MONTH + 1` | Calendar의 월은 0부터라 +1 |
| 반환 | 연·월이 모두 같으면 `true` |

ViewModel이 **이번 달 항목만** 거를 때 사용.

### matchesSearch — 검색

```kotlin
matchesSearch(expense, "식")  // 제목/메모/카테고리에 "식" 포함?
```

| 단계 | 설명 |
|------|------|
| `query.isBlank()` | 검색어 없으면 **전부 통과**(true) |
| `lowercase()` | 대소문자 무시 |
| `contains(q)` | 제목·메모·카테고리 중 하나라도 포함 |

### formatAmount — 금액 포맷

```kotlin
formatAmount(1234000)  // "1,234,000원"
```

`%,d` → 천 단위 콤마.

### monthLabel — 월 라벨

```kotlin
monthLabel(2026, 5)  // "2026년 5월"
```

---

## 사용처

| 함수 | 쓰는 곳 |
|------|---------|
| `matchesMonth`, `matchesSearch` | `ExpenseViewModel` (필터링) |
| `formatAmount` | `HomeScreen`, `CategoryChart` |
| `monthLabel` | `HomeScreen` (월 표시) |

순수 함수라 **테스트하기 쉽고 재사용** 가능합니다.

---

## 다음 문서

→ [09-viewmodel-ExpenseViewModel.md](./09-viewmodel-ExpenseViewModel.md)
