package it.dos.doubtini.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.domain.Experience
import it.dos.doubtini.domain.Product
import it.dos.doubtini.domain.ProductCategory
import it.dos.doubtini.domain.Venue
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import java.util.UUID

abstract class DatabaseTestBase {
    protected val context: Context = ApplicationProvider.getApplicationContext()
    protected val databaseName = "phase2-test-${UUID.randomUUID()}.db"
    internal lateinit var database: DoubtiniDatabase
    internal lateinit var repository: RoomDiaryRepository

    @Before fun openDatabase() {
        database = DoubtiniDatabase.builder(context, databaseName).build()
        repository = RoomDiaryRepository(database)
    }

    @After fun deleteOnlyTestDatabase() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    protected fun id(value: Long) = UUID(0L, value).toString()
    protected fun product(number: Long = 1L) = Product(
        name = "Bevanda sintetica", category = ProductCategory.WINE,
        id = id(number), createdAt = 100L,
    )
    protected fun venue(number: Long = 10L) = Venue(
        name = "Locale sintetico", id = id(number), createdAt = 100L,
    )
    protected fun experience(
        number: Long, product: Product, venue: Venue? = null,
        rating: Int = 8, consumedAt: Long = number * 1_000L, createdAt: Long = 100L,
    ) = Experience(id = id(number), productId = product.id, venueId = venue?.id,
        rating = rating, consumedAt = consumedAt, createdAt = createdAt)

    protected suspend fun assertRejected(block: suspend () -> Unit) {
        assertNotNull("Write must fail", runCatching { block() }.exceptionOrNull())
    }
}
