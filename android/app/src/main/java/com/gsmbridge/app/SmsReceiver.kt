package com.gsmbridge.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    companion object {
        const val TAG = "SmsReceiver"
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                val sender = message.displayOriginatingAddress ?: "Bilinmeyen"
                val body = message.displayMessageBody ?: ""
                Log.d(TAG, "Gelen SMS - Gönderen: $sender, Mesaj: $body")
                
                // Forward over TCP socket to connected client if running on host
                scope.launch {
                    try {
                        NetworkBridgeManager.instance?.sendMessage("EVT:SMS_RECEIVED|$sender|$body")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Local broadcast for UI
                context?.let {
                    val broadcastIntent = Intent("com.gsmbridge.app.SMS_RECEIVED_ACTION")
                    broadcastIntent.putExtra("sender", sender)
                    broadcastIntent.putExtra("body", body)
                    it.sendBroadcast(broadcastIntent)
                }
            }
        }
    }
}
