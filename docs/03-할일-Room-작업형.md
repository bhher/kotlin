# app-todo-room — 작업형 문제 4개

**모듈:** `sample-apps/app-todo-room`  
**선행:** [03-할일-목록.md](./03-할일-목록.md), [05-메모-Room.md](./05-메모-Room.md)  
**정답/완성 코드:** `app-todo-room` 모듈 (기본 기능). 아래 4문제는 **직접 확장**하는 연습입니다.

> Android Studio에서 **`d:\kotlin\sample-apps`** 루트를 연 뒤 Run configuration → **`app-todo-room`**

---

## 진행 순서

```
문제 1 (Room DB)  →  문제 2 (ViewModel)  →  문제 3 (Compose UI)  →  문제 4 (기능 확장)
```

| # | 주제 | 배우는 것 |
|---|------|-----------|
| 1 | Entity · DAO · Database | Room 3요소, KSP |
| 2 | ViewModel · Flow | `stateIn`, 코루틴, DB 구독 |
| 3 | 화면 연결 | `collectAsState`, UI ↔ ViewModel |
| 4 | 기능 추가 | `@Query`, UI 확장, Migration |

---

## 문제 1 — Room DB 레이어 만들기

### 목표

`app-todo`는 메모리(`mutableStateListOf`)에 저장합니다.  
**Room으로 바꾸기 위한 DB 3파일**을 직접 작성해 보세요.

### 문제

`data` 패키지에 아래를 구현하세요.

#### 1-1. `TodoEntity.kt`

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | `Long` | PK, `autoGenerate = true` |
| `title` | `String` | 할 일 제목 |
| `done` | `Boolean` | 완료 여부, 기본값 `false` |

- `@Entity(tableName = "todos")` 사용

#### 1-2. `TodoDao.kt`

| 함수 | 어노테이션 | 설명 |
|------|-----------|------|
| `observeAll()` | `@Query` | 전체 조회, `Flow<List<TodoEntity>>` |
| `insert()` | `@Insert` | `suspend`, 추가 |
| `update()` | `@Update` | `suspend`, 수정 (체크 토글용) |
| `delete()` | `@Delete` | `suspend`, 삭제 |

정렬: `ORDER BY id ASC` (또는 `id DESC`)

#### 1-3. `AppDatabase.kt`

- `@Database(entities = [TodoEntity::class], version = 1, ...)`
- `todoDao(): TodoDao`
- `getInstance(context)` **싱글톤**
- DB 파일 이름: **`"todos.db"`**

#### 1-4. `build.gradle.kts`

- `ksp` 플러그인
- `room-runtime`, `room-ktx`, `ksp(room-compiler)`

### 힌트

- 참고: `app-notes/data/` 폴더 구조
- KSP 생성 파일: `build/generated/ksp/` (직접 수정 X)

### 완료 기준

- [ ] Gradle Sync 성공 (KSP 오류 없음)
- [ ] `TodoEntity`, `TodoDao`, `AppDatabase` 컴파일됨
- [ ] (아직 UI 없어도 됨) DAO를 ViewModel에서 호출할 준비 완료

---

## 문제 2 — ViewModel + Flow 연결

### 목표

DB를 **직접 건드리지 않고** ViewModel을 통해 추가·수정·삭제합니다.  
목록은 **Flow → stateIn** 으로 UI에 넘깁니다.

### 문제

`TodoViewModel.kt`를 작성하세요.

#### 2-1. 클래스 구조

```kotlin
class TodoViewModel(application: Application) : AndroidViewModel(application)
```

- `AppDatabase.getInstance(application).todoDao()` 로 DAO 획득

#### 2-2. 목록 상태

```kotlin
val todos = dao.observeAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
```

**질문 (스스로 답해 보기):**

1. `observeAll()`이 `suspend`가 아닌 이유는?
2. `stateIn`의 `emptyList()`는 언제 보이나?

#### 2-3. 함수 3개

| 함수 | 동작 | 주의 |
|------|------|------|
| `addTodo(title: String)` | `trim` 후 빈 문자열이면 return | `viewModelScope.launch { dao.insert(...) }` |
| `toggleDone(todo: TodoEntity)` | `done` 반전 후 `update` | `todo.copy(done = !todo.done)` |
| `deleteTodo(todo: TodoEntity)` | `delete` | |

### 힌트

- `insert` 후 UI에서 `todos.add()` **하지 않음** → Flow가 자동 갱신
- 참고: `app-notes/NotesViewModel.kt`

### 완료 기준

- [ ] ViewModel만으로 add / toggle / delete 호출 가능
- [ ] `todos`가 `StateFlow`처럼 구독 가능
- [ ] `build.gradle.kts`에 `lifecycle-viewmodel-compose` 의존성 있음

---

## 문제 3 — Compose UI 연결

### 목표

`MainActivity.kt`에서 ViewModel과 화면을 연결합니다.  
**입력 상태**와 **DB 목록 상태**를 구분하세요.

### 문제

#### 3-1. `TodoScreen` 상태

