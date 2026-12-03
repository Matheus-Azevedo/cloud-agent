package dev.remoteagent.data.credencial

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class AndroidKeystoreKeys : SecretKeySource {
    override fun current(): SecretKey {
        val store = KeyStore.getInstance(ANDROID_KEY_STORE)
        store.load(null)
        if (!store.containsAlias(ALIAS)) {
            val generator =
                KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    ANDROID_KEY_STORE,
                )
            val spec =
                KeyGenParameterSpec
                    .Builder(
                        ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(KEY_BITS)
                    .setRandomizedEncryptionRequired(true)
                    .build()
            generator.init(spec)
            generator.generateKey()
        }
        return store.getKey(ALIAS, null) as SecretKey
    }

    companion object {
        const val ALIAS: String = "dev.remoteagent.api-key"
        private const val ANDROID_KEY_STORE: String = "AndroidKeyStore"
        private const val KEY_BITS: Int = 256
    }
}
