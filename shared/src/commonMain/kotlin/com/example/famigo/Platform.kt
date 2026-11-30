package com.example.famigo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform