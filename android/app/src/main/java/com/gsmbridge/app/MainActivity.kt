package com.gsmbridge.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class SmsMessageItem(val sender: String, val body: String, val time: String)
data class CallAlertItem(val status: String, val number: String)

class MainActivity : ComponentActivity() {

    private val smsList = mutableStateListOf<SmsMessageItem>()
    private var activeCall by mutableStateOf<CallAlertItem?>(null)
    private var deviceRole by mutableStateOf<String?>(null) // "HOST" or "CLIENT"
    private var connectionStatus by mutableStateOf("Bağlantı Bekleniyor...")
    private var hostIpInput by mutableStateOf("192.168.43.1")

    private val clientScope = CoroutineScope(Dispatchers.IO)
    private val clientBridge = NetworkBridgeClient()
    private var audioBridge: AudioBridgeManager? = null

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
                    triggerAlertSoundAndVibration()
                } else if (state == "IDLE") {
                    activeCall = null
                    audioBridge?.stopAudioBridge()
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
        Manifest.permission.MODIFY_AUDIO_SETTINGS,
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
                    RoleSelectionScreen(
                        hostIpInput = hostIpInput,
                        onHostIpChanged = { hostIpInput = it },
                        onRoleSelected = { role ->
                            deviceRole = role
                            if (role == "HOST") {
                                val intent = Intent(this, GsmBridgeService::class.java)
                                ContextCompat.startForegroundService(this, intent)
                                connectionStatus = "Host Sunucusu Çalışıyor (Port 8080)"
                            } else {
                                startClientConnection(hostIpInput)
                            }
                        }
                    )
                } else {
                    MainDashboardScreen(
                        role = deviceRole!!,
                        connectionStatus = connectionStatus,
                        smsList = smsList,
                        activeCall = activeCall,
                        onSwitchRole = { 
                            clientBridge.disconnect()
                            audioBridge?.stopAudioBridge()
                            deviceRole = null 
                        },
                        onSendReplySms = { recipient, body ->
                            if (deviceRole == "HOST") {
                                try {
                                    val smsManager = android.telephony.SmsManager.getDefault()
                                    smsManager.sendTextMessage(recipient, null, body, null, null)
                                    smsList.add(0, SmsMessageItem("Siz (SIM)", body, android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()))
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            } else {
                                clientScope.launch {
                                    clientBridge.sendCommand("CMD:SEND_SMS|$recipient|$body")
                                }
                            }
                        },
                        onAnswerCall = {
                            audioBridge = AudioBridgeManager(hostIpInput)
                            audioBridge?.startAudioBridge()
                        },
                        onRejectCall = {
                            activeCall = null
                            audioBridge?.stopAudioBridge()
                        },
                        onSimulateTestSms = {
                            val sender = "+90 532 000 0000"
                            val body = "Test SMS: Bu mesaj köprü testi içindir."
                            val time = android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()
                            smsList.add(0, SmsMessageItem(sender, body, time))
                            if (deviceRole == "HOST") {
                                HostServer.broadcast("EVT:SMS_RECEIVED|$sender|$body")
                            }
                        },
                        onSimulateTestCall = {
                            val number = "+90 542 111 2233"
                            activeCall = CallAlertItem("RINGING", number)
                            triggerAlertSoundAndVibration()
                            if (deviceRole == "HOST") {
                                HostServer.broadcast("EVT:CALL_RINGING|$number")
                            }
                        }
                    )
                }
            }
        }
    }

    private fun triggerAlertSoundAndVibration() {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val r = RingtoneManager.getRingtone(applicationContext, notification)
            r.play()

            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 1000, 500, 1000), 0))
            } else {
                vibrator.vibrate(2000)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startClientConnection(ip: String) {
        connectionStatus = "Bağlanılıyor: $ip..."
        clientScope.launch {
            clientBridge.connect(ip) { message ->
                if (message.startsWith("EVT:SMS_RECEIVED|")) {
                    val parts = message.split("|")
                    if (parts.size >= 3) {
                        val sender = parts[1]
                        val body = parts[2]
                        val time = android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()
                        runOnUiThread {
                            smsList.add(0, SmsMessageItem(sender, body, time))
                            triggerAlertSoundAndVibration()
                        }
                    }
                } else if (message.startsWith("EVT:CALL_RINGING|")) {
                    val parts = message.split("|")
                    if (parts.size >= 2) {
                        val number = parts[1]
                        runOnUiThread {
                            activeCall = CallAlertItem("RINGING", number)
                            triggerAlertSoundAndVibration()
                        }
                    }
                } else if (message.startsWith("EVT:CALL_IDLE")) {
                    runOnUiThread {
                        activeCall = null
                        audioBridge?.stopAudioBridge()
                    }
                } else if (message.startsWith("EVT:SMS_SENT_STATUS|SUCCESS|")) {
                    val parts = message.split("|")
                    val recipient = if (parts.size >= 3) parts[2] else "Alıcı"
                    runOnUiThread {
                        smsList.add(0, SmsMessageItem("Siz ($recipient)", "Gönderildi (SIM)", android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()))
                    }
                }
            }
        }
        connectionStatus = "Bağlı: $ip"
    }

    override fun onDestroy() {
        super.onDestroy()
        clientBridge.disconnect()
        audioBridge?.stopAudioBridge()
        try {
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Composable
fun RoleSelectionScreen(
    hostIpInput: String,
    onHostIpChanged: (String) -> Unit,
    onRoleSelected: (String) -> Unit
) {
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
            text = "Cihaz Rolünü ve Bağlantıyı Belirleyin",
            fontSize = 13.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(text = "📱 Cihaz 1: GSM Ana Cihazı (SIM Kartlı)", fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Gelen SMS ve aramaları yakalar, Wi-Fi Hotspot üzerinden istemciye aktarır.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRoleSelected("HOST") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Ana Cihaz Olarak Başlat", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(text = "📲 Cihaz 2: Uzak İstemci (SIM Kartsız)", fontWeight = FontWeight.Bold, color = Color(0xFFA855F7), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Ana cihazın Hotspot IP adresini girerek SMS ve arama bildirimlerini alın.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = hostIpInput,
                    onValueChange = onHostIpChanged,
                    label = { Text("Ana Cihaz IP Adresi (Örn: 192.168.43.1)", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFA855F7),
                        unfocusedBorderColor = Color(0xFF475569)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRoleSelected("CLIENT") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Uzak İstemci Olarak Bağlan", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MainDashboardScreen(
    role: String,
    connectionStatus: String,
    smsList: List<SmsMessageItem>,
    activeCall: CallAlertItem?,
    onSwitchRole: () -> Unit,
    onSendReplySms: (String, String) -> Unit,
    onAnswerCall: () -> Unit,
    onRejectCall: () -> Unit,
    onSimulateTestSms: () -> Unit,
    onSimulateTestCall: () -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    var selectedSender by remember { mutableStateOf("") }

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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (role == "HOST") Color(0xFF38BDF8) else Color(0xFFA855F7)
                )
                Text(text = connectionStatus, fontSize = 11.sp, color = Color(0xFF34D399))
            }
            TextButton(onClick = onSwitchRole) {
                Text(text = "Çıkış / Rol", fontSize = 12.sp, color = Color(0xFFF87171))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSimulateTestSms,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "⚡ Test SMS", fontSize = 11.sp, color = Color.White)
            }
            Button(
                onClick = onSimulateTestCall,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "⚡ Test Arama", fontSize = 11.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (activeCall != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDC2626))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📞 GELEN GSM ARAMASI!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Arayan Numara: ${activeCall.number}", color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onAnswerCall,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "Cevapla & Konuş", color = Color.White, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onRejectCall,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "Kapat / Reddet", color = Color(0xFFDC2626), fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // SMS Reply Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "💬 Uzaktan SMS Yanıtla", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = selectedSender,
                    onValueChange = { selectedSender = it },
                    label = { Text("Alıcı Numara (+90...)", color = Color(0xFF94A3B8), fontSize = 10.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF475569)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Mesajınız...", color = Color(0xFF94A3B8), fontSize = 10.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF475569)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (selectedSender.isNotBlank() && replyText.isNotBlank()) {
                            onSendReplySms(selectedSender, replyText)
                            replyText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Ana Cihaz SIM Kartı ile SMS Gönder", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Gelen Mesaj ve Arama Akışı",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            if (smsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz gelen SMS veya arama yok...", color = Color(0xFF64748B), fontSize = 13.sp)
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
                                Spacer(modifier = Modifier.height(4.dp))
                                TextButton(
                                    onClick = { selectedSender = sms.sender },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(text = "Bu numaraya yanıt yaz", fontSize = 10.sp, color = Color(0xFF34D399))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
