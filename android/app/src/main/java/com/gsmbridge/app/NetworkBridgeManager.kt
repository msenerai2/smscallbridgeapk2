package com.gsmbridge.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

object HostServer {
    private const val TAG = "HostServer"
    private const val PORT = 8080
    private var serverSocket: ServerSocket? = null
    private val clientSockets = CopyOnWriteArrayList<Socket>()
    private var isRunning = false

    fun start() {
        if (isRunning) return
        isRunning = true
        GlobalScope.launch(Dispatchers.IO) {
            try {
                serverSocket = ServerSocket(PORT)
                Log.d(TAG, "HostServer başlatıldı. Dinlenen port: $PORT")

                while (isRunning) {
                    val socket = serverSocket?.accept() ?: break
                    clientSockets.add(socket)
                    Log.d(TAG, "Yeni uzak istemci bağlandı: ${socket.inetAddress.hostAddress}. Toplam istemci: ${clientSockets.size}")

                    GlobalScope.launch(Dispatchers.IO) {
                        try {
                            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                            var line: String?
                            while (isRunning && reader.readLine().also { line = it } != null) {
                                Log.d(TAG, "İstemciden komut alındı: $line")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "İstemci okuma hatası: ${e.message}")
                        } finally {
                            clientSockets.remove(socket)
                            try { socket.close() } catch (ignored: Exception) {}
                            Log.d(TAG, "İstemci bağlantısı koptu. Kalan istemci: ${clientSockets.size}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "HostServer hata: ${e.message}")
            }
        }
    }

    fun broadcast(message: String) {
        GlobalScope.launch(Dispatchers.IO) {
            Log.d(TAG, "Broadcast mesajı gönderiliyor ($message). Bağlı istemci sayısı: ${clientSockets.size}")
            for (socket in clientSockets) {
                try {
                    if (socket.isConnected && !socket.isClosed) {
                        val writer = PrintWriter(socket.getOutputStream(), true)
                        writer.println(message)
                        writer.flush()
                        Log.d(TAG, "İstemciye iletildi -> ${socket.inetAddress.hostAddress}: $message")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Socket yazma hatası: ${e.message}")
                }
            }
        }
    }

    fun stop() {
        isRunning = false
        try {
            for (socket in clientSockets) {
                socket.close()
            }
            clientSockets.clear()
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        Log.d(TAG, "HostServer durduruldu.")
    }
}

class NetworkBridgeClient {
    companion object {
        const val TAG = "NetworkBridgeClient"
    }

    private var socket: Socket? = null
    private var isRunning = false

    suspend fun connect(hostIp: String, port: Int = 8080, onMessageReceived: (String) -> Unit) = withContext(Dispatchers.IO) {
        isRunning = true
        while (isRunning) {
            try {
                Log.d(TAG, "Ana cihaza bağlanılıyor: $hostIp:$port...")
                socket = Socket(hostIp, port)
                Log.d(TAG, "Ana cihaza BAĞLANDI: $hostIp:$port")

                val reader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
                var line: String?
                while (isRunning && reader.readLine().also { line = it } != null) {
                    if (line != null) {
                        Log.d(TAG, "Ana cihazdan veri alındı: $line")
                        onMessageReceived(line)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bağlantı hatası: ${e.message}. 3 saniye sonra tekrar denenecek...")
                delay(3000)
            }
        }
    }

    fun disconnect() {
        isRunning = false
        try {
            socket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
