package dev.remoteagent.data.api

import dev.remoteagent.domain.isLocalNetwork
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

sealed class Trust {
    /** O cliente que só aceita o certificado já provado. */
    data class Proven(
        val client: OkHttpClient,
    ) : Trust()

    /** O computador não conhece o segredo deste celular, ou não é o computador. */
    data object Refused : Trust()

    /** Quem atende não oferece a conexão cifrada desta versão. */
    data object Outdated : Trust()

    data object Down : Trust()
}

/**
 * Na rede local, pede ao computador a prova de que conhece o segredo antes de mandar o segredo. A prova assina a
 * impressão do certificado: quem está no meio do caminho tem outro certificado e não consegue repeti-la.
 */
class MachineIdentity(
    private val nonce: () -> String = ::randomNonce,
) {
    private val proven = ConcurrentHashMap<String, String>()

    fun applies(url: HttpUrl): Boolean = url.isHttps && isLocalNetwork(url.host)

    fun clientFor(
        url: HttpUrl,
        secret: String,
        base: OkHttpClient,
    ): Trust {
        val key = keyOf(url, secret)
        proven[key]?.let { print -> return Trust.Proven(pinned(base, print)) }
        val seen = SeenCertificate()
        val handshake = Handshake()
        val sent = nonce()
        val request =
            Request
                .Builder()
                .url(url.newBuilder("/v1/identidade")!!.addQueryParameter("n", sent).build())
                .build()
        val asking =
            trusting(base, seen)
                .newBuilder()
                .eventListener(handshake)
                .readTimeout(PROOF_SECONDS, TimeUnit.SECONDS)
                .callTimeout(PROOF_SECONDS, TimeUnit.SECONDS)
                .build()
        val answer =
            try {
                asking.newCall(request).execute().use { response ->
                    if (response.code == 200) response.peekBody(MAX_PROOF).string() else null
                }
            } catch (error: IOException) {
                // Atendeu a porta e não fez o aperto de mão: é o `workspace-agent` sem cifra, não um computador fora do ar.
                return if (handshake.unfinished) Trust.Outdated else Trust.Down
            }
        val print = seen.fingerprint
        val proof = answer?.let(::proofFrom)
        if (print == null || proof == null) {
            return Trust.Outdated
        }
        val expected = identityProof(secret, sent, print)
        if (!MessageDigest.isEqual(expected.toByteArray(), proof.toByteArray())) {
            return Trust.Refused
        }
        proven[key] = print
        return Trust.Proven(pinned(base, print))
    }

    /** O certificado mudou: a próxima chamada pede a prova de novo. */
    fun forget(
        url: HttpUrl,
        secret: String,
    ) {
        proven.remove(keyOf(url, secret))
    }

    private fun pinned(
        base: OkHttpClient,
        print: String,
    ): OkHttpClient = trusting(base, PinnedCertificate(print))

    private fun trusting(
        base: OkHttpClient,
        manager: X509TrustManager,
    ): OkHttpClient {
        val context = SSLContext.getInstance("TLS")
        context.init(null, arrayOf(manager), null)
        return base
            .newBuilder()
            .sslSocketFactory(context.socketFactory, manager)
            // O nome no certificado não diz nada numa rede local. Quem confirma é a impressão.
            .hostnameVerifier { _, _ -> true }
            .followRedirects(false)
            .build()
    }

    private fun keyOf(
        url: HttpUrl,
        secret: String,
    ): String = "${url.host}:${url.port} ${sha256(secret.toByteArray())}"

    private companion object {
        const val PROOF_SECONDS: Long = 5
        const val MAX_PROOF: Long = 4_096
    }
}

fun identityProof(
    secret: String,
    nonce: String,
    fingerprint: String,
): String {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(secret.toByteArray(), "HmacSHA256"))
    return mac.doFinal("workspace-agent/identidade/v1\n$nonce\n$fingerprint".toByteArray()).hex()
}

private fun randomNonce(): String {
    val bytes = ByteArray(24)
    SecureRandom().nextBytes(bytes)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
}

@Serializable
private class ProofBody(
    val proof: String = "",
)

private val proofJson = Json { ignoreUnknownKeys = true }

private fun proofFrom(body: String): String? =
    try {
        proofJson.decodeFromString<ProofBody>(body).proof.takeIf { value -> value.isNotBlank() }
    } catch (error: IllegalArgumentException) {
        null
    }

private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).hex()

private fun ByteArray.hex(): String = joinToString("") { byte -> "%02x".format(byte) }

private class Handshake : EventListener() {
    @Volatile
    var unfinished: Boolean = false
        private set

    override fun secureConnectStart(call: Call) {
        unfinished = true
    }

    override fun secureConnectEnd(
        call: Call,
        handshake: okhttp3.Handshake?,
    ) {
        unfinished = false
    }
}

/** Só para o pedido da prova, que não leva o segredo: aceita o certificado e guarda a impressão dele. */
private class SeenCertificate : X509TrustManager {
    @Volatile
    var fingerprint: String? = null

    override fun checkClientTrusted(
        chain: Array<X509Certificate>,
        authType: String,
    ): Unit = throw CertificateException()

    override fun checkServerTrusted(
        chain: Array<X509Certificate>,
        authType: String,
    ) {
        fingerprint = sha256(chain.first().encoded)
    }

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

private class PinnedCertificate(
    private val fingerprint: String,
) : X509TrustManager {
    override fun checkClientTrusted(
        chain: Array<X509Certificate>,
        authType: String,
    ): Unit = throw CertificateException()

    override fun checkServerTrusted(
        chain: Array<X509Certificate>,
        authType: String,
    ) {
        if (sha256(chain.first().encoded) != fingerprint) {
            throw CertificateException("outro certificado")
        }
    }

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}
