package com.gsmbridge.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log

class CallStateReceiver : BroadcastReceiver() {
    companion object {
        const val TAG = "CallStateReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                Log.d(TAG, "Gelen Arama Çalıyor - Numara: $incomingNumber")
                context?.let {
                    val broadcastIntent = Intent("com.gsmbridge.app.CALL_STATE_CHANGED")
                    broadcastIntent.putExtra("state", "RINGING")
                    broadcastIntent.putExtra("number", incomingNumber ?: "Gizli Numara")
                    it.sendBroadcast(broadcastIntent)
                }
            } else if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                Log.d(TAG, "Arama Sonlandı / Boşta")
                context?.let {
                    val broadcastIntent = Intent("com.gsmbridge.app.CALL_STATE_CHANGED")
                    broadcastIntent.putExtra("state", "IDLE")
                    broadcastIntent.putExtra("number", "")
                    it.sendBroadcast(broadcastIntent)
                }
            }
        }
    }
}
