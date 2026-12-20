import React, { useState } from 'react';
import { 
  Smartphone, Wifi, Bluetooth, Radio, ShieldAlert, CheckCircle2, XCircle, 
  Layers, Cpu, Server, MessageSquare, PhoneCall, Volume2, ArrowRightLeft, 
  Settings, Terminal, Check, AlertTriangle, FileCode, Play, Award, HelpCircle
} from 'lucide-react';

export default function App() {
  const [activeTab, setActiveTab] = useState<'feasibility' | 'audio' | 'connectivity' | 'architecture' | 'stages' | 'simulator'>('feasibility');
  const [approved, setApproved] = useState(false);
  const [simState, setSimState] = useState({
    hostStatus: 'connected', // connected, disconnected
    clientStatus: 'connected',
    networkType: 'WiFi Hotspot',
    incomingCall: false,
    callActive: false,
    callerNumber: '+90 555 123 4567',
    callerName: 'Ahmet Yılmaz',
    callDuration: 0,
    smsList: [
      { id: 1, sender: '+90 532 987 6543', text: 'Merhaba, bu otomatik GSM test mesajıdır.', time: '10:15', type: 'incoming' },
      { id: 2, sender: '+90 555 123 4567', text: 'Anlaşıldı, köprü sistemi aktif.', time: '10:16', type: 'outgoing' }
    ],
    newSmsText: '',
    audioBridgeActive: false,
    audioRoute: 'HFP / Bluetooth Gateway'
  });

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 font-sans selection:bg-cyan-500 selection:text-slate-950">
      {/* Top Header */}
      <header className="border-b border-slate-800 bg-slate-900/80 backdrop-blur sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 py-4 flex flex-col md:flex-row justify-between items-center gap-4">
          <div className="flex items-center gap-3">
            <div className="p-2.5 bg-gradient-to-br from-cyan-500 to-blue-600 rounded-xl shadow-lg shadow-cyan-500/20">
              <Radio className="w-6 h-6 text-white animate-pulse" />
            </div>
            <div>
              <h1 className="text-xl font-bold tracking-tight text-white flex items-center gap-2">
                Android GSM Telefon Köprüsü
                <span className="text-xs px-2.5 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/30">
                  Teknik Fizibilite & Mimari Raporu
                </span>
              </h1>
              <p className="text-xs text-slate-400">
                SIM Kartlı GSM Ana Cihazı ile SIM Kartsız Uzak İstemci Arasındaki Köprü Sistemi
              </p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className={`px-3 py-1.5 rounded-lg border text-xs font-medium flex items-center gap-2 ${
              approved ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-400' : 'bg-amber-500/10 border-amber-500/30 text-amber-400'
            }`}>
              {approved ? <CheckCircle2 className="w-4 h-4" /> : <AlertTriangle className="w-4 h-4" />}
              {approved ? 'Onaylandı - Uygulama Aşamasına Hazır' : 'Onay Bekleniyor (Kod Yazımı Askıda)'}
            </div>
            {!approved && (
              <button
                onClick={() => setApproved(true)}
                className="px-4 py-2 bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-white font-medium text-xs rounded-lg shadow-lg shadow-cyan-500/25 transition-all transform active:scale-95 flex items-center gap-2"
              >
                <Check className="w-4 h-4" /> Planı Onayla
              </button>
            )}
          </div>
        </div>

        {/* Navigation Tabs */}
        <div className="max-w-7xl mx-auto px-4 flex overflow-x-auto scrollbar-none space-x-1 border-t border-slate-800/80">
          {[
            { id: 'feasibility', label: '1. Fizibilite ve Sınırlar', icon: ShieldAlert },
            { id: 'audio', label: '2. Çift Yönlü Ses Engelleri', icon: Volume2 },
            { id: 'connectivity', label: '3. Wi-Fi vs Bluetooth', icon: Wifi },
            { id: 'architecture', label: '4. Mimari ve Çözüm', icon: Layers },
            { id: 'stages', label: '5. Geliştirme Aşamaları', icon: Terminal },
            { id: 'simulator', label: '6. Canlı Sistem Simülatörü', icon: Play },
          ].map((tab) => {
            const Icon = tab.icon;
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id as any)}
                className={`flex items-center gap-2 px-4 py-3 text-xs font-medium border-b-2 transition-all whitespace-nowrap ${
                  isActive
                    ? 'border-cyan-500 text-cyan-400 bg-cyan-500/5'
                    : 'border-transparent text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
                }`}
              >
                <Icon className={`w-4 h-4 ${isActive ? 'text-cyan-400' : 'text-slate-500'}`} />
                {tab.label}
              </button>
            );
          })}
        </div>
      </header>

      {/* Main Content Area */}
      <main className="max-w-7xl mx-auto px-4 py-8">
        {/* TAB 1: FEASIBILITY */}
        {activeTab === 'feasibility' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <div className="flex items-center gap-3 mb-4">
                <div className="p-2 bg-amber-500/10 text-amber-400 rounded-lg border border-amber-500/20">
                  <ShieldAlert className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-lg font-bold text-white">Android Teknik Fizibilite Değerlendirmesi</h2>
                  <p className="text-xs text-slate-400">Standart Android API'leri ile nelerin yapılıp nelerin yapılamayacağının net sınırları</p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-6">
                {/* Yapılabilenler */}
                <div className="bg-slate-950/60 border border-emerald-500/20 rounded-xl p-5">
                  <div className="flex items-center gap-2 text-emerald-400 font-semibold text-sm mb-3">
                    <CheckCircle2 className="w-5 h-5" /> Standart Android ile %100 Yapılabilenler
                  </div>
                  <ul className="space-y-3 text-xs text-slate-300">
                    <li className="flex items-start gap-2">
                      <span className="text-emerald-400 font-bold">•</span>
                      <span><strong>SMS Yönetimi:</strong> Gelen SMS'leri algılama (SMS_RECEIVED broadcast), SIM üzerinden SMS gönderme (SmsManager), gelen kutusu ve geçmiş senkronizasyonu.</span>
                    </li>
                    <li className="flex items-start gap-2">
                      <span className="text-emerald-400 font-bold">•</span>
                      <span><strong>Çağrı Durumu Tespiti:</strong> TelephonyManager (CALL_STATE_RINGING, OFFHOOK, IDLE) ile gelen aramaları ve arayan numarayı anında yakalama.</span>
                    </li>
                    <li className="flex items-start gap-2">
                      <span className="text-emerald-400 font-bold">•</span>
                      <span><strong>Cihazlar Arası Bağlantı:</strong> Wi-Fi Direct, Wi-Fi Hotspot + TCP/WebSocket socket iletişimi ile güvenli lokal ağ köprüsü.</span>
                    </li>
                    <li className="flex items-start gap-2">
                      <span className="text-emerald-400 font-bold">•</span>
                      <span><strong>Uzaktan Komut İletimi:</strong> İkinci telefondan birinci telefona "SMS gönder", "Aramayı cevapla", "Aramayı sonlandır" komutlarının iletilmesi.</span>
                    </li>
                  </ul>
                </div>

                {/* Yapılamayanlar / Kısıtlılar */}
                <div className="bg-slate-950/60 border border-rose-500/20 rounded-xl p-5">
                  <div className="flex items-center gap-2 text-rose-400 font-semibold text-sm mb-3">
                    <XCircle className="w-5 h-5" /> Standart Android ile Doğrudan YAPILAMAYANLAR
                  </div>
                  <ul className="space-y-3 text-xs text-slate-300">
                    <li className="flex items-start gap-2">
                      <span className="text-rose-400 font-bold">•</span>
                      <span><strong>GSM Sesini Doğrudan Yakalama:</strong> Android güvenlik kısıtlamaları nedeniyle (Android 10+), normal bir uygulama GSM aktif arama sırasında hattın çift yönlü ses akışını (AudioSource.VOICE_CALL) doğrudan ham PCM olarak okuyamaz.</span>
                    </li>
                    <li className="flex items-start gap-2">
                      <span className="text-rose-400 font-bold">•</span>
                      <span><strong>Uzaktan Çağrı Cevaplama API'si:</strong> Android Telecom API (InCallService), çağrıları programatik olarak cevaplamak için uygulamanın "Default Phone App" (Varsayılan Telefon Uygulaması) olmasını gerektirir.</span>
                    </li>
                    <li className="flex items-start gap-2">
                      <span className="text-rose-400 font-bold">•</span>
                      <span><strong>Arka Planda Sürekli Ses Akışı:</strong> Pil tasarrufu (Doze mode) ve Foreground Service kısıtlamaları altında yüksek hızlı UDP/TCP ses paket iletimi.</span>
                    </li>
                  </ul>
                </div>
              </div>
            </div>

            {/* Android Sürüm Uyumluluğu */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <h3 className="text-sm font-bold text-white mb-4 flex items-center gap-2">
                <Cpu className="w-4 h-4 text-cyan-400" /> Android 10 - 16 Sürüm Kısıtlamaları ve İzin Matrisi
              </h3>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs text-slate-300">
                  <thead className="bg-slate-950 text-slate-400 border-b border-slate-800">
                    <tr>
                      <th className="p-3">Android Sürümü</th>
                      <th className="p-3">SMS İzinleri & Varsayılan Uygulama</th>
                      <th className="p-3">Arama Yakalama & Telecom API</th>
                      <th className="p-3">Arka Plan / Foreground Servisler</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    <tr>
                      <td className="p-3 font-semibold text-white">Android 10 - 11</td>
                      <td className="p-3">READ_SMS, SEND_SMS, RECEIVE_SMS kritik rol kontrolleri.</td>
                      <td className="p-3">READ_PHONE_STATE ile arama algılama kolay.</td>
                      <td className="p-3">Standart Foreground Service yeterli.</td>
                    </tr>
                    <tr>
                      <td className="p-3 font-semibold text-white">Android 12 - 13</td>
                      <td className="p-3">Scoped Storage ve katı SMS varsayılan uygulama denetimi.</td>
                      <td className="p-3">Telecom InCallService zorunluluğu artıyor.</td>
                      <td className="p-3">Foreground Service başlatma kısıtlamaları (FGS restrictions).</td>
                    </tr>
                    <tr>
                      <td className="p-3 font-semibold text-white">Android 14 - 15 - 16</td>
                      <td className="p-3">Çok katı SMS/Call Log izin politikaları (Google Play kısıtları).</td>
                      <td className="p-3">Hassas mikrofon ve telefon izinleri için özel beyan gerekir.</td>
                      <td className="p-3">Exact Alarm ve katı güç yönetimi (Standby buckets).</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: AUDIO STREAMING OBSTACLES */}
        {activeTab === 'audio' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <div className="flex items-center gap-3 mb-4">
                <div className="p-2 bg-cyan-500/10 text-cyan-400 rounded-lg border border-cyan-500/20">
                  <Volume2 className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-lg font-bold text-white">GSM Çağrısı Çift Yönlü Ses Aktarımı & Teknik Engeller</h2>
                  <p className="text-xs text-slate-400">Projenin en kritik bileşeni olan ses köprüsünün arkasındaki gerçekler ve çözüm yolları</p>
                </div>
              </div>

              <div className="space-y-4 text-xs text-slate-300 mt-4">
                <div className="bg-slate-950/80 p-4 rounded-xl border border-slate-800">
                  <h3 className="font-bold text-white text-sm mb-2 text-cyan-400">1. Neden Doğrudan Ses Kaydı (AudioRecord) Çalışmaz?</h3>
                  <p className="leading-relaxed">
                    Android işletim sisteminde, telekomünikasyon devreleri (Baseband / Telephony audio path) ile normal uygulama ses işlem hatları (Media / MIC) birbirinden donanımsal ve yazılımsal olarak izole edilmiştir. Android 10 sonrasında `AudioSource.VOICE_CALL` kaynağına erişim ya tamamen engellenmiş ya da üretici (OEM) kısıtlamalarına tabi tutulmuştur. Bu nedenle birinci telefon hoparlöre verilmediği sürece GSM hattındaki karşı tarafın sesini yakalayamaz.
                  </p>
                </div>

                <div className="bg-slate-950/80 p-4 rounded-xl border border-slate-800">
                  <h3 className="font-bold text-white text-sm mb-2 text-cyan-400">2. Üç Aşamalı Çözüm Yaklaşımı (Fizibiliteye Göre)</h3>
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-3">
                    <div className="bg-slate-900 p-3 rounded-lg border border-slate-700">
                      <div className="font-bold text-amber-400 mb-1">Yöntem A: Hoparlör + Yankı Önleme (Root Yok)</div>
                      <p className="text-[11px] text-slate-400">
                        Birinci telefon arama geldiğinde otomatik olarak hoparlöre (Speakerphone) alınır. Fiziksel mikrofon, ortam sesini ve hoparlörden çıkan karşı tarafın sesini yakalayarak ikinci telefona aktarır. 
                        <br/><span className="text-rose-400">Dezavantaj:</span> Ortam gürültüsü ve echo (yankı) oluşabilir.
                      </p>
                    </div>
                    <div className="bg-slate-900 p-3 rounded-lg border border-slate-700">
                      <div className="font-bold text-cyan-400 mb-1">Yöntem B: Bluetooth HFP / AG Köprüsü (En Şık Çözüm)</div>
                      <p className="text-[11px] text-slate-400">
                        İkinci telefon, birinci telefona bir Bluetooth kulaklık (Hands-Free Profile - HFP) gibi tanıtılır. Birinci telefon GSM sesini Bluetooth üzerinden ikinci telefona aktarır; ikinci telefonun mikrofon sesi de birinci telefona GSM mikrofon girdisi olarak verilir.
                      </p>
                    </div>
                    <div className="bg-slate-900 p-3 rounded-lg border border-slate-700">
                      <div className="font-bold text-emerald-400 mb-1">Yöntem C: Root / Magisk Modülü (Profesyonel)</div>
                      <p className="text-[11px] text-slate-400">
                        Birinci telefonda root yetkisiyle ALSA / AudioPolicy Service yamalanarak VoIP ve GSM ses akışları doğrudan socket üzerinden yakalanır ve ikinci cihaza TCP/UDP ile low-latency aktarılır.
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 3: CONNECTIVITY */}
        {activeTab === 'connectivity' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <div className="flex items-center gap-3 mb-4">
                <div className="p-2 bg-emerald-500/10 text-emerald-400 rounded-lg border border-emerald-500/20">
                  <Wifi className="w-5 s-5" />
                </div>
                <div>
                  <h2 className="text-lg font-bold text-white">Bağlantı Yöntemlerinin Karşılaştırılması (Wi-Fi Hotspot vs Bluetooth)</h2>
                  <p className="text-xs text-slate-400">Cihazlar arası gecikme, kararlılık ve menzil analizi</p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
                <div className="bg-slate-950/60 border border-cyan-500/20 rounded-xl p-5">
                  <div className="flex items-center gap-2 text-cyan-400 font-semibold text-sm mb-3">
                    <Wifi className="w-5 h-5" /> 1. Wi-Fi Hotspot + TCP/WebSocket (Önerilen Ana Yöntem)
                  </div>
                  <ul className="space-y-2 text-xs text-slate-300">
                    <li><strong>Bant Genişliği:</strong> Çok yüksek (Çift yönlü ses, SMS, durum senkronizasyonu için fazlasıyla yeterli).</li>
                    <li><strong>Menzil:</strong> Ev veya araç içinde 10-15 metre sorunsuz.</li>
                    <li><strong>Gecikme (Latency):</strong> Yerel ağda 5ms - 20ms arası (Mükemmel ses aktarımı).</li>
                    <li><strong>Avantaj:</strong> İnternet gerektirmez, SIM'li telefon kendi Wi-Fi erişim noktasını açar, istemci bağlanır.</li>
                  </ul>
                </div>

                <div className="bg-slate-950/60 border border-blue-500/20 rounded-xl p-5">
                  <div className="flex items-center gap-2 text-blue-400 font-semibold text-sm mb-3">
                    <Bluetooth className="w-5 h-5" /> 2. Bluetooth Classic / HFP (Alternatif Destek)
                  </div>
                  <ul className="space-y-2 text-xs text-slate-300">
                    <li><strong>Bant Genişliği:</strong> Düşük/Orta (A2DP ve HFP profilleri ile ses aktarımı mümkündür).</li>
                    <li><strong>Menzil:</strong> 5-8 metre.</li>
                    <li><strong>Gecikme (Latency):</strong> 50ms - 150ms arası.</li>
                    <li><strong>Avantaj:</strong> Doğrudan kulaklık/kulaklık profili simülasyonu sağladığı için ses yönlendirmede avantajlıdır.</li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 4: ARCHITECTURE */}
        {activeTab === 'architecture' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <div className="flex items-center gap-3 mb-4">
                <div className="p-2 bg-purple-500/10 text-purple-400 rounded-lg border border-purple-500/20">
                  <Layers className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-lg font-bold text-white">Uygulanabilir Sistem Mimarisi</h2>
                  <p className="text-xs text-slate-400">Birinci Cihaz (GSM Host) ve İkinci Cihaz (Uzak İstemci) Modül Dağılımı</p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mt-6">
                {/* Phone 1 */}
                <div className="bg-slate-950 p-5 rounded-xl border border-slate-800">
                  <div className="flex items-center gap-2 text-white font-bold text-sm mb-3 pb-2 border-b border-slate-800">
                    <Smartphone className="w-5 h-5 text-cyan-400" />
                    <span>Cihaz 1: GSM Ana Telefonu (SIM Kartlı)</span>
                  </div>
                  <ul className="space-y-2 text-xs text-slate-300">
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>SMS Broadcast Receiver</span>
                      <span className="text-cyan-400 font-mono">SMS API</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>Telephony Call State Manager</span>
                      <span className="text-cyan-400 font-mono">Telecom API</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>WebSocket Server / TCP Socket</span>
                      <span className="text-cyan-400 font-mono">Net Engine</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>Audio Gateway & Speaker Router</span>
                      <span className="text-cyan-400 font-mono">Audio Manager</span>
                    </li>
                  </ul>
                </div>

                {/* Phone 2 */}
                <div className="bg-slate-950 p-5 rounded-xl border border-slate-800">
                  <div className="flex items-center gap-2 text-white font-bold text-sm mb-3 pb-2 border-b border-slate-800">
                    <Smartphone className="w-5 h-5 text-purple-400" />
                    <span>Cihaz 2: Uzak İstemci (SIM Kartsız)</span>
                  </div>
                  <ul className="space-y-2 text-xs text-slate-300">
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>WebSocket Client / Reconnection</span>
                      <span className="text-purple-400 font-mono">Coroutines</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>SMS Conversation UI & Inbox</span>
                      <span className="text-purple-400 font-mono">Jetpack Compose</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>Full-Screen Incoming Call UI</span>
                      <span className="text-purple-400 font-mono">Notification API</span>
                    </li>
                    <li className="bg-slate-900 p-2 rounded flex items-center justify-between">
                      <span>Real-time Voice Stream (Mic / Speaker)</span>
                      <span className="text-purple-400 font-mono">Audio Track</span>
                    </li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 5: DEVELOPMENT STAGES */}
        {activeTab === 'stages' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <h2 className="text-lg font-bold text-white mb-2 flex items-center gap-2">
                <Terminal className="w-5 h-5 text-cyan-400" /> Geliştirme ve Test Aşamaları (Roadmap)
              </h2>
              <p className="text-xs text-slate-400 mb-6">Projeyi adım adım hayata geçirmek için izlenecek mühendislik adımları</p>

              <div className="space-y-4">
                {[
                  { step: 'Aşama 1', title: 'Teknik Fizibilite ve İzin Tanımları', desc: 'Android Manifest izinlerinin (RECEIVE_SMS, READ_PHONE_STATE, RECORD_AUDIO, BLUETOOTH vb.) yapılandırılması.' },
                  { step: 'Aşama 2', title: 'Wi-Fi Hotspot & Socket Köprüsü', desc: 'İki cihazın QR kod ile eşleşmesi ve TCP/WebSocket üzerinden komut kanalının kurulması.' },
                  { step: 'Aşama 3', title: 'SMS Senkronizasyon Modülü', desc: 'Gelen SMSlerin anında ikinci telefona düşmesi ve ikinci telefondan SIM üzerinden SMS gönderimi.' },
                  { step: 'Aşama 4', title: 'Gelen Arama ve Bildirim Yönetimi', desc: 'Birinci cihazda çalınan çağrının ikinci telefonda tam ekran arayüzle gösterilmesi.' },
                  { step: 'Aşama 5', title: 'Çift Yönlü Ses Aktarımı', desc: 'Hoparlör ve ses akış protokolünün entegre edilerek sesin ikinci cihaza taşınması.' },
                  { step: 'Aşama 6', title: 'Gerçek Cihaz Testleri', desc: 'SIM kartlı ve SIM kartsız iki fiziksel Android cihaz üzerinde saha testleri.' },
                ].map((item, idx) => (
                  <div key={idx} className="bg-slate-950 p-4 rounded-xl border border-slate-800 flex items-start gap-4">
                    <div className="px-3 py-1 bg-cyan-500/10 text-cyan-400 rounded-lg text-xs font-mono border border-cyan-500/30">
                      {item.step}
                    </div>
                    <div>
                      <h3 className="text-sm font-bold text-white">{item.title}</h3>
                      <p className="text-xs text-slate-400 mt-1">{item.desc}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* TAB 6: SIMULATOR */}
        {activeTab === 'simulator' && (
          <div className="space-y-6 animate-fade-in">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-xl">
              <div className="flex justify-between items-center mb-6">
                <div>
                  <h2 className="text-lg font-bold text-white flex items-center gap-2">
                    <Play className="w-5 h-5 text-cyan-400" /> İnteraktif İki Cihaz Köprü Simülatörü
                  </h2>
                  <p className="text-xs text-slate-400">SIM'li GSM Ana Cihazı ile SIM kartsız İstemci arasındaki köprü akışını test edin</p>
                </div>
                <div className="flex gap-2">
                  <button
                    onClick={() => setSimState(s => ({ ...s, incomingCall: true }))}
                    className="px-3 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-medium rounded-lg shadow transition"
                  >
                    Simüle Et: Gelen Arama
                  </button>
                  <button
                    onClick={() => {
                      const newMsg = {
                        id: Date.now(),
                        sender: '+90 532 987 6543',
                        text: 'Simüle edilen yeni SMS mesajı!',
                        time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
                        type: 'incoming'
                      };
                      setSimState(s => ({ ...s, smsList: [...s.smsList, newMsg] }));
                    }}
                    className="px-3 py-1.5 bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-medium rounded-lg shadow transition"
                  >
                    Simüle Et: Gelen SMS
                  </button>
                </div>
              </div>

              {/* Dual Phone Grid */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* Phone 1: GSM Host */}
                <div className="bg-slate-950 border border-slate-800 rounded-2xl p-5 relative overflow-hidden">
                  <div className="absolute top-0 right-0 bg-cyan-500/10 text-cyan-400 px-3 py-1 rounded-bl-xl text-[10px] font-mono border-l border-b border-cyan-500/20">
                    CİHAZ 1 (GSM Host - SIM Aktif)
                  </div>
                  <div className="flex items-center gap-3 mb-4">
                    <Smartphone className="w-6 h-6 text-cyan-400" />
                    <div>
                      <h3 className="text-sm font-bold text-white">Samsung Galaxy (Ana Telefon)</h3>
                      <p className="text-[11px] text-emerald-400 flex items-center gap-1">
                        <span className="w-2 h-2 rounded-full bg-emerald-400 animate-ping"></span>
                        Vodafone TR • 4.5G • Hotspot Aktif
                      </p>
                    </div>
                  </div>

                  <div className="space-y-3 text-xs">
                    <div className="bg-slate-900 p-3 rounded-xl border border-slate-800">
                      <div className="text-slate-400 mb-1 font-medium">Bağlantı Durumu</div>
                      <div className="text-white font-mono flex items-center justify-between">
                        <span>İstemci Bağlı (192.168.43.15)</span>
                        <span className="text-emerald-400">● WebSocket OK</span>
                      </div>
                    </div>

                    <div className="bg-slate-900 p-3 rounded-xl border border-slate-800">
                      <div className="text-slate-400 mb-1 font-medium">GSM Modülü Durumu</div>
                      <div className="text-white flex justify-between items-center">
                        <span>Aktif Çağrı: {simState.callActive ? 'Görüşmede (Ses Köprülendi)' : 'Beklemede'}</span>
                        {simState.callActive && <span className="text-cyan-400 animate-pulse">🔊 Ses Aktarılıyor</span>}
                      </div>
                    </div>
                  </div>
                </div>

                {/* Phone 2: Remote Client */}
                <div className="bg-slate-950 border border-slate-800 rounded-2xl p-5 relative overflow-hidden">
                  <div className="absolute top-0 right-0 bg-purple-500/10 text-purple-400 px-3 py-1 rounded-bl-xl text-[10px] font-mono border-l border-b border-purple-500/20">
                    CİHAZ 2 (Uzak İstemci - SIM Yok)
                  </div>
                  <div className="flex items-center gap-3 mb-4">
                    <Smartphone className="w-6 h-6 text-purple-400" />
                    <div>
                      <h3 className="text-sm font-bold text-white">Xiaomi Tablet / İkinci Telefon</h3>
                      <p className="text-[11px] text-purple-400 flex items-center gap-1">
                        <span className="w-2 h-2 rounded-full bg-purple-400"></span>
                        Wi-Fi Hotspot Bağlı • SIM Yok
                      </p>
                    </div>
                  </div>

                  {/* Incoming Call Overlay inside Simulator */}
                  {simState.incomingCall && !simState.callActive && (
                    <div className="bg-amber-500/10 border border-amber-500/30 rounded-xl p-4 mb-4 animate-bounce">
                      <div className="flex items-center gap-2 text-amber-400 font-bold text-xs mb-1">
                        <PhoneCall className="w-4 h-4 animate-pulse" /> Gelen GSM Araması!
                      </div>
                      <div className="text-white font-semibold text-sm">{simState.callerName} ({simState.callerNumber})</div>
                      <div className="flex gap-2 mt-3">
                        <button
                          onClick={() => setSimState(s => ({ ...s, callActive: true, incomingCall: false }))}
                          className="flex-1 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-medium"
                        >
                          Cevapla & Köprüle
                        </button>
                        <button
                          onClick={() => setSimState(s => ({ ...s, incomingCall: false }))}
                          className="flex-1 py-1.5 bg-rose-600 hover:bg-rose-500 text-white rounded-lg text-xs font-medium"
                        >
                          Reddet
                        </button>
                      </div>
                    </div>
                  )}

                  {/* Active Call State */}
                  {simState.callActive && (
                    <div className="bg-cyan-500/10 border border-cyan-500/30 rounded-xl p-4 mb-4">
                      <div className="flex items-center justify-between text-cyan-400 font-bold text-xs mb-1">
                        <span className="flex items-center gap-1"><Volume2 className="w-4 h-4 animate-pulse" /> Aktif Görüşme (Ses Köprüsü Devrede)</span>
                        <span className="font-mono">01:24</span>
                      </div>
                      <div className="text-white text-xs mb-3">{simState.callerName} ile konuşuluyor... Ses ikinci cihazın mikrofonundan alınıp birinci cihaza aktarılıyor.</div>
                      <button
                        onClick={() => setSimState(s => ({ ...s, callActive: false }))}
                        className="w-full py-1.5 bg-rose-600 hover:bg-rose-500 text-white rounded-lg text-xs font-medium"
                      >
                        Görüşmeyi Sonlandır
                      </button>
                    </div>
                  )}

                  {/* SMS Inbox preview */}
                  <div className="bg-slate-900 p-3 rounded-xl border border-slate-800 space-y-2">
                    <div className="text-xs font-bold text-slate-400 flex items-center justify-between">
                      <span>SMS Gelen Kutusu Senkronizasyonu</span>
                      <span className="text-[10px] text-cyan-400">2 Mesaj</span>
                    </div>
                    <div className="max-h-32 overflow-y-auto space-y-2 pr-1">
                      {simState.smsList.map((msg) => (
                        <div key={msg.id} className={`p-2 rounded-lg text-xs ${msg.type === 'incoming' ? 'bg-slate-800 text-slate-200' : 'bg-cyan-950/60 text-cyan-200 ml-4'}`}>
                          <div className="flex justify-between text-[10px] text-slate-400 mb-0.5">
                            <span>{msg.sender}</span>
                            <span>{msg.time}</span>
                          </div>
                          <div>{msg.text}</div>
                        </div>
                      ))}
                    </div>

                    {/* Quick SMS Send */}
                    <div className="flex gap-2 mt-2">
                      <input
                        type="text"
                        placeholder="İkinci telefondan SMS yaz ve gönder..."
                        value={simState.newSmsText}
                        onChange={(e) => setSimState(s => ({ ...s, newSmsText: e.target.value }))}
                        className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-1.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                      />
                      <button
                        onClick={() => {
                          if (!simState.newSmsText.trim()) return;
                          const outMsg = {
                            id: Date.now(),
                            sender: '+90 555 123 4567',
                            text: simState.newSmsText,
                            time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
                            type: 'outgoing'
                          };
                          setSimState(s => ({ ...s, smsList: [...s.smsList, outMsg], newSmsText: '' }));
                        }}
                        className="px-3 py-1.5 bg-cyan-600 hover:bg-cyan-500 text-white rounded-lg text-xs font-medium"
                      >
                        Gönder
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
      </main>

      {/* Footer */}
      <footer className="border-t border-slate-800 bg-slate-900/50 py-6 text-center text-xs text-slate-500">
        <p>Android GSM Telefon Köprüsü Projesi • Teknik Fizibilite & Mimari Raporu • Tüm hakları saklıdır.</p>
      </footer>
    </div>
  );
}
