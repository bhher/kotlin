# Kotlin 샘플 앱 모음 (초급 → 중급)

Android Studio에서 **`sample-apps`** 폴더를 프로젝트로 열면 12개의 독립 앱 모듈을 한 번에 실습할 수 있습니다.

## 열기 & 실행

1. Android Studio → **Open** → `e:\Kotlin\sample-apps` 선택
2. Gradle Sync 완료 대기
3. 상단 **Run configuration**에서 실행할 모듈 선택:
   - `app-res-demo` — 00 res 폴더 연습
   - `app-counter` — 01 카운터
   - `app-tip` — 02 팁 계산기
   - `app-todo` — 03 할 일
   - `app-todo-room` — 03 할 일 (Room DB)
   - `app-quiz` — 04 Kotlin 퀴즈
   - `app-notes` — 05 메모 (Room)
   - `app-timer` — 06 스톱워치
   - `app-nav` — 07 화면 이동
   - `app-bmi` — 08 BMI 계산
   - `app-expense` — 가계부 (메모리)
   - `app-expense-room` — 가계부 (Room DB)
4. 에뮬레이터 또는 실기기에서 **Run ▶**

> `local.properties`는 Studio가 SDK 경로를 자동 생성합니다. 없으면 Sync 시 만들어집니다.

## ⚠️ Sync / Run 오류

### `Task 'prepareKotlinBuildScriptModel' not found in project ':app-quiz'`

**원인:** `app-quiz` **폴더만** 열었을 때 발생합니다. 이 모듈은 **단독 프로젝트가 아닙니다.**

**해결:**

1. **File → Close Project**
2. **Open** → **`d:\kotlin\sample-apps`** (루트 폴더) 선택
3. Gradle Sync 완료 후 Run configuration → **app-quiz** → **Run ▶**

```
❌ d:\kotlin\sample-apps\app-quiz   ← 이렇게 열면 안 됨
✅ d:\kotlin\sample-apps           ← 이렇게 열기
```

## 앱 목록

| 순서 | 모듈 | 난이도 | 학습 포인트 |
|------|------|--------|-------------|
| 00 | app-res-demo | 초급 | `stringResource`, `colorResource`, `painterResource` |
| 01 | app-counter | 초급 | Compose, `remember`, 상태 |
| 02 | app-tip | 초급 | 입력, Slider, 계산 |
| 03 | app-todo | 초중급 | 리스트, `LazyColumn`, data class |
| 03 | app-todo-room | 초중급 | app-todo + Room, ViewModel, Flow |
| 04 | app-quiz | 중급 | ViewModel, StateFlow |
| 05 | app-notes | 중급 | Room, DAO, Flow, ViewModel |
| 06 | app-timer | 초중급 | `LaunchedEffect`, `delay`, 코루틴 |
| 07 | app-nav | 중급 | Navigation Compose, `NavHost` |
| 08 | app-bmi | 초중급 | 입력 검증, `when`, `data class` |
| — | app-expense | 중급 | MVVM, Navigation, Compose 막대 차트 (메모리) |
| — | app-expense-room | 중급 | MVVM, Room, Flow, Navigation, Compose 막대 차트 |

## 설명 문서

각 앱 상세 설명은 [`../docs/`](../docs/) 폴더를 참고하세요.

- [docs/README.md](../docs/README.md) — 전체 로드맵
- [05-메모-전체-설명.md](../docs/05-메모-전체-설명.md) — **app-notes** 코드·흐름 상세
- [04-퀴즈-전체-설명.md](../docs/04-퀴즈-전체-설명.md) — **app-quiz** 코드·흐름 상세
- [06-스톱워치-전체-설명.md](../docs/06-스톱워치-전체-설명.md) — **app-timer** 코드·흐름 상세
- [07-화면-이동-전체-설명.md](../docs/07-화면-이동-전체-설명.md) — **app-nav** 코드·흐름 상세
- [08-BMI-계산기-전체-설명.md](../docs/08-BMI-계산기-전체-설명.md) — **app-bmi** 코드·흐름 상세
- [03-할일-Room-작업형.md](../docs/03-할일-Room-작업형.md) — **app-todo-room** 작업형 문제 4개
- [가계부-CategoryChart-설명.md](../docs/가계부-CategoryChart-설명.md) — **app-expense** 차트 설명
- [가계부-HomeScreen-설명.md](../docs/가계부-HomeScreen-설명.md) — **app-expense** 메인 화면 설명

## 기술 스택

- Kotlin 2.0 + Jetpack Compose + Material3
- minSdk 24 / compileSdk 35
- Room 2.6 (app-notes, app-todo-room, app-expense-room)
- 차트: 순수 Compose 막대 그래프 (app-expense, app-expense-room) — 외부 라이브러리 없음
