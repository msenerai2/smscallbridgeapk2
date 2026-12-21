package com.gsmbridge.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class AudioBridgeManager(private val targetIp: String, private val udpPort: Int = 8081) {
    companion object {
        const val TAG = "AudioBridgeManager"
        const val SAMPLE_RATE = 8000 // GSM quality
        const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO)
    private var socket: DatagramSocket? = null
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null

    fun startAudioBridge() {
        if (isStreaming) return
        isStreaming = true

        scope.launch {
            try {
                socket = DatagramSocket(udpPort)
                val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT) * 2

                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    SAMPLE_RATE,
                    CHANNEL_CONFIG,
                    AUDIO_FORMAT,
                    bufferSize
                )

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AUDIO_FORMAT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioRecord?.startRecording()
                audioTrack?.play()

                // Receive loop (Play incoming audio)
                scope.launch(Dispatchers.IO) {
                    val receiveBuffer = ByteArray(bufferSize)
                    val packet = DatagramPacket(receiveBuffer, receiveBuffer.size)
                    while (isStreaming) {
                        try {
                            socket?.receive(packet)
                            audioTrack?.write(packet.data, 0, packet.length)
                        } catch (e: Exception) {
                            Log.e(TAG, "Ses alma hatası: ${e.message}")
                        }
                    }
                }

                // Send loop (Capture mic and send via UDP)
                scope.launch(Dispatchers.IO) {
                    val sendBuffer = ByteArray(bufferSize)
                    val address = InetAddress.getByName(targetIp)
                    while (isStreaming) {
                        try {
                            val readSize = audioRecord?.read(sendBuffer, 0, sendBuffer.size) ?: 0
                            if (readSize > 0) {
                                val packet = DatagramPacket(sendBuffer, readSize, address, udpPort)
                                socket?.send(packet)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Ses gönderme hatası: ${e.message}")
                        }
                    }
                }

                Log.d(TAG, "UDP ses köprüsü başlatıldı.")
            } catch (e: Exception) {
                Log.e(TAG, "AudioBridge başlatma hatası: ${e.message}")
            }
        }
    }

    fun stopAudioBridge() {
        isStreaming = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioTrack?.stop()
            audioTrack?.release()
            socket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        Log.d(TAG, "UDP ses köprüsü durduruldu.")
    }
}
