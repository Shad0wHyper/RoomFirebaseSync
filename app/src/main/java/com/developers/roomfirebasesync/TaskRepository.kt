package com.developers.roomfirebasesync

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class TaskRepository(private val taskDao: TaskDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val tasksCollection = firestore.collection("tasks")

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun addTask(title: String) {
        val newTask = Task(title = title)
        taskDao.insertTask(newTask)

        try {
            tasksCollection.document(newTask.id).set(newTask).await()

            taskDao.updateTask(newTask.copy(isSynced = true))
            Log.d("Sync", "Tarea sincronizada con éxito: ${newTask.title}")

        } catch (e: Exception) {
            Log.e("Sync", "Error de red inmediato. Guardado solo en Room local: ${e.message}")
        }
    }
}