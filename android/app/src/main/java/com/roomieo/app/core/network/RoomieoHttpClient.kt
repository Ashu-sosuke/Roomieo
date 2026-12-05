package com.roomieo.app.core.network

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class ApiHttpResponse(
    val statusCode: Int,
    val body: String
)

class ApiException(
    val statusCode: Int,
    val errorCode: String,
    override val message: String
) : Exception(message)

interface RoomieoApiClient {
    suspend fun request(
        method: String,
        url: String,
        body: JSONObject? = null,
        headers: Map<String, String> = emptyMap(),
        useAuthToken: Boolean = true
    ): ApiHttpResponse

    suspend fun checkHealth(): Result<String>
}

class HttpUrlConnectionApiClient(
    private val config: RoomieoApiConfig,
    private val tokenStore: TokenStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : RoomieoApiClient {

    override suspend fun request(
        method: String,
        url: String,
        body: JSONObject?,
        headers: Map<String, String>,
        useAuthToken: Boolean
    ): ApiHttpResponse = withContext(ioDispatcher) {
        val fullUrl = if (url.startsWith("http")) url else "${config.apiBaseUrl}$url"
        val connection = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            if (useAuthToken) {
                tokenStore.accessToken?.let { token ->
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }

        try {
            if (body != null) {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body.toString())
                    writer.flush()
                }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code !in 200..299) {
                throw parseApiException(code, responseText)
            }

            ApiHttpResponse(statusCode = code, body = responseText)
        } finally {
            connection.disconnect()
        }
    }

    override suspend fun checkHealth(): Result<String> = runCatching {
        val res = request(method = "GET", url = "/health", useAuthToken = false)
        val json = JSONObject(res.body)
        "OK (${json.optString("environment", "local")})"
    }

    private fun parseApiException(statusCode: Int, responseText: String): ApiException {
        return try {
            val json = JSONObject(responseText)
            val err = json.optJSONObject("error")
            val code = err?.optString("code") ?: json.optString("error_code", "HTTP_$statusCode")
            val msg = err?.optString("message") ?: json.optString("msg", responseText.ifBlank { "Request failed ($statusCode)" })
            ApiException(statusCode, code, msg)
        } catch (_: Exception) {
            ApiException(statusCode, "HTTP_$statusCode", responseText.ifBlank { "Request failed ($statusCode)" })
        }
    }
}
