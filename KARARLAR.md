# Saha Asistanı — Karar Defteri

> **Bu belge nedir?** Saha Asistanı'nın bugünkü halini şekillendiren bütün tasarım kararlarının, **gerekçeleriyle** birlikte tek kaydı.
> Kod "ne yapıldığını" gösterir; bu defter "**neden böyle yapıldığını**" saklar.
>
> **Kurallar (her sohbet, her değişiklikte):**
> 1. Uygulamada bir şey değiştirmeden önce ilgili bölümü oku. Burada yazan bir kararı **bilmeden geri alma**.
> 2. Bir karar değişirse eskisini silme: `Önceki karar` olarak tarihle bırak, yenisini ve nedenini yaz.
> 3. Her yeni özellik / değişiklik sonunda bu defter güncellenir ve kodla birlikte gönderilir.
> 4. Harun "bunu unuttun" derse önce burada ara; yoksa kodda ve değişiklik geçmişinde (`git log`) bul, sonra buraya ekle.
>
> Kaynaklar: kod (`index.html`, `sw.js`, `android/`), değişiklik geçmişi (29.11–02.12.2026), `CLAUDE.md`, Harun'un sohbetlerde söyledikleri.
> İlk derleme: 02.12.2026. Etiketler: **[H]** = Harun'un açık isteği/kararı · **[T]** = teknik zorunluluk · **[Ö]** = Claude'un önerisi, Harun onayladı.

---

## 1. Ürünün amacı ve felsefesi

- **Ana fikir [H]:** "Arkada çok iş yapılsın; arazideki eleman için arayüz çok pratik olsun; ofisteki mühendise çok fazla işlenmiş veri verilsin."
- **Tek uygulama [H]:** Hesaplama aracı, dijital sondaj logu ve proje takibi ayrı uygulamalar değil, **hepsi bir arada**.
- **Kullanıcılar [H]:** Sahada sondajdaki **yardımcı elemana bir telefon veriliyor**; videoyu o çekiyor, verileri o giriyor. Mühendis yanına gelince aynı telefonda Ofis görünümüne geçip detayları görüyor. Rapor ofiste yazılıyor.
- **Sondaj ve jeofizik başka ekipte [H]:** Bu yüzden uygulama sondaj/jeofizik iş takibi yapmaz; numune ve rapor odaklıdır.
- **Saha videosu kritik [H]:** Mevzuat gereği her SPT'de video çekiliyor; geri dönüşü yok → **video kaydında hata olmamalı**.
- **Türkiye uygulaması [H]:** Hesaplar Türkiye'de kullanılan, laboratuvar sonuçlarına dayalı yöntemlerle (TBDY 2018, firma raporlarındaki Meyerhof uygulaması) yapılır. Log JMO şablonuna uyar (herkes bu şablonu kullanmak zorunda).
- **Ticari hedef [H]:** Uygulamayı **satmayı** planlıyor; App Store'a eklemeyi düşünüyor.

## 2. Platform, dağıtım, kurulum