```kotlin
@Composable
fun TodoScreen(viewModel: TodoViewModel = viewModel()) {
    val todos by viewModel.todos.collectAsState()
    var input by remember { mutableStateOf("") }
    // ...
}
```

| 변수 | 출처 | 용도 |
|------|------|------|
| `todos` | ViewModel (DB) | 목록 표시 |
| `input` | `remember` (화면 로컬) | 입력창 (저장 전) |

#### 3-2. 추가 버튼

```kotlin
viewModel.addTodo(input)
input = ""
```

#### 3-3. `LazyColumn`

```kotlin
items(todos, key = { it.id }) { item ->
    TodoRow(
        item = item,
        onToggle = { viewModel.toggleDone(item) },
        onDelete = { viewModel.deleteTodo(item) },
    )
}
```

#### 3-4. `TodoRow`

- `Checkbox` → 완료 시 `TextDecoration.LineThrough`
- `IconButton` + `Icons.Default.Delete` → 삭제  
  (의존성: `material-icons-extended`)

### 확인 문제

앱 실행 후:

1. 할 일 2개 추가
2. 하나 체크
3. **앱 완전 종료 후 재실행**
4. 목록이 **그대로**인가? → Room 저장 확인

### 완료 기준

- [ ] 추가 / 체크 / 삭제 UI 동작
- [ ] 앱 재시작 후 데이터 유지
- [ ] 빈 목록일 때 안내 문구 표시

---

## 문제 4 — 기능 확장 (도전)

### 목표

Room + ViewModel + UI 패턴을 이용해 **기능 2가지**를 추가하세요.

### 문제 A — 남은 할 일 개수 표시

1. ViewModel에 **미완료 개수** 노출  
   - 방법 1: `todos` Flow를 `map { list -> list.count { !it.done } }`  
   - 방법 2: UI에서 `todos.count { !it.done }` (간단)

2. 화면 제목 아래에 Text 추가:

   ```
   남은 할 일 3개
   ```

3. (선택) `TodoDao`에 미완료만 조회:

   ```kotlin
   @Query("SELECT * FROM todos WHERE done = 0 ORDER BY id ASC")
   fun observeIncomplete(): Flow<List<TodoEntity>>
   ```

### 문제 B — 완료된 항목 일괄 삭제

1. `TodoDao`에 추가:

   ```kotlin
   @Query("DELETE FROM todos WHERE done = 1")
   suspend fun deleteCompleted()
   ```

2. `TodoViewModel`에 `clearCompleted()` 함수

3. UI에 **「완료 항목 삭제」** `TextButton` 추가  
   - 완료 항목이 없으면 버튼 비활성화 (`enabled = todos.any { it.done }`)

### 보너스 (여유 있으면)

- `TodoEntity`에 `createdAt: Long` 추가 → DB `version = 2` + Migration
- `TodoRow`에 등록 날짜 `MM.dd` 표시
- 제목 검색 `OutlinedTextField` + DAO `LIKE` 쿼리

### 완료 기준

- [ ] **문제 A** — 남은 할 일 N개 표시
- [ ] **문제 B** — 완료 항목 일괄 삭제 동작
- [ ] (보너스) 검색 또는 `createdAt` 중 1개 이상

---

## 전체 흐름 복습

```
[추가]
  input → viewModel.addTodo() → dao.insert() → Flow → todos → LazyColumn

[체크]
  toggleDone() → dao.update(copy) → Flow → UI 취소선

[삭제]
  deleteTodo() → dao.delete() → Flow → 항목 사라짐

[문제 4-B]
  clearCompleted() → dao.deleteCompleted() → Flow → 완료 항목만 제거
```

---

## app-todo vs app-todo-room 비교표

| | app-todo | app-todo-room |
|---|----------|---------------|
| 저장 | `mutableStateListOf` | SQLite (Room) |
| 재시작 | 초기화 | **유지** |
| 목록 갱신 | `add` / `remove` 직접 | **Flow 자동** |
| 비동기 | 없음 | `suspend` + 코루틴 |
| ViewModel | 없음 | **TodoViewModel** |

---

## 자주 나는 오류

| 오류 | 원인 | 해결 |
|------|------|------|
| KSP / built-in Kotlin | AGP 9 + KSP 버전 | AGP 8.x 또는 KSP/Kotlin 버전 맞추기 |
| `Unresolved reference viewmodel` | 의존성 누락 | `lifecycle-viewmodel-compose` |
| Sync 후 Run 안 됨 | `app-todo-room`만 열음 | **`sample-apps` 루트** 열기 |
| 체크해도 DB 안 바뀜 | `update` 대신 insert | `@Update` + `copy` |

---

## 체크리스트 (4문제 모두)

- [ ] **1** — Entity / DAO / Database / KSP
- [ ] **2** — ViewModel + Flow + stateIn
- [ ] **3** — collectAsState + LazyColumn + 재시작 유지
- [ ] **4** — 남은 개수 + 완료 일괄 삭제

정답 참고는 `app-todo-room` 소스와 [05-메모-전체-설명.md](./05-메모-전체-설명.md)를 함께 보세요.
