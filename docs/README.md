# 샘플 앱 학습 가이드

`sample-apps` 프로젝트의 5개 앱을 **난이도 순**으로 진행하는 것을 권장합니다.

## 학습 로드맵

```
[초급] 01 카운터 → 02 팁 계산기
         ↓
[초중급] 03 할 일 목록
         ↓
[중급] 04 Kotlin 퀴즈 → 05 메모 (Room)
```

## 문서 목록

| 앱 | 문서 | 핵심 키워드 |
|----|------|-------------|
| 01 카운터 | [01-카운터.md](./01-카운터.md) | `@Composable`, `remember`, `mutableIntStateOf` |
| 02 팁 계산기 | [02-팁-계산기.md](./02-팁-계산기.md) | `OutlinedTextField`, `Slider`, 파생 상태 |
| 03 할 일 | [03-할일-목록.md](./03-할일-목록.md) | `LazyColumn`, `data class`, 리스트 CRUD |
| 04 퀴즈 | [04-퀴즈.md](./04-퀴즈.md) | `ViewModel`, `StateFlow`, `collectAsState` |
| 05 메모 | [05-메모-Room.md](./05-메모-Room.md) | Room, DAO, `Flow`, `viewModelScope` |

## 사전 준비

- [안드로이드-코틀린-가이드.md](../안드로이드-코틀린-가이드.md) — 환경 설치 및 Kotlin 기초

## 실습 팁

1. **실행 → 코드 읽기 → 작은 수정** 순으로 반복하세요.
2. 각 문서 끝의 **도전 과제**를 직접 구현해 보세요.
3. 한 모듈을 이해하면 다음 모듈의 `MainActivity.kt`부터 읽으면 흐름이 이어집니다.
