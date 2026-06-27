# AGENTS-CN.md

## 项目概述

Android 应用 "LuckyDay"（内部名称：EBCalendar）—— 基于艾宾浩斯遗忘曲线的间隔重复学习日历。用户创建学习条目，应用自动生成 6 轮复习计划（间隔 1、2、4、7、15、30 天）。

## 构建命令

```bash
./gradlew assembleDebug          # 构建调试版 APK
./gradlew assembleRelease        # 构建发布版 APK
./gradlew clean                  # 清理构建产物
./gradlew lint                   # 运行 Android lint 检查
./gradlew test                   # 运行单元测试（目前无测试）
./gradlew connectedAndroidTest   # 运行仪器化测试（目前无测试）
```

无自定义 Gradle 任务，标准 Android 项目结构。

## 架构

**单模块** Android 应用（`app/`）。

| 层级 | 位置 |
|------|------|
| 入口 | `app/src/main/java/com/example/epcalendar/MainActivity.kt` |
| Application | `app/src/main/java/com/example/epcalendar/EBCalendarApp.kt` |
| 导航 | `app/src/main/java/com/example/epcalendar/navigation/Navigation.kt` |
| ViewModel | `app/src/main/java/com/example/epcalendar/viewmodel/LearningViewModel.kt` |
| 复习逻辑 | `app/src/main/java/com/example/epcalendar/engine/ReviewEngine.kt` |
| 数据库 | `app/src/main/java/com/example/epcalendar/data/database/AppDatabase.kt` |
| 依赖注入 | `app/src/main/java/com/example/epcalendar/di/DatabaseModule.kt` |
| UI 界面 | `app/src/main/java/com/example/epcalendar/ui/screens/` |

**技术栈**：Kotlin、Jetpack Compose、Room、Hilt、WorkManager。

## 关键注意事项

1. **无测试代码** — 测试依赖已声明，但 `app/src/test/` 和 `app/src/androidTest/` 目录不存在。不要浪费时间搜索测试。

2. **中文 UI 字符串硬编码在 Kotlin 中** — 未使用 `strings.xml`。`strings.xml` 只包含 `app_name`。所有用户可见文本都是简体中文，直接写在 Composable 函数里。

3. **无 README 或说明文件** — 这是一个只有一次提交的新仓库，没有文档。

4. **无 CI/CD** — 没有 GitHub Actions、GitLab CI 或 Jenkinsfile。

5. **数据库 Schema 未导出** — Room 配置中 `exportSchema = false`。无迁移追踪，修改数据库版本需手动迁移。

6. **WorkManager 自定义初始化** — 清单中禁用了默认自动初始化。`EBCalendarApp` 提供自定义 `Configuration.Provider` 并集成 Hilt Worker Factory。

7. **日期处理需要 API 26+** — 使用 `java.time.LocalDate` 配合 Room TypeConverter（ISO-8601 字符串序列化）。与 `minSdk = 26` 匹配。

8. **包名容易混淆**：
   - 应用名称："LuckyDay"
   - Gradle 项目名称："EBCalendar"
   - 命名空间：`com.example.epcalendar`
   - 数据库名称：`epcalendar_database`

## 代码规范

- `kotlin.code.style=official`（来自 `gradle.properties`）
- `android.nonTransitiveRClass=true`
- 单 Activity + Compose Navigation
- MVVM 模式，单一 `LearningViewModel`
- Hilt 依赖注入（`@HiltAndroidApp`、`@AndroidEntryPoint`、`@HiltViewModel`、`@HiltWorker`）
- Room 持久化，复杂操作使用 `@Transaction`
- 无代码格式化工具（无 detekt、ktlint 或 editorconfig）

## 依赖版本

| 分类 | 库 | 版本 |
|------|-----|------|
| Compose BOM | `androidx.compose:compose-bom` | 2023.10.01 |
| Navigation | `navigation-compose` | 2.7.5 |
| Room | `room-runtime/ktx/compiler` | 2.6.0 |
| Hilt | `hilt-android/compiler` | 2.48 |
| WorkManager | `work-runtime-ktx` | 2.9.0 |
| Kotlin | | 1.9.0 |
| KSP | | 1.9.0-1.0.13 |
| AGP | | 8.2.0 |
| Gradle | | 8.2 |

## 环境要求

- Android SDK 位于 `C:\Users\Administrator\AppData\Local\Android\Sdk`
- JDK 8+（JVM target 1.8）
- minSdk 26（Android 8.0+）
- compileSdk/targetSdk 34