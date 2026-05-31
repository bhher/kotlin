# 가계부 — CategoryChart (Vico 차트) 전체 설명

**모듈:** `sample-apps/app-expense`, `sample-apps/app-expense-room`  
**파일:** `ui/CategoryChart.kt`  
**라이브러리:** [Vico](https://github.com/patrykandpatrick/vico) (Compose 차트)

> 한 문장 요약: **카테고리별 지출 `Map`을 받아 세로 막대 그래프(Bar Chart)로 그리는 Composable**

---

## 목차

1. [전체 역할](#1-전체-역할)
2. [함수 구조](#2-함수-구조)
3. [Card · Column · 제목](#3-card--column--제목)
4. [데이터 없을 때 처리](#4-데이터-없을-때-처리)
5. [데이터 변환 (labels · values)](#5-데이터-변환-labels--values)
6. [Chart Model 생성](#6-chart-model-생성)
7. [Chart · 축 설정](#7-chart--축-설정)
8. [크기 지정](#8-크기-지정)
9. [실제 흐름](#9-실제-흐름)
10. [핵심 개념 정리](#10-핵심-개념-정리)
11. [개선하면 좋은 점](#11-개선하면-좋은-점)
12. [정렬 적용 예시 코드](#12-정렬-적용-예시-코드)

---

## 1. 전체 역할

```kotlin
CategoryChart(
    categoryExpenses = mapOf(
        "식비" to 200000,
        "교통" to 50000,
        "쇼핑" to 120000,
    )
)
```

이런 데이터가 들어오면 막대 그래프로 표현합니다.

```
식비   ██████████
교통   ███
쇼핑   ██████
```

`HomeScreen`에서 `uiState.categoryExpenses`(이번 달 카테고리별 지출 합계)를 넘겨받아 그립니다.

---

## 2. 함수 구조

```kotlin
@Composable
fun CategoryChart(
    categoryExpenses: Map<String, Long>,
    modifier: Modifier = Modifier,
)
```

| 매개변수 | 타입 | 의미 |
|---------|------|------|
| `categoryExpenses` | `Map<String, Long>` | key=카테고리명, value=지출 금액 |
| `modifier` | `Modifier` | 외부에서 크기·여백 조정 (기본값 있음) |

예:

```kotlin
mapOf(
    "식비" to 100000,
    "교통" to 30000,
    "카페" to 50000,
)
```

---

## 3. Card · Column · 제목

```kotlin
Card(modifier = modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("카테고리별 지출", style = MaterialTheme.typography.titleMedium)
        // ...
    }
}
```

| 요소 | 역할 |
|------|------|
| `Card` | 그래프를 카드로 감싸기 (테두리·그림자) |
| `fillMaxWidth()` | 가로 전체 사용 |
| `Column` | 세로 배치 (제목 → 차트) |
| `spacedBy(8.dp)` | 항목 사이 8dp 간격 |
| `Text(...)` | 카드 제목 |

```
┌─────────────────┐
│ 카테고리별 지출   │
│                 │
│   그래프         │
└─────────────────┘
```

---

## 4. 데이터 없을 때 처리

```kotlin
if (categoryExpenses.isEmpty()) {
    Text(
        "이번 달 지출 내역이 없습니다.",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
} else {
    // 차트 그리기
}
```

지출 데이터가 없으면 차트 대신 안내 문구를 표시합니다.

```
카테고리별 지출
이번 달 지출 내역이 없습니다.
```

**빈 데이터로 차트를 그리면 오류가 날 수 있으므로**, 먼저 검사하는 안정적인 코드입니다.

---

## 5. 데이터 변환 (labels · values)

### labels — 카테고리 이름

```kotlin
val labels = categoryExpenses.keys.toList()
```

```
mapOf("식비" to 100000, "교통" to 50000)
  → ["식비", "교통"]
```

### values — 금액 (Float)

```kotlin
val values = categoryExpenses.values.map { it.toFloat() }
```

```
[100000f, 50000f]
```

**왜 `Float`?** Vico 차트 라이브러리는 막대 높이를 **Float** 숫자로 처리하기 때문입니다.

---

## 6. Chart Model 생성

```kotlin
val model = entryModelOf(*values.toTypedArray())
```

| 부분 | 의미 |
|------|------|
| `entryModelOf(...)` | Vico **차트 데이터 모델** 생성 |
| `*values.toTypedArray()` | 리스트를 **가변 인자(vararg)** 로 펼침 (`*` = spread) |

```
[100000f, 50000f] → 막대 그래프 데이터
```

> `*` 연산자는 `List`/`Array`를 `vararg` 함수에 넘길 때 각 원소로 풀어 줍니다.

---

## 7. Chart · 축 설정

```kotlin
ProvideChartStyle {
    Chart(
        chart = columnChart(),
        model = model,
        startAxis = rememberStartAxis(),
        bottomAxis = rememberBottomAxis(
            valueFormatter = { value, _ ->
                labels.getOrNull(value.toInt()) ?: ""
            },
        ),
        modifier = Modifier.fillMaxWidth().height(200.dp),
    )
}
```

### columnChart() — 세로 막대

```
   █
█  █
█  █
█  █
────────
식비 교통
```

### startAxis — 왼쪽(Y) 축

```kotlin
startAxis = rememberStartAxis()
```

왼쪽에 금액 눈금을 표시합니다.

```
200000 ┤
100000 ┤
 50000 ┤
```

### bottomAxis — 아래(X) 축 (핵심)

```kotlin
bottomAxis = rememberBottomAxis(
    valueFormatter = { value, _ ->
        labels.getOrNull(value.toInt()) ?: ""
    },
)
```

차트 X축은 기본적으로 **숫자 인덱스(0, 1, 2)** 입니다. 이를 **카테고리 이름**으로 바꿔 줍니다.

```
0 1 2  →  식비 교통 쇼핑
```

| 동작 | 결과 |
|------|------|
| `labels[0]` | `"식비"` |
| `labels[1]` | `"교통"` |
| `labels[2]` | `"쇼핑"` |
| `getOrNull(...) ?: ""` | 인덱스 범위 밖이면 빈 문자열 (오류 방지) |

`ProvideChartStyle`은 차트의 기본 색·글꼴 스타일을 적용하는 래퍼입니다.

---

## 8. 크기 지정

```kotlin
modifier = Modifier
    .fillMaxWidth()
    .height(200.dp)
```

| 설정 | 값 |
|------|-----|
| 너비 | 화면 전체 |
| 높이 | 200dp 고정 |

---

## 9. 실제 흐름

입력:

```kotlin
mapOf(
    "식비" to 150000,
    "카페" to 40000,
    "쇼핑" to 90000,
)
```

처리 순서:

```
keys   → ["식비", "카페", "쇼핑"]   (labels)
values → [150000f, 40000f, 90000f]
entryModelOf(...)
   ↓
Chart(columnChart())
   ↓
막대 그래프 출력
   ↓
bottomAxis → 0,1,2 를 식비/카페/쇼핑 으로 표시
```

---

## 10. 핵심 개념 정리

| 개념 | 역할 |
|------|------|
| `Map<String, Long>` | 카테고리 → 금액 |
| `keys.toList()` | X축 라벨 |
| `values.map { it.toFloat() }` | 막대 높이 (Float) |
| `entryModelOf(*...)` | Vico 데이터 모델 + spread(`*`) |
| `columnChart()` | 세로 막대 차트 |
| `rememberStartAxis()` | Y축 (금액) |
| `rememberBottomAxis(valueFormatter)` | X축 라벨을 이름으로 |
| `getOrNull() ?: ""` | 인덱스 안전 처리 |
| `isEmpty()` 분기 | 빈 데이터 보호 |

---

## 11. 개선하면 좋은 점

### 1) 금액 큰 순 정렬

현재는 `Map` 순서 그대로입니다. **큰 지출부터** 보이면 가독성이 좋아집니다. ([12장 코드](#12-정렬-적용-예시-코드) 참고)

### 2) 막대 위 금액 표시

각 막대 위에 숫자를 표시하면 값을 바로 읽을 수 있습니다.

```
150000
  █      90000
  █       █
────────────────
 식비    쇼핑
```

### 3) 카테고리가 많을 때 스크롤

10개 이상이면 막대 라벨이 겹칠 수 있습니다 → `horizontalScroll()` 또는 Vico의 스크롤 옵션 적용 추천.

> 추가로 **금액 포맷(₩ / 천 단위 콤마)** 과 **애니메이션**을 더하면 실제 앱 완성도가 올라갑니다.

---

## 12. 정렬 적용 예시 코드

`else` 블록의 변환 부분을 아래처럼 바꾸면 **금액 내림차순**으로 그립니다.

```kotlin
} else {
    val sortedExpenses = categoryExpenses
        .toList()
        .sortedByDescending { it.second }

    val labels = sortedExpenses.map { it.first }
    val values = sortedExpenses.map { it.second.toFloat() }
    val model = entryModelOf(*values.toTypedArray())

    ProvideChartStyle {
        Chart(
            chart = columnChart(),
            model = model,
            startAxis = rememberStartAxis(),
            bottomAxis = rememberBottomAxis(
                valueFormatter = { value, _ ->
                    labels.getOrNull(value.toInt()) ?: ""
                },
            ),
            modifier = Modifier.fillMaxWidth().height(200.dp),
        )
    }
}
```

| 추가 코드 | 의미 |
|-----------|------|
| `toList()` | `Map` → `List<Pair<String, Long>>` |
| `sortedByDescending { it.second }` | 금액(value) 큰 순 정렬 |
| `it.first` / `it.second` | Pair의 key / value |

---

`app-expense`(메모리)와 `app-expense-room`(Room)의 `CategoryChart.kt`는 **동일한 코드**입니다. 가계부 앱 전체 구조는 두 모듈의 `ui/`, `viewmodel/`, `data/` 폴더를 참고하세요.
