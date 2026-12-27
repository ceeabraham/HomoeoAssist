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
            val existing = database.remedyDao().getAllRemedies().associateBy { it.name.lowercase() }
            RemedySeed.items.forEach { seed ->
                val current = existing[seed.name.lowercase()]
                if (current == null) {
                    database.remedyDao().insertAll(listOf(seed))
                } else {
                    database.remedyDao().updateRemedy(
                        current.copy(
                            aliases = seed.aliases,
                            remedyType = seed.remedyType,
                            keyNotes = seed.keyNotes,
                            complementary = seed.complementary,
                            antidotes = seed.antidotes,
                            inimical = seed.inimical,
                            followsWell = seed.followsWell,
                            durationOfAction = seed.durationOfAction,
                            miasm = seed.miasm,
                            thermals = seed.thermals
                        )
                    )
                }
            }
        }
    }
}
