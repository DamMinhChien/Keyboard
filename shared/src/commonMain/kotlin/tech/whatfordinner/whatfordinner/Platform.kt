package tech.whatfordinner.whatfordinner

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform