# EdgeStore Sample App

A complete Android sample application demonstrating EdgeStore integration with full CRUD operations and multiple data collections.

## Overview

This sample app showcases:
- **EdgeStore Library Integration**: Local persistence with complete ObjectBox abstraction
- **Full CRUD Operations**: Create, Read, Update, Delete tasks with real-time UI updates
- **Multiple Collections**: Tasks and TaskProgress stored in the same local store
- **Manual Joins**: Foreign key relationships using `_id` fields (no ORM relations)
- **Context Tracking**: All mutations logged with source, actor, and reason
- **Repository Pattern**: Clean separation between UI and persistence logic

## Architecture

```
Sample App
├── Application (EdgeStoreApplication)
├── Activity (MainActivity)
├── Repository (TaskRepository)
├── EdgeStore (EdgeStoreInitializer → EdgeStore)
├── EdgeBox (ObjectBox wrapper)
└── ObjectBox (Local persistence)
```

### Data Model
- **Task**: Primary entity with title, description, priority, timestamps
- **TaskProgress**: Progress tracking linked to tasks via `taskId` (foreign key)
- **Both collections** stored in the same ObjectBox database under "tasks" store

## Dependency Wiring

### Approach Used: Gradle Module Include
The sample app includes the EdgeStore library as a **local Gradle module** rather than a remote dependency:

**settings.gradle:**
```gradle
rootProject.name = "EdgeStore Sample App"
include ':app'
include ':edge-store'  // Local module include
```

**app/build.gradle:**
```gradle
dependencies {
    implementation project(':edge-store')  // Local module dependency
}
```

### Alternative Approaches (Not Used)
- **Git Submodule**: Would require separate Git operations
- **JitPack**: Requires published artifacts
- **Maven Central**: Requires published library

The chosen approach is simplest for development and ensures the sample always uses the latest local EdgeStore code.

## Setup & Running

### Prerequisites
- **Android Studio**: Arctic Fox or later
- **Gradle**: 8.0+ (for Java 21 compatibility)
- **Android SDK**: API 21+ (minSdkVersion)

### Steps to Run

1. **Open Project**:
   ```bash
   # Clone or navigate to edge-store-sample-app directory
   cd edge-store-sample-app
   ```

2. **Open in Android Studio**:
   - File → Open → Select `edge-store-sample-app` directory
   - Wait for Gradle sync to complete

3. **Run App**:
   - Connect Android device or start emulator
   - Click "Run" button or Shift+F10
   - App launches automatically

### No Manual Steps Required
The app is configured to build and run without additional setup:
- ✅ Gradle wrapper included
- ✅ All dependencies declared
- ✅ ObjectBox annotation processing configured
- ✅ EdgeStore initialization handled automatically

## EdgeStore Initialization

### Application Level (EdgeStoreApplication.kt)
```kotlin
class EdgeStoreApplication : Application() {
    lateinit var edgeStoreInitializer: EdgeStoreInitializer

    override fun onCreate() {
        super.onCreate()
        // Initialize EdgeStore once for entire app
        edgeStoreInitializer = EdgeStoreInitializer(applicationContext)

        // Pre-create store to ensure schema initialization
        edgeStoreInitializer.getOrCreate("tasks")
    }
}
```

### Activity Level (MainActivity.kt)
```kotlin
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get EdgeStore instance from application
        val app = application as EdgeStoreApplication
        val edgeStore = app.edgeStoreInitializer.getOrCreate("tasks")

        // Create repository wrapper
        taskRepository = TaskRepository(edgeStore)
    }
}
```

## Multiple Collections in One Store

### Store Configuration
Both Task and TaskProgress entities are stored in the **same ObjectBox database**:

```kotlin
// Single store named "tasks" contains both collections
val edgeStore = edgeStoreInitializer.getOrCreate("tasks")

// Task operations
edgeStore.create(TaskEntity, taskPayload, context)

// TaskProgress operations (same store!)
edgeStore.create(TaskProgressEntity, progressPayload, context)
```

### Foreign Key Relationships
Manual joins using `_id` strings (no ObjectBox relations):

**TaskProgress Model:**
```kotlin
@Entity
data class TaskProgress(
    val _id: String,
    val taskId: String,  // Foreign key to Task._id
    val action: String,
    val timestamp: Long
)
```

**Querying Related Data:**
```kotlin
// Get progress for a specific task
val taskProgress = edgeStore.query(
    TaskProgressEntity,
    listOf(EdgeFilter("taskId", Op.EQ, task._id))
)
```

### Why Manual Joins?
- **Debuggability**: Clear, explicit relationships
- **Performance**: Optimized queries with indexed foreign keys
- **Flexibility**: Easy to change relationships without schema migrations
- **Sync-Safe**: No ORM assumptions about data consistency

## UI Features

