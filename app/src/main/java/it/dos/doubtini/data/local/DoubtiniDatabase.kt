package it.dos.doubtini.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import it.dos.doubtini.data.local.dao.ExperienceDao
import it.dos.doubtini.data.local.dao.ProductDao
import it.dos.doubtini.data.local.dao.StatisticsDao
import it.dos.doubtini.data.local.dao.VenueDao
import it.dos.doubtini.data.local.entity.ExperienceEntity
import it.dos.doubtini.data.local.entity.ProductEntity
import it.dos.doubtini.data.local.entity.VenueEntity

@Database(
    entities = [ProductEntity::class, VenueEntity::class, ExperienceEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class DoubtiniDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun venueDao(): VenueDao
    abstract fun experienceDao(): ExperienceDao
    abstract fun statisticsDao(): StatisticsDao

    companion object {
        const val NAME = "doubtini.db"

        // Shared by production and tests. Never opt into destructive migration or main-thread I/O.
        fun builder(context: Context, name: String = NAME): Builder<DoubtiniDatabase> =
            Room.databaseBuilder(context.applicationContext, DoubtiniDatabase::class.java, name)
                .addCallback(IntegrityCallback)

        fun build(context: Context): DoubtiniDatabase = builder(context).build()
    }
}

internal object IntegrityCallback : RoomDatabase.Callback() {
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        // Configure the Android connection pool, including WAL reader connections.
        // Room's generated PRAGMA enables enforcement on its writer connection.
        db.setForeignKeyConstraintsEnabled(true)
        // Room has no CHECK annotation. Versioned triggers complement its generated schema/FKs.
        SchemaGuards.install(db)
    }
}
