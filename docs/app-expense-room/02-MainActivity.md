# 02 · MainActivity.kt

**파일:** `MainActivity.kt`  
**역할:** 앱 **진입점** — Compose 시작 + `ExpenseApp()` 호출

---

## 전체 코드

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ExpenseApp()
            }
        }
    }
}
```

---

## 줄별 설명

| 코드 | 의미 |
|------|------|
| `ComponentActivity` | Compose용 Activity |
| `onCreate()` | 앱 시작 시 자동 호출 |
| `enableEdgeToEdge()` | 상태바·내비게이션 바까지 화면 확장 |
| `setContent { }` | XML 대신 **Compose UI** 시작 |
| `MaterialTheme` | Material3 디자인 적용 |
| `ExpenseApp()` | **Navigation 구조** 시작 (홈/등록/수정 화면) |

---

## 흐름

```
앱 실행
  → MainActivity.onCreate
  → setContent
  → ExpenseApp()  (NavHost)
  → HomeScreen 표시
```

`MainActivity`는 화면을 직접 그리지 않고 **`ExpenseApp()` 하나만** 호출합니다.  
실제 화면 구성과 이동은 [10-ui-ExpenseApp.md](./10-ui-ExpenseApp.md)에서 담당합니다.

---

## 다음 문서

→ [03-model-Expense.md](./03-model-Expense.md)
