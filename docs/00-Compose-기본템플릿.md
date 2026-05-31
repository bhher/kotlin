# Compose 기본 템플릿 · AndroidManifest · res 폴더 가이드

**대상:** Empty Compose Activity로 만든 새 프로젝트 (예: `MyApplication003`)  
**목표:** 기본 템플릿 코드, `AndroidManifest.xml`, `res` 폴더 역할을 이해합니다.

---

## 목차

1. [MainActivity (Compose 기본 템플릿)](#1-mainactivity-compose-기본-템플릿)
2. [AndroidManifest.xml](#2-androidmanifestxml)
3. [res 폴더](#3-res-폴더)
4. [Compose 학습 순서](#4-compose-학습-순서)

---

## 1. MainActivity (Compose 기본 템플릿)

아래 코드는 **Jetpack Compose 기본 템플릿**입니다. 실행하면 화면에 **"Hello Android!"** 가 표시됩니다.

```kotlin
package com.example.myapplication003

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication003.ui.theme.MyApplication003Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplication003Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplication003Theme {
        Greeting("Android")
    }
}
```

### 1.1 MainActivity

앱이 시작될 때 **가장 먼저 실행되는 화면(Activity)** 입니다.

```kotlin
class MainActivity : ComponentActivity()
```

`onCreate()` 안에서 UI를 설정합니다.

### 1.2 setContent { }

XML(`activity_main.xml`) 대신 **Compose UI를 그리는 부분**입니다.

```kotlin
setContent {
    // Compose UI 트리
}
```

### 1.3 MyApplication003Theme

앱의 **테마(색상, 글꼴 등)** 를 적용합니다. 쉽게 말하면 앱 전체 **디자인 스타일**입니다.

```kotlin
MyApplication003Theme {
    // 이 블록 안의 UI는 테마를 따름
}
```

### 1.4 Scaffold

Compose에서 **기본 화면 구조**를 만드는 레이아웃입니다.

```kotlin
Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
    // 콘텐츠
}
```

보통 여기 안에 다음을 넣습니다.

- 상단바 (TopAppBar)
- 하단바 (BottomBar)
- Floating 버튼 (FAB)

현재 템플릿은 **빈 Scaffold** 상태입니다.

### 1.5 Greeting()

실제로 **텍스트를 출력**하는 Composable 함수입니다.

```kotlin
Greeting(name = "Android")
```

`name = "Android"` 값이 전달되고, 아래 코드가 실행됩니다.

```kotlin
Text(text = "Hello $name!")
```

**결과:** `Hello Android!`

### 1.6 @Composable

**Compose UI 함수**라는 표시입니다. XML 대신 Kotlin 함수로 UI를 만드는 방식입니다.

```kotlin
@Composable
fun Greeting(name: String)
```

### 1.7 @Preview

앱 실행 없이 **Android Studio Preview**에서 화면을 확인하는 용도입니다.

```kotlin
@Preview(showBackground = true)
@Composable
fun GreetingPreview() { ... }
```

---

### 실행 결과

앱을 실행하면 화면에 다음이 표시됩니다.

```
Hello Android!
```

---

### 예제 1: 텍스트 변경하기

```kotlin
Greeting(name = "Kotlin")
```

**결과:** `Hello Kotlin!`

---

### 예제 2: 버튼 추가하기

`Greeting()`을 아래처럼 바꾸면 버튼도 만들 수 있습니다.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(text = "Hello $name!")

        Button(onClick = {}) {
            Text("버튼 클릭")
        }
    }
}
```

**결과:** "Hello Android!" 텍스트 + "버튼 클릭" 버튼

---

### Compose 핵심 개념

| XML 방식 | Compose 방식 |
|----------|--------------|
| `<TextView />` | `Text()` |
| `<Button />` | `Button()` |
| `<LinearLayout />` | `Column()`, `Row()` |

**XML 없이 Kotlin으로 화면을 만드는 방식**이 Compose입니다.

---

## 2. AndroidManifest.xml

`AndroidManifest.xml`은 안드로이드 앱의 **설정 파일(앱의 주민등록증)** 같은 역할을 합니다.  
앱 실행 설정 + `MainActivity` 등록이 되어 있는 상태입니다.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication003">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MyApplication003">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

### 2.1 manifest

앱 전체 설정의 시작입니다.

| 접두사 | 의미 |
|--------|------|
| `android:` | 안드로이드 기본 속성 |
| `tools:` | 개발 도구용 속성 |

### 2.2 application

앱 **전체 설정** 영역입니다. 아이콘, 이름, 테마 등을 설정합니다.

| 속성 | 역할 |
|------|------|
| `android:icon="@mipmap/ic_launcher"` | 홈 화면에 보이는 앱 아이콘 |
| `android:label="@string/app_name"` | 앱 이름 (`strings.xml` 참조) |
| `android:theme="@style/Theme.MyApplication003"` | 앱 디자인 스타일 (색상, 다크모드 등) |

`strings.xml` 예시:

```xml
<string name="app_name">MyApplication003</string>
```

### 2.3 MainActivity 등록

```xml
<activity android:name=".MainActivity" ...>
```

앱에서 사용할 **화면(Activity)** 을 등록합니다. 현재는 `MainActivity` 하나만 있으므로 이것이 첫 화면입니다.

### 2.4 exported="true"

안드로이드 12(API 31) 이상에서 필수입니다.

**의미:** 다른 앱(런처)이 이 Activity를 실행할 수 있는가?  
홈 화면에서 실행해야 하므로 **`true`** 입니다.

### 2.5 intent-filter (가장 중요)

이 부분 때문에 **앱 시작 화면**이 결정됩니다.

```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```

| 항목 | 의미 |
|------|------|
| `MAIN` | 앱의 **시작점** Activity |
| `LAUNCHER` | 홈 화면에서 **실행 가능** |

**`MAIN` + `LAUNCHER`가 붙어 있는 Activity = 앱 시작 화면**

---

### 앱 실행 흐름

```
앱 실행
  ↓
AndroidManifest.xml
  ↓
MainActivity 찾음
  ↓
setContent 실행
  ↓
Greeting()
  ↓
Hello Android! 출력
```

---

### 첫 화면(Activity) 바꾸기

예: `SecondActivity`를 첫 화면으로 만들고 싶다면

1. `MainActivity`의 `<intent-filter>` **삭제**
2. `SecondActivity`에 `<intent-filter>` **추가**

```xml
<activity
    android:name=".SecondActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

Compose에서도 이 원리는 **동일**합니다.

---

## 3. res 폴더

`res` 폴더는 앱에서 사용하는 **리소스(Resource)** 를 저장하는 공간입니다.

쉽게 말하면 **화면(UI), 이미지, 문자열, 색상, 디자인 설정** 파일들을 넣는 폴더입니다.

### 3.1 폴더 구조

```
res
 ├── drawable      ← 이미지
 ├── layout        ← XML 화면 (Compose에서는 거의 안 씀)
 ├── mipmap        ← 앱 아이콘
 ├── values        ← 문자열, 색상, 테마
 ├── xml           ← 백업 등 설정
 └── font          ← 글꼴
```

---

### drawable — 이미지

```
res/drawable/
```

PNG, JPG, SVG(Vector) 등을 저장합니다.

**사용 (Compose):**

```kotlin
Image(
    painter = painterResource(R.drawable.logo),
    contentDescription = null
)
```

---

### layout — XML UI

```
res/layout/
```

예: `activity_main.xml`, `login.xml`

**Compose 프로젝트**에서는 XML UI를 쓰지 않으므로 `layout` 폴더를 **거의 사용하지 않습니다.**

대신 Kotlin으로 작성합니다.

```kotlin
Text("안녕하세요")
Button(onClick = {}) { Text("확인") }
Column { ... }
```

---

### mipmap — 앱 아이콘

```
res/mipmap/
```

- `ic_launcher`
- `ic_launcher_round`

Manifest에서 연결:

```xml
android:icon="@mipmap/ic_launcher"
```

앱 설치 후 **홈 화면 아이콘**입니다.

---

### values — 문자열 · 색상 · 테마

```
res/values/
```

| 파일 | 내용 |
|------|------|
| `strings.xml` | 문자열 |
| `colors.xml` | 색상 |
| `themes.xml` | 앱 테마 |

**strings.xml 예시:**

```xml
<string name="app_name">My App</string>
```

**Compose에서 사용:**

```kotlin
stringResource(R.string.app_name)
```

**colors.xml 예시:**

```xml
<color name="purple">#6200EE</color>
```

```kotlin
colorResource(R.color.purple)
```

---

### xml — 설정용 XML

```
res/xml/
```

예: `backup_rules.xml`, `data_extraction_rules.xml`

Manifest에서 연결:

```xml
android:dataExtractionRules="@xml/data_extraction_rules"
```

---

### font — 글꼴

```
res/font/
```

```kotlin
FontFamily(Font(R.font.nanum))
```

---

### 프로젝트 유형별 사용 빈도

**XML 프로젝트**

```
res
 ├── layout      ← 많이 사용
 ├── drawable
 └── values
```

**Compose 프로젝트**

```
res
 ├── drawable
 ├── mipmap
 ├── values
 └── font
```

`layout`은 거의 안 씁니다.

---

### 쉬운 비유

| 위치 | 역할 |
|------|------|
| `java` / `kotlin` 폴더 | 앱 **로직**(동작) — 버튼 눌렀을 때 무엇을 할지 |
| `res` 폴더 | 앱 **디자인 재료** — 색상, 글자, 이미지 |

**`res` = 화면에 필요한 자원 창고**

---

### 입문 시 우선 익힐 4가지

1. **drawable** → 이미지
2. **mipmap** → 앱 아이콘
3. **values** → 문자열 / 색상
4. **layout** → XML 화면 (Compose면 거의 안 씀)

---

## 4. Compose 학습 순서

현재 단계에서 아래 순서로 배우는 것을 권장합니다.

1. `Text()`
2. `Button()`
3. `Column`, `Row`
4. `Modifier`
5. `TextField`
6. 클릭 이벤트
7. 상태 관리 (`remember`)
8. 화면 이동 (Navigation)

---

## 다음 단계

**버튼 클릭 시 글자 변경** 앱을 만들어 보세요. Compose 입문에서 가장 중요한 예제입니다.

→ [01-카운터.md](./01-카운터.md) (`sample-apps/app-counter`)

---

## 관련 문서

- [안드로이드-코틀린-가이드.md](../안드로이드-코틀린-가이드.md) — 환경 설치 및 Kotlin 기초
- [docs/README.md](./README.md) — 샘플 앱 학습 로드맵
