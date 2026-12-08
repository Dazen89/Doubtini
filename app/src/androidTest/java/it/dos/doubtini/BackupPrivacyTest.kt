package it.dos.doubtini

import android.content.pm.ApplicationInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

@RunWith(AndroidJUnit4::class)
class BackupPrivacyTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val excludedDomains = setOf("root", "file", "database", "sharedpref", "external",
        "device_root", "device_file", "device_database", "device_sharedpref")

    @Test fun installedManifestDisablesAutomaticBackupAndKeepsApplicationId() {
        assertEquals("it.dos.doubtini", context.packageName)
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test fun legacyRulesExcludeEveryPrivateStorageDomain() {
        assertEquals(excludedDomains, exclusions(R.xml.backup_rules).getValue("full-backup-content"))
    }

    @Test fun modernRulesExcludeCloudAndDeviceTransferSeparately() {
        val result = exclusions(R.xml.data_extraction_rules)
        assertEquals(excludedDomains, result.getValue("cloud-backup"))
        assertEquals(excludedDomains, result.getValue("device-transfer"))
    }

    private fun exclusions(resource: Int): Map<String, Set<String>> {
        val result = mutableMapOf<String, MutableSet<String>>()
        val stack = mutableListOf<String>()
        context.resources.getXml(resource).use { xml ->
            while (xml.eventType != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType == XmlPullParser.START_TAG) {
                    if (xml.name == "include") fail("Automatic backup must not include any data")
                    if (xml.name == "exclude") {
                        assertEquals(".", xml.getAttributeValue(null, "path"))
                        result.getOrPut(stack.last()) { mutableSetOf() }
                            .add(xml.getAttributeValue(null, "domain"))
                    }
                    stack.add(xml.name)
                } else if (xml.eventType == XmlPullParser.END_TAG) {
                    stack.removeAt(stack.lastIndex)
                }
                xml.next()
            }
        }
        return result
    }
}
