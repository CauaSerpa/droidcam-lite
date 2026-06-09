package com.caua.droidcamlite.network

import android.util.Log
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

object FrameBuffer {

    @Volatile
    var currentFrame: ByteArray? = null

}

class StreamServer {

    companion object {
        private const val TAG = "StreamServer"
        private const val PORT = 5000
    }

    private var serverSocket: ServerSocket? = null

    private var framesSent = 0
    private var bytesSent = 0L

    private var lastStatsTime =
        System.currentTimeMillis()

    private fun updateStats(
        frameSize: Int
    ) {

        framesSent++
        bytesSent += frameSize

        val now =
            System.currentTimeMillis()

        if (now - lastStatsTime >= 1000) {

            val mbps =
                (bytesSent * 8.0) /
                        1024 / 1024

            Log.d(
                "STREAM",
                "Enviados: $framesSent FPS | ${String.format("%.2f", mbps)} Mbps"
            )

            framesSent = 0
            bytesSent = 0

            lastStatsTime = now
        }
    }

    @Volatile
    private var running = false

    fun start() {

        if (running) {
            return
        }

        running = true

        thread {
            try {
                serverSocket = ServerSocket(PORT)

                Log.d(
                    TAG,
                    "Servidor iniciado na porta $PORT"
                )

                while (running) {

                    val socket = serverSocket?.accept() ?: continue

                    Log.d(TAG, "Cliente conectado: ${socket.inetAddress}")

                    thread {

                        try {

                            val out = socket.getOutputStream()

                            out.write(
                                (
                                        "HTTP/1.1 200 OK\r\n" +
                                                "Cache-Control: no-cache\r\n" +
                                                "Pragma: no-cache\r\n" +
                                                "Connection: close\r\n" +
                                                "Content-Type: multipart/x-mixed-replace; boundary=frame\r\n" +
                                                "\r\n"
                                        ).toByteArray()
                            )

                            out.flush()

                            while (
                                running &&
                                !socket.isClosed
                            ) {

                                val frame =
                                    FrameBuffer.currentFrame

                                if (frame != null) {

                                    out.write("--frame\r\n".toByteArray())

                                    out.write(
                                        (
                                                "Content-Type: image/jpeg\r\n" +
                                                        "Content-Length: ${frame.size}\r\n" +
                                                        "\r\n"
                                                ).toByteArray()
                                    )

                                    out.write(frame)

                                    out.write("\r\n".toByteArray())

                                    out.flush()

                                    updateStats(
                                        frame.size
                                    )
                                }

                                Thread.sleep(33)
                            }

                            socket.close()

                        } catch (e: Exception) {
                            Log.e(TAG, "Erro", e)
                        }

                    }

                }
            } catch (e: Exception) {
                if (running) {
                    Log.e(
                        TAG,
                        "Erro ao iniciar servidor",
                        e
                    )
                }
            }
        }

    }

    fun stop() {

        running = false

        try {

            serverSocket?.close()
            serverSocket = null

            Log.d(
                TAG,
                "Servidor encerrado"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Erro ao encerrar servidor",
                e
            )

        }

    }
}