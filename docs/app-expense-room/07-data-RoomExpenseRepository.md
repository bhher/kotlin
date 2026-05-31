# 07 · data/RoomExpenseRepository.kt

**파일:** `data/RoomExpenseRepository.kt`  
**역할:** DAO를 감싸 **모델(`Expense`) ↔ Entity 변환**을 담당하는 중간 계층

> ViewModel은 DAO나 Entity를 직접 모릅니다. **Repository**를 통해서만 `Expense`로 주고받습니다.

---

## 전체 코드

```kotlin
class RoomExpenseRepository(
    private val dao: ExpenseDao,
) {
    fun observeAll(): Flow<List<Expense>> =
        dao.observeAll().map { entities -> entities.map { it.toExpense() } }

    suspend fun getById(id: Long): Expense? =
        dao.getById(id)?.toExpense()

    suspend fun insert(expense: Expense): Long =
        dao.insert(expense.toEntity())

    suspend fun update(expense: Expense) {
        dao.update(expense.toEntity())
    }

    suspend fun delete(expense: Expense) {
        dao.delete(expense.toEntity())
    }
}
```

---

## 함수별 설명

| 함수 | 동작 | 변환 |
|------|------|------|
| `observeAll()` | DB Flow 구독 | Entity 목록 → `Expense` 목록 |
| `getById(id)` | 1건 조회 | Entity → `Expense` |
| `insert(expense)` | 추가 | `Expense` → Entity |
| `update(expense)` | 수정 | `Expense` → Entity |
| `delete(expense)` | 삭제 | `Expense` → Entity |

### observeAll — Flow.map

```kotlin
dao.observeAll()                       // Flow<List<ExpenseEntity>>
   .map { entities ->
       entities.map { it.toExpense() } // Flow<List<Expense>>
   }
```

- 바깥 `.map` : **Flow** 변환 (방출될 때마다)
- 안쪽 `.map` : **List** 변환 (각 Entity → Expense)

---

## 왜 Repository를 두나?

```
ViewModel ──Expense──> Repository ──Entity──> DAO ──> Room
```

| 장점 | 설명 |
|------|------|
| 계층 분리 | ViewModel이 Room을 몰라도 됨 |
| 교체 용이 | 메모리 ↔ Room ↔ 네트워크로 바꾸기 쉬움 |
| 변환 집중 | Entity↔모델 변환이 **한 곳**에 |

실제로 `app-expense`(메모리)는 `InMemoryExpenseRepository`만 다르고, **ViewModel 이상은 거의 동일**합니다.

---

## 다음 문서

→ [08-util-ExpenseUtils.md](./08-util-ExpenseUtils.md)
