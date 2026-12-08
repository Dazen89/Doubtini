package it.dos.doubtini.domain

object ManagedPhoto {
    private val pattern = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.jpg")
    fun isValidName(name: String) = pattern.matches(name)
}

data class StagedPhoto(val ownerId: String, val name: String)

sealed interface PhotoChange {
    data object Keep : PhotoChange
    data object Remove : PhotoChange
    data class Replace(val photo: StagedPhoto) : PhotoChange
}

data class WriteOutcome(val cleanupPending: Boolean = false)

class ExperienceConflictException : IllegalStateException("Experience changed or was removed")

/** Filesystem operations used by the repository. All implementations must confine file names. */
interface PhotoFiles {
    suspend fun promote(photo: StagedPhoto): String
    suspend fun discard(photo: StagedPhoto)
    suspend fun cleanup(referencedNames: Set<String>): Boolean
}

/** Used by non-photo persistence tests; refuses operations requiring a private photo store. */
internal object NoPhotoFiles : PhotoFiles {
    override suspend fun promote(photo: StagedPhoto): String = error("Photo storage is unavailable")
    override suspend fun discard(photo: StagedPhoto) = Unit
    override suspend fun cleanup(referencedNames: Set<String>): Boolean {
        check(referencedNames.isEmpty()) { "Photo storage is unavailable" }
        return true
    }
}
