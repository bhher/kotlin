# 06 · data/AppDatabase.kt

**파일:** `data/AppDatabase.kt`  
**역할:** Room **DB 본체** — Entity + DAO를 묶고 `expenses.db` 파일을 싱글톤으로 생성

---

## 전체 코드

```kotlin
@Database(entities = [ExpenseEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expenses.db",
                ).build().also { instance = it }
            }
        }
    }
}
```

---

## @Database

| 속성 | 값 | 의미 |
|------|-----|------|
| `entities` | `[ExpenseEntity::class]` | 포함 테이블 |
| `version` | `1` | 스키마 버전 |
| `exportSchema` | `false` | 스키마 JSON 미출력 (학습용) |
| `expenseDao()` | DAO 진입점 | `db.expenseDao()` |

---

## 싱글톤 (getInstance)

| 요소 | 역할 |
|------|------|
| `@Volatile` | 여러 스레드에서 최신 값 보장 |
| `synchronized(this)` | 동시에 호출돼도 **한 번만** 생성 |
| `context.applicationContext` | 앱 수명 Context (누수 방지) |
| `"expenses.db"` | SQLite 파일 이름 |
| `also { instance = it }` | 만든 DB를 저장 → 재사용 |

---

## DB 파일 위치

```
/data/data/com.kotlinlearning.expenseroom/databases/expenses.db
```

- 앱 첫 실행 후 ViewModel이 DB를 열 때 생성
- Android Studio **Device File Explorer**로 확인
- 앱 삭제 시 함께 삭제

---

## 사용처

```kotlin
// ExpenseViewModel
private val repository = RoomExpenseRepository(
    AppDatabase.getInstance(application).expenseDao(),
)
```

ViewModel이 `getInstance(application)`으로 DB를 얻고, `expenseDao()`를 Repository에 넘깁니다.

---

## Room 3요소 정리

| 파일 | 역할 |
|------|------|
| `ExpenseEntity` | 테이블 구조 |
| `ExpenseDao` | SQL 함수 |
| **`AppDatabase`** | 둘을 묶고 DB 파일 생성 |

---

## 다음 문서

→ [07-data-RoomExpenseRepository.md](./07-data-RoomExpenseRepository.md)
