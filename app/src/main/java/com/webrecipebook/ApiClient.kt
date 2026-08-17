package com.webrecipebook

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ApiClient {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun executeRequest(
        methodStr: String,
        urlStr: String,
        requestBody: String = ""
    ): String {
        return try {
            val httpMethod = when (methodStr.uppercase()) {
                "GET" -> HttpMethod.Get
                "POST" -> HttpMethod.Post
                "PUT" -> HttpMethod.Put
                "DELETE" -> HttpMethod.Delete
                else -> HttpMethod.Get
            }

            val response = client.request(urlStr) {
                method = httpMethod
                if ((httpMethod == HttpMethod.Post || httpMethod == HttpMethod.Put) && requestBody.isNotBlank()) {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }
            }

            "Status: ${response.status}\n\n${response.bodyAsText()}"
        } catch (e: Exception) {
            "Error executing request:\n${e.localizedMessage ?: e.message}"
        }
    }
}