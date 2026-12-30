# Android AppFunctions TaskApp

A minimal, beginner-friendly Android sample app demonstrating how to expose local Kotlin functions as on-device tools for Android's intelligence system (Android MCP) using **AppFunctions (`androidx.appfunctions:1.0.0`)**.

It intentionally avoids Hilt/Dagger and uses a simple manual service locator (`TaskApplication.appContainer`) so the AppFunctions integration stays clear and easy to follow.

## Exposed Tools

1. **`createTask`** — Creates a new personal task with a title, content, or both.
2. **`listTasks`** — Lists the most recently created tasks (newest first). Defaults to `10` when `limit` is omitted or `0`.

## Requirements

- **Android Studio** with **JDK 17+**
- **Android Gradle Plugin:** `9.1.1` (built-in Kotlin enabled, no `kotlin-android` plugin needed)
- **Gradle:** `9.3.1`
- **Compile SDK:** API `37` (`platforms;android-37.0`)
- **Runtime Device / Emulator:** Android 16 (API `36`) or higher (Android 17 / API `37` recommended)
- **Min SDK:** API `24` (the app installs on older devices; AppFunctions runs on API `36+`)

> If your SDK setup requires an explicit minor API level for SDK 37, replace `compileSdk = 37` in `app/build.gradle.kts` with:
> ```kotlin
> compileSdk {
>     version = release(37) {
>         minorApiLevel = 0
>     }
> }
> ```

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml                    # Registers KSP-generated TaskAppFunctionService + app_metadata
├── java/com/example/taskapp/
│   ├── AppContainer.kt                    # Manual service locator container
│   ├── BaseTaskAppFunctionService.kt      # @AppFunctionServiceEntryPoint (createTask, listTasks)
│   ├── MainActivity.kt                    # Minimal UI observing TaskRepository live
│   ├── TaskApplication.kt                 # Application subclass exposing appContainer
│   ├── TaskModels.kt                      # @AppFunctionSerializable I/O data classes
│   └── TaskRepository.kt                  # Thread-safe in-memory task store with StateFlow
└── res/
    ├── layout/activity_main.xml
    ├── values/
    │   ├── strings.xml
    │   └── themes.xml
    └── xml/app_metadata.xml               # App-level instructions (appfn:instructions)
```

## Key Implementation Notes

- **KSP code generation:** On build, `androidx.appfunctions:appfunctions-compiler` generates the concrete `TaskAppFunctionService` class and `assets/task_app_function_service.xml`. If Android Studio highlights `TaskAppFunctionService` in `AndroidManifest.xml` before your first build, run **Build → Make Project** (or `./gradlew assembleDebug`).
- **Inline KDoc on serializables:** For `@AppFunctionSerializable` classes, put KDoc comments directly above each `val` property—class-level `@param` / `@property` tags are not extracted by KSP.
- **Explicit `isDescribedByKDoc`:** Since `1.0.0-beta01`, `isDescribedByKDoc` has no default value, so set `isDescribedByKDoc = true` explicitly on every `@AppFunctionDeclaration` and `@AppFunctionSerializable`.
- **Optional parameter defaults:** Omitted optional parameters arrive as `null`, `0`, `false`, or empty collections instead of Kotlin's declared default value. `listTasks` handles this explicitly (`if (limit <= 0) 10 else limit`).
- **Threading:** AppFunctions start on the main thread by default. Both functions are `suspend` and switch to `Dispatchers.IO`.
- **Typed exceptions:** Invalid inputs throw `AppFunctionInvalidArgumentException`, and missing lookups throw `AppFunctionElementNotFoundException` so callers receive actionable error types and messages.
- **In-memory storage:** `TaskRepository` keeps tasks in memory to stay minimal. Keep the app process alive when testing `createTask` followed by `listTasks` (or swap in Room for persistence).

## Build & Install

Open the project in Android Studio and run on an Android 16/17 emulator, or generate the wrapper and build from the command line:

```bash
gradle wrapper --gradle-version 9.3.1
./gradlew clean installDebug
```

## Verify with ADB

Confirm the OS indexed both functions:

```bash
adb shell cmd app_function list-app-functions --package com.example.taskapp
```

Create a task:

```bash
adb shell "cmd app_function execute-app-function \
  --package com.example.taskapp \
  --function 'com.example.taskapp.BaseTaskAppFunctionService#createTask' \
  --parameters '{\"createTaskParams\": {\"title\": \"Buy milk\", \"content\": \"From grocery store\"}}'"
```

List recent tasks with no `limit` parameter (verifies `0` falls back to `10`):

```bash
adb shell "cmd app_function execute-app-function \
  --package com.example.taskapp \
  --function 'com.example.taskapp.BaseTaskAppFunctionService#listTasks' \
  --parameters '{}'"
```

Test error handling with blank input:

```bash
adb shell "cmd app_function execute-app-function \
  --package com.example.taskapp \
  --function 'com.example.taskapp.BaseTaskAppFunctionService#createTask' \
  --parameters '{\"createTaskParams\": {\"title\": \"\", \"content\": \"\"}}'"
```

## References

- [Overview of AppFunctions](https://developer.android.com/ai/appfunctions)
- [Add the AppFunctions API to your app](https://developer.android.com/ai/appfunctions/add-appfunctions)
- [AppFunctions quality guidelines](https://developer.android.com/ai/appfunctions/quality-guidelines)
- [Jetpack AppFunctions release notes](https://developer.android.com/jetpack/androidx/releases/appfunctions)

## License

This project is licensed under the [MIT License](LICENSE).
