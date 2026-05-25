# Kotlin 샘플 앱 모음 (초급 → 중급)

Android Studio에서 **`sample-apps`** 폴더를 프로젝트로 열면 5개의 독립 앱 모듈을 한 번에 실습할 수 있습니다.

## 열기 & 실행

1. Android Studio → **Open** → `e:\Kotlin\sample-apps` 선택
2. Gradle Sync 완료 대기
3. 상단 **Run configuration**에서 실행할 모듈 선택:
   - `app-counter` — 01 카운터
   - `app-tip` — 02 팁 계산기
   - `app-todo` — 03 할 일
   - `app-quiz` — 04 Kotlin 퀴즈
   - `app-notes` — 05 메모 (Room)
4. 에뮬레이터 또는 실기기에서 **Run ▶**

> `local.properties`는 Studio가 SDK 경로를 자동 생성합니다. 없으면 Sync 시 만들어집니다.

## 앱 목록

| 순서 | 모듈 | 난이도 | 학습 포인트 |
|------|------|--------|-------------|
| 01 | app-counter | 초급 | Compose, `remember`, 상태 |
| 02 | app-tip | 초급 | 입력, Slider, 계산 |
| 03 | app-todo | 초중급 | 리스트, `LazyColumn`, data class |
| 04 | app-quiz | 중급 | ViewModel, StateFlow |
| 05 | app-notes | 중급 | Room, DAO, Flow, ViewModel |

## 설명 문서

각 앱 상세 설명은 [`../docs/`](../docs/) 폴더를 참고하세요.

- [docs/README.md](../docs/README.md) — 전체 로드맵

## 기술 스택

- Kotlin 2.0 + Jetpack Compose + Material3
- minSdk 24 / compileSdk 35
- Room 2.6 (app-notes만)
