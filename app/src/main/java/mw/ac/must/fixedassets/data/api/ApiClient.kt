package mw.ac.must.fixedassets.data.api

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mw.ac.must.fixedassets.data.AppError
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Small JSON client for the web app's mobile API (Laravel + Sanctum bearer tokens).
 *
 * Security:
 * - Release builds only talk HTTPS ([allowCleartext] is true in debug builds only, for a local dev server).
 * - Redirects are not followed, so a token is never sent to another host.
 * - The token is sent only in the Authorization header, never in URLs, and is never logged.
 * - Responses over 2 MB are refused.
 */
class ApiClient(
    baseUrl: String,
    private val tokens: TokenStore,
    private val allowCleartext: Boolean,
) {
    private val base: String = baseUrl.trim().trimEnd('/')

    init {
        val scheme = Uri.parse(base).scheme?.lowercase()
        require(scheme == "https" || (allowCleartext && scheme == "http")) {
            "The API address must start with https:// (http:// is only allowed in debug builds)."
        }
    }

    val hasToken: Boolean get() = tokens.load() != null

    fun saveToken(token: String) = tokens.save(token)
    fun clearToken() = tokens.clear()

    suspend fun get(path: String): JSONObject = request("GET", path, null)
    suspend fun post(path: String, body: JSONObject? = null, auth: Boolean = true): JSONObject = request("POST", path, body, auth)
    suspend fun patch(path: String, body: JSONObject): JSONObject = request("PATCH", path, body)

    private suspend fun request(method: String, path: String, body: JSONObject?, auth: Boolean = true): JSONObject =
        withContext(Dispatchers.IO) {
            val connection = try {
                URL(base + path).openConnection() as HttpURLConnection
            } catch (e: IOException) {
                throw AppError.Offline()
            }
            try {
                // HttpURLConnection has no PATCH: send POST with Laravel's _method field instead.
                connection.requestMethod = if (method == "PATCH") "POST" else method
                connection.instanceFollowRedirects = false
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                connection.useCaches = false
                connection.setRequestProperty("Accept", "application/json")
                if (auth) {
                    tokens.load()?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
                }
                if (body != null) {
                    // Laravel reads _method for PATCH sent as POST.
                    if (method == "PATCH") body.put("_method", "PATCH")
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }

                val code = connection.responseCode
                val text = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.use { stream ->
                        val bytes = stream.readBytes()
                        if (bytes.size > MAX_RESPONSE_BYTES) throw AppError.Server("The server sent too much data.")
                        String(bytes, Charsets.UTF_8)
                    }
                    .orEmpty()
                val json = parse(text)

                when (code) {
                    in 200..299 -> json
                    401 -> {
                        if (auth) tokens.clear()
                        throw AppError.Unauthorized(messageOf(json) ?: "Your session has ended. Sign in again.")
                    }
                    403 -> throw AppError.Forbidden(messageOf(json) ?: "You don’t have permission to do that.")
                    404 -> throw AppError.NotFound(messageOf(json) ?: "Not found.")
                    409 -> throw AppError.Conflict(messageOf(json) ?: "That already exists.")
                    422 -> throw AppError.Rejected(firstValidationError(json) ?: messageOf(json) ?: "Some details aren’t valid.")
                    429 -> throw AppError.Rejected("Too many attempts. Wait a minute and try again.")
                    in 300..399 -> throw AppError.Server("The server address has moved. Check the API address in the app settings.")
                    else -> throw AppError.Server()
                }
            } catch (e: AppError) {
                throw e
            } catch (e: IOException) {
                throw AppError.Offline()
            } finally {
                connection.disconnect()
            }
        }

    private fun parse(text: String): JSONObject {
        if (text.isBlank()) return JSONObject()
        return try {
            JSONObject(text)
        } catch (e: Exception) {
            JSONObject()
        }
    }

    private fun messageOf(json: JSONObject): String? =
        json.optString("message").takeIf { it.isNotBlank() && it.length <= 300 }

    /** Laravel validation: {"errors": {"field": ["message", ...]}} */
    private fun firstValidationError(json: JSONObject): String? {
        val errors = json.optJSONObject("errors") ?: return null
        val keys = errors.keys()
        while (keys.hasNext()) {
            val list: JSONArray? = errors.optJSONArray(keys.next())
            val first = list?.optString(0)
            if (!first.isNullOrBlank()) return first
        }
        return null
    }

    companion object {
        private const val TIMEOUT_MS = 15_000
        private const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024

        /** Encodes one URL path segment (asset tags can contain "/"). */
        fun segment(value: String): String = Uri.encode(value)
    }
}

/** Laravel API resources wrap results in {"data": ...}; accept both shapes. */
internal fun JSONObject.unwrap(key: String): JSONObject? =
    optJSONObject("data")?.let { it.optJSONObject(key) ?: it } ?: optJSONObject(key)
