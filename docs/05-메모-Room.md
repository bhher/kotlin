# 05 — 메모장 (Room, 중급)

**모듈:** `sample-apps/app-notes`  
**목표:** **Room** 로컬 DB로 메모를 저장·조회·삭제하고, **Flow**로 UI를 자동 갱신합니다.

> 코드·흐름 **전체 설명** → [05-메모-전체-설명.md](./05-메모-전체-설명.md)

---

## 앱 소개

제목·내용을 입력해 저장하면 SQLite DB에 기록됩니다. 앱을 종료했다 다시 켜도 목록이 유지됩니다.

---

## 레이어 구조

```
MainActivity (Compose UI)
      ↓ collectAsState
NotesViewModel
      ↓ stateIn / launch
NoteDao ← Room
      ↓
SQLite (notes.db)
```

---

## 핵심 코드

### Entity (테이블 1행 = 객체 1개)

```kotlin
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
)
```

### DAO (DB 접근 인터페이스)

```kotlin
@Query("SELECT * FROM notes ORDER BY createdAt DESC")
fun observeAll(): Flow<List<NoteEntity>>

@Insert
suspend fun insert(note: NoteEntity): Long
```

- `Flow` 반환 → DB 변경 시 새 목록이 방출됨
- `suspend` → 코루틴 안에서만 호출

### Database

```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "notes.db").build()
```

싱글톤으로 한 인스턴스만 씁니다.

### ViewModel

```kotlin
val notes = dao.observeAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

fun addNote(title: String, body: String) {
    viewModelScope.launch {
        dao.insert(NoteEntity(...))
    }
}
```

| API | 역할 |
|-----|------|
| `viewModelScope.launch` | ViewModel 생명주기에 맞는 코루틴 |
| `stateIn` | Flow → StateFlow (Compose 구독용) |

### KSP

`build.gradle.kts`의 `ksp(libs.androidx.room.compiler)`가 컴파일 시 DAO 구현체를 생성합니다.

---

## 03 할 일과 비교

| | 03 할 일 | 05 메모 |
|---|---------|---------|
| 저장 | 메모리 (`mutableStateListOf`) | SQLite (Room) |
| 앱 재시작 | 초기화 | 유지 |
| 비동기 | 없음 | `suspend` + 코루틴 |

---

## 배운 것 정리

- [x] Room Entity / DAO / Database
- [x] `Flow` + `stateIn` + `collectAsState`
- [x] `AndroidViewModel` + `viewModelScope`
- [x] KSP Room 컴파일러

---

## 도전 과제

1. **검색** — 제목/내용 `LIKE` 쿼리 + 검색창
2. **수정** — 항목 탭 시 편집 후 `UPDATE`
3. **Repository** — `NoteRepository` 클래스로 DAO 감싸기 (테스트·구조 분리)

---

## 이후 학습 방향

- **Navigation Compose** — 여러 화면
- **Retrofit** — REST API
- **Hilt** — 의존성 주입
- **DataStore** — 설정값 저장

기초 설치·문법은 [안드로이드-코틀린-가이드.md](../안드로이드-코틀린-가이드.md)를 참고하세요.
