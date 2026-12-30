package com.example.taskapp

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "TaskAppFunctionService",
    appFunctionXmlFileName = "task_app_function_service",
)
abstract class BaseTaskAppFunctionService : AppFunctionService() {

    private val taskRepository: TaskRepository by lazy {
        (applicationContext as TaskApplication).appContainer.taskRepository
    }

    /**
     * Creates a task with a title, content, or both.
     *
     * @param createTaskParams The title and content of the task. At least one is required.
     * @return The created task, including its ID.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun createTask(
        createTaskParams: CreateTaskParams,
    ): Task = withContext(Dispatchers.IO) {
        val cleanTitle = createTaskParams.title?.trim()?.takeIf { it.isNotEmpty() }
        val cleanContent = createTaskParams.content?.trim()?.takeIf { it.isNotEmpty() }

        if (cleanTitle == null && cleanContent == null) {
            throw AppFunctionInvalidArgumentException(
                "A task needs a non-blank title, content, or both."
            )
        }

        val id = taskRepository.createTask(cleanTitle, cleanContent)
        taskRepository.getTask(id)?.toTask()
            ?: throw AppFunctionElementNotFoundException("Task not found for ID = $id")
    }

    /**
     * Lists the most recently created tasks.
     *
     * @param limit Maximum number of tasks to return. Defaults to 10 if omitted or 0.
     * @return A list of recent tasks, newest first.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun listTasks(
        limit: Int = 10,
    ): List<Task> = withContext(Dispatchers.IO) {
        // Omitted optional Int parameters arrive as 0 rather than the Kotlin default.
        val effectiveLimit = if (limit <= 0) 10 else limit.coerceAtMost(50)
        taskRepository.getRecentTasks(effectiveLimit).map { it.toTask() }
    }

    private fun TaskEntity.toTask() = Task(
        id = id,
        title = title,
        content = description,
    )
}
