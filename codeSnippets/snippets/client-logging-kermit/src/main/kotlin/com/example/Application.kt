package com.example

import co.touchlab.kermit.Logger as KermitLogger
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.runBlocking

fun main() {
    runBlocking {
        val kermit = KermitLogger.withTag("HTTP Client")
        val client = HttpClient(CIO) {
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        kermit.v { message }
                    }
                }
                level = LogLevel.HEADERS
            }
        }

        val response: HttpResponse = client.get("https://ktor.io/")
    }
}
