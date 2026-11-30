package com.example.famigo.platform

import android.content.Context
import android.content.Intent

/** Must be initialised from the Activity before the UI is shown. */
object AndroidContext {
    lateinit var app: Context
}

actual object Storage : KeyValueStore {
    private val prefs by lazy { AndroidContext.app.getSharedPreferences("famigo_experiment", Context.MODE_PRIVATE) }
    actual override fun get(key: String): String? = prefs.getString(key, null)
    actual override fun put(key: String, value: String) { prefs.edit().putString(key, value).apply() }
}

actual fun shareText(title: String, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    AndroidContext.app.startActivity(chooser)
}
