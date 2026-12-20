package com.gsmbridge.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CallStateReceiver : BroadcastReceiver() {
    companion object {
        const val TAG = "CallStateReceiver"
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: "Gizli Numara"

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                Log.d(TAG, "Gelen Arama Çalıyor - Numara: $incomingNumber")
                
                scope.launch {
                    try {
                        NetworkBridgeManager.instance?.sendMessage("EVT:CALL_RINGING|$incomingNumber")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                context?.let {
                    val broadcastIntent = Intent("com.gsmbridge.app.CALL_STATE_CHANGED")
                    broadcastIntent.putExtra("state", "RINGING")
                    broadcastIntent.putExtra("number", incomingNumber)
                    it.sendBroadcast(broadcastIntent)
                }
            } else if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                Log.d(TAG, "Arama Sonlandı / Boşta")
                
                scope.launch {
                    try {
                        NetworkBridgeManager.instance?.sendMessage("EVT:CALL_IDLE|")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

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
