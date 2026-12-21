package com.shapeshed.aerial.ui

import android.content.Context
import android.content.Intent
import android.content.pm.FeatureInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TvManifestTest {
    @Test
    fun mainActivityHasLeanbackLauncherAndBanner() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            .setPackage(context.packageName)

        val launchers = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)

        assertTrue(launchers.any { it.activityInfo.name == MainActivity::class.java.name })
        val applicationInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
        assertNotEquals(0, applicationInfo.banner)
    }

    @Test
    fun applicationIdAndLabelUseTvIdentity() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val applicationInfo = context.packageManager.getApplicationInfo(context.packageName, 0)

        assertEquals("com.marv_in1.aerial_tv.deviceTest", context.packageName)
        assertEquals(
            "Aerial TV",
            applicationInfo.loadLabel(context.packageManager).toString(),
        )
    }

    @Test
    fun tvFeaturesDoNotExcludeTouchDevices() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_CONFIGURATIONS,
        )
        val features = packageInfo.reqFeatures.orEmpty().associateBy { it.name }

        assertEquals(
            0,
            features.getValue("android.software.leanback").flags and FeatureInfo.FLAG_REQUIRED,
        )
        assertEquals(
            0,
            features.getValue("android.hardware.touchscreen").flags and FeatureInfo.FLAG_REQUIRED,
        )
        assertEquals(
            0,
            features.getValue("android.hardware.faketouch").flags and FeatureInfo.FLAG_REQUIRED,
        )
    }
}
