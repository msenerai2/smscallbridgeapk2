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
                // Here we can notify the remote client phone about the incoming call
            } else if (state == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                Log.d(TAG, "Arama Yanıtlandı / Görüşmede")
            } else if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                Log.d(TAG, "Arama Sonlandı / Boşta")
            }
        }
    }
}
