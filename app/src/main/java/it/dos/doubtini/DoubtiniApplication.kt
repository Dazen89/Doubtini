package it.dos.doubtini

import android.app.Application
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.domain.DiaryRepository

class DoubtiniApplication : Application() {
    // One database/repository per process. Opening/querying happens on Room's I/O executors.
    val repository: DiaryRepository by lazy {
        RoomDiaryRepository(DoubtiniDatabase.build(this))
    }
}
