# Android 앱에 basics(기초 문법 연습) 넣기

**대상:** Empty Compose Activity로 만든 Android 프로젝트 (예: `MyApplication001`, `MyApplication003`)  
**원본:** `d:\kotlin\basics` (Kotlin JVM 프로젝트)  
**목표:** 앱 화면에서 버튼으로 문법 예제를 실행하고 결과를 확인합니다.

---

## 목차

1. [전체 순서](#1-전체-순서)
2. [사전 준비](#2-사전-준비)
3. [1단계 — basics 패키지 만들기](#3-1단계--basics-패키지-만들기)
4. [2단계 — Lesson 파일 복사](#4-2단계--lesson-파일-복사)
5. [3단계 — Android 전용 파일 추가](#5-3단계--android-전용-파일-추가)
6. [4단계 — MainActivity 연결](#6-4단계--mainactivity-연결)
7. [5단계 — Gradle 의존성 추가](#7-5단계--gradle-의존성-추가)
8. [6단계 — 빌드 & 실행](#8-6단계--빌드--실행)
9. [폴더 구조 (완성 후)](#9-폴더-구조-완성-후)
10. [주의사항](#10-주의사항)
11. [참고 예제](#11-참고-예제)

---

## 1. 전체 순서

```
Empty Compose Activity 프로젝트 생성
         ↓
basics 패키지 폴더 생성
         ↓
kotlin/basics 에서 Lesson 파일 복사 (패키지명 변경)
         ↓
LessonRegistry.kt 추가 (println → 화면 출력)
         ↓
BasicsScreen.kt 추가 (Compose UI)
         ↓
MainActivity에서 BasicsScreen 표시
         ↓
coroutines 의존성 추가 (Lesson09용)
         ↓
Run ▶ 실행
```

---

## 2. 사전 준비

| 항목 | 내용 |
|------|------|
| 프로젝트 | **Empty Compose Activity** 템플릿 |
| 원본 코드 | `d:\kotlin\basics\src\main\kotlin\com\kotlinlearning\basics\` |
| JDK | **17** (Android Studio 번들 JDK 권장) |
| 실행 | **Android Studio**에서 Run ▶ (Cursor 터미널 Gradle은 JDK 설정 문제 가능) |

---

## 3. 1단계 — basics 패키지 만들기

Android Studio **Project** 창에서:

```
app/src/main/java/com/example/앱패키지명/
```

우클릭 → **New → Package** → 이름: `basics`

예 (`MyApplication001`):

```
app/src/main/java/com/example/myapplication001/basics/
```

---

## 4. 2단계 — Lesson 파일 복사

`d:\kotlin\basics` 에서 아래 파일을 **basics 패키지**로 복사합니다.

| 복사할 파일 | 역할 |
|-------------|------|
| `Lesson.kt` | `Lesson` 인터페이스, `section()`, `demo()` |
| `Lesson01Variables.kt` | val / var |
| `Lesson02Functions.kt` | 함수 |
| `Lesson03NullSafety.kt` | null 안전 |
| `Lesson04ControlFlow.kt` | if / for / while |
| `Lesson05Classes.kt` | class / data class |
| `Lesson06When.kt` | when |
| `Lesson07Collections.kt` | list, map, filter |
| `Lesson08Extensions.kt` | 확장함수, enum, sealed class |
| `Lesson09Coroutines.kt` | 코루틴 |

### 패키지명 변경 (필수)

복사 후 **첫 줄 package** 를 앱 패키지에 맞게 수정합니다.

```kotlin
// 변경 전 (원본)
package com.kotlinlearning.basics

// 변경 후 (MyApplication001 예시)
package com.example.myapplication001.basics
```

> Android Studio: 파일 열기 → package 줄 수정 → Alt+Enter → **Move to package** 로 폴더도 맞출 수 있습니다.

---

## 5. 3단계 — Android 전용 파일 추가

JVM용 `Main.kt`는 Android 앱에서 쓰지 않습니다. 대신 아래 **2개 파일**을 새로 만듭니다.

### 5.1 LessonRegistry.kt

역할: Lesson 목록 관리 + `println` 결과를 **문자열로 캡처** (화면에 표시하기 위함)

```kotlin
package com.example.myapplication001.basics

import java.io.ByteArrayOutputStream
import java.io.PrintStream

object LessonRegistry {
    val all: List<Lesson> = listOf(
        Lesson01Variables,
        Lesson02Functions,
        Lesson03NullSafety,
        Lesson04ControlFlow,
        Lesson05Classes,
        Lesson06When,
        Lesson07Collections,
        Lesson08Extensions,
        Lesson09Coroutines,
    )

    fun runLesson(lesson: Lesson): String = captureOutput { lesson.run() }
    fun runAll(): String = captureOutput { all.forEach { it.run() } }

    private fun captureOutput(block: () -> Unit): String {
        val buffer = ByteArrayOutputStream()
        val printStream = PrintStream(buffer, true, Charsets.UTF_8.name())
        val originalOut = System.out
        System.setOut(printStream)
        try {
            block()
        } finally {
            System.setOut(originalOut)
            printStream.close()
        }
        return buffer.toString(Charsets.UTF_8.name())
    }
}
```

### 5.2 BasicsScreen.kt

역할: Compose UI — 주제 버튼 + 실행 결과 표시

핵심 동작:

- **LazyColumn**에 01~09 버튼
- **전체 실행** 버튼
- 버튼 클릭 → `Dispatchers.Default`에서 Lesson 실행 → 하단 **Card**에 결과 출력

> 전체 코드는 [MyApplication001 예제](#11-참고-예제)의 `BasicsScreen.kt` 참고

---

## 6. 4단계 — MainActivity 연결

기존 `Greeting("Android")` 대신 **BasicsScreen** 을 표시합니다.

```kotlin
import com.example.myapplication001.basics.BasicsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplication001Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BasicsScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
            }
        }
    }
}
```

---

## 7. 5단계 — Gradle 의존성 추가

`Lesson09Coroutines.kt` 는 **kotlinx-coroutines** 가 필요합니다.

### gradle/libs.versions.toml

```toml
[versions]
coroutines = "1.9.0"

[libraries]
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
```

### app/build.gradle.kts

```kotlin
dependencies {
    // ... 기존 의존성
    implementation(libs.kotlinx.coroutines.android)
}
```

**Sync Project with Gradle Files** 실행

---

## 8. 6단계 — 빌드 & 실행

1. Android Studio → **File → Sync Project with Gradle Files**
2. Run configuration: **app** 선택
3. 에뮬레이터 선택
4. **Run ▶** (Shift + F10)

### 사용법

1. 앱 실행
2. **01. 변수** ~ **09. 코루틴** 버튼 클릭
3. 화면 하단에 실행 결과 표시
4. `LessonXX.kt` 코드 수정 → 다시 Run → 결과 비교

---

## 9. 폴더 구조 (완성 후)

```
app/src/main/java/com/example/myapplication001/
├── MainActivity.kt
├── ui/theme/...
└── basics/
    ├── Lesson.kt
    ├── LessonRegistry.kt
    ├── BasicsScreen.kt
    ├── Lesson01Variables.kt
    ├── Lesson02Functions.kt
    ├── Lesson03NullSafety.kt
    ├── Lesson04ControlFlow.kt
    ├── Lesson05Classes.kt
    ├── Lesson06When.kt
    ├── Lesson07Collections.kt
    ├── Lesson08Extensions.kt
    └── Lesson09Coroutines.kt
```

---

## 10. 주의사항

### 문자열 템플릿 + 한글

변수 바로 뒤에 한글이 붙으면 Kotlin이 변수명으로 인식합니다.

```kotlin
// ❌ 오류
println("$maxLevel까지")
println("$score점")

// ✅ 올바름
println("${maxLevel}까지")
println("${score}점")
```

### JVM basics vs Android 앱

| 구분 | `kotlin/basics` | Android 앱 |
|------|-------------------|------------|
| 실행 | `Main.kt` → Run | `MainActivity` → Run ▶ |
| 결과 | Run 창 (콘솔) | 앱 화면 Card |
| Main.kt | 있음 | **없음** (LessonRegistry + BasicsScreen) |

### JDK / jlink 오류

Cursor에서 Gradle 빌드 시 `jlink.exe does not exist` 가 나오면:

- **Android Studio**에서 Run ▶ 사용
- JDK **17** 설정 (Cursor JRE 아님)

---

## 11. 참고 예제

이미 반영된 프로젝트:

| 항목 | 경로 |
|------|------|
| Android 앱 | `D:\flutter-work\MyApplication001` |
| 원본 JVM | `d:\kotlin\basics` |
| 앱 내 README | `MyApplication001/기초문법-연습.md` |

---

## 학습 순서

```
kotlin/basics (JVM, 콘솔)  또는  MyApplication001 (앱, 화면)
         ↓
sample-apps/app-counter (Compose 상태)
         ↓
docs/00-Compose-기본템플릿.md
```

---

## 관련 문서

- [basics/README.md](../basics/README.md) — JVM 프로젝트 만들기
- [00-Compose-기본템플릿.md](./00-Compose-기본템플릿.md) — Empty Activity 구조
- [01-카운터.md](./01-카운터.md) — 다음 단계 Compose 실습
