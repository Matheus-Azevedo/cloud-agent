package dev.remoteagent.data.api

fun httpLogLine(
    method: String,
    path: String,
    status: Int,
): String = "$method $path $status"
