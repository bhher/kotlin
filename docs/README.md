# 샘플 앱 학습 가이드

`sample-apps` 프로젝트의 5개 앱을 **난이도 순**으로 진행하는 것을 권장합니다.

## 학습 로드맵

```
[입문] 00 Compose 기본 / res 연습 / basics → Android
         ↓
[초급] 01 카운터 → 02 팁 계산기
         ↓
[초중급] 03 할 일 목록
         ↓
[중급] 04 Kotlin 퀴즈 → 05 메모 (Room)
         ↓
[추가] 06 스톱워치 → 07 화면 이동 → 08 BMI 계산
```

## 문서 목록

| 순서 | 문서 | 핵심 키워드 |
|------|------|-------------|
| 00 | [00-Compose-기본템플릿.md](./00-Compose-기본템플릿.md) | MainActivity, Manifest, res, `@Composable` |
| 00 | [00-res-폴더-연습.md](./00-res-폴더-연습.md) | `stringResource`, `colorResource`, drawable |
| 00 | [00-basics-Android-앱-넣기.md](./00-basics-Android-앱-넣기.md) | basics 패키지, BasicsScreen, LessonRegistry |
| 01 | [01-카운터.md](./01-카운터.md) | `@Composable`, `remember`, `mutableIntStateOf` |
| — | [용어-정리-예제1-2-3.md](./용어-정리-예제1-2-3.md) | 예제 1~3 Kotlin/Compose 용어 사전 |
| 02 | [02-팁-계산기.md](./02-팁-계산기.md) | `OutlinedTextField`, `Slider`, 파생 상태 |
| 03 | [03-할일-목록.md](./03-할일-목록.md) | `LazyColumn`, `data class`, 리스트 CRUD |
| 03 | [03-할일-Room-작업형.md](./03-할일-Room-작업형.md) | app-todo-room 작업형 문제 4개 |
| 04 | [04-퀴즈.md](./04-퀴즈.md) | `ViewModel`, `StateFlow`, `collectAsState` |
| 04 | [04-퀴즈-전체-설명.md](./04-퀴즈-전체-설명.md) | app-quiz 코드·흐름 상세 |
| 05 | [05-메모-Room.md](./05-메모-Room.md) | Room, DAO, `Flow`, `viewModelScope` |
| 05 | [05-메모-전체-설명.md](./05-메모-전체-설명.md) | app-notes 코드·흐름 상세 |
| 06 | [06-스톱워치.md](./06-스톱워치.md) | `LaunchedEffect`, `delay` |
| 06 | [06-스톱워치-전체-설명.md](./06-스톱워치-전체-설명.md) | app-timer 코드·흐름 상세 |
| 07 | [07-화면-이동.md](./07-화면-이동.md) | Navigation Compose, `NavHost` |
| 07 | [07-화면-이동-전체-설명.md](./07-화면-이동-전체-설명.md) | app-nav 코드·흐름 상세 |
| 08 | [08-BMI-계산기.md](./08-BMI-계산기.md) | 입력 검증, `when`, `data class` |
| 08 | [08-BMI-계산기-전체-설명.md](./08-BMI-계산기-전체-설명.md) | app-bmi 코드·흐름 상세 |

## 가계부 앱 (심화)

- [app-expense-room/](./app-expense-room/README.md) — **app-expense-room** 파일별 설명 13개 (Room + MVVM + Navigation + 차트)
- [가계부-HomeScreen-설명.md](./가계부-HomeScreen-설명.md) — 메인 화면
- [가계부-CategoryChart-설명.md](./가계부-CategoryChart-설명.md) — 차트

## 사전 준비

- [안드로이드-코틀린-가이드.md](../안드로이드-코틀린-가이드.md) — 환경 설치 및 Kotlin 기초

## 실습 팁

1. **실행 → 코드 읽기 → 작은 수정** 순으로 반복하세요.
2. 각 문서 끝의 **도전 과제**를 직접 구현해 보세요.
3. 한 모듈을 이해하면 다음 모듈의 `MainActivity.kt`부터 읽으면 흐름이 이어집니다.
