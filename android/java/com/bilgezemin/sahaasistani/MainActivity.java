package com.bilgezemin.sahaasistani;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaScannerConnection;
import android.os.Handler;
import android.os.Looper;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Saha Asistani - Android kabugu.
 * Uygulamanin kendisi assets/www/index.html icinde, tamamen internetsiz calisir.
 * Bu sinif sadece telefonun yerel ozelliklerini (kamera, galeri, indirilenler,
 * yazdirma/PDF, geri tusu) web arayuzune baglar.
 */
public class MainActivity extends Activity {

    private static final int REQ_VIDEO = 101;
    private static final int REQ_FILE = 102;
    private static final int REQ_PERM_VIDEO = 103;
    private static final int REQ_PERM_TEXT = 104;
    private static final int REQ_PERM_LOC = 105;
    private static final int REQ_PHOTO = 106;
    private static final String K_PNAME = "pendingPhotoName";
    private static final String K_PURI = "pendingPhotoUri";
    private static final String K_PDIR = "pendingPhotoDir";

    private static final String FOLDER = "SahaAsistani";
    private static final String PREFS = "saha";
    private static final String K_NAME = "pendingVideoName";
    private static final String K_URI = "pendingVideoUri";
    private static final String K_DIR = "pendingVideoDir";

    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private Uri chooserCameraUri;
    private SharedPreferences prefs;

