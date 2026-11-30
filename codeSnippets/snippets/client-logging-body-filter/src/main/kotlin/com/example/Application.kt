package com.example

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.utils.io.*
import io.ktor.utils.io.charsets.*
import kotlinx.coroutines.runBlocking

fun main() {
    runBlocking {
        val client = HttpClient(CIO) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
                format = LoggingFormat.OkHttp
                bodyFilter = CommonLogBodyFilter { _, contentType, _, body ->
                    when (contentType?.contentType) {
                        "text" -> BodyFilterResult.BufferContent(body.readBuffer(), Charsets.UTF_8)
                        else -> BodyFilterResult.Skip("unsupported")
                    }
                }
            }
        }

        val textResponse: HttpResponse = client.get("https://ktor.io/robots.txt")
        val imageResponse: HttpResponse =
            client.get("https://resources.jetbrains.com/storage/products/company/brand/logos/Ktor_icon.png")
    }
}
