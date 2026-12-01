# Saha Asistanı — Android APK derleme notları

Android uygulaması, web uygulamasını (kök dizindeki `index.html`) çevrimdışı açan ince bir WebView sarmalayıcısıdır.

## İçerik
- `java/com/bilgezemin/sahaasistani/MainActivity.java` — WebView + `window.SahaNative` köprüsü (video/foto kaydı, dosya kaydetme, yedek, yazdırma, GPS)
- `proj/` — apktool proje iskeleti (manifest, kaynaklar, `apktool.yml` sürüm bilgisi)
- `icon/` — uygulama simgesi kaynakları

## Gerekenler
- JDK 8+ (`javac`), `android.jar` (API 30), `dx` (dex-tools 2.4 içindeki dx-30.0.2.jar), apktool, uber-apk-signer
- İmza anahtarı `saha-asistani.keystore` (alias `saha`). **Depoda yoktur**, Harun'da saklanır. Aynı anahtar kullanılmazsa yeni APK eski kurulumun üstüne yüklenemez.

## Adımlar
```bash
# 1) Java derle
javac -source 8 -target 8 -bootclasspath android-30/android.jar -d classes java/com/bilgezemin/sahaasistani/*.java
# 2) dex üret
java -cp dx-30.0.2.jar com.android.dx.command.Main --dex --output=proj/classes.dex classes
# 3) web uygulamasını içine koy (sw.js hariç)
rm -rf proj/assets/www && mkdir -p proj/assets/www && cp ../index.html ../manifest.json ../*.png proj/assets/www/
# 4) apktool.yml içinde versionCode / versionName artır, sonra paketle
java -jar apktool.jar b proj -o saha-unsigned.apk
# 5) imzala
java -jar uber-apk-signer.jar --apks saha-unsigned.apk --ks saha-asistani.keystore --ksAlias saha --ksPass <şifre> --ksKeyPass <şifre> -o signed
```
Paket adı `com.bilgezemin.sahaasistani`, minSdk 24, targetSdk 30.