    private String waitingVideoName, waitingVideoFolder;
    private String waitingTextName, waitingTextContent, waitingTextMime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(0xFFC2540A);
        }

        web = new WebView(this);
        web.setBackgroundColor(0xFFC2540A);
        getWindow().getDecorView().setBackgroundColor(0xFFC2540A);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setTextZoom(100);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("file://")) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignored) { }
                return true;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                boolean wantsImage = false;
                String[] types = params.getAcceptTypes();
                if (types != null) for (String t : types) if (t != null && t.startsWith("image")) wantsImage = true;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(wantsImage ? "image/*" : "*/*");
                Intent chooser = Intent.createChooser(i, wantsImage ? "Fotoğraf çek veya seç" : "Dosya seç");
                chooserCameraUri = null;
                if (wantsImage && !needsLegacyStoragePermission()) {
                    try {
                        ContentValues v = new ContentValues();
                        String nm = "SandikHam_" + System.currentTimeMillis() + ".jpg";
                        v.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                        if (Build.VERSION.SDK_INT >= 29) {
                            v.put(MediaStore.MediaColumns.DISPLAY_NAME, nm);
                            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + FOLDER + "/Ham");
                        } else {
                            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), FOLDER + "/Ham");
                            if (!dir.exists()) dir.mkdirs();
                            v.put(MediaStore.MediaColumns.DISPLAY_NAME, nm);
                            v.put(MediaStore.MediaColumns.DATA, new File(dir, nm).getAbsolutePath());
                        }
                        chooserCameraUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                        if (chooserCameraUri != null) {
                            Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            cam.putExtra(MediaStore.EXTRA_OUTPUT, chooserCameraUri);
                            cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
                        }
                    } catch (Exception ignored) { chooserCameraUri = null; }
                }
                try {
                    startActivityForResult(chooser, REQ_FILE);
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });

        web.addJavascriptInterface(new Bridge(), "SahaNative");
        setContentView(web);
        web.loadUrl("file:///android_asset/www/index.html");

        // Uygulama kamera acikken kapanmis olabilir: bekleyen video varsa sahipsiz kalmasin.
        if (savedInstanceState == null) {
            String leftover = prefs.getString(K_URI, null);
            if (leftover != null) {
                // Onceki oturumdan kalan bos kayit varsa temizle (dolu ise dokunma).
                cleanupIfEmpty(Uri.parse(leftover));
                clearPending();
            }
        }
    }

    // ------------------------------------------------------------------
    // Web arayuzunden cagrilan metodlar
    // ------------------------------------------------------------------
    private class Bridge {
        @JavascriptInterface
        public void captureVideo(final String name) {
            runOnUiThread(new Runnable() {
                public void run() { startVideoCapture(name, null); }
            });
        }

        @JavascriptInterface
        public void captureVideoInFolder(final String name, final String folder) {
            runOnUiThread(new Runnable() {
                public void run() { startVideoCapture(name, folder); }
            });
        }

        @JavascriptInterface
        public void capturePhotoInFolder(final String name, final String folder) {
            runOnUiThread(new Runnable() {
                public void run() { startPhotoCapture(name, folder); }
            });
        }

        @JavascriptInterface
        public void saveBase64File(final String name, final String b64, final String mime) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        saveBytes(name, android.util.Base64.decode(b64, android.util.Base64.DEFAULT), mime, "Dosya kaydedildi");
                    } catch (Exception e) {
                        new AlertDialog.Builder(MainActivity.this).setTitle("Kaydedilemedi")
                                .setMessage(String.valueOf(e.getMessage())).setPositiveButton("Tamam", null).show();
                    }
                }
            });
        }

        // Sessiz otomatik yedek: Download/SahaAsistani/Yedek/<ad> (aynı ad varsa üzerine yazar)
        @JavascriptInterface
        public boolean saveBackupSilent(String name, String content) {
            try {
                byte[] bytes = content.getBytes("UTF-8");
                String sub = FOLDER + "/Yedek";
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentResolver cr = getContentResolver();
                    String rel = Environment.DIRECTORY_DOWNLOADS + "/" + sub + "/";
                    try {
                        cr.delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?",
                                new String[]{name, rel});
                    } catch (Exception ignored) { }
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + sub);
                    Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) return false;
                    OutputStream os = cr.openOutputStream(uri, "w");
                    if (os == null) return false;
                    os.write(bytes); os.close();
                    return true;
                } else {
                    if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) return false;
                    File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), sub);
                    if (!dir.exists() && !dir.mkdirs()) return false;
                    File f = new File(dir, name);
                    FileOutputStream fos = new FileOutputStream(f, false);
                    fos.write(bytes); fos.close();
                    MediaScannerConnection.scanFile(MainActivity.this, new String[]{f.getAbsolutePath()}, null, null);
                    return true;
                }
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void getLocation() {
            runOnUiThread(new Runnable() {
                public void run() { locTarget = 8; locMaxMs = 15000; MainActivity.this.startLocation(); }
            });
        }

        @JavascriptInterface
        public void startLocation(final double target, final int maxSec) {
            runOnUiThread(new Runnable() {
                public void run() { locTarget = (float) target; locMaxMs = Math.max(10, maxSec) * 1000L; MainActivity.this.startLocation(); }
            });
        }

        @JavascriptInterface
        public void stopLocation() {
            runOnUiThread(new Runnable() {
                public void run() { cancelLocation(); }
            });
        }

        @JavascriptInterface
        public void saveTextFile(final String name, final String content, final String mime) {
            runOnUiThread(new Runnable() {
                public void run() { saveText(name, content, mime); }
            });
        }

        @JavascriptInterface
        public void printPage(final String title) {
            runOnUiThread(new Runnable() {
                public void run() {
                    PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
                    String t = (title == null || title.length() == 0) ? "Saha Asistani" : title;
                    pm.print(t, web.createPrintDocumentAdapter(t), new PrintAttributes.Builder().build());
                }
            });
        }
    }

    private boolean needsLegacyStoragePermission() {
        return Build.VERSION.SDK_INT < 29 && Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED;
    }

    // ------------------------------------------------------------------
    // Video: dogru adla Movies/SahaAsistani klasorune
    // ------------------------------------------------------------------
    private void startVideoCapture(String name, String folder) {
        folder = cleanFolder(folder);
        if (needsLegacyStoragePermission()) {
            waitingVideoName = name;
            waitingVideoFolder = folder;
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM_VIDEO);
            return;
        }
        Uri target;
        try {
            target = createVideoEntry(name, folder);
        } catch (Exception e) {
            target = null;
        }
        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
        if (target != null) {
            intent.putExtra(MediaStore.EXTRA_OUTPUT, target);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        prefs.edit()
                .putString(K_NAME, name)
                .putString(K_URI, target == null ? null : target.toString())
                .putString(K_DIR, folder)
                .commit();
        try {
            startActivityForResult(intent, REQ_VIDEO);
        } catch (ActivityNotFoundException e) {
            if (target != null) deleteQuietly(target);
            clearPending();
            notifyVideo(false, name, "Telefonda kamera uygulaması bulunamadı.");
        }
    }

    /** Movies/SahaAsistani icinde, verilen adla bos bir video kaydi olusturur. */
    private static String cleanFolder(String folder) {
        if (folder == null) return "";
        StringBuilder out = new StringBuilder();
        for (String part : folder.split("/")) {
            String p = part.replaceAll("[\\\\:*?\"<>|]", "").trim();
            if (p.length() == 0 || p.equals(".") || p.equals("..")) continue;
            if (out.length() > 0) out.append('/');
            out.append(p);
        }
        return out.toString();
    }

    private static String subPath(String folder) {
        return (folder == null || folder.length() == 0) ? FOLDER : FOLDER + "/" + folder;
    }

    private Uri createVideoEntry(String name, String folder) throws Exception {
        ContentResolver cr = getContentResolver();
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.MIME_TYPE, mimeForName(name));
        if (Build.VERSION.SDK_INT >= 29) {
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/" + subPath(folder));
            return cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
        } else {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), subPath(folder));
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Klasör oluşturulamadı");
            File f = uniqueFile(dir, name);
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, f.getName());
            v.put(MediaStore.MediaColumns.TITLE, f.getName());
            v.put(MediaStore.MediaColumns.DATA, f.getAbsolutePath());
            return cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
        }
    }

    private void handleVideoResult(int resultCode, Intent data) {
        final String name = prefs.getString(K_NAME, "video.mp4");
        final String folder = prefs.getString(K_DIR, "");
        String uriStr = prefs.getString(K_URI, null);
        final Uri target = uriStr == null ? null : Uri.parse(uriStr);
        clearPending();

        final Uri returned = (data != null) ? data.getData() : null;

        if (resultCode != RESULT_OK) {
            // Iptal edildi. Kamera yine de dosyaya yazmis olabilir - doluysa koru.
            if (target != null && sizeOf(target) > 0) {
                finishVideo(target, name, folder);
            } else {
                if (target != null) deleteQuietly(target);
                notifyVideo(false, name, null);
            }
            return;
        }

        new Thread(new Runnable() {
            public void run() {
                try {
                    // 1) Kamera dogrudan bizim dosyamiza yazdiysa: tamam.
                    if (target != null && sizeOf(target) > 0) {
                        finishVideo(target, name, folder);
                        return;
                    }
                    // 2) Kamera kendi yerine kaydedip adresini dondurduyse: adlandirilmis kopya al.
                    if (returned != null && (target == null || !returned.equals(target))) {
                        Uri dest = target != null ? target : createVideoEntry(name, folder);
                        copy(returned, dest);
                        if (sizeOf(dest) > 0) {
                            finishVideo(dest, name, folder);
                            return;
                        }
                    }
                    if (target != null) deleteQuietly(target);
                    notifyVideo(false, name,
                            "Video adlandırılmış olarak kaydedilemedi. Kamera kendi galerisine kaydetmiş olabilir, lütfen galeriyi kontrol edin.");
                } catch (final Exception e) {
                    if (target != null && sizeOf(target) == 0) deleteQuietly(target);
                    notifyVideo(false, name,
                            "Video adlandırılmış olarak kaydedilemedi (" + e.getMessage()
                                    + "). Kamera kendi galerisine kaydetmiş olabilir, lütfen galeriyi kontrol edin.");
                }
            }
        }).start();
    }

    private void finishVideo(Uri uri, String requested, String folder) {
        String actual = displayName(uri);
        if (actual == null) actual = requested;
        if (Build.VERSION.SDK_INT < 29) {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), subPath(folder));
            MediaScannerConnection.scanFile(this, new String[]{new File(dir, actual).getAbsolutePath()}, null, null);
        }
        final String shown = actual;
        runOnUiThread(new Runnable() {
            public void run() {
                Toast.makeText(MainActivity.this,
                        "Video kaydedildi: Movies/" + subPath(folder) + "/" + shown, Toast.LENGTH_LONG).show();
            }
        });
        notifyVideo(true, actual, null);
    }

    private void notifyVideo(final boolean ok, final String name, final String message) {
        runOnUiThread(new Runnable() {
            public void run() {
                String js = "window.__onVideoSaved && window.__onVideoSaved(" + ok + ","
                        + JSONObject.quote(name == null ? "" : name) + ","
                        + (message == null ? "null" : JSONObject.quote(message)) + ")";
                web.evaluateJavascript(js, null);
                if (!ok && message != null && !hasWindowFocus()) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // GPS konumu: 15 sn icinde en iyi okumayi al (<= 8 m olursa hemen bitir)
    // ------------------------------------------------------------------
    private LocationManager locManager;
    private LocationListener locListener;
    private Location bestLoc;
    private boolean locDone = true;
    private float locTarget = 8;
    private long locMaxMs = 15000;
    private final Runnable locTimeoutTask = new Runnable() { public void run() { finishLocation(); } };
    private final Handler handler = new Handler(Looper.getMainLooper());

    private void startLocation() {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_PERM_LOC);
            return;
        }
        locManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        boolean gps = false, net = false;
        try { gps = locManager.isProviderEnabled(LocationManager.GPS_PROVIDER); } catch (Exception ignored) { }
        try { net = locManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER); } catch (Exception ignored) { }
        if (!gps && !net) {
            notifyLocation(false, 0, 0, 0, "Telefonun konum servisi kapalı. Ayarlardan Konum'u açıp tekrar dene.");
            return;
        }
        bestLoc = null;
        locDone = false;
        locListener = new LocationListener() {
            public void onLocationChanged(Location l) {
                if (locDone) return;
                if (!l.hasAccuracy()) return;
                if (bestLoc == null || l.getAccuracy() < bestLoc.getAccuracy()) bestLoc = l;
                web.evaluateJavascript("window.__onNativeLocationProgress && window.__onNativeLocationProgress("
                        + bestLoc.getLatitude() + "," + bestLoc.getLongitude() + "," + bestLoc.getAccuracy() + ")", null);
                if (bestLoc.getAccuracy() <= locTarget) finishLocation();
            }
            public void onStatusChanged(String p, int st, Bundle b) { }
            public void onProviderEnabled(String p) { }
            public void onProviderDisabled(String p) { }
        };
        try {
            if (gps) locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locListener, Looper.getMainLooper());
            if (net) locManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locListener, Looper.getMainLooper());
        } catch (SecurityException e) {
            locDone = true;
            notifyLocation(false, 0, 0, 0, "Konum izni verilmedi.");
            return;
        }
        handler.removeCallbacks(locTimeoutTask);
        handler.postDelayed(locTimeoutTask, locMaxMs);
    }

    private void cancelLocation() {
        if (locDone) return;
        locDone = true;
        handler.removeCallbacks(locTimeoutTask);
        try { if (locManager != null && locListener != null) locManager.removeUpdates(locListener); } catch (Exception ignored) { }
    }

    private void finishLocation() {
        if (locDone) return;
        locDone = true;
        handler.removeCallbacks(locTimeoutTask);
        try { if (locManager != null && locListener != null) locManager.removeUpdates(locListener); } catch (Exception ignored) { }
        if (bestLoc != null) {
            notifyLocation(true, bestLoc.getLatitude(), bestLoc.getLongitude(), bestLoc.getAccuracy(), null);
        } else {
            notifyLocation(false, 0, 0, 0, "GPS sinyali alınamadı. Açık alana çıkıp tekrar dene.");
        }
    }

    private void notifyLocation(boolean ok, double lat, double lon, float acc, String msg) {
        String js = "window.__onNativeLocation && window.__onNativeLocation(" + ok + "," + lat + "," + lon + "," + acc + ","
                + (msg == null ? "null" : JSONObject.quote(msg)) + ")";
        web.evaluateJavascript(js, null);
    }

    @Override
    protected void onDestroy() {
        try { if (locManager != null && locListener != null) locManager.removeUpdates(locListener); } catch (Exception ignored) { }
        super.onDestroy();
    }

    // ------------------------------------------------------------------
    // Yedek / disa aktarma: Download/SahaAsistani
    // ------------------------------------------------------------------
    private void saveText(String name, String content, String mime) {
        if (needsLegacyStoragePermission()) {
            waitingTextName = name;
            waitingTextContent = content;
            waitingTextMime = mime;
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM_TEXT);
            return;
        }
        try {
            saveBytes(name, content.getBytes("UTF-8"), mime, "Yedek kaydedildi");
        } catch (Exception e) {
            new AlertDialog.Builder(this).setTitle("Kaydedilemedi").setMessage(String.valueOf(e.getMessage()))
                    .setPositiveButton("Tamam", null).show();
        }
    }

    private void saveBytes(String name, byte[] bytes, String mime, String title) throws Exception {
        if (needsLegacyStoragePermission()) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM_TEXT);
            throw new Exception("Depolama izni gerekiyor, izin verip tekrar dene.");
        }
        {
            String shown = name;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, mime == null ? "application/json" : mime);
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) throw new Exception("kayıt oluşturulamadı");
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(bytes);
                os.close();
                String dn = displayName(uri);
                if (dn != null) shown = dn;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER);
                if (!dir.exists()) dir.mkdirs();
                File f = uniqueFile(dir, name);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(bytes);
                fos.close();
                shown = f.getName();
                MediaScannerConnection.scanFile(this, new String[]{f.getAbsolutePath()}, null, null);
            }
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage("İndirilenler/" + FOLDER + "/" + shown)
                    .setPositiveButton("Tamam", null)
                    .show();
        }
    }

    // ------------------------------------------------------------------
    // Sandık fotoğrafı: Pictures/SahaAsistani/Proje/SK
    // ------------------------------------------------------------------
    private void startPhotoCapture(String name, String folder) {
        folder = cleanFolder(folder);
        if (needsLegacyStoragePermission()) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM_TEXT);
            notifyPhoto(false, name, "Depolama izni verip tekrar dene.");
            return;
        }
        Uri target;
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= 29) {
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + subPath(folder));
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), subPath(folder));
                if (!dir.exists()) dir.mkdirs();
                File f = uniqueFile(dir, name);
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, f.getName());
                v.put(MediaStore.MediaColumns.DATA, f.getAbsolutePath());
            }
            target = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
        } catch (Exception e) {
            target = null;
        }
        if (target == null) {
            notifyPhoto(false, name, "Fotoğraf dosyası oluşturulamadı.");
            return;
        }
        prefs.edit().putString(K_PNAME, name).putString(K_PURI, target.toString()).putString(K_PDIR, folder).commit();
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, target);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQ_PHOTO);
        } catch (ActivityNotFoundException e) {
            deleteQuietly(target);
            prefs.edit().remove(K_PNAME).remove(K_PURI).remove(K_PDIR).commit();
            notifyPhoto(false, name, "Telefonda kamera uygulaması bulunamadı.");
        }
    }

    private void handlePhotoResult(int resultCode) {
        String name = prefs.getString(K_PNAME, "foto.jpg");
        String folder = prefs.getString(K_PDIR, "");
        String u = prefs.getString(K_PURI, null);
        prefs.edit().remove(K_PNAME).remove(K_PURI).remove(K_PDIR).commit();
        if (u == null) { notifyPhoto(false, name, null); return; }
        Uri target = Uri.parse(u);
        if (sizeOf(target) > 0) {
            String actual = displayName(target);
            if (actual == null) actual = name;
            if (Build.VERSION.SDK_INT < 29) {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), subPath(folder));
                MediaScannerConnection.scanFile(this, new String[]{new File(dir, actual).getAbsolutePath()}, null, null);
            }
            Toast.makeText(this, "Fotoğraf kaydedildi: Pictures/" + subPath(folder) + "/" + actual, Toast.LENGTH_LONG).show();
            notifyPhoto(true, actual, null);
        } else {
            deleteQuietly(target);
            notifyPhoto(false, name, resultCode == RESULT_OK ? "Fotoğraf kaydedilemedi, tekrar dene." : null);
        }
    }

    private void notifyPhoto(boolean ok, String name, String message) {
        String js = "window.__onPhotoSaved && window.__onPhotoSaved(" + ok + "," + JSONObject.quote(name == null ? "" : name) + ","
                + (message == null ? "null" : JSONObject.quote(message)) + ")";
        web.evaluateJavascript(js, null);
    }

    // ------------------------------------------------------------------
    // Sistem geri donusleri
    // ------------------------------------------------------------------
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE) {
            if (fileCallback != null) {
                Uri[] result = null;
                if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                    result = new Uri[]{data.getData()};
                } else if (resultCode == RESULT_OK && chooserCameraUri != null && sizeOf(chooserCameraUri) > 0) {
                    result = new Uri[]{chooserCameraUri};
                }
                if (chooserCameraUri != null && (result == null || !result[0].equals(chooserCameraUri))) cleanupIfEmpty(chooserCameraUri);
                chooserCameraUri = null;
                fileCallback.onReceiveValue(result);
                fileCallback = null;
            }
        } else if (requestCode == REQ_VIDEO) {
            handleVideoResult(resultCode, data);
        } else if (requestCode == REQ_PHOTO) {
            handlePhotoResult(resultCode);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        boolean granted = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
        if (requestCode == REQ_PERM_VIDEO) {
            String n = waitingVideoName, f = waitingVideoFolder;
            waitingVideoName = null;
            waitingVideoFolder = null;
            if (granted && n != null) startVideoCapture(n, f);
            else notifyVideo(false, n, "Depolama izni verilmeden video kaydedilemez.");
        } else if (requestCode == REQ_PERM_LOC) {
            if (granted) startLocation();
            else notifyLocation(false, 0, 0, 0, "Konum izni verilmedi. Telefon Ayarları → Uygulamalar → Saha Asistanı → İzinler → Konum'dan izin verebilirsin.");
        } else if (requestCode == REQ_PERM_TEXT) {
            String n = waitingTextName, c = waitingTextContent, m = waitingTextMime;
            waitingTextName = waitingTextContent = waitingTextMime = null;
            if (granted && n != null) saveText(n, c, m);
            else Toast.makeText(this, "Depolama izni verilmeden kaydedilemez.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.__nativeBack ? window.__nativeBack() : false",
                new ValueCallback<String>() {
                    public void onReceiveValue(String value) {
                        if (!"true".equals(value)) {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setMessage("Uygulamadan çıkılsın mı?")
                                    .setPositiveButton("Çık", new android.content.DialogInterface.OnClickListener() {
                                        public void onClick(android.content.DialogInterface d, int w) { finish(); }
                                    })
                                    .setNegativeButton("Vazgeç", null)
                                    .show();
                        }
                    }
                });
    }

    // ------------------------------------------------------------------
    // Yardimcilar
    // ------------------------------------------------------------------
    private void clearPending() {
        prefs.edit().remove(K_NAME).remove(K_URI).remove(K_DIR).commit();
    }

    private long sizeOf(Uri uri) {
        try {
            ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r");
            if (pfd == null) return 0;
            long size = pfd.getStatSize();
            pfd.close();
            return size;
        } catch (Exception e) {
            return 0;
        }
    }

    private void cleanupIfEmpty(Uri uri) {
        if (sizeOf(uri) == 0) deleteQuietly(uri);
    }

    private void deleteQuietly(Uri uri) {
        try { getContentResolver().delete(uri, null, null); } catch (Exception ignored) { }
    }

    private void copy(Uri from, Uri to) throws Exception {
        ContentResolver cr = getContentResolver();
        InputStream in = cr.openInputStream(from);
        if (in == null) throw new Exception("kaynak açılamadı");
        OutputStream out = cr.openOutputStream(to, "w");
        if (out == null) { in.close(); throw new Exception("hedef açılamadı"); }
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush();
        out.close();
        in.close();
    }

    private String displayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    private static File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return f;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 2; i < 1000; i++) {
            f = new File(dir, base + "_" + i + ext);
            if (!f.exists()) return f;
        }
        return new File(dir, base + "_" + System.currentTimeMillis() + ext);
    }

    private static String mimeForName(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".mov")) return "video/quicktime";
        if (n.endsWith(".3gp")) return "video/3gpp";
        if (n.endsWith(".webm")) return "video/webm";
        return "video/mp4";
    }
}
