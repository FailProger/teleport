package com.failproger.teleport.server

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import com.failproger.teleport.data.TextRequest
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.Netty
import io.ktor.server.netty.NettyApplicationEngine
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.partialcontent.PartialContent
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Base64
import java.util.concurrent.TimeUnit

@Serializable
data class FileUploadRequest(
    val name: String,
    val data: String
)

class ClipboardServer {
    private var engine: EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration>? = null
    private var mdnsRegistrar: MdnsRegistrar? = null

    @Volatile
    private var isRunning = false

    suspend fun start(ip: String, serverPort: Int, clipboard: ClipboardManager, context: Context, service: ClipboardService) {
        if (isRunning) return

        synchronized(this) {
            if (isRunning) return

            try {
                val keyStore = createSslKeyStore(context)

                engine = embeddedServer(
                    factory = Netty,
                    configure = {
                        sslConnector(
                            keyStore = keyStore,
                            keyAlias = "sampleAlias",
                            keyStorePassword = { "123456".toCharArray() },
                            privateKeyPassword = { "foobar".toCharArray() }
                        ) {
                            host = ip
                            port = serverPort
                        }
                    }
                ) {
                    install(ContentNegotiation) {
                        json(Json {
                            prettyPrint = true
                            isLenient = true
                        })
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
                                val uuid = service.addFile(tempFile, request.name)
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
                }.start(wait = false)

                // mDNS registration
                mdnsRegistrar = MdnsRegistrar(context).apply {
                    register("my-phone", port = serverPort)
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
            engine?.stop(1000L, 1000L, TimeUnit.MILLISECONDS)
            engine = null
            mdnsRegistrar?.unregister()
            mdnsRegistrar = null
            isRunning = false
        }
    }

    fun isRunning(): Boolean = isRunning
}