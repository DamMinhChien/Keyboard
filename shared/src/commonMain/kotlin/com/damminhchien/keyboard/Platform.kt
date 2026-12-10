package com.damminhchien.keyboard

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform