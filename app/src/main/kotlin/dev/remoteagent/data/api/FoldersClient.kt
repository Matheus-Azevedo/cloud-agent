package dev.remoteagent.data.api

import android.util.Log
import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.FoldersCatalog
import dev.remoteagent.application.LocalRunOutcome
import dev.remoteagent.application.Transcript
import dev.remoteagent.domain.Conversation
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class FoldersClient(
    private val http: OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build(),
    private val followHttp: OkHttpClient =
        http
            .newBuilder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .callTimeout(0, TimeUnit.MILLISECONDS)
            .build(),
) : FoldersCatalog {
    override fun list(
        address: String,
        secret: String,
    ): FolderRead {
        val request = foldersRequest(secret, address) ?: return FolderRead.Unreachable
        return read(request) { status, body -> foldersFrom(status, body) }
    }

    override fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
    ): LocalRunOutcome {
        val request = openRunRequest(secret, address, folder, prompt) ?: return LocalRunOutcome.Unreachable
        return read(request) { status, body -> localRunFrom(status, body) }
    }

    override fun conversations(
        address: String,
        secret: String,
    ): List<Conversation> {
        val request = conversationsRequest(secret, address) ?: return emptyList()
        return read(request) { status, body -> conversationsFrom(status, body) }
    }

    override fun read(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): Transcript {
        val request = followRequest(secret, address, agentId, runId) ?: return Transcript(emptyList(), "", false)
        return read(request, followHttp) { status, body -> transcriptFrom(status, body) }
    }

    override fun continueRun(
        address: String,
        secret: String,
        agentId: String,
        prompt: String,
    ): LocalRunOutcome {
        val request = continueRequest(secret, address, agentId, prompt) ?: return LocalRunOutcome.Unreachable
        return read(request) { status, body -> continueFrom(status, body) }
    }

    private fun <T> read(
        request: Request,
        client: OkHttpClient = http,
        parse: (Int, String) -> T,
    ): T =
        try {
            client.newCall(request).execute().use { response ->
                log(request.method, request.url.encodedPath, response.code)
                parse(response.code, response.body?.string().orEmpty())
            }
        } catch (error: IOException) {
            parse(-1, "")
        }

    private fun log(
        method: String,
        path: String,
        status: Int,
    ) {
        Log.i(LOG_TAG, httpLogLine(method, path, status))
    }

    private companion object {
        const val LOG_TAG: String = "cloud-agent"
    }
}
