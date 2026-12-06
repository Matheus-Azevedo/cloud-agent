package dev.remoteagent.data.api

import android.util.Log
import dev.remoteagent.application.CreateCatalog
import dev.remoteagent.application.CreateCommand
import dev.remoteagent.application.CreateOutcome
import dev.remoteagent.application.ModelResult
import dev.remoteagent.application.RepositoryResult
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class CreateClient(
    private val http: OkHttpClient = OkHttpClient(),
) : CreateCatalog {
    override fun repositories(secret: String): RepositoryResult =
        read(repositoriesRequest(secret)) { status, body ->
            repositoriesFrom(status, body)
        }

    override fun models(secret: String): ModelResult =
        read(modelsRequest(secret)) { status, body ->
            modelsFrom(status, body)
        }

    override fun create(
        secret: String,
        command: CreateCommand,
    ): CreateOutcome {
        val request = createRequest(secret, command)
        return try {
            http.newCall(request).execute().use { response ->
                log(request.method, request.url.encodedPath, response.code)
                createOutcome(
                    status = response.code,
                    body = response.body?.string().orEmpty(),
                    retryAfter = response.header("Retry-After"),
                    rateLimitReset = response.header("X-RateLimit-Reset"),
                    repositoryUrl = command.repositoryUrl,
                )
            }
        } catch (error: IOException) {
            CreateOutcome.Transport
        }
    }

    private fun <T> read(
        request: Request,
        parse: (Int, String) -> T,
    ): T =
        try {
            http.newCall(request).execute().use { response ->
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
