package com.andikatp.devkit.core.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast

/** Suppress sensitive previews where supported. Other clipboard readers may still see the text. */
internal fun Context.copyPrivateText(text: String) {
    if (text.isBlank()) return
    if (text.length > 100_000) {
        Toast.makeText(this, "Text too long to copy safely", Toast.LENGTH_SHORT).show()
        return
    }
    val clip = ClipData.newPlainText("DevKit", text)
    clip.description.extras = PersistableBundle().apply {
        putBoolean("android.content.extra.IS_SENSITIVE", true)
    }
    getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
}
