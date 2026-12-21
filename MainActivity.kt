package com.ista.cleanphone

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.util.concurrent.TimeUnit
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private var request: OneTimeWorkRequest? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnClean = findViewById<Button>(R.id.btnClean)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnClean.setOnClickListener {

            val data = Data.Builder()
                .putString("folder", "images")
                .build()

            val constraints = Constraints.Builder()
                .setRequiresCharging(true)
                .setRequiresBatteryNotLow(true)
                .build()

            request = OneTimeWorkRequestBuilder<CleanCacheWorker>()
                .setInputData(data)
                .setConstraints(constraints)
                .setInitialDelay(5, TimeUnit.SECONDS)
                .build()

            val wm = WorkManager.getInstance(this)

            wm.enqueue(request!!)

            wm.getWorkInfoByIdLiveData(request!!.id)
                .observe(this) { info ->

                    if (info == null) return@observe

                    tvResult.text = "État : ${info.state}"

                    if (info.state == WorkInfo.State.SUCCEEDED) {
                        val deleted = info.outputData.getInt("deleted", 0)
                        tvResult.text = "$deleted fichiers supprimés"
                    }
                }
        }

        btnCancel.setOnClickListener {

            request?.let {
                WorkManager.getInstance(this)
                    .cancelWorkById(it.id)
            }

            tvResult.text = "Nettoyage annulé"
        }
    }

    override fun onResume() {
        super.onResume()

        val tvResult = findViewById<TextView>(R.id.tvResult)

        val prefs = getSharedPreferences(
            "CleanPhonePrefs",
            MODE_PRIVATE
        )

        val result = prefs.getString("last_result", "aucun")

        tvResult.text = "Dernier nettoyage : $result"
    }
}