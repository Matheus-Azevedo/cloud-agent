package dev.remoteagent.data.api

import android.util.Log
import dev.remoteagent.application.AgentRead
import dev.remoteagent.application.CancelOutcome
import dev.remoteagent.application.FollowOutcome
import dev.remoteagent.application.RunCatalog
import dev.remoteagent.application.RunRead
import dev.remoteagent.application.StreamEnd
import dev.remoteagent.domain.SseEvent
import dev.remoteagent.domain.SseReader
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class RunClient(
    private val http: OkHttpClient =
        OkHttpClient
            .Builder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build(),
) : RunCatalog {
    private var streamCall: Call? = null

    override fun agent(
        secret: String,
        agentId: String,
    ): AgentRead =
        read(agentRequest(secret, agentId)) { status, body ->
            agentFrom(status, body)
        }

    override fun run(
        secret: String,
        agentId: String,
        runId: String,
    ): RunRead =
        read(runRequest(secret, agentId, runId)) { status, body ->
            runFrom(status, body)
        }

    override fun follow(
        secret: String,
        agentId: String,
        prompt: String,
    ): FollowOutcome {
        val request = followRequest(secret, agentId, prompt)
        return try {
            http.newCall(request).execute().use { response ->
                log(request.method, request.url.encodedPath, response.code)
                followFrom(
                    status = response.code,
                    body = response.body?.string().orEmpty(),
                    retryAfter = response.header("Retry-After"),
                    rateLimitReset = response.header("X-RateLimit-Reset"),
                )
            }
        } catch (error: IOException) {
            FollowOutcome.Transport
        }
    }

    override fun cancel(
        secret: String,
        agentId: String,
        runId: String,
    ): CancelOutcome {
        val request = cancelRequest(secret, agentId, runId)
        return try {
            http.newCall(request).execute().use { response ->
                log(request.method, request.url.encodedPath, response.code)
                cancelFrom(
                    status = response.code,
                    body = response.body?.string().orEmpty(),
                    retryAfter = response.header("Retry-After"),
                    rateLimitReset = response.header("X-RateLimit-Reset"),
                )
            }
        } catch (error: IOException) {
            CancelOutcome.Transport
        }
    }

    fun stream(
        secret: String,
        agentId: String,
        runId: String,
        lastEventId: String?,
        onEvents: (List<SseEvent>) -> Unit,
    ): StreamEnd {
        val request = streamRequest(secret, agentId, runId, lastEventId)
        val call = http.newCall(request)
        streamCall = call
        return try {
            call.execute().use { response ->
                log(request.method, request.url.encodedPath, response.code)
                if (response.code != 200) {
                    val body = response.body?.string().orEmpty()
                    return StreamEnd.Status(status = response.code, code = errorCode(body))
                }
                val source = response.body?.source() ?: return StreamEnd.Completed
                val reader = SseReader()
                while (!call.isCanceled()) {
                    val line = source.readUtf8Line() ?: break
                    val events = reader.push(line + "\n")
                    if (events.isNotEmpty()) {
                        onEvents(events)
                    }
                }
                StreamEnd.Completed
            }
        } catch (error: IOException) {
            if (call.isCanceled()) {
                StreamEnd.Completed
            } else {
                StreamEnd.Transport
            }
        } finally {
            if (streamCall === call) {
                streamCall = null
            }
        }
    }

    override fun close() {
        streamCall?.cancel()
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
