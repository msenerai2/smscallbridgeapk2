package com.gsmbridge.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

class NetworkBridgeManager(private val port: Int = 8080) {
    companion object {
        const val TAG = "NetworkBridgeManager"
        var instance: NetworkBridgeManager? = null
    }

    init {
        instance = this
    }

    private var serverSocket: ServerSocket? = null
    private val clientSockets = CopyOnWriteArrayList<Socket>()
    private var activeClientSocket: Socket? = null
    private var isRunning = false

    suspend fun startServer(onMessageReceived: (String) -> Unit) = withContext(Dispatchers.IO) {
        try {
            serverSocket = ServerSocket(port)
            isRunning = true
            Log.d(TAG, "TCP Sunucu başlatıldı. Port: $port")

            while (isRunning) {
                val socket = serverSocket?.accept() ?: break
                clientSockets.add(socket)
                activeClientSocket = socket
                Log.d(TAG, "İstemci bağlandı: ${socket.inetAddress.hostAddress}")

                // Handle incoming client messages in a background thread/coroutine per client if needed
                kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                    try {
                        val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                        var line: String? = null
                        while (isRunning && reader.readLine().also { line = it } != null) {
                            if (line != null) {
                                Log.d(TAG, "İstemciden mesaj alındı: $line")
                                onMessageReceived(line!!)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "İstemci okuma hatası: ${e.message}")
                    } finally {
                        clientSockets.remove(socket)
                        try { socket.close() } catch (ignored: Exception) {}
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sunucu hatası: ${e.message}")
        }
    }

    suspend fun connectToServer(hostIp: String, onMessageReceived: (String) -> Unit) = withContext(Dispatchers.IO) {
        while (isRunning) {
            try {
                Log.d(TAG, "Sunucuya bağlanılıyor: $hostIp:$port...")
                val socket = Socket(hostIp, port)
                activeClientSocket = socket
                isRunning = true
                Log.d(TAG, "Sunucuya başarıyla bağlandı: $hostIp:$port")

                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                var line: String? = null
                while (isRunning && reader.readLine().also { line = it } != null) {
                    if (line != null) {
                        Log.d(TAG, "Sunucudan mesaj alındı: $line")
                        onMessageReceived(line!!)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bağlantı hatası veya kopma: ${e.message}. 3 saniye sonra tekrar denenecek...")
                kotlinx.coroutines.delay(3000)
            }
        }
    }

    suspend fun sendMessage(message: String) = withContext(Dispatchers.IO) {
        try {
            // Broadcast to all connected client sockets or active client socket
            val targets = if (clientSockets.isNotEmpty()) clientSockets else listOfNotNull(activeClientSocket)
            for (socket in targets) {
                if (socket.isConnected && !socket.isClosed) {
                    val writer = PrintWriter(socket.getOutputStream(), true)
                    writer.println(message)
                    writer.flush()
                    Log.d(TAG, "Mesaj gönderildi -> $message")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Mesaj gönderme hatası: ${e.message}")
        }
    }

    fun stop() {
        isRunning = false
        try {
            activeClientSocket?.close()
            for (socket in clientSockets) {
                socket.close()
            }
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        instance = null
    }
}
