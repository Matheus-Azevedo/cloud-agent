package dev.remoteagent.data.api

import dev.remoteagent.application.CreateCommand
import dev.remoteagent.application.CreateOutcome
import dev.remoteagent.application.ModelResult
import dev.remoteagent.application.localSecret
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateResponseTest {
    @Test
    fun createdBodyKeepsNameUrlAndRun() {
        val body =
            """
            {"agent":{"id":"bc-1","name":"Acrescentar health check","url":"https://cursor.com/agents/bc-1","repos":[{"url":"https://github.com/loja/loja-api"}]},"run":{"status":"CREATING"}}
            """.trimIndent()

        val created = createOutcome(201, body, null, null, "https://github.com/loja/loja-api") as CreateOutcome.Created

        assertEquals("bc-1", created.agentId)
        assertEquals("Acrescentar health check", created.name)
        assertEquals("https://cursor.com/agents/bc-1", created.webUrl)
        assertEquals("CREATING", created.runStatus)
    }

    @Test
    fun modelsKeepParametersAndTheDefaultVariant() {
        val body =
            """
            {"items":[{"id":"composer-2","displayName":"Composer 2","parameters":[{"id":"reasoning","displayName":"Esforço","values":[{"value":"low","displayName":"Baixo"},{"value":"high","displayName":"Alto"}]}],"variants":[{"isDefault":true,"params":[{"id":"reasoning","value":"high"}]}]}]}
            """.trimIndent()

        val ready = modelsFrom(200, body) as ModelResult.Ready
        val model = ready.models.single()
        val parameter = model.parameters.single()

        assertEquals("reasoning", parameter.id)
        assertEquals("Esforço", parameter.displayName)
        assertEquals("high", parameter.defaultValue)
        assertEquals(listOf("Baixo", "Alto"), parameter.values.map { item -> item.displayName })
    }

    @Test
    fun postLogHidesTheSecret() {
        val secret = localSecret()
        val request =
            createRequest(
                secret,
                CreateCommand(
                    repositoryUrl = "https://github.com/loja/loja-api",
                    startingRef = "main",
                    prompt = "Acrescente um health check em /health.",
                    modelId = null,
                    autoCreatePr = true,
                ),
            )
        val line = httpLogLine(request.method, request.url.encodedPath, 201)
        val json =
            createJson(
                CreateCommand(
                    repositoryUrl = "https://github.com/loja/loja-api",
                    startingRef = "main",
                    prompt = "Acrescente um health check em /health.",
                    modelId = null,
                    autoCreatePr = true,
                ),
            )

        assertEquals("/v1/agents", request.url.encodedPath)
        assertEquals("POST", request.method)
        assertFalse(line.contains(secret))
        assertFalse(line.contains("Authorization"))
        assertEquals("POST /v1/agents 201", line)
        assertFalse(json.contains("model"))
        assertFalse(json.contains(secret))
        assertTrue(json.contains("\"startingRef\":\"main\""))
        assertTrue(json.contains("\"autoCreatePR\":true"))
    }
}
