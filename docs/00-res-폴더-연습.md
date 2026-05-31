# 00 — res 폴더 연습 (초급)

**모듈:** `sample-apps/app-res-demo`  
**목표:** `res` 폴더의 **문자열 · 색상 · drawable** 을 Compose에서 불러오는 방법을 익힙니다.

---

## 앱 소개

코드에 글자·색·이미지를 직접 쓰지 않고 **`res`에 저장**한 뒤 `@string/`, `@color/`, `@drawable/` 로 참조하는 간단한 예제입니다.

---

## 실행 방법

1. Android Studio에서 `sample-apps` 열기
2. Run configuration: **app-res-demo**
3. **Run ▶**

---

## res 폴더 구조

```
app-res-demo/src/main/res/
├── drawable/
│   ├── ic_launcher.xml    ← 앱 아이콘 (Manifest)
│   └── ic_star.xml        ← 화면 별 아이콘
└── values/
    ├── strings.xml        ← 문자열, string-array
    ├── colors.xml         ← 색상
    └── themes.xml         ← 앱 테마 (Manifest)
```

---

## 핵심 코드

### strings.xml → Compose

```xml
<!-- res/values/strings.xml -->
<string name="screen_title">res 폴더 연습</string>
```

```kotlin
Text(text = stringResource(R.string.screen_title))
```

### colors.xml → Compose

```xml
<!-- res/values/colors.xml -->
<color name="accent_orange">#E65100</color>
```

```kotlin
Text(color = colorResource(R.color.accent_orange), ...)
```

### drawable → Compose

```xml
<!-- res/drawable/ic_star.xml -->
<vector ...>...</vector>
```

```kotlin
Image(
    painter = painterResource(R.drawable.ic_star),
    contentDescription = stringResource(R.string.label_drawable),
)
```

### string-array (여러 문장)

```xml
<string-array name="tips">
    <item>첫 번째 팁</item>
    <item>두 번째 팁</item>
</string-array>
```

> 문자열 **안에** `@string/` 같은 글자를 **그대로** 보여주려면 `\@` 로 이스케이프합니다.  
> (`@` 는 Android에서 리소스 참조 기호라서, 그대로 쓰면 빨간 줄/오류)

```xml
<item>\@string/ 은 strings.xml 이름을 가리킵니다.</item>
```

```kotlin
val tips = stringArrayResource(R.array.tips)
Text(text = tips[tipIndex])
```

### Manifest에서 res 사용

```xml
android:label="@string/app_name"
android:icon="@drawable/ic_launcher"
android:theme="@style/Theme.SampleApp"
```

---

## res vs 코드에 직접 쓰기

| 방식 | 예 | 장점 |
|------|-----|------|
| **res** | `stringResource(R.string.screen_title)` | 한곳 수정, 다국어(`values-ko`, `values-en`) 쉬움 |
| **코드** | `Text("res 폴더 연습")` | 빠른 테스트용 |

실무에서는 **문자열·색·이미지는 res**에 두는 경우가 많습니다.

---

## 배운 것 정리

- [x] `strings.xml` + `stringResource()`
- [x] `colors.xml` + `colorResource()`
- [x] `drawable` + `painterResource()`
- [x] `string-array` + `stringArrayResource()`
- [x] Manifest의 `@string/`, `@drawable/`

---

## 도전 과제

1. `strings.xml`에 문장 하나 추가 → 화면에 표시
2. `colors.xml`에 새 색 추가 → Card 배경색 변경
3. `values-en/strings.xml` 만들어 **영어** 문자열 추가 (언어 전환)

---

## 다음 단계

→ [01-카운터.md](./01-카운터.md) — Compose 상태  
→ [00-Compose-기본템플릿.md](./00-Compose-기본템플릿.md) — res 폴더 설명

---

## 관련 문서

- [용어-정리-예제1-2-3.md](./용어-정리-예제1-2-3.md)
