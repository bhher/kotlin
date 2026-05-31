# 04 · data/ExpenseEntity.kt

**파일:** `data/ExpenseEntity.kt`  
**역할:** Room **테이블** 정의 + `Expense`(모델) ↔ `ExpenseEntity`(DB) 변환 함수

---

## ExpenseEntity — DB 테이블

```kotlin
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: String,
    val category: String,
    val memo: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
```

| 요소 | 의미 |
|------|------|
| `@Entity(tableName = "expenses")` | SQLite 테이블 `expenses` |
| `@PrimaryKey(autoGenerate = true)` | `id` 자동 증가 |
| 나머지 필드 | 각각 테이블 컬럼 |

필드 구성은 `Expense` 모델과 **동일**합니다. 차이는 **Room 어노테이션**이 붙는다는 점뿐입니다.

---

## 변환 함수 (Entity ↔ 모델)

### Entity → 모델

```kotlin
fun ExpenseEntity.toExpense(): Expense = Expense(
    id = id, title = title, amount = amount,
    type = type, category = category, memo = memo, createdAt = createdAt,
)
```

DB에서 읽은 `ExpenseEntity`를 UI에서 쓰는 `Expense`로 변환.

### 모델 → Entity

```kotlin
fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id, title = title, amount = amount,
    type = type, category = category, memo = memo, createdAt = createdAt,
)
```

저장할 `Expense`를 DB용 `ExpenseEntity`로 변환.

---

## 왜 변환이 필요한가?

```
[UI/ViewModel]  Expense  ──toEntity()──>  ExpenseEntity  ──> Room 저장
[UI/ViewModel]  Expense  <──toExpense()── ExpenseEntity  <── Room 조회
```

- **UI 계층**은 Room을 몰라도 됨 (`Expense`만 사용)
- **DB 구조 변경**이 UI에 바로 영향을 주지 않음
- 변환은 **Repository**에서 일어남 → [07-data-RoomExpenseRepository.md](./07-data-RoomExpenseRepository.md)

> 확장 함수(`fun ExpenseEntity.toExpense()`)는 클래스 밖에서 메서드처럼 호출할 수 있게 해 줍니다: `entity.toExpense()`.

---

## 다음 문서

→ [05-data-ExpenseDao.md](./05-data-ExpenseDao.md)