- **Claude hesabı olmadan çalışmalı [H]:** İki seçenekten (paylaşımlı/senkron veri ↔ herkeste çalışan ama veri cihazda kalan) **ikincisi seçildi** → bağımsız HTML + tarayıcı hafızası (localStorage).
- **Tek dosya `index.html` [T]:** Uygulamanın tamamı tek dosyada (IIFE içinde, string birleştirmeli `render()`).
- **iPhone sorunu [T]:** WhatsApp'tan gönderilen HTML dosyası iPhone'da boş açılıyordu (iOS yerel HTML'de JavaScript'i engelliyor) → **PWA'ya** geçildi (ana ekrana eklenir, çevrimdışı çalışır).
- **Barındırma:** Önce Netlify (`saha-asistani.netlify.app`) → telefondan açılmadı ("bağlantı kesildi"; netlify Türkiye'de sorunlu) → Netlify projeleri karışıklık olmasın diye **silindi [H]** → **GitHub Pages** (`https://harunnceylan.github.io/saha-asistani/`, depo `harunnceylan/saha-asistani`, Public [H]).
- **Apple Developer hesabı [H]:** Şimdilik para ödenmeyecek. iPhone'da PWA kullanılıyor. Harun iPhone'da da "Android'deki gibi gerçek uygulama" istiyor; bu, App Store aşamasına kaldı.
- **Android APK:** Web uygulamasını içinde taşıyan WebView sarmalayıcısı (`android/`, `window.SahaNative` köprüsü: video/foto kaydı, dosya kaydetme, sessiz yedek, yazdırma, GPS). Paket `com.bilgezemin.sahaasistani`. İndirme: `.../SahaAsistani.apk`.
  - **İmza anahtarı (`saha-asistani.keystore`, alias `saha`) depoda YOK, Harun'da [T].** Kaybolursa yeni APK eski kurulumun üstüne yüklenemez.
  - **APK her web güncellemesini otomatik almaz [T]:** İçindeki kopya güncellenmek için yeniden derlenmelidir. (03.12 itibarıyla APK 1.34; 2B ve 3B kesit APK'da yok.)
- **Servis çalışanı (`sw.js`) [T]:** Önce ağ, ağ yoksa önbellek. **Her yayında `CACHE_NAME` sürümü artırılır.** 02.12: HTTP önbelleği atlanıyor (`cache: 'no-cache'`), çünkü GitHub Pages ~10 dk önbellek yüzünden telefonda eski sürüm açılıyordu.
- **Sahada Android zorunlu [H, 03.12.2026]:** Satışta "saha için Android şart" denecek. Gerekçe (Harun): Apple pahalı, sahada herkes Android kullanıyor, hafıza kartı avantajı (videolar karta). iPhone (PWA) ofis / Harun'un kendi kullanımı için devam eder. Saha'ya özel yerel (native) özellikler bundan sonra Android'e göre tasarlanır; iPhone'da aynı özellik yoksa sorun sayılmaz.
- **Önce örnek, sonra uygulama [H, 03.12.2026]:** Görünüm/yerleşim değişiklikleri (açılış ekranı, düğmeler, renkler, yeni ekranlar) önce uygulamaya dokunmadan örnek resim olarak gösterilir; Harun beğenirse eklenir. Hata düzeltmeleri doğrudan yapılır. Hesap değişikliklerinde örnek resim yerine eski rapor değerleriyle önce/sonra karşılaştırma tablosu gösterilir. Gerekçe (Harun): beğenilmeyen şey için uygulamayı boşuna kurcalamamak.
- **Açılış animasyonu: UFO [H, 03.12.2026]:** Kamyon üstü sondaj makinesi yerine arazi üstünde süzülen bir UFO (kubbede küçük yeşil uzaylı, kenarda sarı ışıklar); altından toprağa ışık hüzmesi iner, burgu hüzmenin içinden halatla salınıp döner ve deler (halat burguyla birlikte uzar), pasa ve toz aynı; gökte birkaç yıldız; kuyu/burgu ortaya alındı. Gerekçe (Harun): "ilkel kalmış bir alana teknoloji getiriyoruz". *Önceki karar:* kamyon üstü sondaj makinesi (Harun kabinin ters çizildiğini fark etti — ön cam kuleye bakıyordu; çevrilmiş hali ve uzay mekiği örnek olarak gösterildi, UFO seçildi). İmza satırı değişmedi.
- **Açılış süresi 4 sn [H, 03.12.2026]:** Harun "süresi çok kısa" dedi. Burgu 2,4 sn'de deler, başlık 1,9 sn'de, alt yazı 2,2 sn'de, imza 2,4 sn'de belirir, ekran 4 sn'de kapanır. Ekrana dokununca hemen geçilir (sahada sık açılırken beklemek zorunda kalınmasın). *Önceki:* 2,1 sn (burgu 1,3 sn).
- **Açılış ekranı imzası [H, 03.12.2026]:** En altta küçük logo + "Geliştirici: Bilge Zemin Teknolojileri · Sürüm 1.0" (başlık 1,9 sn'de, imza 2,4 sn'de belirir). Logo Harun'un gönderdiği dosyadan; beyaz zemini temizlenip (dünyanın iç çizgileri korunarak) doğrudan turuncu zemine kondu, `index.html` içine gömülü (çevrimdışı), ayrıca depoda `bilge-zemin-logo.png`. Gönderilen logo düşük çözünürlüklü — büyük kullanım için orijinal/vektör dosya gerekir. Sürüm numarası elle yazılı (1.0); satış sürümlerinde güncellenecek. Not: "Bilge Zemin" adının kullanım hakkı (eski ortaklık) satıştan önce netleştirilmeli.
- **Geliştirme tek tarafta [H, 03.12.2026]:** Özellikler önce web sürümünde (index.html / PWA) bitirilir; Android (APK) uyarlaması sonra, toplu yapılır. Gerekçe (Harun): iki sürümün özellikleri aynı olacak, geliştirmeyi tek yerde yapmak mantıklı. Bu sürede yayın akışında APK adımı atlanır; Android'e özel işler (ör. video başına sesli giriş, §6) bekler.
- **Yayın akışı:** `CLAUDE.md` → "Yayın akışı".

## 3. Veri, kayıt ve yedek

- **Yapı [H]:** Proje → sondaj kuyusu → numune (üç seviye). Bir projede derinlikleri farklı onlarca kuyu olabilir.
- **localStorage anahtarları:** `saha-asistani-data` (veri), `-meta` (son değişiklik/yedek zamanı), `-kopyalar` (günlük kopyalar), `-mode` (Saha/Ofis), `-wa` (WhatsApp numarası).
- **Numuneler her zaman derinlik sırasında tutulur** (SPT, UD, litoloji, karot); sonradan araya eklenen doğru yere girer.
- **Günlük iç kopya:** Her gün bir kopya, **son 7 gün**; aynı gün içinde en fazla 10 dakikada bir güncellenir. Ofis görünümünden geri dönülebilir.
- **Silme / içe aktarma öncesi kopya:** Proje, kuyu silmede ve yedekten geri yüklemede önce telefonda kopya saklanır, onay sorulur.
- **Yedek uyarısı:** Son yedekten sonra değişiklik varsa "Yedek alınmamış değişiklik var" bandı çıkar.
- **Android:** `Download/SahaAsistani/Yedek/saha-yedek-YYYY-AA-GG.json` dosyasına sessiz otomatik yedek (aynı gün üzerine yazar).
- **Bilinen risk [açık]:** Veri sadece telefonda; telefon kaybolursa ve yedek dışarı alınmadıysa veri gider. Sunucuya otomatik yedek yok.

## 4. Saha / Ofis görünümü

- **[H]** Arazideki eleman **Saha**, mühendis **Ofis** görünümünü seçer; aynı telefonda geçiş yapılır. Saha butonu yeşil, iki görünümün arka plan rengi farklı.
- **Saha'da gizli olanlar (ofis-only):** hesap sonuçları ve düzeltmeler (N60, N1,60), proje ayarları, temel genişliği B / Df, kalite kontrol paneli, SPT tablosu, sondaj logu, laboratuvar, TBDY/sıvılaşma panelleri, Log Bilgileri (sondaj kotu dahil), WhatsApp ayarı, otomatik kopyalar, proje araçları (Litoloji Tablosu, Konum Planı, Kesit…), silme düğmeleri.
- **Temel genişliği B:** Önce formda gizlenmesi istendi; sonra Ofis'te görünür yapıldı. Adı "Pabuç genişliği" **değil**, "**Temel genişliği B**" [H] (pabuç direk temellerinden kalma, genel kavram değil).

## 5. Proje ve sondaj kuyusu

- **Kuyu alanları [H]:** Proje/Direk No yerine **Ada, Parsel, SK** (sondaj kuyusu no). H466 projesinde Ada alanına direk numarası yazılır [H].
- **Yeni kuyu [H]:** Ada/Parsel önceki kuyudan gelir (projedeki kuyular genelde aynı ada/parselde); **SK numarası otomatik artar** (SK-1 → SK-2). İlk kuyu SK-1.
- **Yeni kuyu varsayılanları:** B = 3,5 m, Df = 2 m (Ofis'te değiştirilebilir). *(Hesap kontrolü yapılmadı — bkz. §20.)*
- **Aşama durumu (Numune/Rapor) kaldırıldı [H]**; butonlar arazide basması kolay olacak şekilde **büyütüldü [H]**. (Daha önce jeofizik ve sondaj adımları durum takibinden çıkarılmış, sadece numune ve rapor bırakılmıştı [H].)
- **Kuyu başlangıç tarihi [H]:** İlk numune (SPT/UD/karot) girildiğinde **otomatik** atanır; sonraki ölçümlerde **güncellenmez**. Kuyudaki bütün numuneler silinirse boşalır.
- **Kuyu sonu [H]:** Metrajı operatör iş bitince kendisi girer; kuyu en alttaki **"Kuyuyu Bitir"** butonuyla bitirilir, bitişte tarih atanır, **sonradan değiştirilebilir**. "Kuyuyu yeniden aç" bitiş tarihini siler, verileri korur.
  - *Önceki karar:* Metraj girilince bitiş tarihi otomatik atanıyordu → Harun istemedi, butona bağlandı.
- **Formasyon alanı kaldırıldı [H]** (önce litoloji tablosu için her kuyuya elle girilen formasyon alanı istenmişti; sonra uygun olmadığı için tamamen kaldırıldı).
- **Sondaj kotu [H]:** Otomatik bilinemez (telefon GPS'i düşeyde yetersiz) → **Ofis → kuyu → Log Bilgileri → "Sondaj kotu (m)"** alanına elle girilir (raporda esas olan bu).
- **Yaklaşık kot — SPT-PRO GPS ile [H, 07.12.2026]:** SPT-PRO'ya NEO-6M GPS takılacak. Her SPT'de cihaz yükseklik ölçer (deney süresince birçok okuma), uygulama kuyudaki tüm SPT ölçümlerinin (≥10) ortalamasını "yaklaşık kot ± hata" olarak gösterir. Ölçümler saatlere yayıldığı için ortalama tek ölçümden belirgin iyi olur ama metre mertebesinde kalır; elle girilen kotun yerine geçmez. Plan: cihaz elipsoit yüksekliği + uydu sayısı/HDOP gönderir, uygulama Türkiye geoidiyle (TG-20) ortometrik kota çevirir, kötü HDOP'lu ölçümleri ayıklar. GPS modülü gelince yapılacak.

## 6. SPT

- **Derinlik önerisi [H]:** Her 1,5 m'lik ızgarada otomatik dolar (son ölçüm + 1,5); **elle değiştirilebilir**, sadece pratiklik için. Öneri başka bir numunenin (UD 0,40 m, karot manevrası) içine düşerse o numunenin bittiği yere kayar (ör. 3,00 UD → 3,40 SPT).
- **Darbe girişi:** N1, N2, N3 (15'er cm). **N = N2 + N3.** Darbe eksikse "Yine de eklensin mi?" onayı; sonradan satırdaki ✏️ ile düzenlenir.
- **Refü:** İşaretlenir, penetrasyon (cm) girilir → gösterim `R 50/x cm`; **hesapta N = 50** alınır.
- **Zemin tipi:** Her SPT ve UD satırına serbest metin "Zemin tipi" girilebilir (hesaplarda zemin cinsini belirlemede kullanılır).
- **Silme onaylı [H]**.
- **Numune listeleri (SPT, UD, litoloji, karot) — Saha görünümünde sadece bir önceki kayıt + giriş formu görünür (ekranda iki şey) [H, 2 Aralık 2026].** Daha eskiler "Önceki n kaydı göster" ile açılır, "Önceki kayıtları gizle" ile kapanır. Ofis görünümünde bütün kayıtlar açık. Gerekçe: arazide ekranda sadece o an yapılacak iş ve kontrol için son kayıt kalsın.
  - *Önceki karar (2 Aralık 2026'ya kadar):* her iki görünümde son 2 kayıt görünür, öncekiler açılır-kapanır.
- **SPT tablosu [H]:** Her kuyu için rapora eklenebilecek tablo (Ofis).
- **Şahmerdan zorunlu olarak otomatik [H]** → CE varsayılanı 0,90 (bkz. §13).

### Video [H]
- SPT formundaki **"Video Ekle"** butonu, o an girilen derinliğe göre videoyu **otomatik isimlendirir**. Sorun: telefonun kendi adlarıyla kaydedilen yüzlerce videoyu sonradan tek tek izleyip adlandırmak.
- **Ad biçimi:** `Proje_SK_DERİNLİKm_SPT.uzantı` (ör. `H466_SK-2_4.50m_SPT.mp4`). Proje adı sonradan eklendi [H]. Uzantı orijinal dosyadan korunur (.mp4/.mov).
- **Yarıda kalan video:** Aynı SPT için devamı çekilirse `_2`, `_3` parça numarası.
- **Klasör (Android) [H]:** `Proje/SK` (ör. `H466/SK-2/`).
- **Video uygulamada saklanmaz [T]:** Sadece doğru adla cihaza indirilir.
- **Video sadece SPT için [H]** (UD'de gerekmez).
- **Planlandı — videonun başına sesli + yazılı giriş [H, 03.12.2026] (Android, YAPILMADI):** Uygulama deneyi bildiği için cümleyi kendisi kurar (ör. "5 Ada 3 Parsel, SK-1, 1,50 metre SPT deneyi"). Telefon kamerasıyla çekim bittikten sonra videonun başına 2–3 sn'lik giriş eklenir: Türkçe yapay ses (Android TextToSpeech) + aynı cümle ekranda yazılı kart. Kamera kalitesi korunur (uygulama içi kamera YOK). Sadece Android (APK); iPhone'da yok (tarayıcı video düzenleyemez) — kabul edildi, sahada Android zorunlu (§2). Gerekenler: imza anahtarı + şifre, gerçek Android telefonda deneme, derleme araçları (bu oturumda ağ kapalı). Telefonda Türkçe çevrimdışı ses paketi yoksa yazılı kart yine eklenir.
### SPT-PRO cihazı (bluetooth) [H, 05.12.2026]
- Harun'un geliştirdiği **SPT-PRO** cihazı (tije bağlanır; darbe + batma ölçer) deney bitince sonucu BLE ile gönderir. Servis `5a1e0001-…-53505450524f`; `…0002` sonuç (okunur+bildirim, JSON: id, durum TAMAM/REFU, n1, n2, n3, N, batma; refüde aralik, aralik_cm), `…0003` canlı darbe.
- **Ayrı buton yok; "Video Ekle" ile birleşik [H]:** sahada sıra SPT kurulur → cihaz tije bağlanır → telefon tripoda → video. Video Ekle'ye basınca uygulama cihaza bağlanır (uygulama açılışında ilk seferde cihaz seçimi; bu dokunuşta kamera açılmaz, "tekrar bas" denir), o anki son sonuç no'su (id) not edilir; kameradan dönünce bundan **yeni** id'li sonuç gelirse 0-15/15-30/30-45 ve refü + penetrasyon (aralik_cm) kutuları dolar. **Otomatik kaydedilmez** — eleman kontrol edip Ölçüm Ekle'ye basar.
- Kamera açıkken bağlantı kopabilir → cihaz son sonucu (ve son 50 deneyi) kalıcı hafızada tutar; uygulama ön plana dönünce yeniden bağlanıp son sonucu okur.
- **Uygulama → cihaz komutları [H, 05.12.2026]:** `…0004` (yazılır). Video Ekle'ye basınca `B` → cihaz deneyi kendisi başlatır (o an 0 cm; eleman yeşil butona basmaz). Sonuç uygulamaya ulaşınca `A<id>` → cihaz ancak o zaman HAZIR'a döner (veri kesin ulaşmadan sıfırlanmaz; süreli sıfırlama bilinçli olarak YOK). Cihaz butonları yedek olarak kalır.
- Cihaz LED'i: HAZIR yeşil yanıp söner, deney kırmızı kayar, tamam yeşil kayar, refü mor kayar.
- **Kuyu bilgisi cihaz ekranında [H, 19.12.2026]:** Cihazın HAZIR ekranı yenilendi (taslak B: mavi zemin, büyük HAZIR, altta kuyu + derinlik; GPS/pil/BT üst ince şeritte). Uygulama bağlanınca ve derinlik kutusu değişince `K<SK no>|<derinlik m>` komutu yollar (SK no Türkçe harfsiz, ≤12 karakter; derinlik kutudaki değer, boşsa sıradaki SPT derinliği; aynı bilgi tekrar yollanmaz; deney beklenirken yollanmaz). Cihaz yazılımı v0.5.6+.
- **Video adı Android tarayıcıda [05.12.2026]:** Paylaşım menüsüyle kaydetme sadece iPhone'da; Android Chrome'da video doğrudan doğru adla İndirilenler'e iner (klasör `Proje/SK` sadece APK'da mümkün).
- Video Ekle'nin altında durum satırı (bağlı / bekleniyor / n. darbe / ✓ sonuç yazıldı); dokununca bağlanır (videosuz kullanım için de).
- Web Bluetooth gerekir: **Android Chrome'da çalışır; iPhone Safari'de yok** (iPhone'da Bluefy tarayıcısıyla denenebilir). APK (WebView) henüz desteklemiyor — Android uyarlamasında yerel BLE ile yapılacak. Bluetooth olmayan tarayıcıda satır hiç görünmez.

### SPT ilerleme grafiği [H, 07.12.2026]
- **Fikir (Harun):** Cihaz her darbeyi ve tijin konumunu ölçtüğü için her SPT'de darbe darbe batma bilinir; aralık toplamlarının göremediği çakıl/sert seviye ya da ani batma grafikte görülür (ör. ilk 10 cm 6 darbe, sonraki 3 cm 6 darbe, sonra 2 cm tek darbe).
- **Grafik:** yatay darbe sayısı, dikey batma (0–45 cm, aşağı), basamaklı çizgi; 15/30/45 kesikli çizgiler, sağda aralık darbe sayıları.
- **Kriterler [H onayladı]:** *Ani direnç (çakıl şüphesi):* bir aralıkta üst üste ≥3 darbede batma, o aralığın ortalamasının yarısından az → turuncu bölge + uyarı; hemen sonraki darbe ≥1,5×ortalama ve ≥1 cm indiyse "birden indi" diye eklenir (mavi şerit). *Ani batma:* tek darbede ≥2,5×ortalama ve ≥1,5 cm. *Hız değişimi:* aralığın ilk 10 cm'si ile son 5 cm'si arasında cm/darbe oranı ≥1,5 kat (hızlandı) ya da ≤0,67 (yavaşladı). Aynı aralıkta ani direnç ya da ani batma varsa hız değişimi yazılmaz; hız değişimi için her iki parçada en az 3 darbe gerekir. *Aralıklar arası (07.12, örneklerden sonra eklendi):* bir aralığın cm/darbe değeri bir öncekinin üçte birine düşerse "X cm'de ani sertleşme" uyarısı (ör. kayaya girme), 3 katına çıkarsa "ani yumuşama" notu. Deney 45 cm'ye ulaşmadan durduysa "refü" notu. **Uyarılar yorumdur; N değişmez.**
- **Kim görür [H]:** Sahadaki eleman görmez (Ofis'te SPT Ölçümleri başlığında "İlerleme" düğmesi; yalnız veri olan kuyuda çıkar). **Yazdırılabilir** (A4, iki sütun).
- **Veri:** `reading.blows` = her darbeden sonraki toplam batma (cm, deney başından). Kaynak sırası: cihaz sonucundaki `dmm` (darbe başına batma, **mm tam sayı — önerilen**, 512 bayt sınırına sığar), `z` (toplam cm) ya da `dz` (darbe başına cm) → yoksa deney sırasında canlı gelen `{darbe, cm}` bildirimleri (1..n eksiksizse). Darbe sayısı sonuçtaki n1+n2+n3 ile uyuşmazsa ya da ölçüm geri giderse veri kaydedilmez. Kayıt "Ölçüm Ekle" ile olur; darbe sayıları sonradan elle değiştirilirse grafikte not çıkar.
- **Cihaz yazılımı için yapılacak:** Kamera açıkken BLE kopabildiği için canlı bildirimler eksik kalabilir → SPT-PRO sonuç JSON'una `"dmm":[...]` (her darbenin batması, mm, tam sayı) eklenmeli ve son deneylerle birlikte kalıcı hafızada tutulmalı. Eklenene kadar grafik yalnız bağlantı kopmayan deneylerde çıkar.

- **Açık istek [H]:** Eleman Saha Asistanı'nı kullanmayabilir; videolar normal kamerayla çekilip eleman video başında sesle kuyu, derinlik ve deney türünü söyleyecek → PC'de bir klasördeki videoları **sese göre otomatik isimlendirip klasörlere ayıran** araç istendi (henüz yapılmadı).

## 7. UD numunesi

- **[H]** Sadece derinlik bilgisi (darbe/hesap yok); **video gerekmez**.
- Öneri her 3 m; kuyu daha derine indiyse geriye dönük derinlik önerilmez (sıradaki numune derinliğinden önerilir). UD önce alınır, SPT +0,40'a kayar.

## 8. Karot ve sandık

- Manevra (başlangıç–bitiş), toplam/SCR/RQD uzunluğu → **TCR, SCR, RQD %**. RQD sınıfı: <25 Çok zayıf · <50 Zayıf · <75 Orta · <90 İyi · ≥90 Çok iyi.
- Karot başlangıcı son numunenin bittiği yerden önerilir.
- **Sandık fotoğrafı:** `Proje_SK_Sandik-n.jpg`. Ofis'te sandık fotoğrafından **yarı otomatik TCR/RQD** ölçümü (perspektif düzeltme, kırık/kayıp tespiti); çakışan manevra varsa onay sorulur.

## 9. Litoloji

- Derinlik aralığı + **serbest metin açıklama**. Zemin türü (log deseni, kesit, hesaplar için) açıklamadan çıkarılır (`jmoLith`).
  - **İpucu [Ö]:** Ana zemini büyük harfle yazmak ("siltli KİL") türün doğru anlaşılmasını sağlar.
- **Litoloji Tablosu [H]:** Projedeki tüm kuyuların litolojisini birleştiren tablo (formasyon sütunu kaldırıldı, bkz. §5).

## 10. Yeraltı suyu (YASS)

- İlk görülme, sondaj sonu, 24 saat sonra; ya da "rastlanmadı". Hesapta öncelik: **24 saat → sondaj sonu → ilk**.

## 11. Konum, plan, KML

- **"Şu Anki Konumu Al"** butonu; **±2 m doğruluğa kadar bekler** (en fazla 90 sn), anlık doğruluk gösterir; ulaşılamazsa en iyi sonucu kaydetmek için onay sorar. Var olan konumun üstüne yazmadan önce onay.
- Koordinat dönüşümü: **ITRF96 TM3** (DOM = round(boylam/3)·3) ve **UTM**.
- **Konum Planı:** Kuyuların planı (yeşil bitmiş, turuncu devam eden); kesit hatları mavi kesikli.
- **KML** (Google Earth) dışa aktarma; koordinatı olmayan kuyular için uyarı.

## 12. WhatsApp bildirimi

- Mühendisin numarası proje sayfasında (Ofis). SPT, UD, litoloji ve karot manevrası için satırdaki **yeşil simgeyle** hazır mesaj açılır; eleman sadece "Gönder"e basar. Örnek: `Proje · SK-1 · 1.50 m SPT: 5-6-9 (N=15)`.
- **Otomatik açılma varsayılan KAPALI** (istenirse açılır).

## 13. Hesap yöntemleri

> Ayrıntılı formüller `CLAUDE.md` → "Hesap yöntemleri". Burada **kararlar ve gerekçeler**:

> ### ⛔ KAPANMIŞ KONU — H466 hesap yöntemi uygulama için GEÇERSİZ [H, 02.12.2026]
> Uygulamanın hesapları **TBDY 2018**'e göre yapılır ve bu konu kapanmıştır. H466 projesinde (Kayseri–Gölbaşı hattı) kullanılan yaklaşım — `qa = N/0,08·((B+0,3)/B)²`, "Df'ye en yakın SPT'nin N30'u", zayıf/orta/iyi eşikleri (0–1,5 / 1,5–3 / ≥3 kg/cm²) — uygulamadan **çok önce kaldırıldı** ve **geri getirilmeyecek**. H466, Harun'un ayrı bir proje işidir; oradaki notlar uygulamanın hesaplarına kaynak değildir. Hesaplarda soru çıkarsa ölçüt TBDY ve aşağıdaki güncel uygulamadır; H466 ile karşılaştırma yapılmaz.

- **SPT düzeltmeleri (TBDY 2018 EK 16B):** N60 = N·CE·CR·CB·CS; N1,60 = CN·N60; CN = min(1,70; 9,78·√(1/σ'vo)); σ'vo deney bitiş derinliğinde (z + 0,45), YASS altında γ′.
  - **CE = 0,90 [H]** — TBDY Tablo 16B.1 otomatik tokmak alt sınırı; projede değiştirilebilir. *Önceki karar: 0,75.*
  - CR (tij boyu): <4 m 0,75 · <6 0,85 · <10 0,95 · ≥10 1,0 (raporlardaki uygulama).
  - CB (kuyu çapı): ≤115 mm 1,00 · ≤150 1,05 · >150 1,15. CS = 1,0. Varsayılan çap 100 mm.
  - γ: laboratuvar ortalaması varsa o, yoksa proje ayarı (varsayılan 18 kN/m³).
- **Meyerhof taşıma gücü (firma raporlarındaki uygulama) [H]:** qa = 8·N_ort·((B+0,3)/B)²·Kd; B ≤ 1,2 m → 12·N_ort·Kd.
  - **N_ort temel altındaki SPT'lerden [H]** (varsayılan "Df ve aşağısı"; seçenekler: Df…Df+2B, tümü, elle). N_ort tam sayıya yuvarlanır (raporlardaki gibi).
  - Kd varsayılan 1 (raporlardaki uygulama); istenirse 1 + 0,33·Df/B ≤ 1,33.
  - Tasarım değeri 0,5 kg/cm² adımla aşağı yuvarlanır (elle girilebilir). Ks = tasarım × 400 × 3.
  - **Sınıf adı verilmez [kod]:** Sonuçta yalnızca renk ayrımı var; "zayıf/orta/iyi" gibi ad yok (standart bir sınıflama olmadığı için).
- **TBDY Denk. 16.8 taşıma gücü:** qt = qk/1,4. Kohezyonlu → cu (lab UU; yoksa 5·N60, Stroud). Kohezyonsuz → φ′ (lab kesme kutusu; yoksa √(20·N1,60)+20, Hatanaka-Uchida). Parametre bölgesi Df…Df+B (boşsa Df+2B).
  - **[H] Lab sonucu yoksa SPT'den tahmin edilir ve "lab sonucu yok, SPT ile hesaplandı" uyarısı gösterilir**; lab sonucu gelince kendiliğinden lab değeriyle hesaplanır.
- **Zemin sınıfı (TBDY Tablo 16.1):** ZA > 1500 m/s · ZB 760–1500 · ZC 360–760 · ZD 180–360 · ZE < 180; (Vs)30/(N60)30/(cu)30 **temel alt kotundan** (16.4.2). ZE/ZF uyarıları (PI, w, cu, turba, yumuşak kil kalınlıkları).
- **Sıvılaşma (TBDY EK 16B):** Su altı, ≤ 20 m, kum/silt (PI<12), N1,60<30; FS = τR/τdeprem ≥ 1,10. SDS ve Mw projeden (Mw varsayılan 7,5). Sıvılaşan kuyu varsa ZF uyarısı.
- **Laboratuvar:** TS 1500 / USCS sınıfı, PI, Ic, LI, Cc (Terzaghi-Peck). Lab PDF içe aktarma bekliyor (bkz. §20).

## 14. Kalite kontrol (Ofis, otomatik)

Kuyu ve proje bazında uyarılar:
- SK no / koordinat yok.
- Aynı/çakışan derinlikte iki SPT (⛔); SPT ile UD/karot çakışması — **aynı derinlikten iki numune alınamaz** (⛔).
- Darbe sayısı eksik (⛔); refü penetrasyonu yok; SPT video kaydı yok.
- **Her 1,5 m'lik manevrada numune kuralı:** SPT+UD+karot birlikte değerlendirilir; 1,55 m'den uzun numunesiz ilerleme uyarı (kuyu sonu dahil).
- Sondaj derinliği yetersiz olabilir (TBDY EK 16A.1.4: Df + 1,5·B; sağlam tabakaya 3 m girildiyse uygun). Sığ YASS + gevşek iri daneli zemin → 20 m kuralı uyarısı.
- Litoloji yok / boşluk / çakışma / açıklama boş / kuyu sonuna kadar girilmemiş.
- Karot TCR/RQD girilmemiş; YASS bilgisi yok; lab: bitiş < başlangıç, PI > 50, cu < 25.

## 15. Sondaj logu

- **[H] JMO "Zemin ve Temel Etüt Raporu" EK-5 log formatı**, EK-6 zemin simgeleri; **15 m/sayfa**; UD ve karot ayrı şeritlerde, numaralı; kaya özellikleri (ayrışma, dayanım); telefonda yana kaydırma; PDF olarak yazdırılır.
- **Şablonla birebir [H, 07.12.2026]:** Log JMO EK-5 orijinaliyle (JMO ek dosyası s. 30) karşılaştırıldı; şablonda **N grafiği yok** (önerilen grafik sütunu eklenmedi). İki fark düzeltildi: "Darbe sayısı" başlığı N sütununu da kapsıyor; Açıklamalar kutusuna VST Veyn deneyi, P Presiyometre deneyi, K/C Karot örnek, BST Basınçlı su deneyi eklendi (iki sütun, küçük yazı; sayfa yüksekliği ve 15 m/sayfa değişmedi). "R Refü" bizim eklememiz (N sütununda R yazıldığı için).
- **iPhone'da log yazdırma [14.12.2026]:** iPhone ana ekran uygulamasında `window.print()` çalışmadığı için düğme **"Görüntüyü Kaydet / Yazdır"** olur. Log HTML olduğu ve Safari HTML→resim yolunu (SVG foreignObject) tuvali kirletip engellediği için, ekrandaki her log sayfası kutu/çizgi/yazı satırı konumlarıyla **saf SVG'ye** çevrilir (`domToSvg`), sonra 3× çözünürlükte PNG yapılır; her 15 m sayfa ayrı resim (`Proje_SK_Log_s1.png`…). Hepsi birlikte Paylaş / Yazdır menüsüne verilir. PNG'ye çevrilemezse SVG dosyası olarak verilir. Android, bilgisayar ve APK'da Yazdır aynen kalır. Aynı `domToSvg` tablolar, konum planı ve ilerleme grafiği için de kullanılıyor (§17).
- Log başlık bilgileri: proje (mahalle vb.) ve kuyu (sondaj kotu, muhafaza borusu…) "Log Bilgileri" panellerinde (Ofis).

## 16. Çıktılar

- SPT tablosu, Litoloji tablosu, Laboratuvar tablosu, sondaj logu, kesit → yazdır / PDF.
- **Excel** (proje çalışma kitabı), **KML**, **JSON yedek**.

## 17. Jeolojik kesit (02.12.2026)

- **Amaç [H]:** Projede 2+ kuyu varken kuyular arasında litolojik kesit. Ofis → proje → **Kesit**.
- **Kuyu seçimi ve sıra:** Kuyulara dokunarak seçilir, oklarla sıralanır; eksikler (kot/konum/litoloji yok) işaretlenir.
- **Kot:** Log Bilgileri'ndeki sondaj kotu. Eksikse uyarı + diğer kuyuların **ortalaması** kullanılır (hiçbirinde yoksa 0,00). *Önceki deneme:* eksik kota 0 vermek kesiti bozduğu için değiştirildi.
- **Mesafe:** Kuyu koordinatlarından otomatik (TM3); elle girilebilir; ikisi de yoksa 10 m + uyarı.
- **Katman bağlama [Ö→H]:** Aynı zemin türleri **sırayı bozmadan** otomatik bağlanır (en uzun ortak alt dizi); "Tanımsız" türler otomatik bağlanmaz. **Son karar mühendisin:** "Katman bağlantılarını düzenle" ile her bağlantı değiştirilir/kaldırılır; çapraz bağlantıya izin yok; "Otomatik bağlantıya dön".
- **Eşleşmeyen katmanlar** kama şeklinde biter (karşı kuyunun sınırında). Son bağlantıdan sonraki birimler bağlanmaz, "?" konur. Kesit notu: "Kuyular arası sınırlar enterpolasyondur".
- **Düşey abartma:** otomatik ya da 1×…100×. Çok uzun kesitlerde yatay ölçek daraltılıp ortalanır.
- **Arazi yüzeyi [H]:** "Dümdüz değil, abartmadan eğimli" → kuyular arası **şematik hafif dalga** (uçlarda kuyu kotuna oturur, her çizimde aynı). Açıkken nota "arazi yüzeyi şematiktir" eklenir; kapatılabilir.
- **SPT gösterimi [H]:**
  - N etiketleri **açık yeşilden (0) koyuya (50+)** renk derecelendirmeli; refü 50+ rengi; lejantta renk çubuğu.
  - Kuyular arası **N çizgileri**: aynı derinlik (±0,8 m) eşlenir, renk bir uçtan diğerine geçer. Eşleşme **derinliğe** göre (kota göre değil).
  - Kuyu yanında **dikey N şeridi**: aynı katmanda deneyler arası renk geçişi, **katman sınırında kesilir** [Ö→H]; ölçüm olmayan üst/alt boyanmaz.
  - **Şeffaf N renk alanı** (kesitin tamamı, litoloji altından görünür): kuyu içinde katman sınırında kesik, kuyular arası aynı derinlikte geçiş, tek kuyuda veri varsa diğerine doğru solar; sadece çizilen katman alanında.
- **Rapor / Analiz düğmesi [Ö→H]:** Rapor = litoloji + renkli N etiketleri + YASS, düz yüzey. Analiz = N renk alanı + N şeridi, şematik yüzey. Yeni kesitler Rapor ile başlar; ayarlar tek tek de değiştirilebilir ("Özel ayar"). *Harun'un notu: "olmasa da olurdu" — kaldırılabilir, şimdilik duruyor.*
- **Katman sınırları: Doğrusal | Yumuşak [H, 03.12.2026]:** *(Düğme adları ilk gün "Düz | Eğri" idi; Harun'un onayıyla rapor diline uygun "Doğrusal | Yumuşak" enterpolasyon yapıldı. Aşağıda Düz = Doğrusal, Eğri = Yumuşak.)* Kesit ekranında seçilir (Düzenle → Görünüm'de de var), kesitle birlikte kaydedilir. **Düz** (varsayılan, eski çizim): sınırlar kuyudan kuyuya düz çizgi, eşleşmeyen tabakalar ortada sivri kamayla biter, son bağlantıdan sonraki birimlerde "?". **Eğri:** 3B yan yüzlerle aynı hesap — ortak tabakaların kalınlığı S-eğrisiyle geçer, eşleşmeyen tabaka karşı kuyuya doğru incelip ≈ %62 mesafede yuvarlak sivrilir (son bağlantıdan sonrakiler de böyle kamalanır, "?" konmaz). Elle düzeltilen bağlantılar iki seçenekte de geçerli. Rapor/Analiz düğmeleri bu seçeneği değiştirmez; arazi yüzeyi (şematik dalga) ayrı seçenek olarak kalır. Gerekçe (Harun): 3B'deki yumuşak geçiş daha anlaşılır, 2B'de de seçilebilsin.
- Kesitler projede kayıtlı (A-A', B-B'…); Konum Planı'nda hat olarak görünür; A4 yatay yazdırma.
- **iPhone'da kesit yazdırma [14.12.2026]:** Ana ekrana eklenen uygulamada (iPhone PWA) `window.print()` hiç çalışmıyor (Safari'de çalışır) — Harun "Yazdır / PDF Kaydet çalışmıyor" dedi. iPhone ana ekran uygulamasında düğme **"Görüntüyü Kaydet / Yazdır"** olur: kesit SVG'si desenleriyle birlikte yüksek çözünürlüklü PNG'ye çevrilir (başlık, proje bilgisi, kesit, lejant). Açılan pencerede **Paylaş / Yazdır** (iPhone paylaşım menüsünde Yazdır, Resmi Kaydet, Dosyalara Kaydet), uzun basıp Fotoğraflara Ekle, Dosya olarak indir. PNG'ye çevrilemezse çizim SVG dosyası olarak verilir. Android, bilgisayar ve APK'da eski Yazdır düğmesi aynen kalır. **Log da çözüldü (§15). 14.12'de bütün Yazdır düğmeleri tek yardımcıdan (`doPrint`) geçer:** APK → yerel yazdırma; iPhone ana ekran uygulaması → ekrandaki sayfa `domToSvg` ile resme çevrilir (üstte başlık · proje · tarih şeridi), Paylaş / Yazdır menüsü; diğerleri → tarayıcı yazdırma. iPhone'da düğme adları kendiliğinden "Görüntüyü Kaydet / Yazdır" olur. Kapsananlar: SPT tablosu, litoloji tablosu, laboratuvar tablosu, konum planı, SPT ilerleme grafikleri (kesit ve log kendi özel yollarıyla). Resim iPhone tuval sınırına (~16 milyon piksel) göre ölçeklenir.
- **Bilinen sınırlamalar:** Renk alanı katmanları değil derinliği takip eder (katman boyunca enterpolasyon iyileştirmesi önerildi, yapılmadı). Otomatik bağlama bazen dik geometri üretebilir → mühendis kontrol etmeli.

## 17-B. 3B kesit (uygulamaya eklendi: 03.12.2026)

- **Ne zaman çıkar [H]:** Kesitte 3+ kuyu varsa ve kuyuların konumları bir **alan** oluşturuyorsa, kesit ekranının üstünde **2B | 3B** düğmesi çıkar. Uygulama kendiliğinden 3B'ye **geçmez**; 2B rapor kesiti hep durur. 2 kuyuda düğme yok. Kuyular neredeyse düz bir hattaysa (alan < 0,04·en uzun mesafe²) düğme gösterilmez.
- **Hangi kuyular:** Kesite seçilmiş kuyular. Konumu olmayan ya da başka bir kuyuyla aynı yerde (< 0,5 m) olan kuyu 3B'ye alınmaz, uyarıda yazar. Konumlu kuyu 3'ten azsa "konumu girilmiş en az 3 kuyu gerekir" notu çıkar.
- **Geometri:** Kuyular gerçek TM3 konumlarında. Dış sınır, kuyuların dış bükey zarfı (convex hull). Üst ve alt yüzler kuyular arası **Delaunay üçgenlemesiyle** kurulur; içte kalan kuyular üstte nokta olarak görünür.
- **Yan yüzler [H]:** Zarfın her kenarı, o iki kuyu arasındaki 2B kesit mantığıyla çizilir. **2B'de elle düzeltilmiş bağlantılar 3B'de de kullanılır** (ters sırada kaydedilmişse de). Eşleşmeyen tabaka komşu kuyuya doğru incelip ≈ %62 mesafede yuvarlak sivrilerek biter (kamalanma). Ortak tabakaların kalınlığı S-eğrisiyle geçer. Bağlantıda iki farklı zemin türü eşlenmişse yüzün ortasında renk/desen değişir.
- **Üst yüzey [H]:** Kuyu kotları arasında doğrusal geçiş + şematik hafif dalga (kuyularda sıfır, genlik kuyular arası mesafeye göre 0,15–0,8 m, her açılışta aynı). Desen, en yakın kuyunun en üst biriminden. Alt yüz kuyu sonlarından düz; deseni en yakın kuyunun en alt birimi.
- **Desenler [H]:** Yan ve üst yüzlerde düz renk yerine **JMO EK-6 litoloji desenleri** (2B kesit ve logdaki desenlerin aynısı), ışığa göre gölgeli.
- **Kontroller:** Parmakla sağa çekince blok sağa döner, yukarı-aşağı bakış açısını değiştirir. Düşey abartı kaydırıcısı (1–30×; başta otomatik), Otomatik döndür, N değerleri aç/kapa, Üstten, Alttan, Başa al. Kuzey oku, YASS işareti (kuyunun solunda), SPT N daireleri (2B ile aynı renk ölçeği, refü "R").
- **Görüntüyü Kaydet [H]:** Ekrandaki açı 2400×1700 PNG olarak kaydedilir: beyaz zemin, başlık (3B JEOLOJİK KESİT …, proje, kuyular, tarih), lejant (desenler, YASS, N renk çubuğu), kuzey oku, alt not "Düşey abartı … · Kuyular arası sınırlar tahminidir (enterpolasyon), arazi yüzeyi şematiktir." Android'de dosya kaydedilir, iPhone'da paylaşım menüsü açılır.
- **Görüntüyü Kaydet hatası düzeltildi [03.12.2026]:** iPhone'da düğme çalışmıyordu: resim gecikmeli (toBlob) üretildiği için iOS paylaşım menüsünü "dokunma bitti" sayıp açmıyordu, hata sessizce yutuluyordu. Artık resim aynı dokunuşta eşzamanlı üretilip paylaşım hemen açılıyor. Paylaşım yine açılamazsa resim tam ekranda gösterilir (parmağını basılı tutup Fotoğraflara Ekle / Paylaş) + "Dosya olarak indir".
- **"The operation is insecure" hatası [03.12.2026]:** iPhone Safari, SVG resmi çizilmiş tuvalin resim olarak dışarı verilmesini engelliyor. JMO desenleri artık önceden PNG'ye çevrilip `index.html` içine gömülü (`S3_PAT_PNG`, ~22 KB); **desenler (jmoPatternDefs) değişirse `python3 tools/desen-png-uret.py` çalıştırılmalı.** Yine engellenirse resim desensiz (düz renk) üretilir. Bu sırada Ofiyolit deseninde kaçışsız "<" karakteri bulundu (resim olarak hiç yüklenmiyordu) → `&lt;` yapıldı.
- **3B'de yok:** Yazdır düğmesi (yerine Görüntüyü Kaydet), katman bağlantısı düzenleme (2B'de yapılır, 3B'ye yansır), N renk alanı / şerit.
- **Bilinen sınırlamalar:** Yan yüzleri yalnız o kenarın iki kuyusu belirler; içteki kuyuların litolojisi yan yüzlere yansımaz. Üst yüzde birimler arası sınır "en yakın kuyu" bölgeleridir (tahmin). Çok yatık bakışta etiketler üst üste binebilir.
- **Deneme sayfası** `ornekler/3b-kesit-ornek.html` tarihçe için duruyor.

## 18. Arayüz kararları

- Arazi için **büyük butonlar ve alanlar** [H]; Yeni Proje / Yeni SK düğmesi iPhone'da kaymayan sabit konumda.
- Jeoloji çekici simgesi; kamyon üstü sondaj makinesi (burgu ve pasa) animasyonlu açılış ekranı; ana ekranda özet paneli; simgeli paneller.
- Numune listelerinde Saha'da sadece son kayıt + form görünür, Ofis'te hepsi (§6).
- Silme işlemleri hep onaylı.

## 19. Bilinçli olarak YAPILMAYANLAR / geri alınanlar

| Konu | Karar | Neden |
|---|---|---|
| Formasyon alanı | Kaldırıldı [H] | Harun'a göre uygun olmadı |
| Aşama durumu (Numune/Rapor) | Kaldırıldı [H] | Sahada gereksiz kalabalık |
| Jeofizik/sondaj iş takibi | Yok [H] | Başka ekip yürütüyor |
| Taşıma gücü sınıf adı (zayıf/orta/iyi) | Uygulamada yok | Standart bir sınıflama değil |
| H466 hesap yöntemi (N/0,08, Df'ye en yakın N30, zayıf/orta/iyi eşikleri) | Kaldırıldı, geri gelmeyecek [H] | Hesaplar TBDY 2018'e göre; H466 ayrı bir proje (§13) |
| Bitiş tarihinin metrajla otomatik atanması | Kaldırıldı [H] | Kuyuyu Bitir butonuna bağlandı |
| "Pabuç genişliği" adı | Kullanılmaz [H] | "Temel genişliği B" |
| Netlify | Bırakıldı [H] | Telefonda açılmadı; GitHub Pages'e geçildi |
| Apple Developer hesabı | Şimdilik yok [H] | Maliyet; PWA ile idare |
| WhatsApp otomatik açılma | Varsayılan kapalı | Elemanı rahatsız etmesin |
| Videoyu uygulamada saklamak | Yok [T] | Sadece doğru adla cihaza indirilir |
| GPS'ten kot | Yok [T] | Telefon düşeyde yetersiz; elle girilir |
| SPT cihazı ↔ uygulama entegrasyonu | Ertelendi [H] | Önce cihaz geliştirilecek (QR / Bluetooth sonra) |

- **Gerçek topoğrafya (uydu yükseklik verisi / haritacı alımı) 3B kesite eklenmeyecek [H, 02.12.2026]:** "gereksiz detay". Yüzey ölçülmüş kuyu kotlarından geçer; tekrar önerme.

## 20. Açık işler ve doğrulanması gerekenler

1. **Saha denemesi yapılmadı** — en önemli eksik.
2. **Hesaplar mühendislik kontrolünden geçmedi:** gizli varsayılanlar (B = 3,5 m, Df = 2 m), N düzeltmeleri, sınıf sınırları eski raporlarla (ör. H466) karşılaştırılmalı.
   - Doğrulama ölçütü **TBDY 2018** ve güncel uygulamadır (§13). H466 yöntemiyle karşılaştırma yapılmaz — o konu kapandı.
3. **Veri yedeği:** sunucuya otomatik yedek yok (§3).
4. **APK güncel değil** (2B/3B kesit yok); yeniden derleme için imza anahtarı + şifre gerekli.
5. **Laboratuvar PDF içe aktarma:** Harun'dan seçilebilir yazılı örnek PDF bekleniyor.
6. **Oturma hesabı:** örnek rapor bekleniyor.
7. **14 Aralık:** kod düzenlemesi (modüller, otomatik testler, veri sürümü/göç, imza anahtarını güçlü şifreyle yenileme, deponun açık/kapalı kararı, belgeler/Issues) + İngilizce ve "Uluslararası (ASTM / Eurocode 7)" ayar paketi. Almanca ancak DPH + DIN 4023 log ile.
8. **Videoları sese göre isimlendirme aracı** (PC) — istendi, yapılmadı (§6). Uygulamayla çekilenler için gerekmez; normal kamerayla çekilenler için hâlâ geçerli.
   - **Video başına sesli + yazılı giriş (Android)** — planlandı, yapılmadı (§6).
9. ~~"Yaklaşık kot"~~ → kabul edildi (07.12): SPT-PRO GPS'i ile, §… "Yaklaşık kot — SPT-PRO GPS ile"; modül gelince.
10. **App Store / satış** planı.
11. Bilinen veri hataları Harun'a bildirildi (92282, 1549-2, D-321 raporları).
12. **3B kesit — uygulamaya eklendi (03.12.2026), bkz. §17-B.** *Önceki durum (02.12.2026):* deneme hazırdı, Harun "daha eklemeyelim, hazırda dursun" demişti. Saha denemesinde gerçek projeyle kontrol edilmeli. APK'ya henüz girmedi (imza anahtarı gerekli).
13. **Yedek Al notu (fikir, bekletiliyor):** düğme altına "Açılan menüden Dosyalara Kaydet → iCloud Drive" yazısı. Harun: şimdi yapmayalım. (Paylaşma ekranındaki "kod" görünümü JSON yedek dosyasının içeriğidir.)

## 21. Değişiklik geçmişi (özet)

| Tarih | Ne değişti |
|---|---|
| (GitHub öncesi) | Tek HTML → PWA; Netlify; proje→kuyu→numune; Ada/Parsel/SK; video isimlendirme; UD; litoloji tablosu; Saha/Ofis; 1,5 m derinlik önerisi |
| 29.11 | GitHub Pages; video adına proje adı, Android klasörleri; Kuyuyu Bitir; Ada/Parsel kalıtımı, SK artışı; açılış animasyonu |
| 30.11 | Aşama durumu kaldırıldı, büyük butonlar; GPS (±2 m); refü, YASS, karot, sandık fotoğrafı; N60/N1,60; koordinat dönüşümü, plan; sondaj logu (JMO EK-5); Excel, KML; Saha/Ofis + kalite kontrol; otomatik yedek ve günlük kopyalar; TBDY SPT, laboratuvar, TS 1500, zemin sınıfı, Meyerhof; N_ort temel altı; WhatsApp; video parça numarası; APK 1.27 |
| 01.12 | TBDY ZA 1500, (X)30 temel altından, Denk. 16.8; **CE 0,90**; Android kaynakları; sıvılaşma, sondaj derinliği, ZE/ZF; 1,5 m numune kuralı, çakışma kontrolü; SPT düzenleme, boş darbe uyarısı; sabit Yeni Proje/SK düğmesi; APK 1.34 |
| 02.12 | (Karar defterinde netleştirildi) H466 hesap yöntemi uygulama için geçersiz, hesaplar TBDY'ye göre — konu kapalı |
| 02.12 | Jeolojik kesit ve SPT renk gösterimleri; şematik arazi yüzeyi; Rapor/Analiz; servis çalışanı önbellek düzeltmesi; `CLAUDE.md` devam notu; bu karar defteri |
| 03.12 | **3B kesit uygulamaya eklendi** (2B \| 3B düğmesi, Delaunay, JMO desenleri, kamalanma, Görüntüyü Kaydet); sahada Android zorunlu kararı; servis çalışanı v48 |
| 03.12 | 2B kesite "Katman sınırları: Doğrusal \| Yumuşak" seçeneği (3B ile aynı yumuşak geçiş); servis çalışanı v49 |
| 03.12 | Açılış ekranına logo + "Geliştirici: Bilge Zemin Teknolojileri · Sürüm 1.0"; "önce örnek, sonra uygulama" kuralı; servis çalışanı v51 |
| 03.12 | Açılış animasyonu: kamyon yerine UFO; servis çalışanı v52 |
| 03.12 | Açılış süresi 2,1 → 4 sn (dokununca geçer); servis çalışanı v53 |
| 03.12 | 3B Görüntüyü Kaydet iPhone'da çalışmıyordu → düzeltildi (eşzamanlı paylaşım + tam ekran yedek); servis çalışanı v54 |
| 03.12 | Görüntüyü Kaydet: iPhone "operation is insecure" → desenler gömülü PNG; Ofiyolit deseni düzeltildi; servis çalışanı v55 |
| 05.12 | **SPT-PRO cihazı bluetooth bağlantısı** (Video Ekle ile birleşik, kameradan dönünce SPT kutuları otomatik dolar; §6); servis çalışanı v56 |
| 05.12 | SPT-PRO: Video Ekle cihazı başlatır, sonuç alınınca cihaz HAZIR'a döner (§6); servis çalışanı v57 |
| 06.12 | Android tarayıcıda video doğrudan doğru adla iner; SPT-PRO komut hataları durum satırında görünür; servis çalışanı v59 |
| 07.12 | Sondaj logu JMO EK-5 ile birebir: "Darbe sayısı" N'yi kapsıyor, Açıklamalar'a VST/P/K-C/BST; servis çalışanı v60 |
| 07.12 | **SPT ilerleme grafiği** (darbe–batma, çakıl şüphesi/ani batma/hız değişimi uyarıları; Ofis, yazdırılabilir); cihazdan `z` listesi ya da canlı darbeler; servis çalışanı v61 |
| 07.12 | İlerleme grafiği: cihazdan `dmm` (darbe başına mm) listesi de kabul; servis çalışanı v62 |
| 07.12 | İlerleme grafiği kuralları: aralıklar arası ani sertleşme/yumuşama, refü notu; az darbeli hız uyarısı kaldırıldı; servis çalışanı v63 |
| 07.12 | Cihaz sohbetindeki v63 ile aynı numaraya denk geldi → v64 (ilerleme kuralları + uzun okuma birlikte) |
| 14.12 | iPhone ana ekran uygulamasında 2B kesit "Görüntüyü Kaydet / Yazdır" (PNG + Paylaş menüsü); servis çalışanı v65 |
| 14.12 | iPhone ana ekran uygulamasında sondaj logu "Görüntüyü Kaydet / Yazdır" (sayfa sayfa saf SVG → PNG); servis çalışanı v66 |
| 14.12 | iPhone ana ekran uygulamasında bütün Yazdır düğmeleri (SPT/litoloji/lab tabloları, konum planı, ilerleme) resim + Paylaş; servis çalışanı v67 |
| 19.12 | SPT-PRO HAZIR ekranında kuyu + derinlik: uygulama `K<SK>|<m>` komutu yollar (§6); servis çalışanı v68 |
