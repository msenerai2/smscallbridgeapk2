package com.gsmbridge.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

data class SmsMessageItem(val sender: String, val body: String, val time: String)
data class CallAlertItem(val status: String, val number: String)

class MainActivity : ComponentActivity() {

    private val smsList = mutableStateListOf<SmsMessageItem>()
    private var activeCall by mutableStateOf<CallAlertItem?>(null)
    private var deviceRole by mutableStateOf<String?>(null) // "HOST" or "CLIENT"

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.gsmbridge.app.SMS_RECEIVED_ACTION") {
                val sender = intent.getStringExtra("sender") ?: "Bilinmeyen"
                val body = intent.getStringExtra("body") ?: ""
                val time = android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()
                smsList.add(0, SmsMessageItem(sender, body, time))
            } else if (intent?.action == "com.gsmbridge.app.CALL_STATE_CHANGED") {
                val state = intent.getStringExtra("state") ?: ""
                val number = intent.getStringExtra("number") ?: "Bilinmeyen"
                if (state == "RINGING") {
                    activeCall = CallAlertItem(state, number)
                } else if (state == "IDLE") {
                    activeCall = null
                }
            }
        }
    }

    private val requiredPermissions = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.ANSWER_PHONE_CALLS,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.INTERNET,
        Manifest.permission.ACCESS_WIFI_STATE
    )

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionLauncher.launch(requiredPermissions)

        val filter = IntentFilter().apply {
            addAction("com.gsmbridge.app.SMS_RECEIVED_ACTION")
            addAction("com.gsmbridge.app.CALL_STATE_CHANGED")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0F172A)
            ) {
                if (deviceRole == null) {
                    RoleSelectionScreen(onRoleSelected = { role ->
                        deviceRole = role
                        if (role == "HOST") {
                            val intent = Intent(this, GsmBridgeService::class.java)
                            ContextCompat.startForegroundService(this, intent)
                        }
                    })
                } else {
                    MainDashboardScreen(
                        role = deviceRole!!,
                        smsList = smsList,
                        activeCall = activeCall,
                        onSwitchRole = { deviceRole = null }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Android GSM Köprüsü",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Lütfen bu cihazın rolünü seçin",
            fontSize = 13.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(36.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "📱 Cihaz 1: GSM Ana Cihazı", fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8), fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "SIM kartın takılı olduğu telefondur. Gelen SMS ve aramaları yakalar, Wi-Fi hotspot üzerinden ikinci cihaza aktarır.", fontSize = 12.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onRoleSelected("HOST") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "GSM Ana Cihazı Olarak Başlat", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "📲 Cihaz 2: Uzak İstemci", fontWeight = FontWeight.Bold, color = Color(0xFFA855F7), fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "SIM kartın BULUNMADIĞI telefondur. Ana cihaza Wi-Fi ile bağlanır, SMS ve aramaları uzaktan yönetir.", fontSize = 12.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onRoleSelected("CLIENT") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Uzak İstemci Olarak Başlat", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MainDashboardScreen(
    role: String,
    smsList: List<SmsMessageItem>,
    activeCall: CallAlertItem?,
    onSwitchRole: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (role == "HOST") "📱 GSM Ana Cihazı (SIM Aktif)" else "📲 Uzak İstemci (SIM Yok)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (role == "HOST") Color(0xFF38BDF8) else Color(0xFFA855F7)
                )
                Text(text = "Bağlantı Modu: Wi-Fi / Socket Köprüsü", fontSize = 11.sp, color = Color(0xFF64748B))
            }
            TextButton(onClick = onSwitchRole) {
                Text(text = "Rol Değiştir", fontSize = 12.sp, color = Color(0xFFF87171))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeCall != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDC2626))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📞 GELEN GSM ARAMASI!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Arayan Numara: ${activeCall.number}", color = Color.White, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (role == "HOST") "🟢 Sunucu Aktif (Port: 8080)" else "🟢 İstemci Bağlantısı Bekleniyor...",
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (role == "HOST") "Bu telefon gelen SMS ve aramaları diğer cihaza socket üzerinden iletiyor." else "Bu telefon ana cihazın Wi-Fi hotspot ağına bağlı olmalıdır.",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Mesajlaşma ve Arama Akışı",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            if (smsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz mesaj veya arama bildirimi yok...", color = Color(0xFF64748B), fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(smsList) { sms ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = sms.sender, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = sms.time, color = Color(0xFF64748B), fontSize = 10.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = sms.body, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
