# 05 · data/ExpenseDao.kt

**파일:** `data/ExpenseDao.kt`  
**역할:** Room **DB 접근 인터페이스** — SQL을 함수로 선언 (KSP가 구현 생성)

---

## 전체 코드

```kotlin
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExpenseEntity?

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)
}
```

---

## 함수별 설명

| 함수 | 어노테이션 | 설명 |
|------|-----------|------|
| `observeAll()` | `@Query` | 전체 조회, **최신순**, `Flow` (자동 갱신) |
| `getById(id)` | `@Query` | id로 1건 조회 (수정 화면 로딩용) |
| `insert()` | `@Insert` | 추가, 생성된 `id` 반환 |
| `update()` | `@Update` | 수정 (id 기준) |
| `delete()` | `@Delete` | 삭제 |

### observeAll — Flow

```kotlin
@Query("SELECT * FROM expenses ORDER BY createdAt DESC")
fun observeAll(): Flow<List<ExpenseEntity>>
```

- `Flow` 반환 → DB가 바뀌면 **새 목록 자동 방출**
- `suspend` 아님 → **구독**만 (ViewModel이 `combine`으로 사용)

### getById — :id 바인딩

```kotlin
@Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
suspend fun getById(id: Long): ExpenseEntity?
```

- `:id` → 함수 인자 `id`를 SQL에 바인딩
- 없으면 `null` 반환 (`ExpenseEntity?`)

### insert / update / delete

- 모두 `suspend` → **코루틴 안에서만** 호출 (메인 스레드 보호)
- `@Insert`/`@Update`/`@Delete`는 SQL 없이 어노테이션만으로 동작

---

## 왜 인터페이스인데 동작하나?

`@Dao interface`는 구현이 없습니다. **KSP**(`ksp(room-compiler)`)가 빌드 시 `ExpenseDao_Impl` 같은 실제 SQL 실행 코드를 생성합니다.

```
ExpenseDao (선언) ──KSP──> ExpenseDao_Impl (자동 생성, 실제 SQL)
```

---

## 다음 문서

→ [06-data-AppDatabase.md](./06-data-AppDatabase.md)
