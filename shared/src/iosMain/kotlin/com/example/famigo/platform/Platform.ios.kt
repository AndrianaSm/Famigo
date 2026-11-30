package com.example.famigo.platform

import platform.Foundation.NSUserDefaults
import platform.UIKit.UIPasteboard

actual object Storage : KeyValueStore {
    actual override fun get(key: String): String? = NSUserDefaults.standardUserDefaults.stringForKey(key)
    actual override fun put(key: String, value: String) = NSUserDefaults.standardUserDefaults.setObject(value, key)
}

actual fun shareText(title: String, text: String) {
    UIPasteboard.generalPasteboard.string = text
}
