package dev.remoteagent.data.api

import android.util.Log
import dev.remoteagent.application.AgentCatalog
import dev.remoteagent.application.AgentPageResult
import okhttp3.OkHttpClient
import java.io.IOException

class AgentsClient(
    private val http: OkHttpClient = OkHttpClient(),
) : AgentCatalog {
    override fun list(
        secret: String,
        cursor: String?,
    ): AgentPageResult {
        val request = agentsRequest(secret, cursor)
        return try {
            http.newCall(request).execute().use { response ->
                Log.i(
                    LOG_TAG,
                    httpLogLine(request.method, request.url.encodedPath, response.code),
                )
                agentPageFromResponse(response.code, response.body?.string().orEmpty())
            }
        } catch (error: IOException) {
            agentPageFromTransportFailure()
        }
    }

    private companion object {
        const val LOG_TAG: String = "cloud-agent"
    }
}
