package it.dos.doubtini

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.ui.experience.PrivateTakePicture
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

@RunWith(AndroidJUnit4::class)
class PhotoPrivacyTest {
    private val context = ApplicationProvider.getApplicationContext<DoubtiniApplication>()

    @Suppress("DEPRECATION")
    @Test fun photoSupportDoesNotAddBroadPermissionsOrExportPrivateStorage() {
        val info = context.packageManager.getPackageInfo(context.packageName,
            PackageManager.GET_PROVIDERS or PackageManager.GET_PERMISSIONS)
        val forbidden = setOf("android.permission.CAMERA", "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_IMAGES",
            "android.permission.ACCESS_BACKGROUND_LOCATION", "android.permission.INTERNET")
        assertTrue(info.requestedPermissions.orEmpty().none { it in forbidden })
        val provider = info.providers.orEmpty().single { it.authority == "${context.packageName}.photos" }
        assertFalse(provider.exported); assertTrue(provider.grantUriPermissions)
    }

    @Test fun fileProviderExposesOnlyTheTemporaryCameraDirectory() {
        val paths = mutableListOf<Pair<String, String?>>()
        context.resources.getXml(R.xml.photo_capture_paths).use { xml ->
            while (xml.eventType != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType == XmlPullParser.START_TAG && xml.name != "paths") {
                    paths.add(xml.name to xml.getAttributeValue(null, "path"))
                }
                xml.next()
            }
        }
        assertEquals(listOf("cache-path" to "photo_capture/"), paths)
    }

    @Test fun cameraIntentGrantsOnlyTheControlledDestinationUri() {
        val uri = Uri.parse("content://${context.packageName}.photos/camera_capture/synthetic.jpg")
        val intent = PrivateTakePicture().createIntent(context, uri)
        assertEquals(MediaStore.ACTION_IMAGE_CAPTURE, intent.action)
        @Suppress("DEPRECATION")
        assertEquals(uri, intent.getParcelableExtra<Uri>(MediaStore.EXTRA_OUTPUT))
        assertEquals(uri, intent.clipData!!.getItemAt(0).uri)
        assertEquals(1, intent.clipData!!.itemCount)
        val grants = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        assertEquals(grants, intent.flags and grants)
        assertEquals(0, intent.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
    }
}
