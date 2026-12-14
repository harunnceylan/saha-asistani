# Saha Asistanı — devam notu (yeni sohbet için)

Sahibi: Harun Ceylan (jeoloji mühendisi, zemin etüdü). Yazılımcı değil; bütün yazılım işini Claude yapıyor. Türkçe konuşulur.
Ürün mantığı: "Arazideki adam için arayüz çok pratik, ofistekine çok fazla işlenmiş veri." → Saha / Ofis görünümü.

## ÖNCE OKU: `KARARLAR.md`
Uygulamanın bütün tasarım kararları ve gerekçeleri `KARARLAR.md` karar defterinde. Bir şeyi değiştirmeden önce ilgili bölümü oku; orada yazan bir kararı bilmeden geri alma. Her değişiklikten sonra defteri güncelle (karar değişirse eskisini "Önceki karar" olarak tarihle bırak). Harun "unuttun" derse önce orada ara.

## Nerede ne var
- Canlı uygulama (iPhone PWA): https://harunnceylan.github.io/saha-asistani/  (GitHub Pages; netlify Türkiye'de engelli)
- Android APK: https://harunnceylan.github.io/saha-asistani/SahaAsistani.apk (her sürümde aynı ada konur)
- `index.html` — uygulamanın tamamı (tek dosya, ~4.000 satır, IIFE içinde string birleştirmeli render(), veri localStorage'da)
  - anahtarlar: saha-asistani-data, -meta, -kopyalar, -mode, -wa
- `sw.js` — çevrimdışı önbellek; HER yayında sürümü artır (14 Aralık itibarıyla `saha-asistani-v66`)
- `android/` — WebView sarmalayıcısı (MainActivity.java, `window.SahaNative` köprüsü), apktool projesi, `BUILD.md` derleme adımları
- İmza anahtarı `saha-asistani.keystore` (alias `saha`) depoda YOK; Harun'da. Kaybolursa APK güncellemesi üstüne kurulamaz.
- Son APK: android/proj/apktool.yml içindeki sürüme bak (1 Aralık: 1.34)
- 5 Aralık: SPT-PRO cihazı (Harun'un ESP32 SPT cihazı) Web Bluetooth ile Video Ekle'ye bağlandı; KARARLAR §6
- 7 Aralık: SPT ilerleme grafiği (reading.blows; Ofis → SPT Ölçümleri → İlerleme). Cihaz yazılımı v0.5.1'de `dmm` listesi eklendi (07.12; MTU 517, ≤510 bayt, son 50 deney LittleFS'te) — gerçek cihazla deneme bekleniyor (KARARLAR "SPT ilerleme grafiği")
- 2 Aralık: jeolojik kesit (kuyular arası, SPT N renkleri, Rapor/Analiz görünümü) eklendi; ayrıntılar KARARLAR.md §17

## Yayın akışı
1. index.html düzenle → Playwright ile dene (Chromium kurulu). JMO desenleri değiştiyse `python3 tools/desen-png-uret.py` (3B için gömülü PNG'ler)
2. sw.js sürümünü artır
3. APK — ŞİMDİLİK ATLANIR (3 Aralık kararı: önce web sürümü bitirilecek, Android uyarlaması sonra toplu; KARARLAR §2): www → proj/assets/www (sw.js hariç), apktool.yml versionCode/versionName artır, apktool b, uber-apk-signer ile imzala
4. KARARLAR.md'yi güncelle
5. index.html, sw.js, KARARLAR.md, SahaAsistani.apk, android/proj/apktool.yml → commit + push (main)

## Hesap yöntemleri (raporlarla doğrulandı)
- SPT (TBDY 2018 EK 16B): σ'vo = γ·(z+0,45), su altında γ'; CN = min(1,70; 9,78·√(1/σ'vo)); CR: <4 m 0,75 · <6 0,85 · <10 0,95 · ≥10 1,0; N60 = N·CE·CR·CB·CS; N1,60 = CN·N60
- CE varsayılanı 0,90 (otomatik tokmak alt sınırı, Tablo 16B.1), projede değiştirilebilir
- Meyerhof (firma raporları): qa = 8·N_ort·((B+0,3)/B)²·Kd; B ≤ 1,2 m → 12·N_ort; N_ort temel altı SPT'lerden, tam sayıya yuvarlanır; tasarım 0,5 kg/cm² adımla aşağı; Ks = tasarım×400×3
- TBDY Denk. 16.8 taşıma gücü: qt = qk/1,4; kohezyonlu → cu (lab UU, yoksa 5·N60 Stroud + uyarı), kohezyonsuz → φ′ (lab kesme kutusu, yoksa √(20·N1,60)+20 Hatanaka-Uchida + uyarı); parametreler Df…Df+B
- Zemin sınıfı (Tablo 16.1): ZA > 1500, ZB 760–1500, ZC 360–760, ZD 180–360, ZE < 180; (X)30 temel alt kotundan (16.4.2)
- Sıvılaşma (EK 16B): su altı, ≤ 20 m, kum/silt PI<12, N1,60<30; FS = τR/τdeprem ≥ 1,10; SDS ve Mw projeden
- Kontroller: her 1,5 m manevrada numune (SPT/UD/karot birlikte); aynı derinlikte iki numune hatası; EK 16A.1.4 sondaj derinliği; ZE/ZF kalınlık kontrolleri
- Derinlik önerileri: SPT her 1,5 m, UD her 3 m (UD önce alınır, SPT +0,40'a kayar); karot son numuneden başlar
- Koordinat: ITRF96 TM3 (DOM = round(lon/3)·3) ve UTM; GPS ±2 m'ye kadar bekler
- Sondaj logu: JMO "Zemin ve Temel Etüt Raporu" EK-5 formatı, 15 m/sayfa, EK-6 litoloji simgeleri

## Açık işler / kararlar
- Laboratuvar PDF içe aktarma: Harun'dan seçilebilir yazılı örnek PDF bekleniyor
- Oturma hesabı: örnek rapor bekleniyor
- 14 Aralık: kod düzenlemesi (modüller, otomatik testler, imza anahtarını güçlü şifreyle yenileme, depo açık/kapalı) + İngilizce ve "Uluslararası (ASTM / Eurocode 7)" ayar paketi. Almanca ancak DPH + DIN 4023 log ile.
- GPS'ten kot: telefon düşeyde yetersiz (Android elipsoit yüksekliği); sondaj kotu elle giriliyor. "Yaklaşık kot" KABUL (07.12): SPT-PRO'nun GPS'i her SPT'de ölçecek, uygulama kuyu başına ortalayacak (KARARLAR "Yaklaşık kot — SPT-PRO GPS ile"); GPS modülü gelince.
- Sahada Android zorunlu (3 Aralık). Planlı: SPT videosunun başına yapay ses + yazılı kart (Android, KARARLAR §6) — anahtar + telefon denemesi gerekli.
- 3 Aralık: 3B kesit uygulamaya eklendi (kesit ekranında 2B | 3B; KARARLAR §17-B). APK'da yok — yeniden derleme için imza anahtarı gerekli.
- WhatsApp bildirimi: satırdaki yeşil simgeyle (otomatik açılma varsayılan kapalı)
- Bilinen veri hataları Harun'a bildirildi (92282, 1549-2, D-321 raporları)
