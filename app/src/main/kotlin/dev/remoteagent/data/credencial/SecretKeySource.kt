package dev.remoteagent.data.credencial

import javax.crypto.SecretKey

fun interface SecretKeySource {
    fun current(): SecretKey
}
