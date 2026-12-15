package com.agendaqr.destinations.data

actual fun profileScopedKey(key: String): String {
    val profileId = LocalProfileScope.requireId()
    return "agendaqr.local.v1.$profileId.$key"
}
