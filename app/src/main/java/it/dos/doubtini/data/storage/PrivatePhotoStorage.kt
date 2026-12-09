package it.dos.doubtini.data.storage

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import it.dos.doubtini.domain.DataValidation
import it.dos.doubtini.domain.ManagedPhoto
import it.dos.doubtini.domain.PhotoFiles
import it.dos.doubtini.domain.StagedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.roundToInt

data class CameraCapture(val name: String, val uri: Uri)

/** Persistent normalized photos and recoverable editor drafts, confined to app-owned directories. */
class PrivatePhotoStorage(
    private val context: Context,
    private val root: File = File(context.filesDir, "experience_photos"),
    private val captureRoot: File = File(context.cacheDir, "photo_capture"),
) : PhotoFiles {
    private val savedRoot = File(root, "saved")
    private val draftsRoot = File(root, "drafts")
    private val activeDrafts = ConcurrentHashMap.newKeySet<String>()
    private val discardedDrafts = ConcurrentHashMap.newKeySet<String>()
    private val importLock = Mutex()

    fun retainDraft(owner: String) {
        DataValidation.id(owner)
        activeDrafts.add(owner)
    }

    fun releaseDraft(owner: String) { activeDrafts.remove(owner) }

    suspend fun createCapture(owner: String): CameraCapture = withContext(Dispatchers.IO) {
        val name = newName()
        val file = ownedFile(ownerDirectory(captureRoot, owner), name)
        if (!file.createNewFile()) throw IOException("Capture already exists")
        CameraCapture(name, FileProvider.getUriForFile(context, context.packageName + ".photos", file))
    }

    suspend fun importCapture(owner: String, name: String): StagedPhoto {
        val source = withContext(Dispatchers.IO) { ownedFile(ownerDirectory(captureRoot, owner), name) }
        return try {
            stage(owner, Uri.fromFile(source))
        } finally {
            cancelCapture(owner, name)
        }
    }

    suspend fun cancelCapture(owner: String, name: String) = withContext(Dispatchers.IO) {
        val file = ownedFile(ownerDirectory(captureRoot, owner), name)
        context.revokeUriPermission(FileProvider.getUriForFile(context, context.packageName + ".photos", file),
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        deleteOwned(file)
    }

    suspend fun captureUri(owner: String, name: String): Uri = withContext(Dispatchers.IO) {
        val file = ownedFile(ownerDirectory(captureRoot, owner), name)
        if (!file.exists()) throw IOException("Capture no longer available")
        FileProvider.getUriForFile(context, context.packageName + ".photos", file)
    }

    suspend fun stage(owner: String, source: Uri): StagedPhoto = withContext(Dispatchers.IO) {
        importLock.withLock {
            val directory = ownerDirectory(draftsRoot, owner)
            val raw = File(directory, "raw-${UUID.randomUUID()}.input")
            val name = newName()
            val temporary = File(directory, "$name.tmp")
            val output = ownedFile(directory, name)
            try {
                context.contentResolver.openInputStream(source)?.use { input ->
                    FileOutputStream(raw).use { stream ->
                        val buffer = ByteArray(32 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > MAX_SOURCE_BYTES) throw IOException("Image exceeds source limit")
                            stream.write(buffer, 0, count)
                        }
                    }
                } ?: throw IOException("Image cannot be read")
                normalize(raw, temporary)
                if (!temporary.renameTo(output)) throw IOException("Draft cannot be finalized")
                StagedPhoto(owner, name)
            } catch (error: OutOfMemoryError) {
                output.delete()
                throw IOException("Image exceeds memory limit", error)
            } catch (error: Exception) {
                output.delete()
                throw error
            } finally {
                raw.delete()
                temporary.delete()
            }
        }
    }

    override suspend fun promote(photo: StagedPhoto): String = withContext(Dispatchers.IO) {
        val input = ownedFile(ownerDirectory(draftsRoot, photo.ownerId), photo.name)
        if (!input.isFile) throw IOException("Draft is no longer available")
        val name = newName()
        ensureDirectory(savedRoot)
        val output = ownedFile(savedRoot, name)
        val temporary = File(savedRoot, "$name.tmp")
        try {
            FileOutputStream(temporary).use { stream ->
                input.inputStream().use { it.copyTo(stream) }
                stream.fd.sync()
            }
            if (!temporary.renameTo(output)) throw IOException("Photo cannot be finalized")
            // Keep the draft until its database transaction commits; errors can be retried.
            name
        } finally {
            temporary.delete()
        }
    }

    override suspend fun discard(photo: StagedPhoto) = withContext(Dispatchers.IO) {
        deleteOwned(ownedFile(ownerDirectory(draftsRoot, photo.ownerId), photo.name))
    }

    suspend fun discardOwner(owner: String): Boolean = withContext(Dispatchers.IO) {
        DataValidation.id(owner)
        discardedDrafts.add(owner)
        val success = deleteDirectoryFiles(File(draftsRoot, owner)) and
            deleteDirectoryFiles(File(captureRoot, owner))
        if (success) discardedDrafts.remove(owner)
        success
    }

    suspend fun previewSaved(name: String): Bitmap = withContext(Dispatchers.IO) {
        decodePreview(ownedFile(savedRoot, name))
    }

    suspend fun thumbnailSaved(name: String): Bitmap = withContext(Dispatchers.IO) {
        decodePreview(ownedFile(savedRoot, name), 320)
    }

    suspend fun previewDraft(photo: StagedPhoto): Bitmap = withContext(Dispatchers.IO) {
        decodePreview(ownedFile(ownerDirectory(draftsRoot, photo.ownerId), photo.name))
    }

    /** Called under the repository's write lock; never collects a promoted file before DB commit. */
    override suspend fun cleanup(referencedNames: Set<String>): Boolean = withContext(Dispatchers.IO) {
        var success = true
        val savedFiles = savedRoot.listFiles()
        if (savedRoot.exists() && savedFiles == null) success = false
        savedFiles?.forEach { file ->
            val managed = ManagedPhoto.isValidName(file.name)
            val temporary = file.name.endsWith(".tmp") &&
                ManagedPhoto.isValidName(file.name.removeSuffix(".tmp"))
            if ((managed && file.name !in referencedNames) || temporary) {
                if (!runCatching { deleteOwned(file) }.isSuccess) success = false
            }
        }
        val expiry = System.currentTimeMillis() - DRAFT_RETENTION_MS
        listOf(draftsRoot, captureRoot).forEach { parent ->
            val directories = parent.listFiles()
            if (parent.exists() && directories == null) success = false
            directories?.filter { it.isDirectory }?.forEach { directory ->
                val owner = directory.name
                val validOwner = runCatching { DataValidation.id(owner) }.isSuccess
                if (validOwner && (owner in discardedDrafts ||
                    (owner !in activeDrafts && directory.lastModified() < expiry))) {
                    if (!deleteDirectoryFiles(directory)) success = false
                }
            }
        }
        success
    }

    private fun normalize(source: File, output: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, bounds)
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0 || width.toLong() * height > MAX_SOURCE_PIXELS) {
            throw IOException("Image dimensions are invalid")
        }
        var sample = 1
        while (width / sample > MAX_EDGE * 2 || height / sample > MAX_EDGE * 2 ||
            (width / sample).toLong() * (height / sample) > MAX_DECODE_PIXELS) sample *= 2
        val decoded = BitmapFactory.decodeFile(source.path, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }) ?: throw IOException("Image cannot be decoded")
        var oriented: Bitmap? = null
        var scaled: Bitmap? = null
        var opaque: Bitmap? = null
        try {
            val orientation = ExifInterface(source).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            oriented = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height,
                orientationMatrix(orientation), true)
            val ratio = minOf(1.0, MAX_EDGE.toDouble() / max(oriented.width, oriented.height))
            scaled = if (ratio < 1.0) Bitmap.createScaledBitmap(oriented,
                max(1, (oriented.width * ratio).roundToInt()),
                max(1, (oriented.height * ratio).roundToInt()), true) else oriented
            val encoded = if (scaled.hasAlpha()) {
                Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888).also {
                    opaque = it
                    Canvas(it).apply { drawColor(Color.WHITE); drawBitmap(scaled, 0f, 0f, null) }
                }
            } else scaled
            FileOutputStream(output).use {
                // Re-encoding pixels writes no source EXIF/GPS, thumbnails, camera or date metadata.
                if (!encoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) {
                    throw IOException("Image cannot be encoded")
                }
                it.fd.sync()
            }
        } finally {
            setOfNotNull(decoded, oriented, scaled, opaque).forEach { it.recycle() }
        }
    }

    private fun decodePreview(file: File, maxEdge: Int = 1280): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Photo unavailable")
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxEdge) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: throw IOException("Photo unavailable")
    }

    private fun ownerDirectory(parent: File, owner: String): File {
        DataValidation.id(owner)
        return File(parent, owner).also { ensureDirectory(it) }
    }

    private fun ensureDirectory(directory: File) {
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Private storage unavailable")
    }

    private fun ownedFile(directory: File, name: String): File {
        require(ManagedPhoto.isValidName(name)) { "Invalid managed file name" }
        val file = File(directory, name)
        check(file.canonicalFile.parentFile == directory.canonicalFile) { "Invalid private path" }
        return file
    }

    private fun deleteOwned(file: File) {
        if (file.exists() && !file.delete()) throw IOException("Private cleanup pending")
    }

    private fun deleteDirectoryFiles(directory: File): Boolean {
        if (!directory.exists()) return true
        var success = true
        directory.listFiles()?.forEach { file ->
            // No recursive deletion or traversal outside the one app-created owner directory.
            if (!file.isFile || file.canonicalFile.parentFile != directory.canonicalFile ||
                !runCatching { deleteOwned(file) }.isSuccess) success = false
        }
        if (success && !directory.delete() && directory.exists()) success = false
        return success
    }

    private fun newName() = UUID.randomUUID().toString() + ".jpg"

    companion object {
        const val MAX_EDGE = 3200
        const val JPEG_QUALITY = 92
        const val MAX_SOURCE_BYTES = 32L * 1024 * 1024
        private const val MAX_SOURCE_PIXELS = 120_000_000L
        private const val MAX_DECODE_PIXELS = 12_000_000L
        const val DRAFT_RETENTION_MS = 7L * 24 * 60 * 60 * 1000

        internal fun orientationMatrix(orientation: Int) = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(-90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
            }
        }
    }
}
