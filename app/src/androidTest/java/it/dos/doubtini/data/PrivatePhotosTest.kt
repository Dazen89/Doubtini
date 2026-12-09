package it.dos.doubtini.data

import android.graphics.*
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.math.abs

/** Images are generated in the test sandbox; no personal gallery or production files are used. */
@RunWith(AndroidJUnit4::class)
class PrivatePhotosTest : DatabaseTestBase() {
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir, "phase3-photo-test-$token")
    private val sources = File(context.cacheDir, "phase3-source-test-$token")
    private val captures = File(context.cacheDir, "photo_capture/phase3-test-$token")
    private val owner = UUID.randomUUID().toString()
    private lateinit var storage: PrivatePhotoStorage

    @Before fun prepareStorage() {
        sources.mkdirs()
        storage = PrivatePhotoStorage(context, root, captures)
        repository = RoomDiaryRepository(database, storage)
        storage.retainDraft(owner)
    }
    @After fun deleteSyntheticFiles() {
        storage.releaseDraft(owner)
        listOf(root, sources, captures).forEach { it.deleteRecursively() }
    }
    private fun source(width: Int = 120, height: Int = 80): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW).forEachIndexed { index, color ->
            paint.color = color
            val x = (index % 2) * width / 2f; val y = (index / 2) * height / 2f
            canvas.drawRect(x, y, x + width / 2f, y + height / 2f, paint)
        }
        return File(sources, "synthetic-${UUID.randomUUID()}.jpg").also { file ->
            file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)) }
            bitmap.recycle()
        }
    }
    private fun saved(name: String) = File(root, "saved/$name")
    private fun draft(photo: StagedPhoto) = File(root, "drafts/${photo.ownerId}/${photo.name}")
    private suspend fun stage(file: File = source()) = storage.stage(owner, Uri.fromFile(file))
    private fun assertColor(expected: Int, actual: Int) {
        assertTrue("Synthetic quadrant must retain its orientation", abs(Color.red(expected) - Color.red(actual)) < 30 &&
            abs(Color.green(expected) - Color.green(actual)) < 30 && abs(Color.blue(expected) - Color.blue(actual)) < 30)
    }

    @Test fun allEightExifOrientationsAreNormalizedAndPersonalMetadataIsStripped() = runBlocking {
        val expected = listOf(
            listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW),
            listOf(Color.GREEN, Color.RED, Color.YELLOW, Color.BLUE),
            listOf(Color.YELLOW, Color.BLUE, Color.GREEN, Color.RED),
            listOf(Color.BLUE, Color.YELLOW, Color.RED, Color.GREEN),
            listOf(Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW),
            listOf(Color.BLUE, Color.RED, Color.YELLOW, Color.GREEN),
            listOf(Color.YELLOW, Color.GREEN, Color.BLUE, Color.RED),
            listOf(Color.GREEN, Color.YELLOW, Color.RED, Color.BLUE),
        )
        (1..8).forEach { orientation ->
            val original = source()
            ExifInterface(original).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                setAttribute(ExifInterface.TAG_MAKE, "SYNTHETIC CAMERA")
                setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, "2024:01:02 03:04:05")
                setLatLong(0.0, 0.0) // Synthetic, never a user's position.
                saveAttributes()
            }
            val bytes = original.readBytes()
            val photo = stage(original)
            val bitmap = BitmapFactory.decodeFile(draft(photo).path)
            assertEquals(if (orientation >= 5) 80 else 120, bitmap.width)
            assertEquals(if (orientation >= 5) 120 else 80, bitmap.height)
            expected[orientation - 1].forEachIndexed { index, color ->
                assertColor(color, bitmap.getPixel(if (index % 2 == 0) bitmap.width / 4 else bitmap.width * 3 / 4,
                    if (index / 2 == 0) bitmap.height / 4 else bitmap.height * 3 / 4))
            }
            bitmap.recycle()
            val exif = ExifInterface(draft(photo))
            listOf(ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_MAKE,
                ExifInterface.TAG_DATETIME_ORIGINAL).forEach { assertNull(exif.getAttribute(it)) }
            assertFalse(exif.hasThumbnail())
            assertArrayEquals(bytes, original.readBytes())
        }
    }

    @Test fun largeImagesRetain3200PixelDetailAndTransparentPixelsBecomeWhite() = runBlocking {
        val photo = stage(source(4000, 1000))
        val bitmap = BitmapFactory.decodeFile(draft(photo).path)
        assertEquals(3200, bitmap.width); assertEquals(800, bitmap.height)
        assertColor(Color.RED, bitmap.getPixel(400, 200)); bitmap.recycle()
        val transparent = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        val png = File(sources, "synthetic-transparent.png")
        png.outputStream().use { transparent.compress(Bitmap.CompressFormat.PNG, 100, it) }
        transparent.recycle()
        val normalized = BitmapFactory.decodeFile(draft(stage(png)).path)
        assertColor(Color.WHITE, normalized.getPixel(20, 20)); normalized.recycle()
    }

    @Test fun photoIsIndependentPersistentAndPreviewableAfterSourceDeletionAndDatabaseReopen() = runBlocking {
        val original = source(); val photo = stage(original)
        val p = product(); val experience = experience(20, p)
        assertFalse(repository.addExperience(experience, p, photoChange = PhotoChange.Replace(photo)).cleanupPending)
        val name = repository.getExperience(experience.id)!!.photoPath!!
        assertTrue(saved(name).isFile); assertFalse(draft(photo).exists())
        original.delete() // Test owns this synthetic source; production code never does this.
        database.close()
        database = DoubtiniDatabase.builder(context, databaseName).build()
        storage = PrivatePhotoStorage(context, root, captures)
        repository = RoomDiaryRepository(database, storage)
        assertTrue(repository.cleanupOrphanPhotos())
        assertEquals(name, repository.getExperience(experience.id)!!.photoPath)
        storage.previewSaved(name).recycle()
    }

    @Test fun replaceRemoveDeleteAndVenueCascadeCollectOnlyUnreferencedPrivateFiles() = runBlocking {
        val p = product(); val v = venue(); val first = experience(20, p, v)
        repository.addExperience(first, p, v, PhotoChange.Replace(stage()))
        val old = repository.getExperience(first.id)!!; val oldFile = saved(old.photoPath!!)
        val replacement = stage()
        repository.updateExperience(old.copy(rating = 9), old.updatedAt, photoChange = PhotoChange.Replace(replacement))
        val updated = repository.getExperience(first.id)!!
        assertFalse(oldFile.exists()); assertTrue(saved(updated.photoPath!!).exists())
        repository.updateExperience(updated, updated.updatedAt, photoChange = PhotoChange.Remove)
        assertNull(repository.getExperience(first.id)!!.photoPath); assertFalse(saved(updated.photoPath!!).exists())
        val second = experience(21, p, v); val unrelated = experience(22, p)
        repository.addExperience(second, photoChange = PhotoChange.Replace(stage()))
        repository.addExperience(unrelated, photoChange = PhotoChange.Replace(stage()))
        val cascadeFile = saved(repository.getExperience(second.id)!!.photoPath!!)
        val unrelatedFile = saved(repository.getExperience(unrelated.id)!!.photoPath!!)
        repository.deleteVenue(v.id)
        assertFalse(cascadeFile.exists()); assertTrue(unrelatedFile.exists())
        assertNotNull(repository.getProduct(p.id))
        repository.deleteExperience(unrelated.id)
        assertFalse(unrelatedFile.exists())
    }

    @Test fun sharedPhotoReferenceAndOldPhotoSurviveFailedReplacementTransaction() = runBlocking {
        val p = product(); val first = experience(20, p)
        repository.addExperience(first, p, photoChange = PhotoChange.Replace(stage()))
        val savedExperience = repository.getExperience(first.id)!!
        val file = saved(savedExperience.photoPath!!)
        // A synthetic shared reference exercises defensive cleanup (ordinary UI creates independent copies).
        database.openHelper.writableDatabase.execSQL(
            "INSERT INTO experiences (id,product_id,venue_id,consumed_at,rating,price_cents,notes,photo_path,created_at,updated_at) SELECT ?,product_id,venue_id,consumed_at,rating,price_cents,notes,photo_path,created_at,updated_at FROM experiences WHERE id = ?",
            arrayOf(id(21), first.id))
        assertEquals(savedExperience.photoPath, repository.getExperience(id(21))!!.photoPath)
        val nextDraft = stage()
        val duplicateVenue = venue(); repository.addVenue(duplicateVenue)
        assertRejected { repository.updateExperience(savedExperience.copy(venueId = duplicateVenue.id),
            savedExperience.updatedAt, newVenue = duplicateVenue, photoChange = PhotoChange.Replace(nextDraft)) }
        assertEquals(savedExperience, repository.getExperience(first.id)); assertTrue(file.exists())
        assertTrue(draft(nextDraft).exists()) // Retry remains possible.
        assertEquals(1, File(root, "saved").listFiles()!!.size)
        repository.deleteExperience(first.id)
        assertTrue(file.exists())
        repository.deleteExperience(id(21))
        assertFalse(file.exists())
    }

    @Test fun cleanupFailureAfterCommitIsReportedAndRetriedWithoutLosingSavedData() = runBlocking {
        var failCleanup = true
        val controlled = object : PhotoFiles by storage {
            override suspend fun cleanup(referencedNames: Set<String>): Boolean =
                if (failCleanup) throw IOException("Synthetic cleanup failure") else storage.cleanup(referencedNames)
        }
        repository = RoomDiaryRepository(database, controlled)
        val p = product(); val first = experience(20, p)
        val result = repository.addExperience(first, p, photoChange = PhotoChange.Replace(stage()))
        assertTrue(result.cleanupPending)
        val name = repository.getExperience(first.id)!!.photoPath!!
        assertTrue(saved(name).exists())
        failCleanup = false
        assertTrue(repository.cleanupOrphanPhotos()); assertTrue(saved(name).exists())
        failCleanup = true
        assertTrue(repository.deleteExperience(first.id).cleanupPending)
        assertTrue(saved(name).exists()); assertNull(repository.getExperience(first.id))
        failCleanup = false
        assertTrue(repository.cleanupOrphanPhotos()); assertFalse(saved(name).exists())
    }

    @Test fun promotionFailureOrMissingDraftDoesNotCreateRowsOrAlterSavedExperience() = runBlocking {
        val p = product(); val first = experience(20, p)
        val controlled = object : PhotoFiles by storage {
            override suspend fun promote(photo: StagedPhoto): String = throw IOException("Synthetic full storage")
        }
        repository = RoomDiaryRepository(database, controlled)
        val photo = stage()
        assertRejected { repository.addExperience(first, p, photoChange = PhotoChange.Replace(photo)) }
        assertNull(repository.getExperience(first.id)); assertNull(repository.getProduct(p.id))
        assertTrue(draft(photo).exists())
        repository = RoomDiaryRepository(database, storage)
        repository.addExperience(first, p)
        assertRejected { repository.updateExperience(first, first.updatedAt,
            photoChange = PhotoChange.Replace(StagedPhoto(owner, UUID.randomUUID().toString() + ".jpg"))) }
        assertEquals(first, repository.getExperience(first.id))
    }

    @Test fun orphanFinalsAndExpiredUnleasedDraftsAreCollectedButActiveDraftsAndOriginalsSurvive() = runBlocking {
        val original = source(); val photo = stage(original)
        val orphan = storage.promote(photo)
        val ownerFolder = draft(photo).parentFile!!
        ownerFolder.setLastModified(System.currentTimeMillis() - PrivatePhotoStorage.DRAFT_RETENTION_MS - 1000)
        assertTrue(repository.cleanupOrphanPhotos())
        assertFalse(saved(orphan).exists()); assertTrue(draft(photo).exists()); assertTrue(original.exists())
        storage.releaseDraft(owner)
        assertTrue(repository.cleanupOrphanPhotos()); assertFalse(draft(photo).exists())
    }

    @Test fun cameraCancellationAndCorruptImportRemoveOnlyOwnedTemporaryFiles() = runBlocking {
        val capture = storage.createCapture(owner)
        assertEquals("content", capture.uri.scheme)
        context.contentResolver.openOutputStream(capture.uri)!!.use { it.write(byteArrayOf(1, 2, 3)) }
        storage.cancelCapture(owner, capture.name)
        assertFalse(File(captures, "$owner/${capture.name}").exists())
        storage.cancelCapture(owner, capture.name) // Idempotent.
        val corrupt = File(sources, "synthetic-corrupt.jpg").apply { writeText("not an image") }
        assertRejected { stage(corrupt) }
        assertEquals("not an image", corrupt.readText())
        assertTrue(File(root, "drafts/$owner").listFiles().orEmpty().isEmpty())
        val badCapture = storage.createCapture(owner)
        assertRejected { storage.importCapture(owner, badCapture.name) }
        assertFalse(File(captures, "$owner/${badCapture.name}").exists())
        assertRejected { storage.previewSaved("../outside.jpg") }
        assertRejected { storage.stage("../outside", Uri.fromFile(corrupt)) }
    }

    @Test fun sourceByteLimitAndSavedDirectoryIoErrorAreHandledWithoutDatabaseWrite() = runBlocking {
        val tooLarge = File(sources, "synthetic-too-large.jpg")
        java.io.RandomAccessFile(tooLarge, "rw").use { it.setLength(PrivatePhotoStorage.MAX_SOURCE_BYTES + 1) }
        assertRejected { stage(tooLarge) }
        val photo = stage()
        File(root, "saved").writeText("Synthetic obstruction")
        val p = product(); val first = experience(20, p)
        assertRejected { repository.addExperience(first, p, photoChange = PhotoChange.Replace(photo)) }
        assertNull(repository.getExperience(first.id)); assertTrue(draft(photo).exists())
    }

    @Test fun confirmedVenueDeletionReportsCleanupFailureAndPreservesPhotosInOtherContexts() = runBlocking {
        val p = product(); val v = venue(); val atVenue = experience(20,p,v); val elsewhere = experience(21,p)
        repository.addExperience(atVenue,p,v,PhotoChange.Replace(stage()))
        repository.addExperience(elsewhere,photoChange = PhotoChange.Replace(stage()))
        val removedFile = saved(repository.getExperience(atVenue.id)!!.photoPath!!)
        val keptFile = saved(repository.getExperience(elsewhere.id)!!.photoPath!!)
        var fail = true
        val controlled = object : PhotoFiles by storage {
            override suspend fun cleanup(referencedNames: Set<String>): Boolean =
                if (fail) throw IOException("Synthetic cleanup failure") else storage.cleanup(referencedNames)
        }
        repository = RoomDiaryRepository(database,controlled)
        assertTrue(repository.deleteVenue(v.id,v.updatedAt,1).cleanupPending)
        assertNull(repository.getVenue(v.id)); assertNull(repository.getExperience(atVenue.id))
        assertNotNull(repository.getProduct(p.id)); assertEquals(elsewhere.copy(photoPath = repository.getExperience(elsewhere.id)!!.photoPath),
            repository.getExperience(elsewhere.id))
        assertTrue(removedFile.exists()); assertTrue(keptFile.exists())
        fail = false; assertTrue(repository.cleanupOrphanPhotos())
        assertFalse(removedFile.exists()); assertTrue(keptFile.exists())
        val thumbnail = storage.thumbnailSaved(keptFile.name)
        assertTrue(thumbnail.width <= 320 && thumbnail.height <= 320); thumbnail.recycle()
    }
}
