package dev.remoteagent.domain

/**
 * O endereço como o app usa: fora do cabo, sempre `https`. A pessoa pode digitar sem o esquema ou com o `http`
 * que o `workspace-agent` mostrava antes.
 */
fun machineAddress(typed: String): String {
    val text = typed.trim().trimEnd('/')
    val rest = text.substringAfter("://")
    if (rest.isEmpty()) {
        return text
    }
    val scheme = if (isLoopback(hostOf(rest))) "http" else "https"
    return "$scheme://$rest"
}

/** Na rede local nenhuma autoridade assina o certificado: quem confirma o computador é a prova do segredo. */
fun isLocalNetwork(host: String): Boolean =
    !isLoopback(host) && (IPV4.matches(host) || ':' in host || '.' !in host || host.endsWith(".local"))

private fun isLoopback(host: String): Boolean = host == "localhost" || host == "::1" || (IPV4.matches(host) && host.startsWith("127."))

private fun hostOf(rest: String): String {
    val authority = rest.substringBefore('/')
    return if (authority.startsWith("[")) {
        authority.drop(1).substringBefore(']')
    } else {
        authority.substringBefore(':')
    }.lowercase()
}

private val IPV4 = Regex("\\d{1,3}(\\.\\d{1,3}){3}")
