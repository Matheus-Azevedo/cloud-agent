package dev.remoteagent.data.api

import android.util.Log
import dev.remoteagent.application.AccountLookup
import dev.remoteagent.domain.Validation
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class MeClient(
    private val http: OkHttpClient = OkHttpClient(),
) : AccountLookup {
    override fun lookup(secret: String): Validation {
        val request =
            Request
                .Builder()
                .url(ME_URL)
                .header("Authorization", "Bearer $secret")
                .get()
                .build()
        return try {
            http.newCall(request).execute().use { response ->
                Log.i(
                    LOG_TAG,
                    httpLogLine(request.method, request.url.encodedPath, response.code),
                )
                validationFromResponse(response.code, response.body?.string().orEmpty())
            }
        } catch (error: IOException) {
            validationFromTransportFailure()
        }
    }

    private companion object {
        const val ME_URL: String = "https://api.cursor.com/v1/me"
        const val LOG_TAG: String = "cloud-agent"
    }
}
