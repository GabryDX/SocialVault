package com.heronikostudios.vaultbrowse

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle

/**
 * Centralizes clipboard writes with optional sensitive-content masking (Android 13+)
 * and automatic 60-second clipboard clearing.
 */
object ClipboardHelper {

    const val AUTO_CLEAR_DELAY_MS = 60_000L

    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingClearRunnable: Runnable? = null

    @Volatile
    private var isSelfClearing = false

    fun copyText(
        context: Context,
        label: String,
        text: String,
        protectionEnabled: Boolean
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText(label, text)
        if (protectionEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)

        if (protectionEnabled) {
            scheduleAutoClear(context.applicationContext, text)
        } else {
            cancelPendingClear()
        }
    }

    fun scheduleAutoClear(appContext: Context, expectedText: String) {
        cancelPendingClear()
        val runnable = Runnable {
            val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return@Runnable
            val currentText = try {
                clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
            } catch (_: Exception) {
                null
            }
            if (shouldClearClip(currentText, expectedText)) {
                clearClipboard(clipboard)
            }
        }
        pendingClearRunnable = runnable
        mainHandler.postDelayed(runnable, AUTO_CLEAR_DELAY_MS)
    }

    fun cancelPendingClear() {
        pendingClearRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingClearRunnable = null
    }

    fun handleExternalPrimaryClipChange(appContext: Context) {
        if (isSelfClearing) return
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = try {
            clipboard.primaryClip
        } catch (_: Exception) {
            null
        } ?: return
        if (clip.itemCount <= 0) return
        val text = clip.getItemAt(0).text?.toString()
        if (!text.isNullOrEmpty()) {
            scheduleAutoClear(appContext, text)
        }
    }

    internal fun shouldClearClip(currentText: String?, expectedText: String): Boolean {
        return !currentText.isNullOrEmpty() && currentText == expectedText
    }

    private fun clearClipboard(clipboard: ClipboardManager) {
        isSelfClearing = true
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboard.clearPrimaryClip()
            } else {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        } catch (_: Exception) {
        } finally {
            isSelfClearing = false
        }
    }
}
