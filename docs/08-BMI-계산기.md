# 08 — BMI 계산기 (초중급)

**모듈:** `sample-apps/app-bmi`  
**목표:** 입력 검증 + **`when`** 으로 결과 분류합니다.

> 코드·흐름 **전체 설명** → [08-BMI-계산기-전체-설명.md](./08-BMI-계산기-전체-설명.md)

---

## 앱 소개

키(cm)와 몸무게(kg)를 입력하면 **BMI**와 **판정**(저체중/정상/과체중/비만)을 보여 줍니다.

---

## 실행 방법

1. Run configuration: **app-bmi**
2. **Run ▶**

---

## 핵심 코드

### data class 결과

```kotlin
data class BmiResult(val bmi: Double, val category: String)
var result by remember { mutableStateOf<BmiResult?>(null) }
```

### 계산 + 검증

```kotlin
val heightCm = heightText.toDoubleOrNull()
val weightKg = weightText.toDoubleOrNull()
if (heightCm == null || weightKg == null || heightCm <= 0.0) {
    result = null
    return
}
val heightM = heightCm / 100.0
val bmi = weightKg / (heightM * heightM)
```

### when 분류

```kotlin
fun bmiCategory(bmi: Double): String = when {
    bmi < 18.5 -> "저체중"
    bmi < 23.0 -> "정상"
    bmi < 25.0 -> "과체중"
    else -> "비만"
}
```

| vs app-tip | app-bmi |
|------------|---------|
| 실시간 파생 (`val`) | **버튼 누를 때** 계산 |
| Slider | **when** 판정 |

---

## 배운 것 정리

- [x] `data class` 결과 모델
- [x] nullable `BmiResult?`
- [x] 입력 검증 (`toDoubleOrNull`, `<= 0`)
- [x] `when` 범위 분기
- [x] `Card`로 결과 표시

---

## 도전 과제

1. 잘못된 입력 시 **에러 메시지** Text 표시
2. **이상적 체중 범위** 함께 표시
3. `stringResource`로 판정 문구를 `res`로 이동

---

## 다음 단계

→ [04-퀴즈.md](./04-퀴즈.md) 또는 [05-메모-Room.md](./05-메모-Room.md) 재복습
