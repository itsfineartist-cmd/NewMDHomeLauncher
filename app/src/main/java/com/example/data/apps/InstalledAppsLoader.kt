package com.example.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import com.example.ui.home.AppIconId
import com.example.ui.home.DrawerAppItem
import com.example.ui.home.DrawerFilter
import com.example.ui.home.defaultDrawerApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object InstalledAppsLoader {

    suspend fun loadInstalledAndCuratedApps(context: Context): List<DrawerAppItem> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos: List<ResolveInfo> = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        mainIntent,
                        PackageManager.ResolveInfoFlags.of(0L),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(mainIntent, 0)
                }
            }.getOrDefault(emptyList())

            val selfPackage = context.packageName
            val installedByPkg = linkedMapOf<String, String>()
            for (info in resolveInfos) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == selfPackage) continue
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isNotEmpty() && !installedByPkg.containsKey(pkg)) {
                    installedByPkg[pkg] = label
                }
            }

            val curated = defaultDrawerApps()
            val matchedPackages = mutableSetOf<String>()

            val updatedCurated = curated.map { item ->
                if (item.id == AppIconId.MD_SETTINGS) {
                    item
                } else {
                    val foundPkg = item.packageHints.firstOrNull { hint ->
                        installedByPkg.containsKey(hint)
                    } ?: installedByPkg.entries.firstOrNull { (pkg, label) ->
                        label.equals(item.name, ignoreCase = true) ||
                            pkg.contains(item.name.replace(" ", ""), ignoreCase = true)
                    }?.key

                    if (foundPkg != null) {
                        matchedPackages.add(foundPkg)
                        item.copy(resolvedPackage = foundPkg)
                    } else {
                        item
                    }
                }
            }

            val extraInstalled = installedByPkg
                .filterKeys { pkg -> pkg !in matchedPackages }
                .map { (pkg, label) ->
                    val category = inferCategory(pkg, label)
                    DrawerAppItem(
                        id = null,
                        name = label,
                        category = category,
                        isLimeAccent = false,
                        packageHints = listOf(pkg),
                        key = "pkg:$pkg",
                        resolvedPackage = pkg,
                    )
                }

            (updatedCurated + extraInstalled).sortedBy { it.name.lowercase() }
        }

    fun launchApp(context: Context, app: DrawerAppItem): Boolean {
        val pm = context.packageManager
        val directPkg = app.resolvedPackage
        if (directPkg != null) {
            val intent = pm.getLaunchIntentForPackage(directPkg)
            if (intent != null) {
                return startActivitySafe(context, intent)
            }
        }
        for (pkg in app.packageHints) {
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                return startActivitySafe(context, intent)
            }
        }
        val fallback: Intent? = when (app.id) {
            AppIconId.BROWSER, AppIconId.CHROME ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER)
            AppIconId.CALCULATOR ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
            AppIconId.CALENDAR ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            AppIconId.CAMERA ->
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            AppIconId.CLOCK ->
                Intent(AlarmClock.ACTION_SHOW_ALARMS)
            AppIconId.CONTACTS ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CONTACTS)
            AppIconId.FILES ->
                Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*" }
            AppIconId.GMAIL ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL)
            AppIconId.MAPS ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MAPS)
            AppIconId.MESSAGES ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
            AppIconId.PHONE ->
                Intent(Intent.ACTION_DIAL)
            AppIconId.PHOTOS ->
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
            AppIconId.SEARCH ->
                Intent(Intent.ACTION_WEB_SEARCH)
            AppIconId.SETTINGS ->
                Intent(Settings.ACTION_SETTINGS)
            else -> null
        }
        if (fallback != null && startActivitySafe(context, fallback)) {
            return true
        }
        return false
    }

    fun loadAppIconBitmap(context: Context, packageName: String): Bitmap? {
        return runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawableToBitmap(drawable)
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun startActivitySafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun inferCategory(pkg: String, label: String): DrawerFilter {
        val text = "$pkg $label".lowercase()
        return when {
            listOf("docs", "slack", "teams", "meet", "zoom", "mail", "calendar", "office", "sheets", "slides", "keep", "note", "work")
                .any { text.contains(it) } -> DrawerFilter.WORK
            listOf("calc", "clock", "setting", "file", "camera", "browser", "chrome", "map", "tool", "store", "terminal")
                .any { text.contains(it) } -> DrawerFilter.TOOLS
            else -> DrawerFilter.PERSONAL
        }
    }
}
