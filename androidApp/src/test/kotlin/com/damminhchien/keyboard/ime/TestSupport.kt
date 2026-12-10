package com.damminhchien.keyboard.ime

import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** Hộp mã hóa cho test: khóa AES mềm của JVM thay cho Android Keystore. */
fun testSecretBox(key: SecretKey = newTestKey()): SecretBox = SecretBox { key }

fun newTestKey(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
