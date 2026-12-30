package com.example.taskapp

import androidx.appfunctions.AppFunctionSerializable

/** The title and content for creating a new task. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class CreateTaskParams(
    /** The short title of the task, such as "Buy milk". */
    val title: String?,
    /** Additional details or notes for the task. */
    val content: String?,
)

/** A saved personal task. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class Task(
    /** The unique identifier of the task. */
    val id: String,
    /** The short title of the task. */
    val title: String,
    /** Additional details or notes for the task. */
    val content: String,
)
