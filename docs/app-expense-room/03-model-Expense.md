# 03 · model/Expense.kt

**파일:** `model/Expense.kt`  
**역할:** 앱 안에서 쓰는 **도메인 모델**(화면·로직용 데이터) + 타입/카테고리 상수

> DB 전용 클래스(`ExpenseEntity`)와 **구분**됩니다. UI·ViewModel은 이 `Expense`를 사용합니다.

---

## Expense — 가계부 한 건

```kotlin
data class Expense(
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: String,
    val category: String,
    val memo: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
```

| 필드 | 타입 | 의미 |
|------|------|------|
| `id` | `Long` | 고유 번호 (0 = 아직 미저장) |
| `title` | `String` | 제목 |
| `amount` | `Long` | 금액 (원) |
| `type` | `String` | `"income"` / `"expense"` |
| `category` | `String` | 카테고리 |
| `memo` | `String` | 메모 |
| `createdAt` | `Long` | 등록 시각 (밀리초) |

---

## ExpenseType — 수입/지출 구분

```kotlin
object ExpenseType {
    const val INCOME = "income"
    const val EXPENSE = "expense"

    fun label(type: String): String = when (type) {
        INCOME -> "수입"
        else -> "지출"
    }
}
```

| 멤버 | 의미 |
|------|------|
| `INCOME` / `EXPENSE` | 문자열 상수 (오타 방지) |
| `label(type)` | 화면 표시용 한글 ("수입"/"지출") |

문자열을 직접 `"income"` 쓰지 않고 **상수**로 두어 실수를 줄입니다.

---

## ExpenseCategories — 카테고리 목록

```kotlin
object ExpenseCategories {
    val income = listOf("급여", "부수입", "기타")
    val expense = listOf("식비", "교통", "쇼핑", "주거", "기타")

    fun forType(type: String): List<String> =
        if (type == ExpenseType.INCOME) income else expense
}
```

| 함수 | 동작 |
|------|------|
| `forType("income")` | 수입 카테고리 목록 |
| `forType("expense")` | 지출 카테고리 목록 |

`AddEditScreen`에서 **수입/지출 전환 시** 카테고리 칩 목록을 바꾸는 데 사용합니다.

---

## 왜 Entity와 따로?

| | `Expense` (이 파일) | `ExpenseEntity` (DB) |
|---|---------------------|----------------------|
| 용도 | UI·ViewModel·로직 | Room 테이블 |
| 의존성 | 없음 (순수 Kotlin) | Room 어노테이션 |
| 변환 | ← `toExpense()` | `toEntity()` → |

이렇게 나누면 **DB 구조가 바뀌어도 UI 모델은 그대로** 둘 수 있습니다 (계층 분리). 변환은 [04-data-ExpenseEntity.md](./04-data-ExpenseEntity.md) 참고.

---

## 다음 문서

→ [04-data-ExpenseEntity.md](./04-data-ExpenseEntity.md)
