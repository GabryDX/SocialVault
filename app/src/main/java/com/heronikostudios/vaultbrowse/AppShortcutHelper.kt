package com.heronikostudios.vaultbrowse

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

object AppShortcutHelper {

    const val ACTION_SHORTCUT_BURNER = "com.heronikostudios.vaultbrowse.action.SHORTCUT_BURNER"
    const val ACTION_SHORTCUT_PLATFORM = "com.heronikostudios.vaultbrowse.action.SHORTCUT_PLATFORM"
    const val EXTRA_SHORTCUT_PLATFORM_ID = "extra_shortcut_platform_id"

    fun updateDynamicShortcuts(context: Context, platforms: List<Platform>) {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context) &&
            ShortcutManagerCompat.getMaxShortcutCountPerActivity(context) == 0
        ) {
            return
        }

        try {
            val shortcuts = mutableListOf<ShortcutInfoCompat>()

            // 1. Burner Tab Shortcut
            val burnerIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_SHORTCUT_BURNER
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val burnerShortcut = ShortcutInfoCompat.Builder(context, "shortcut_burner_tab")
                .setShortLabel("Burner Tab")
                .setLongLabel("🔥 Open Burner Tab")
                .setIcon(IconCompat.createWithResource(context, R.drawable.ic_burner))
                .setIntent(burnerIntent)
                .setRank(0)
                .build()
            shortcuts.add(burnerShortcut)

            // 2. Up to 3 top platforms
            val maxPlatforms = (ShortcutManagerCompat.getMaxShortcutCountPerActivity(context) - 1).coerceAtMost(3)
            val topPlatforms = platforms.take(maxPlatforms)

            topPlatforms.forEachIndexed { index, platform ->
                val platformIntent = Intent(context, MainActivity::class.java).apply {
                    action = ACTION_SHORTCUT_PLATFORM
                    putExtra(EXTRA_SHORTCUT_PLATFORM_ID, platform.id)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val shortcut = ShortcutInfoCompat.Builder(context, "shortcut_platform_${platform.id}")
                    .setShortLabel(platform.name)
                    .setLongLabel("Open ${platform.name}")
                    .setIcon(IconCompat.createWithResource(context, platform.iconResId))
                    .setIntent(platformIntent)
                    .setRank(index + 1)
                    .build()
                shortcuts.add(shortcut)
            }

            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        } catch (_: Exception) {
            // Fail safely if launcher does not support dynamic shortcuts
        }
    }
}
