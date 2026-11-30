package com.example.famigo.platform

/** Tiny persistent key-value store for the experiment log. */
interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
}

expect object Storage : KeyValueStore {
    override fun get(key: String): String?
    override fun put(key: String, value: String)
}

/** Opens the system share sheet (Android) or copies to the clipboard (iOS). */
expect fun shareText(title: String, text: String)
