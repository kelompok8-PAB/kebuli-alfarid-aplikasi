package com.kebulalfarid.management.utils

import org.json.JSONObject
import retrofit2.Response

object ApiErrorUtils {
    fun parseMessage(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrBlank()) return fallback
            val json = JSONObject(raw)
            val msg = json.optString("message")
            if (msg.isNotBlank()) msg else fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
