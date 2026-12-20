package com.gsmbridge.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class NetworkBridgeManager(private val port: Int = 8080) {
    companion object {
        const val TAG = "NetworkBridgeManager"
        var instance: NetworkBridgeManager? = null
    }

    init {
        instance = this
    }

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var isRunning = false

    suspend fun startServer(onMessageReceived: (String) -> Unit) = withContext(Dispatchers.IO) {
        try {
            serverSocket = ServerSocket(port)
            isRunning = true
            Log.d(TAG, "TCP Sunucu başlatıldı. Port: $port")

            while (isRunning) {
                val socket = serverSocket?.accept() ?: break
                clientSocket = socket
                Log.d(TAG, "İstemci bağlandı: ${socket.inetAddress.hostAddress}")

                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                var line: String? = null
                while (isRunning && reader.readLine().also { line = it } != null) {
                    if (line != null) {
                        onMessageReceived(line!!)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sunucu hatası: ${e.message}")
        }
    }

    suspend fun connectToServer(hostIp: String, onMessageReceived: (String) -> Unit) = withContext(Dispatchers.IO) {
        try {
            clientSocket = Socket(hostIp, port)
            isRunning = true
            Log.d(TAG, "Sunucuya bağlanıldı: $hostIp:$port")

            val reader = BufferedReader(InputStreamReader(clientSocket!!.getInputStream()))
            var line: String? = null
            while (isRunning && reader.readLine().also { line = it } != null) {
                if (line != null) {
                    onMessageReceived(line!!)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Bağlantı hatası: ${e.message}")
        }
    }

    suspend fun sendMessage(message: String) = withContext(Dispatchers.IO) {
        try {
            clientSocket?.let { socket ->
                if (socket.isConnected && !socket.isClosed) {
                    val writer = PrintWriter(socket.getOutputStream(), true)
                    writer.println(message)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Mesaj gönderme hatası: ${e.message}")
        }
    }

    fun stop() {
        isRunning = false
        try {
            clientSocket?.close()
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        instance = null
    }
}
