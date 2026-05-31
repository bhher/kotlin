# 13 · ui/CategoryChart.kt

**파일:** `ui/CategoryChart.kt`  
**역할:** 카테고리별 지출을 **순수 Compose 막대 그래프**로 표시 (외부 라이브러리 없음)

---

## 전체 코드

```kotlin
@Composable
fun CategoryChart(categoryExpenses: Map<String, Long>, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("카테고리별 지출", style = MaterialTheme.typography.titleMedium)

            if (categoryExpenses.isEmpty()) {
                Text("이번 달 지출 내역이 없습니다.", ...)
            } else {
                val sorted = categoryExpenses.toList().sortedByDescending { it.second }
                val maxAmount = sorted.first().second.coerceAtLeast(1)

                sorted.forEach { (category, amount) ->
                    CategoryBar(category, amount, ratio = amount.toFloat() / maxAmount)
                }
            }
        }
    }
}
```

---

## 동작

입력: `Map<String, Long>` (카테고리 → 지출 합계)

```
식비   ████████████  200,000원
쇼핑   ███████       120,000원
교통   ███            50,000원
```

| 단계 | 코드 | 설명 |
|------|------|------|
| 정렬 | `sortedByDescending { it.second }` | 금액 **큰 순** |
| 기준값 | `maxAmount = first().coerceAtLeast(1)` | 가장 큰 금액 (0 나눗셈 방지) |
| 비율 | `amount / maxAmount` | 막대 길이 (0.0~1.0) |

---

## CategoryBar — 막대 1개

```kotlin
@Composable
private fun CategoryBar(category: String, amount: Long, ratio: Float) {
    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            Text(category)
            Text(formatAmount(amount), fontWeight = FontWeight.Bold)  // 금액
        }
        Box(  // 배경 막대 (회색)
            Modifier.fillMaxWidth().height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceVariant),
        ) {
            Box(  // 채워진 막대 (파랑)
                Modifier.fillMaxWidth(ratio).height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(primary),
            )
        }
    }
}
```

| 요소 | 역할 |
|------|------|
| 위 Row | 카테고리명 + 금액 |
| 배경 Box | 전체 길이 (회색 트랙) |
| 안쪽 Box | `fillMaxWidth(ratio)` → **비율만큼** 채움 (파란 막대) |
| `RoundedCornerShape(8.dp)` | 둥근 모서리 |

### fillMaxWidth(ratio)

```kotlin
Modifier.fillMaxWidth(ratio)  // ratio=0.6 → 너비의 60%
```

가장 큰 항목은 1.0(100%), 나머지는 비례해서 짧아집니다.

---

## 왜 라이브러리 대신 직접?

| | 외부 라이브러리(Vico 등) | 순수 Compose (현재) |
|---|--------------------------|---------------------|
| 의존성 | 인터넷·버전 영향 | **없음** |
| 빌드 안정성 | 실패 가능 | **항상 됨** |
| 커스터마이즈 | 복잡 | 간단 (Box/색) |
| 고급 기능 | 많음 | 기본 막대만 |

학습·포트폴리오용으로는 **순수 Compose 막대**가 안정적이고 이해하기 쉽습니다.

> 참고: 이전에 Vico를 썼다가 빌드 실패로 제거했습니다. 자세한 차트 설명은 [가계부-CategoryChart-설명.md](../가계부-CategoryChart-설명.md).

---

## 끝

`app-expense-room` 13개 파일 설명을 모두 마쳤습니다. 처음으로 → [README.md](./README.md)