### Task Management
- ✅ **Create**: Add new tasks with title and description
- ✅ **Read**: Display all tasks in scrollable list
- ✅ **Update**: Edit existing tasks inline
- ✅ **Delete**: Remove tasks with confirmation dialog

### Progress Tracking
- ✅ **Add Progress**: Track task lifecycle events ("started", "completed", etc.)
- ✅ **View History**: Expand tasks to see progress timeline
- ✅ **Timestamp Display**: Formatted timestamps for all events

### Real-time Updates
- ✅ **Immediate Refresh**: UI updates after every operation
- ✅ **Error Handling**: Toast messages for success/failure states
- ✅ **Loading States**: Async operations with proper threading

## Logging & Debugging

### EdgeStore Operation Logs
All EdgeStore operations are logged with full context:

```
EdgeStore: CREATE: task with _id=task-001, source=ui, actor=user123, reason=task creation
EdgeStore: UPDATE: task with _id=task-001, source=ui, actor=user123, reason=updating description
EdgeStore: QUERY: taskProgress with filters=[EdgeFilter(field=taskId, op=EQ, value=task-001)]
```

### Repository Logs
Business logic operations logged at repository level:

```
TaskRepository: Created task: task-001
TaskRepository: Added progress to task task-001: completed
```

## File Structure

```
edge-store-sample-app/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml           # App manifest with EdgeStoreApplication
│   │   ├── java/com/example/edgestore/
│   │   │   ├── EdgeStoreApplication.kt   # App-level EdgeStore initialization
│   │   │   ├── MainActivity.kt          # UI with full CRUD operations
│   │   │   ├── TaskRepository.kt        # Repository wrapper for EdgeStore
│   │   │   └── models.kt                # Task + TaskProgress entities
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml    # Main screen with task list
│   │       │   ├── item_task.xml        # Task item with actions
│   │       │   ├── item_progress.xml    # Progress item display
│   │       │   └── dialog_add_task.xml  # Add/edit task dialog
│   │       └── values/strings.xml       # UI strings
│   └── build.gradle                     # Dependencies + ObjectBox plugin
├── edge-store/                          # Local EdgeStore library module
├── build.gradle                         # Project-level plugins
├── settings.gradle                      # Module includes
└── README.md                           # This documentation
```

## Key Technical Decisions

### 1. Repository Pattern
- **Why**: Clean separation between UI and persistence logic
- **Benefits**: Testable, maintainable, single responsibility
- **No EdgeStore leakage**: UI only sees repository methods

### 2. Single Store for Multiple Collections
- **Why**: Demonstrates EdgeStore's ability to manage multiple entity types
- **Benefits**: Efficient storage, easy querying across collections
- **Pattern**: Foreign keys with manual joins

### 3. Context Tracking
- **Why**: Essential for debugging and future sync/P2P features
- **Implementation**: Every mutation includes source, actor, reason
- **Visibility**: Logged in EdgeStore operations

### 4. Async Operations
- **Why**: Database operations must be off main thread
- **Implementation**: Coroutines with `lifecycleScope`
- **Error Handling**: Result-based API with proper UI feedback

## Performance Optimizations

### Indexed Fields
```kotlin
// _id fields indexed for fast lookups
@Index val _id: String

// Foreign keys indexed for join performance
@Index val taskId: String
```

### Efficient Queries
- Structured filters with `EdgeFilter` and `Op` enums
- Indexed lookups for foreign key relationships
- Minimal data transfer with selective field queries

## Troubleshooting

### Build Issues
- **Gradle Version**: Ensure Gradle 8.0+ is used
- **Java Compatibility**: Java 21 requires Gradle 8.0+
- **Dependency Resolution**: Check local EdgeStore module is included

### Runtime Issues
- **ObjectBox Schema**: Ensure models have proper @Entity annotations
- **EdgeStore Init**: Check Application class is registered in manifest
- **Permissions**: Verify storage permissions if needed

### Debugging Tips
- **Filter Logs**: Use "EdgeStore" and "TaskRepository" tags
- **Database Inspection**: Use ObjectBox browser for data verification
- **Mutation Tracking**: Check EdgeDirty table for operation history

## Integration Checklist

- [x] EdgeStore library included as local module
- [x] ObjectBox annotation processing configured
- [x] Application class initializes EdgeStore
- [x] Repository pattern wraps EdgeStore calls
- [x] Full CRUD operations implemented
- [x] Multiple collections demonstrated
- [x] Foreign key relationships working
- [x] Context tracking enabled
- [x] Comprehensive logging added
- [x] Error handling implemented
- [x] UI provides immediate feedback

## Next Steps

1. **Run the App**: Follow setup steps above
2. **Explore Features**: Create, edit, delete tasks and track progress
3. **Check Logs**: Filter by EdgeStore tags to see operation details
4. **Inspect Data**: Use ObjectBox tools to verify stored entities
5. **Customize**: Add your own entities following the established patterns

This sample app serves as a complete reference implementation for integrating EdgeStore into Android applications.
