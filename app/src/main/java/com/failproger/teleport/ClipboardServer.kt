package com.failproger.teleport

import android.content.ClipboardManager
import android.content.Context
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.engine.*
import io.ktor.server.netty.Netty
import io.ktor.http.ContentType
import io.ktor.server.request.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

@Serializable
data class TextRequest(val text: String)

class ClipboardServer {
    private var engine: ApplicationEngine? = null

    suspend fun start(ip: String, port: Int, clipboard: ClipboardManager, context: Context, service: ClipboardService) {
        engine = embeddedServer(Netty, host = ip, port = port) {
            routing {
                get("/") {
                    call.respondText(getHtmlPage(), ContentType.Text.Html)
                }

                get("/clipboard") {
                    try {
                        val clip = clipboard.primaryClip
                        if (clip != null && clip.itemCount > 0) {
                            val text = clip.getItemAt(0)?.text?.toString()
                            if (!text.isNullOrEmpty()) {
                                service.updateCachedText(text)
                            }
                        }
                    } catch (_: Exception) { /* игнорируем */ }
                    call.respondText(service.getCachedText(), ContentType.Text.Plain)
                }

                post("/clipboard") {
                    try {
                        val body = call.receiveText()
                        val request = Json.decodeFromString<TextRequest>(body)
                        if (request.text.isNotEmpty()) {
                            service.updateCachedText(request.text)
                            try {
                                val clip = android.content.ClipData.newPlainText("from_pc", request.text)
                                clipboard.setPrimaryClip(clip)
                            } catch (_: Exception) { /* игнорируем */ }
                            call.respondText("OK", ContentType.Text.Plain)
                        } else {
                            call.respondText("Empty text", status = io.ktor.http.HttpStatusCode.BadRequest)
                        }
                    } catch (e: Exception) {
                        call.respondText("Error: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
                    }
                }

                post("/push-to-pc") {
                    try {
                        val body = call.receiveText()
                        val request = Json.decodeFromString<TextRequest>(body)
                        if (request.text.isNotEmpty()) {
                            service.updateCachedText(request.text)
                            call.respondText("OK", ContentType.Text.Plain)
                        } else {
                            call.respondText("Empty text", status = io.ktor.http.HttpStatusCode.BadRequest)
                        }
                    } catch (e: Exception) {
                        call.respondText("Error: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
                    }
                }
            }
        }.apply { start(wait = false) }
    }

    fun stop() {
        engine?.stop(1000, 1000)
        engine = null
    }
}