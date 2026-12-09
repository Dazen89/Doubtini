package it.dos.doubtini

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.location.AndroidLocationGateway
import it.dos.doubtini.domain.LocationPermission
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationPlatformTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    @Suppress("DEPRECATION")
    @Test fun installedManifestAllowsOnlyOptionalForegroundLocationWithoutServicesOrInternet() {
        val info = context.packageManager.getPackageInfo(context.packageName,PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES)
        val permissions = info.requestedPermissions.orEmpty().toSet()
        assertTrue(Manifest.permission.ACCESS_FINE_LOCATION in permissions)
        assertTrue(Manifest.permission.ACCESS_COARSE_LOCATION in permissions)
        assertFalse(Manifest.permission.ACCESS_BACKGROUND_LOCATION in permissions)
        assertFalse(Manifest.permission.FOREGROUND_SERVICE_LOCATION in permissions)
        assertFalse(Manifest.permission.INTERNET in permissions)
        assertEquals(setOf("androidx.room.MultiInstanceInvalidationService"),info.services.orEmpty().map { it.name }.toSet())
        assertTrue(info.services.orEmpty().none { it.exported })
        if (android.os.Build.VERSION.SDK_INT >= 29) assertTrue(info.services.orEmpty().none {
            it.foregroundServiceType and android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION != 0
        })
        val feature = context.packageManager.getPackageInfo(context.packageName,PackageManager.GET_CONFIGURATIONS)
            .reqFeatures.orEmpty().single { it.name == PackageManager.FEATURE_LOCATION }
        assertEquals(0,feature.flags and android.content.pm.FeatureInfo.FLAG_REQUIRED)
    }
    @Suppress("DEPRECATION", "MissingPermission")
    @SdkSuppress(minSdkVersion = 29)
    @Test fun androidAdapterUsesSyntheticFixKeepsImpreciseResultAndCancelsPendingFix(): Unit = runBlocking {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.grantRuntimePermission(context.packageName,Manifest.permission.ACCESS_COARSE_LOCATION)
        automation.grantRuntimePermission(context.packageName,Manifest.permission.ACCESS_FINE_LOCATION)
        val manager = context.getSystemService(LocationManager::class.java)
        val provider = "doubtini_synthetic_test"
        val secondProvider = "doubtini_synthetic_pending"
        fun shell(command: String): String =
            android.os.ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes().toString(Charsets.UTF_8) }
        shell("appops set ${context.packageName} android:mock_location allow 2>&1")
        shell("appops set --uid ${context.packageName} android:mock_location allow 2>&1")
        val mode = context.getSystemService(android.app.AppOpsManager::class.java)
            .unsafeCheckOpNoThrow(android.app.AppOpsManager.OPSTR_MOCK_LOCATION,context.applicationInfo.uid,context.packageName)
        assertEquals(android.app.AppOpsManager.MODE_ALLOWED,mode)
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            manager.addTestProvider(provider,false,false,false,false,true,true,true,Criteria.POWER_LOW,Criteria.ACCURACY_FINE)
            manager.setTestProviderEnabled(provider,true)
            val gateway = AndroidLocationGateway(context,listOf(provider))
            assertEquals(LocationPermission.PRECISE,gateway.permission())
            val value = async { gateway.currentFix() }
            manager.setTestProviderLocation(provider,Location(provider).apply {
                latitude = 0.0; longitude = 0.0; accuracy = 8f
                time = System.currentTimeMillis(); elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            })
            val fix = withTimeout(15_000) { value.await() }
            assertNotNull(fix); assertEquals(0.0,fix!!.latitude,0.0); assertEquals(0.0,fix.longitude,0.0)
            // A disabled provider returns no fix; no fallback to another real provider.
            manager.setTestProviderEnabled(provider,false)
            assertNull(gateway.currentFix())
            manager.removeTestProvider(provider)
            manager.addTestProvider(provider,false,false,false,false,true,true,true,Criteria.POWER_LOW,Criteria.ACCURACY_FINE)
            manager.setTestProviderEnabled(provider,true)
            manager.addTestProvider(secondProvider,false,false,false,false,true,true,true,Criteria.POWER_LOW,Criteria.ACCURACY_FINE)
            manager.setTestProviderEnabled(secondProvider,true)
            val imprecise = async { AndroidLocationGateway(context,listOf(provider,secondProvider)).currentFix() }
            manager.setTestProviderLocation(provider,Location(provider).apply {
                latitude = 0.0; longitude = 0.0; accuracy = 500f
                time = System.currentTimeMillis(); elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            })
            assertEquals(500.0,withTimeout(15_000) { imprecise.await() }!!.accuracyMeters,0.0)
            manager.removeTestProvider(provider)
            manager.addTestProvider(provider,false,false,false,false,true,true,true,Criteria.POWER_LOW,Criteria.ACCURACY_FINE)
            manager.setTestProviderEnabled(provider,true)
            val pending = launch(start = CoroutineStart.UNDISPATCHED) { gateway.currentFix() }
            yield()
            assertTrue(pending.isActive)
            pending.cancelAndJoin(); assertTrue(pending.isCancelled)
        } finally {
            runCatching { manager.removeTestProvider(provider) }
            runCatching { manager.removeTestProvider(secondProvider) }
            scenario.close()
            shell("appops set --uid ${context.packageName} android:mock_location default")
            shell("appops set ${context.packageName} android:mock_location default")
        }
    }
}
