# 01 · build.gradle.kts

**파일:** `app-expense-room/build.gradle.kts`  
**역할:** 이 모듈의 **빌드 설정** — 플러그인, SDK, 의존성

---

## plugins

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)   // ← Room 코드 생성
}
```

| 플러그인 | 역할 |
|---------|------|
| `android.application` | 안드로이드 앱 (AGP) |
| `kotlin.android` | Kotlin 컴파일 |
| `kotlin.compose` | Compose 컴파일러 |
| `ksp` | **Room DAO 구현 코드 생성** |

> `app-expense`(메모리)에는 `ksp`가 **없습니다**. Room을 쓰는 이 모듈에만 필요합니다.

---

## android 블록

```kotlin
android {
    namespace = "com.kotlinlearning.expenseroom"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kotlinlearning.expenseroom"
        minSdk = 24
        targetSdk = 35
    }
    compileOptions { /* Java 17 */ }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}
```

| 항목 | 값 |
|------|-----|
| `namespace` / `applicationId` | `com.kotlinlearning.expenseroom` |
| `minSdk` | 24 |
| `compileSdk` / `targetSdk` | 35 |
| `compose = true` | Compose 사용 |

---

## dependencies

```kotlin
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)  // viewModel()
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)           // 화면 이동
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended") // Add/Edit/Delete
    implementation(libs.androidx.room.runtime)                 // Room
    implementation(libs.androidx.room.ktx)                     // suspend, Flow
    ksp(libs.androidx.room.compiler)                           // DAO 생성
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

| 묶음 | 라이브러리 | 용도 |
|------|-----------|------|
| Compose | bom, ui, material3 | 화면 |
| ViewModel | lifecycle-viewmodel-compose | `viewModel()` |
| Navigation | navigation-compose | `NavHost` |
| 아이콘 | material-icons-extended | `Add`, `Edit`, `Delete` |
| **Room** | room-runtime, room-ktx, **ksp(room-compiler)** | DB |

> 차트는 **순수 Compose**라 별도 라이브러리가 없습니다. (이전 Vico 의존성은 빌드 실패 때문에 제거)

---

## 다음 문서

→ [02-MainActivity.md](./02-MainActivity.md)
