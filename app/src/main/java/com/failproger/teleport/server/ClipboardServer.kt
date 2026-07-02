package com.failproger.teleport.server

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.failproger.teleport.data.TextRequest
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.engine.*
import io.ktor.server.netty.Netty
import io.ktor.http.*
import io.ktor.server.request.receive
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import io.ktor.server.plugins.partialcontent.PartialContent
import kotlinx.serialization.Serializable
import java.io.File
import java.util.Base64

@Serializable
data class FileUploadRequest(
    val name: String,
    val data: String
)

class ClipboardServer {
    private var engine: EmbeddedServer<*, *>? = null
    private var mdnsRegistrar: MdnsRegistrar? = null

    @Volatile
    private var isRunning = false

    suspend fun start(ip: String, port: Int, clipboard: ClipboardManager, context: Context, service: ClipboardService) {
        // Быстрая проверка без блокировки
        if (isRunning) return

        synchronized(this) {
            // Двойная проверка внутри блока
            if (isRunning) return

            try {
                engine = embeddedServer(Netty, host = ip, port = port) {
                    install(ContentNegotiation) {
                        json(Json { ignoreUnknownKeys = true })
                    }
                    install(PartialContent)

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
                            } catch (_: Exception) { }
                            call.respondText(service.getCachedText(), ContentType.Text.Plain)
                        }

                        post("/clipboard") {
                            try {
                                val request = call.receive<TextRequest>()
                                if (request.text.isNotEmpty()) {
                                    service.updateCachedText(request.text)
                                    try {
                                        val clip = ClipData.newPlainText("from_pc", request.text)
                                        clipboard.setPrimaryClip(clip)
                                    } catch (_: Exception) { }
                                    call.respondText("OK", ContentType.Text.Plain)
                                } else {
                                    call.respondText("Empty", status = HttpStatusCode.BadRequest)
                                }
                            } catch (e: Exception) {
                                call.respondText("Error: ${e.message}", status = HttpStatusCode.BadRequest)
                            }
                        }

                        get("/files") {
                            val list = service.getFileList()
                            call.respond(list)
                        }

                        get("/file/{uuid}") {
                            val uuid = call.parameters["uuid"] ?: return@get call.respondText("Missing uuid", status = HttpStatusCode.BadRequest)
                            val file = service.getFile(uuid)
                            if (file == null || !file.exists()) {
                                call.respondText("File not found", status = HttpStatusCode.NotFound)
                            } else {
                                call.respondFile(file)
                            }
                        }

                        post("/upload") {
                            try {
                                val request = call.receive<FileUploadRequest>()
                                val bytes = Base64.getDecoder().decode(request.data)
                                val tempFile = File(context.cacheDir, "temp_${System.currentTimeMillis()}")
                                tempFile.writeBytes(bytes)
                                val uuid = service.addFile(tempFile)
                                call.respond(mapOf("uuid" to uuid, "name" to request.name))
                            } catch (e: Exception) {
                                call.respondText("Upload error: ${e.message}", status = HttpStatusCode.InternalServerError)
                            }
                        }

                        delete("/file/{uuid}") {
                            val uuid = call.parameters["uuid"] ?: return@delete call.respondText("Missing uuid", status = HttpStatusCode.BadRequest)
                            val deleted = service.removeFile(uuid)
                            if (deleted) call.respondText("OK") else call.respondText("Not found", status = HttpStatusCode.NotFound)
                        }
                    }
                }.apply { start(wait = false) }

                mdnsRegistrar = MdnsRegistrar(context).apply {
                    register("my-phone", port = port)
                }

                isRunning = true
            } catch (e: Exception) {
                isRunning = false
                throw e
            }
        }
    }

    fun stop() {
        synchronized(this) {
            engine?.stop(1000, 1000)
            engine = null
            mdnsRegistrar?.unregister()
            mdnsRegistrar = null
            isRunning = false
        }
    }

    fun isRunning(): Boolean = isRunning
}