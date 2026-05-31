# 10 · ui/ExpenseApp.kt

**파일:** `ui/ExpenseApp.kt`  
**역할:** **Navigation** — 홈/등록/수정 화면을 등록하고 ViewModel을 공유

---

## 전체 코드

```kotlin
@Composable
fun ExpenseApp(viewModel: ExpenseViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
    ) {
        composable("home") {
            HomeScreen(viewModel = viewModel, navController = navController)
        }
        composable("add") {
            AddEditScreen(expenseId = null, viewModel = viewModel, navController = navController)
        }
        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            AddEditScreen(expenseId = id, viewModel = viewModel, navController = navController)
        }
    }
}
```

---

## 핵심 포인트

### ViewModel 공유

```kotlin
fun ExpenseApp(viewModel: ExpenseViewModel = viewModel())
```

- `viewModel()`로 만든 **하나의 ViewModel**을 home/add/edit에 **모두 전달**
- → 세 화면이 **같은 데이터**를 봄 (등록하면 홈 목록 즉시 갱신)

### rememberNavController

화면 이동 관리자. `remember`로 재구성 시에도 유지.

### route 3개

| route | 화면 | 의미 |
|-------|------|------|
| `"home"` | HomeScreen | 시작 화면 (목록) |
| `"add"` | AddEditScreen(id=null) | 신규 등록 |
| `"edit/{id}"` | AddEditScreen(id=...) | 기존 수정 |

### edit/{id} — 인자 전달

```kotlin
route = "edit/{id}",
arguments = listOf(navArgument("id") { type = NavType.LongType }),
```

```kotlin
val id = backStackEntry.arguments?.getLong("id")
```

- `{id}` 자리에 항목 id가 들어옴 (`edit/5`)
- `NavType.LongType` → 숫자로 처리
- 같은 `AddEditScreen`을 **등록(id=null)**과 **수정(id 있음)** 둘 다에 재사용

---

## 이동 흐름

```
HomeScreen
  FAB(+)        → navigate("add")     → AddEditScreen(null)
  항목 수정(✏)   → navigate("edit/5")  → AddEditScreen(5)
AddEditScreen
  저장/수정      → popBackStack()      → HomeScreen 복귀
```

---

## 다음 문서

→ [11-ui-HomeScreen.md](./11-ui-HomeScreen.md)
