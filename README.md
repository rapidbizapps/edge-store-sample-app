# Edge Store Sample Android App

A minimal Android sample demonstrating how to integrate the Edge Store library using a copied Gradle module. The app shows CRUD for `Task` items and a second `TaskProgress` collection stored in the same local store.

## Dependency wiring
- The repository vendors the `edge-store` module directly (approach B: copied Gradle module). It is included in `settings.gradle.kts` and referenced from `app/build.gradle.kts` via `implementation(project(":edge-store"))`.
- The library is initialized through `EdgeStoreInitializer` and consumed only through its APIs in the app code.

## Running the app
1. Install Gradle locally (the wrapper JAR is not checked in). Run `gradle wrapper` once to generate `gradle/wrapper/gradle-wrapper.jar`, then use `./gradlew` for subsequent commands, or run Gradle tasks directly with your local Gradle installation.
2. Open the project in Android Studio.
3. Let Android Studio download missing Android SDK components and the Gradle distribution if prompted.
4. Press **Run** to install the app on an emulator or device (no extra manual steps required).

## Edge Store initialization
- `EdgeStoreInitializer.initialize(applicationContext)` is invoked once in `EdgeStoreSampleApp` (`app/src/main/java/com/groundhog/edgestoresample/EdgeStoreSampleApp.kt`).
- The shared store is requested from `TasksViewModel` using `EdgeStoreInitializer.store("tasks")`, and that instance is passed into the repository.

## Collections in a single store
- Both `Task` and `TaskProgress` are serialized into the same store name (`storeName = "tasks"`).
- Each collection is written under its own key (`"tasks"` and `"progress"`) inside that store, demonstrating multiple collections sharing one on-device database.
- `TaskProgress` uses the `taskId` field as a manual foreign key to the owning task; no ObjectBox relations are used.
- `remoteId` fields are annotated with `@Indexed` to mark them for indexing when backed by ObjectBox models.

## UI flows
- Create a task via the text field and **Create Task** button.
- Select a task, edit its name, and press **Save** to update.
- Press **Delete** to remove a task.
- With a task selected, add progress notes and see them listed below the task list to prove a second collection lives alongside tasks in the same store.

## Debugging tips
- All mutations (`create`, `update`, `delete`, and `addProgress`) log an entry using the `TasksRepository` tag to make it easy to follow the store interactions while running the app.
