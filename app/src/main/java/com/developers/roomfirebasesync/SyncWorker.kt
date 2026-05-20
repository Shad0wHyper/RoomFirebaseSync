package com.developers.roomfirebasesync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SyncWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getDatabase(applicationContext).taskDao()
        val firestore = FirebaseFirestore.getInstance()

        return try {
            val unsyncedTasks = dao.getUnsyncedTasks()

            for (task in unsyncedTasks) {
                firestore.collection("tasks").document(task.id).set(task).await()
                dao.updateTask(task.copy(isSynced = true))
                Log.d("SyncWorker", "Sincronizada con éxito desde segundo plano: ${task.title}")
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Fallo en la sincronización de fondo, reintentando después...", e)
            Result.retry()
        }
    }
}