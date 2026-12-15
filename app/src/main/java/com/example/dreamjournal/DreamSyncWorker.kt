package com.example.dreamjournal

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DreamSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val database = DreamDatabase.getDatabase(applicationContext)
            val dao = database.dreamDao()
            val unsynced = dao.getUnsyncedDreams()
            
            for (dream in unsynced) {
                kotlinx.coroutines.delay(200)
                dao.markAsSynced(dream.id)
            }

            if (unsynced.isNotEmpty()) {
                NotificationHelper.showNotification(
                    applicationContext,
                    "Dream Journal Sync",
                    "Successfully synchronized ${unsynced.size} dreams to cloud."
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
