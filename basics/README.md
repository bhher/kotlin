# Kotlin 기초 문법 연습

Android 앱(`sample-apps`)에 들어가기 **전에** 터미널에서 바로 실행해 볼 수 있는 Kotlin 문법 예제입니다.

## 포함 주제 (9개)

| # | 파일 | 내용 |
|---|------|------|
| 01 | `Lesson01Variables.kt` | `val` / `var`, 타입, 문자열 템플릿 |
| 02 | `Lesson02Functions.kt` | 함수, 단일 표현식, 기본값, 이름 인자 |
| 03 | `Lesson03NullSafety.kt` | `?`, `?.`, `?:`, `let` |
| 04 | `Lesson04ControlFlow.kt` | `if`, `for`, `while`, `break` |
| 05 | `Lesson05Classes.kt` | class, `data class`, `copy` |
| 06 | `Lesson06When.kt` | `when`, 타입 분기 |
| 07 | `Lesson07Collections.kt` | `listOf`, `map`, `filter`, `groupBy` |
| 08 | `Lesson08Extensions.kt` | 확장 함수, `enum`, `sealed class` |
| 09 | `Lesson09Coroutines.kt` | `suspend`, `delay`, `runBlocking` |

## 실행 방법

### Android Studio / IntelliJ

1. **Open** → `kotlin/basics` 폴더 선택
2. Gradle Sync 완료 대기
3. `Main.kt` 열기 → **Run ▶**

### 터미널 (Gradle 설치된 경우)

```bash
cd kotlin/basics
gradle run              # 전체 9개 실행
gradle run --args="3"   # 03번(null 안전)만 실행
```

## 학습 순서

```
basics (이 폴더) → sample-apps/app-counter → ...
```

각 `LessonXX` 파일을 열어 **`📝 연습`** 주석 부분을 직접 수정해 보세요.

## 관련 문서

- [안드로이드-코틀린-가이드.md](../안드로이드-코틀린-가이드.md) — 7장 Kotlin 기초 문법
- [00-basics-Android-앱-넣기.md](../docs/00-basics-Android-앱-넣기.md) — Android 앱에 basics 넣기
- [sample-apps/README.md](../sample-apps/README.md) — Compose 앱 실습
