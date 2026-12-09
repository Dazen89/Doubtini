package it.dos.doubtini

import android.app.Application
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.domain.DiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DoubtiniApplication : Application() {
    val recognitionPreferences by lazy { it.dos.doubtini.data.preferences.RecognitionDataStore(this) }
    val locationGateway by lazy { it.dos.doubtini.data.location.AndroidLocationGateway(this) }
    val photoStorage: PrivatePhotoStorage by lazy { PrivatePhotoStorage(this) }
    private val maintenanceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    // One database/repository per process. Opening/querying happens on Room's I/O executors.
    val repository: DiaryRepository by lazy {
        RoomDiaryRepository(DoubtiniDatabase.build(this), photoStorage)
    }

    override fun onCreate() {
        super.onCreate()
        maintenanceScope.launch {
            // Recovery is idempotent. DB/version failures are surfaced by the UI; never reset data.
            runCatching { repository.cleanupOrphanPhotos() }
        }
    }
}
