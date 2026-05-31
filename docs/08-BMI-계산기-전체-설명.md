# 08 — BMI 계산기 (app-bmi) 전체 설명

**모듈:** `sample-apps/app-bmi`  
**난이도:** 초중급  
**목표:** **상태(state)** 로 입력을 관리하고, **입력 검증** + **`when`** 으로 BMI를 계산·판정합니다.

> 한 문장 요약: **Compose 상태로 입력값을 관리하고, 버튼 클릭 시 BMI를 계산하여 결과를 화면에 동적으로 보여주는 앱**

---

## 목차

1. [앱 소개](#1-앱-소개)
2. [실행 방법](#2-실행-방법)
3. [프로젝트 구조](#3-프로젝트-구조)
4. [전체 흐름](#4-전체-흐름)
5. [MainActivity — 앱 시작점](#5-mainactivity--앱-시작점)
6. [BmiScreen — BMI 화면](#6-bmiscreen--bmi-화면)
7. [상태(State) 변수](#7-상태state-변수)
8. [remember — 값 유지](#8-remember--값-유지)
9. [calculate() — 핵심 로직](#9-calculate--핵심-로직)
10. [Scaffold · Column — 레이아웃](#10-scaffold--column--레이아웃)
11. [OutlinedTextField — 입력창](#11-outlinedtextfield--입력창)
12. [계산 버튼 · result?.let · Card](#12-계산-버튼--resultlet--card)
13. [BmiResult · bmiCategory()](#13-bmiresult--bmicategory)
14. [전체 실행 흐름](#14-전체-실행-흐름)
15. [핵심 개념 정리](#15-핵심-개념-정리)
16. [이전 예제와 비교](#16-이전-예제와-비교)
17. [도전 과제](#17-도전-과제)
18. [다음 단계](#18-다음-단계)

---

## 1. 앱 소개

쉽게 말하면:

**키(cm)와 몸무게(kg)를 입력해서 BMI를 계산하고, 비만도를 판정하는 앱**

| 기능 | 설명 |
|------|------|
| 키 입력 | cm 단위 (숫자·소수점만) |
| 몸무게 입력 | kg 단위 |
| 계산하기 | BMI + 판정 표시 |
| 판정 | 저체중 / 정상 / 과체중 / 비만 |

ViewModel·Navigation 없이 **MainActivity.kt 한 파일**에 UI와 로직이 모두 있습니다.

---

## 2. 실행 방법

1. Android Studio → **Open** → `d:\kotlin\sample-apps` (**루트** 폴더)
2. Gradle Sync 완료
3. Run configuration → **`app-bmi`**
4. 에뮬레이터 선택 → **Run ▶**

> `app-bmi` 폴더만 열면 Gradle 오류가 납니다. 반드시 **`sample-apps`** 를 엽니다.

---

## 3. 프로젝트 구조

```
app-bmi/
├── build.gradle.kts
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/kotlinlearning/bmi/
│   │   └── MainActivity.kt   ← BmiScreen, BmiResult, bmiCategory (112줄)
│   └── res/
│       └── values/strings.xml
```

| 구성 | 역할 |
|------|------|
| `MainActivity` | 앱 시작, `BmiScreen()` 호출 |
| `BmiScreen()` | 입력 UI + `calculate()` |
| `BmiResult` | BMI + 판정 결과 `data class` |
| `bmiCategory()` | BMI 값 → 판정 문자열 |

---

## 4. 전체 흐름

```
앱 실행
  ↓
키 입력 (heightText)
  ↓
몸무게 입력 (weightText)
  ↓
[계산하기] 버튼 클릭
  ↓
calculate() — 검증 + BMI 계산
  ↓
저체중 / 정상 / 과체중 / 비만 판정
  ↓
result 저장 → Card로 화면 출력
```

---

## 5. MainActivity — 앱 시작점

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                BmiScreen()
            }
        }
    }
}
```

| 코드 | 의미 |
|------|------|
| `ComponentActivity` | Compose 앱 Activity |
| `onCreate()` | 앱이 켜질 때 **자동 실행** |
| `enableEdgeToEdge()` | 상태바·내비게이션 바까지 **화면 꽉 차게** |
| `setContent { }` | Compose UI 시작 (XML 대신 Kotlin) |
| `BmiScreen()` | BMI 화면 Composable 호출 |

```
앱 실행 → BmiScreen() → BMI 화면 표시
```

---

## 6. BmiScreen — BMI 화면

```kotlin
@Composable
fun BmiScreen()
```

Compose에서 **UI를 만드는 함수**입니다.  
입력창, 버튼, 결과 카드, `calculate()` 로직이 모두 이 함수 안에 있습니다.

---

## 7. 상태(State) 변수

Compose에서 **가장 중요한 개념**입니다.

```kotlin
var heightText by remember { mutableStateOf("") }
var weightText by remember { mutableStateOf("") }
var result by remember { mutableStateOf<BmiResult?>(null) }
```

### heightText — 키 입력값

| 항목 | 값 |
|------|-----|
| 초기값 | `""` (빈 문자열) |
| 예 | 사용자 `"170"` 입력 → `heightText = "170"` |

### weightText — 몸무게 입력값

| 항목 | 값 |
|------|-----|
| 초기값 | `""` |
| 예 | `"65"` 입력 → `weightText = "65"` |

### result — 계산 결과

| 시점 | 값 | 화면 |
|------|-----|------|
| 처음 | `null` | 결과 카드 **안 보임** |
| 계산 후 | `BmiResult(bmi, category)` | 카드 **표시** |

```kotlin
mutableStateOf<BmiResult?>(null)
```

`?` = **nullable** — 결과가 없을 수 있음.

---

## 8. remember — 값 유지

Compose는 상태가 바뀔 때마다 화면을 **다시 그립니다(Recomposition)**.

```kotlin
// ❌ remember 없이
var heightText = ""   // 재구성 때마다 초기화될 수 있음

// ✅ remember
var heightText by remember { mutableStateOf("") }
```

**쉽게 말하면:** Compose가 다시 그려져도 **입력값·결과를 잃지 않게** 저장합니다.

---

## 9. calculate() — 핵심 로직

```kotlin
fun calculate() {
    val heightCm = heightText.toDoubleOrNull()
    val weightKg = weightText.toDoubleOrNull()
    if (heightCm == null || weightKg == null || heightCm <= 0.0) {
        result = null
        return
    }
    val heightM = heightCm / 100.0
    val bmi = weightKg / (heightM * heightM)
    result = BmiResult(bmi = bmi, category = bmiCategory(bmi))
}
```

`BmiScreen` **안에** 로컬 함수로 정의되어 있습니다. [계산하기] 버튼에서 호출합니다.

### 문자열 → 숫자 변환

```kotlin
val heightCm = heightText.toDoubleOrNull()
val weightKg = weightText.toDoubleOrNull()
```

| 입력 | 결과 |
|------|------|
| `"170"` | `170.0` |
| `"abc"` | `null` (변환 실패) |

**왜 `toDoubleOrNull()`?**

- 사용자가 이상한 값을 입력할 수 있음
- `toDouble()`은 실패 시 **앱 크래시** 가능
- `toDoubleOrNull()`은 실패 시 **`null`** → 앱 안 죽음

### 입력값 검증

```kotlin
if (heightCm == null || weightKg == null || heightCm <= 0.0) {
    result = null
    return
}
```

| 조건 | 예 | 처리 |
|------|-----|------|
| 키 입력 안 됨 | `null` | `result = null`, 카드 숨김 |
| 몸무게 입력 안 됨 | `null` | 동일 |
| 키 ≤ 0 | `0`, `-10` | 동일 |

### BMI 공식

\[
\text{BMI} = \frac{\text{weight (kg)}}{\text{height (m)}^2}
\]

```kotlin
val heightM = heightCm / 100.0   // cm → m
val bmi = weightKg / (heightM * heightM)
```

**예:** 키 170cm, 몸무게 65kg

```
170 ÷ 100 = 1.70m
65 ÷ (1.7 × 1.7) = 22.49...
```

### 결과 저장

```kotlin
result = BmiResult(bmi = bmi, category = bmiCategory(bmi))
```

예: BMI 22.5 → `BmiResult(bmi = 22.5, category = "정상")`

---

## 10. Scaffold · Column — 레이아웃

```kotlin
Scaffold { innerPadding ->
    Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ...
    }
}
```

| 구성 | 역할 |
|------|------|
| `Scaffold` | Compose 기본 화면 틀 |
| `Column` | **세로 배치** |
| `spacedBy(16.dp)` | 항목 사이 16dp 간격 |

```
BMI 계산기 (제목)
   ↓
키 입력
   ↓
몸무게 입력
   ↓
[계산하기]
   ↓
결과 Card (있을 때만)
```

---

## 11. OutlinedTextField — 입력창

```kotlin
OutlinedTextField(
    value = heightText,
    onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
    label = { Text("키 (cm)") },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    singleLine = true,
    modifier = Modifier.fillMaxWidth(),
)
```

몸무게 입력창도 **같은 원리**입니다.

### value = heightText

현재 **state**와 연결 — 입력값이 `heightText`에 저장됩니다.

### onValueChange + filter

```kotlin
onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } }
```

| 허용 | 차단 |
|------|------|
| 숫자 `0-9` | 문자 `abc` |
| 소수점 `.` | 기타 기호 |

예: `"170abc"` 입력 → `"170"`만 남음

### keyboardOptions

```kotlin
KeyboardOptions(keyboardType = KeyboardType.Number)
```

숫자 **키패드** 표시 (모바일)

### singleLine = true

**한 줄** 입력만 허용

---

## 12. 계산 버튼 · result?.let · Card

### 계산 버튼

```kotlin
Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
    Text("계산하기")
}
```

```
버튼 클릭 → calculate() → result 저장 → Recomposition → 화면 갱신
```

### result?.let

```kotlin
result?.let { bmiResult ->
    Card(...) { ... }
}
```

| 의미 | 설명 |
|------|------|
| `result?.let` | **result가 null이 아니면** 블록 실행 |
| 처음 `null` | 카드 **안 보임** |
| 계산 후 값 있음 | 카드 **표시** |

Kotlin의 **안전 호출 + 스코프 함수** 패턴입니다.

### Card — 결과 표시

```kotlin
Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), ...) {
        Text(text = "BMI: %.1f".format(bmiResult.bmi), ...)
        Text("판정: ${bmiResult.category}")
    }
}
```

| 출력 | 예 |
|------|-----|
| `"%.1f".format(bmi)` | `22.4892` → **`22.5`** (소수 1자리) |
| `"판정: ${category}"` | **`판정: 정상`** |

---

## 13. BmiResult · bmiCategory()

### data class BmiResult

```kotlin
data class BmiResult(val bmi: Double, val category: String)
```

BMI 결과를 **한 객체로 묶는** 데이터 클래스입니다.

```kotlin
BmiResult(bmi = 22.5, category = "정상")
```

### bmiCategory() — when 판정

```kotlin
fun bmiCategory(bmi: Double): String = when {
    bmi < 18.5 -> "저체중"
    bmi < 23.0 -> "정상"
    bmi < 25.0 -> "과체중"
    else -> "비만"
}
```

| BMI 범위 | 판정 |
|----------|------|
| 18.5 미만 | 저체중 |
| 23 미만 | 정상 |
| 25 미만 | 과체중 |
| 그 이상 | 비만 |

**예:** BMI 22.4

```
22.4 < 23.0 → true → "정상" 반환
```

`when`은 **위에서부터 순서대로** 조건을 검사합니다.

> 참고: 아시아 기준(23/25)을 사용한 예제입니다. WHO 국제 기준(18.5/25/30)과 다를 수 있습니다.

---

## 14. 전체 실행 흐름

```
앱 실행
  heightText = ""
  weightText = ""
  result = null
  → 입력창만, 카드 없음

사용자 입력
  키: 170
  몸무게: 65

[계산하기] 클릭
  calculate()
    → toDoubleOrNull() 성공
    → heightM = 1.7
    → bmi ≈ 22.5
    → category = "정상"
    → result = BmiResult(...)

Recomposition
  result?.let → Card 표시
    BMI: 22.5
    판정: 정상
```

---

## 15. 핵심 개념 정리

| 개념 | app-bmi에서의 역할 |
|------|---------------------|
| `remember` + `mutableStateOf` | 입력·결과 상태 유지 |
| `BmiResult?` | nullable — 결과 없음/있음 |
| `toDoubleOrNull()` | 안전한 문자열→숫자 변환 |
| 입력 검증 | null, `<= 0` 차단 |
| `when` | BMI 구간별 판정 |
| `data class` | BMI + category 묶음 |
| `filter` | 숫자·`.`만 입력 허용 |
| `result?.let` | 결과 있을 때만 Card |
| `%.1f` | 소수점 1자리 포맷 |

---

## 16. 이전 예제와 비교

| | app-tip (02) | app-bmi (08) |
|---|--------------|--------------|
| 입력 | `OutlinedTextField` | 동일 |
| 계산 시점 | **입력할 때마다** (파생 상태) | **버튼 클릭 시** |
| 분류 | 없음 | **`when` 판정** |
| 결과 | Text | **`Card` + nullable result** |
| 검증 | 간단 | **`toDoubleOrNull`, `<= 0`** |

02 팁 계산기에서 **입력 UI**를, 여기서 **검증 + when + 결과 모델**을 더한 형태입니다.

---

## 17. 도전 과제

1. 잘못된 입력 시 **에러 메시지** Text 표시 (`"키를 올바르게 입력하세요"`)
2. **이상적 체중 범위** 함께 표시
3. `stringResource`로 판정 문구를 `res/values/strings.xml`로 이동
4. 몸무게도 `<= 0` 검증 추가
5. **실시간 계산** — app-tip처럼 입력할 때마다 BMI 갱신 (두 방식 비교)

---

## 18. 다음 단계

- [04-퀴즈.md](./04-퀴즈.md) — ViewModel 패턴
- [05-메모-Room.md](./05-메모-Room.md) — Room + Flow

짧은 요약은 [08-BMI-계산기.md](./08-BMI-계산기.md)를 참고하세요.
