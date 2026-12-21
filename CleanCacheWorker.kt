package com.ista.cleanphone

import android.content.Context
import androidx.work.Data
import androidx.work.Worker
import androidx.work.WorkerParameters


class CleanCacheWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val folder = inputData.getString("folder")

        if (folder == null) {
            return Result.failure()
        }

        val deleted = (10..50).random()
        Thread.sleep(deleted * 100L)
        val message = "$deleted fichiers supprimés"


        android.util.Log.d("CleanPhone", message)

        val prefs = applicationContext.getSharedPreferences(
            "CleanPhonePrefs",
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString("last_result", message)
            .apply()



        val data = Data.Builder()
            .putInt("deleted", deleted)
            .build()

        return Result.success(data)
    }
}

