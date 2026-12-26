package com.homeoassist

import android.app.Application
import com.homeoassist.data.database.AppDatabase
import com.homeoassist.data.repository.RemedySeed
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HomoeoAssistApp : Application() {
    @Inject
    lateinit var database: AppDatabase

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            if (database.remedyDao().count() == 0) {
                database.remedyDao().insertAll(RemedySeed.items)
            }
        }
    }
}
