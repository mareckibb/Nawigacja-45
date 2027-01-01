package pl.marecki.nawigacja45;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/** Nawigacja 45: samodzielna nawigacja motorowerowa 50 cm³ / maks. 45 km/h,
 *  wyodrebniona z Radaru Mareckiego. Start od razu w nawigacji. */
public class MainActivity extends Activity {

    public MainActivity() {
    }
    // Skorki aplikacji (jak style widgetow): kolory interfejsu nie sa
    // stale, tylko ustawiane z palety wybranej skorki (set_app_skin).
    // Indeksy jak w widgetach: 0 obecna, 1 Glassmorphic, 2 Luxury Gold,
    // 4 Minimal Dark, 7 Ciemne szklo, 8-17 szklane 1-10.
    // Indeksy 3, 5 i 6 po usunietych
    // stylach zostaja puste (paleta obecnej), zeby zapisany wybor
    // z poprzednich wersji dal sie przelaczyc na obecna.
    // Paleta: tlo, karta, aktywne wypelnienie, akcent, ramka, ramka 2,
    // tekst, tekst przygaszony, tekst na akcencie.
    private static final int[][] SKIN_PALETTE = {
            {0xFF11130E, 0xFF1B1E16, 0xFF332A18, 0xFFE8A33D, 0xFF5C5236, 0xFF3D3A2C, 0xFFF0EBDB, 0xFFA8A794, 0xFF11130E},
            {0xFF554B38, 0xFF77694E, 0xFF96835C, 0xFFFFE9B8, 0xFFD9B88A, 0xFFA68F6E, 0xFFFFFFFF, 0xFFF3EBD8, 0xFF3A3222},
            {0xFF0D0B05, 0xFF171106, 0xFF2A2008, 0xFFE8C97A, 0xFFC9A24B, 0xFF6B551F, 0xFFF0D48A, 0xFFC4A96A, 0xFF171106},
            {0xFF11130E, 0xFF1B1E16, 0xFF332A18, 0xFFE8A33D, 0xFF5C5236, 0xFF3D3A2C, 0xFFF0EBDB, 0xFFA8A794, 0xFF11130E},
            {0xFF1B1D22, 0xFF22242A, 0xFF3A2C14, 0xFFE8A33D, 0xFF8A6D2F, 0xFF3D4048, 0xFFF5E9D0, 0xFFB8A888, 0xFF1B1D22},
            {0xFF11130E, 0xFF1B1E16, 0xFF332A18, 0xFFE8A33D, 0xFF5C5236, 0xFF3D3A2C, 0xFFF0EBDB, 0xFFA8A794, 0xFF11130E},
            {0xFF11130E, 0xFF1B1E16, 0xFF332A18, 0xFFE8A33D, 0xFF5C5236, 0xFF3D3A2C, 0xFFF0EBDB, 0xFFA8A794, 0xFF11130E},
            {0xFF1E2025, 0xFF2B2E34, 0xFF3A3D44, 0xFFF2F3F5, 0xFF6A6E78, 0xFF4E525C, 0xFFFFFFFF, 0xFFC9CEDA, 0xFF1E2025},
            {0xFFE2E7EA, 0xFFEFF2F4, 0xFFFFFFFF, 0xFF2B343B, 0xFFE8EEF2, 0xFFF4F6F7, 0xFF171B1F, 0xFF59636C, 0xFFFFFFFF},
            {0xFFD7D9D5, 0xFFF0F1EE, 0xFFFCFCFA, 0xFF3A3F3A, 0xFFF0F1ED, 0xFFE9EAE7, 0xFF20231F, 0xFF62665E, 0xFFFFFFFF},
            {0xFFBDDCEC, 0xFFE4F2F9, 0xFFF4FBFE, 0xFF24506B, 0xFFEAF7FD, 0xFFD8EDF6, 0xFF14242E, 0xFF4D6574, 0xFFFFFFFF},
            {0xFF91979C, 0xFFC1C6C9, 0xFFDADDDF, 0xFF33383D, 0xFFE6E9EB, 0xFFB0B5B8, 0xFF1C1F22, 0xFF5B6167, 0xFFFFFFFF},
            {0xFF555A5D, 0xFF878C8F, 0xFFB0B5B7, 0xFFFFFFFF, 0xFFD8DBDD, 0xFF767B7E, 0xFFFFFFFF, 0xFFE2E3E4, 0xFF222426},
            {0xFF3F3831, 0xFF70655B, 0xFF9E9387, 0xFFFFFFFF, 0xFFD2C7BA, 0xFF61574E, 0xFFFFFFFF, 0xFFD7D8D9, 0xFF1D1F21},
            {0xFF2A2E32, 0xFF54595E, 0xFF84898E, 0xFFF2F3F5, 0xFFCCD0D4, 0xFF45494D, 0xFFFFFFFF, 0xFFC9CED6, 0xFF202329},
            {0xFF323D46, 0xFF616F7A, 0xFF97A5AF, 0xFFEEF0F2, 0xFFD6E1E9, 0xFF505C66, 0xFFFFFFFF, 0xFFBCC2CA, 0xFF171A1E},
            {0xFF16181A, 0xFF393C3E, 0xFF6A6E71, 0xFFFFFFFF, 0xFFBCC1C5, 0xFF2B2E30, 0xFFFFFFFF, 0xFFB9BFC7, 0xFF0C0E10},
            {0xFF070809, 0xFF242729, 0xFF50555A, 0xFFF5F6F7, 0xFF9EA4AA, 0xFF181A1C, 0xFFFFFFFF, 0xFFAEB4BA, 0xFF000000}};
    // v1.47: gradienty tla jak w widgecie tej samej skorki
    // (gora, srodek, dol, delikatna ciemna krawedz) z drawable
    // widget_tile/widget_bg; wypukle, bez bialej obwodki.
    private static final int[][] SKIN_TILE_GRADIENT = {
            {0xFF4C4434, 0xFF302817, 0xFF241E10, 0x73141009},
            {0xB3D3C4A6, 0x9BA88E61, 0x88644D2E, 0x73372A19},
            {0xFF3E372A, 0xFF161006, 0xFF090703, 0x73050402},
            {0xFF4C4434, 0xFF302817, 0xFF241E10, 0x73141009},
            {0xFF5B4D36, 0xFF372A13, 0xFF20180B, 0x73120D06},
            {0xFF4C4434, 0xFF302817, 0xFF241E10, 0x73141009},
            {0xFF4C4434, 0xFF302817, 0xFF241E10, 0x73141009},
            {0xE68F9298, 0xD64A4C53, 0xD11F2126, 0x73111215},
            {0xEBFFFFFF, 0xE0E3E6E8, 0xDBA0A3A5, 0x73585A5B},
            {0xEBFDFDFB, 0xE0E4E5E2, 0xDB9C9F9B, 0x73565755},
            {0xEBF5FCFE, 0xE0D9E6ED, 0xDB8D9FA9, 0x734E575D},
            {0xEBDEE1E2, 0xE0B7BCBF, 0xDB737779, 0x733F4143},
            {0xEBBABEBF, 0xE0808588, 0xDB45494B, 0x73262829},
            {0xEBA9A095, 0xE06A6056, 0xDB332D28, 0x731C1916},
            {0xEB93989C, 0xE0505559, 0xDB24272A, 0x73141517},
            {0xEBA4B0B9, 0xE05C6974, 0xDB2A333A, 0x73171C20},
            {0xEB7C7F82, 0xE036393B, 0xDB161718, 0x730C0D0D},
            {0xEB65696E, 0xE0222527, 0xDB090A0B, 0x73050606}};
    private static final int[][] SKIN_BG_GRADIENT = {
            {0xFF373932, 0xFF1A1C15, 0xFF13150F, 0x730A0C08},
            {0xA6DED7C9, 0x8BA99D8B, 0x7D615642, 0x73352F24},
            {0xFF363125, 0xFF0C0A05, 0xFF030302, 0x73020201},
            {0xFF373932, 0xFF1A1C15, 0xFF13150F, 0x730A0C08},
            {0xFF44464C, 0xFF202228, 0xFF131518, 0x730A0C0D},
            {0xFF373932, 0xFF1A1C15, 0xFF13150F, 0x730A0C08},
            {0xFF373932, 0xFF1A1C15, 0xFF13150F, 0x730A0C08},
            {0xE686878C, 0xD63D4044, 0xD115171A, 0x730C0D0E},
            {0xE6FFFFFF, 0xDBE8EAEB, 0xD69FA2A4, 0x7357595A},
            {0xE6F8F8F7, 0xDBDDDEDB, 0xD6969895, 0x73525452},
            {0xE6F0F8FD, 0xDBCDE1EA, 0xD6859AA5, 0x7349555B},
            {0xE6D1D5D8, 0xDBA7ACAF, 0xD6666A6D, 0x73383A3C},
            {0xE6A9AEAF, 0xDB707578, 0xD63C3F41, 0x73212324},
            {0xE69A9086, 0xDB5C534A, 0xD62C2722, 0x73181513},
            {0xE6828588, 0xDB424549, 0xD61E2023, 0x73101213},
            {0xE68F9AA3, 0xDB4C5761, 0xD6232A31, 0x7313171B},
            {0xE66C6F71, 0xDB292C2E, 0xD60F1013, 0x7308090A},
            {0xE6575A5D, 0xDB17191B, 0xD6050506, 0x73030303}};
    private static int BG = 0xFF11130E;
    private static int CARD = 0xFF1B1E16;
    private static int ACTIVE_FILL = 0xFF332A18;
    private static int AMBER = 0xFFE8A33D;
    private static int BORDER = 0xFF5C5236;
    private static int BORDER2 = 0xFF3D3A2C;
    private static int TEXT_MAIN = 0xFFF0EBDB;
    private static int TEXT_DIM = 0xFFA8A794;
    private static int ON_ACCENT = 0xFF11130E;
    private static final String PREFS = "panel";
    private static final int REQ_LOCATION = 42;
    private static final int REQ_BACKUP_CREATE = 71;
    private static final int REQ_BACKUP_OPEN = 72;
    private static final int REQ_UPDATE_APK = 73;
    private static final int REQ_SHIZUKU_PERM = 74;

    private FrameLayout contentFrame;
    private LinearLayout rootView;
    private WebView web;          // nawigacja (zawsze zywa, nie przeladowuje sie)
    private WebView webWeather;   // pogoda (osobny WebView, ladowany przy 1. wejsciu)
    private WebView webRuhavik;   // RUHAVIK (osobny WebView, bez mostkow programu)
    private FrameLayout ruhavikView;
    private boolean ruhavikOpen = false;
    private boolean ruhavikLoaded = false;
    private Button ruhavikNightBtn;
    private boolean weatherSection = false;
    private boolean weatherLoaded = false;
    private ScrollView settingsView;
    private ProgressBar progress;
    private boolean settingsOpen = false;
    private boolean navFullscreen = false;
    private volatile boolean navActive = false;
    private final java.util.List<Runnable> setRefresh = new java.util.ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private android.speech.tts.TextToSpeech tts;
    private volatile boolean ttsReady = false;
    private java.io.File pendingUpdateApk;
    private String pendingUpdateVersion;
    private AlertDialog updateProgress;
    private TextView updateStatus;
    private ProgressBar updateBar;
    private boolean updateRunning = false;
    private boolean shizukuListenerRegistered = false;
    // Listener Shizuku tworzony leniwie dopiero przy instalacji:
    // inicjalizator pola dotykal klasy Shizuku juz w konstruktorze
    // aktywnosci, przed handlerem crasha z onCreate.
    private rikka.shizuku.Shizuku.OnRequestPermissionResultListener
            shizukuPermListener;

    private rikka.shizuku.Shizuku.OnRequestPermissionResultListener
            shizukuPermListener() {
        if (shizukuPermListener == null) {
            shizukuPermListener = (requestCode, grantResult) -> {
                if (requestCode != REQ_SHIZUKU_PERM) return;
                handler.post(() -> {
                    try {
                        if (grantResult == PackageManager.PERMISSION_GRANTED) {
                            bindUpdateService();
                        } else {
                            updateRunning = false;
                            closeUpdateProgress();
                            showUpdateDialog("Brak zgody Shizuku",
                                    "Bez zgody Shizuku program nie zainstaluje "
                                    + "aktualizacji. Kliknij przycisk jeszcze raz "
                                    + "i zezwól, albo zainstaluj plik przez "
                                    + "KingInstaller z włączonym Shizuku.");
                        }
                    } catch (Throwable t) {
                        recordUpdateError("Zgoda Shizuku", t);
                    }
                });
            };
        }
        return shizukuPermListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        installCrashHandler();
        applySkinColors();
        applyScreenOrientation();
        // Shizuku celowo NIE jest ruszane przy starcie (v1.29 wywalala sie
        // tu przez brakujaca biblioteke aidl): inicjalizacja dopiero po
        // kliknieciu przycisku aktualizacji, w try/catch.

        LinearLayout root = new LinearLayout(this);
        rootView = root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        FrameLayout content = new FrameLayout(this);
        contentFrame = content;
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        web = new WebView(this);
        web.setBackgroundColor(BG);
        content.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Pogoda w osobnym WebView: przelaczenie dzialu tylko chowa/pokazuje
        // widoki, strona nawigacji nigdy sie nie przeladowuje, wiec zaplanowana
        // trasa i aktywna jazda (GPS, glos) przetrwaja przelaczenie.
        webWeather = new WebView(this);
        webWeather.setBackgroundColor(BG);
        webWeather.setVisibility(View.GONE);
        content.addView(webWeather, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(ColorStateList.valueOf(AMBER));
        progress.setVisibility(View.GONE);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3));
        plp.gravity = Gravity.TOP;
        content.addView(progress, plp);
        settingsView = buildSettings();
        settingsView.setVisibility(View.GONE);
        content.addView(settingsView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        buildRuhavikView(content);
        buildLockView(content);
        setContentView(root);
        applyKeepScreenOn();
        applyFlagSecure();

        configureWebView(web);
        configureWebView(webWeather);
        CookieManager.getInstance().setAcceptCookie(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) return false;
                if (url.startsWith("https://")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) { }
                }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 || navFullscreen
                        ? View.GONE : View.VISIBLE);
            }
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin,
                    GeolocationPermissions.Callback callback) {
                boolean granted = origin != null
                        && origin.startsWith("file://")
                        && (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                                == PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                                == PackageManager.PERMISSION_GRANTED);
                callback.invoke(origin, granted, false);
            }
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
                    Message resultMsg) {
                WebView.HitTestResult result = view.getHitTestResult();
                String url = result != null ? result.getExtra() : null;
                if (url != null) {
                    if (url.startsWith("https://")) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                        } catch (Exception ignored) { }
                    }
                    return true;
                }
                WebView transport = new WebView(MainActivity.this);
                transport.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                        String u = r.getUrl().toString();
                        if (u.startsWith("https://")) {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
                            } catch (Exception ignored) { }
                        }
                        return true;
                    }
                });
                WebView.WebViewTransport t = (WebView.WebViewTransport) resultMsg.obj;
                t.setWebView(transport);
                resultMsg.sendToTarget();
                return true;
            }
        });

        webWeather.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) return false;
                if (url.startsWith("https://")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) { }
                }
                return true;
            }
        });
        webWeather.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 || navFullscreen
                        ? View.GONE : View.VISIBLE);
            }
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin,
                    GeolocationPermissions.Callback callback) {
                boolean granted = origin != null
                        && origin.startsWith("file://")
                        && (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                                == PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                                == PackageManager.PERMISSION_GRANTED);
                callback.invoke(origin, granted, false);
            }
        });

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
        }
        web.loadUrl("file:///android_asset/nawigacja.html?v=1.55");
        lock();
        handleWidgetIntent(getIntent());
        handleUpdateIntent(getIntent());
        NavWidgetProvider.updateAll(this);
    }

    // ---- otwarcie z widgetu ekranu glownego ----
    // Akcja czeka na odblokowanie PIN-em: widget nie omija blokady.
    private String pendingWidgetTarget;
    private boolean activityResumed = false;
    private String pendingDestName;
    private double pendingDestLat, pendingDestLon;

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleWidgetIntent(intent);
        handleUpdateIntent(intent);
    }

    // ---- aktualizacja jednym linkiem z czatu ----
    // nawigacja45://update?url=<zakodowany adres https pliku APK>
    // Link czeka na odblokowanie PIN-em, jak akcje widgetu.
    private String pendingUpdateLinkUrl;

    private void handleUpdateIntent(Intent intent) {
        try {
            if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction()))
                return;
            Uri data = intent.getData();
            if (data == null || !"nawigacja45".equals(data.getScheme())
                    || !"update".equals(data.getHost()))
                return;
            String url = data.getQueryParameter("url");
            if (url == null || url.trim().isEmpty()) {
                if (!locked && activityResumed)
                    showUpdateError("Link aktualizacji jest niepełny — "
                            + "poproś o nowy link.");
                return;
            }
            pendingUpdateLinkUrl = url.trim();
            schedulePendingUpdateLink();
        } catch (Throwable t) {
            recordUpdateError("Link aktualizacji (intent)", t);
        }
    }

    // Aktualizacja z linku startuje dopiero chwile po onResume, gdy
    // okno aktywnosci jest juz na pewno gotowe: dialog postepu
    // pokazywany synchronicznie w onResume przy zimnym starcie
    // z deep linka mogl wywalac program (BadToken / okno niegotowe).
    private boolean updateLinkScheduled = false;

    private void schedulePendingUpdateLink() {
        if (pendingUpdateLinkUrl == null || locked || !activityResumed
                || updateLinkScheduled)
            return;
        updateLinkScheduled = true;
        handler.postDelayed(() -> {
            updateLinkScheduled = false;
            applyPendingUpdateLink();
        }, 700);
    }

    private void applyPendingUpdateLink() {
        try {
            if (pendingUpdateLinkUrl == null || locked || !activityResumed
                    || isFinishing() || isDestroyed())
                return;
            String url = pendingUpdateLinkUrl;
            pendingUpdateLinkUrl = null;
            downloadUpdate(url);
        } catch (Throwable t) {
            updateRunning = false;
            recordUpdateError("Link aktualizacji (start pobierania)", t);
            showUpdateError("Nie udało się rozpocząć aktualizacji "
                    + "z linku. Szczegóły zapisały się w Ustawieniach, "
                    + "w sekcji Diagnostyka.");
        }
    }

    private void recordUpdateError(String where, Throwable t) {
        NavApplication.recordError(this, where, t);
    }

    // Dialog aktualizacji pokazywany bezpiecznie: blad okna nie
    // wywala programu, tylko zapisuje sie do Diagnostyki.
    private void showUpdateDialog(String title, String message) {
        try {
            if (isFinishing() || isDestroyed()) return;
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("OK", null).show();
        } catch (Throwable t) {
            recordUpdateError("Dialog aktualizacji: " + title, t);
        }
    }

    private void handleWidgetIntent(Intent intent) {
        if (intent == null) return;
        String target = intent.getStringExtra(NavWidgetProvider.EXTRA_TARGET);
        if (target == null) return;
        pendingWidgetTarget = target;
        pendingDestName = intent.getStringExtra(NavWidgetProvider.EXTRA_DEST_NAME);
        pendingDestLat = intent.getDoubleExtra(NavWidgetProvider.EXTRA_DEST_LAT, 0);
        pendingDestLon = intent.getDoubleExtra(NavWidgetProvider.EXTRA_DEST_LON, 0);
        // akcja dopiero po onResume: tam zapada blokada po minucie
        // w tle, wiec PIN RUHAVIK nie pokaze sie pod ekranem blokady
        if (!locked && activityResumed) applyWidgetAction();
    }

    private void applyWidgetAction() {
        if (pendingWidgetTarget == null || locked) return;
        String target = pendingWidgetTarget;
        pendingWidgetTarget = null;
        if ("ruhavik".equals(target)) {
            // prosto do RUHAVIK, ale PIN przy kazdym otwarciu jak
            // przycisk GPS; switchSection zamyka tez otwarty RUHAVIK,
            // wiec widget nie omija PIN-u nawet przy powrocie z tla
            switchSection(false);
            requestRuhavik();
        } else {
            switchSection(false);
            if ("dest".equals(target) && pendingDestName != null) {
                final String name = pendingDestName;
                final double lat = pendingDestLat, lon = pendingDestLon;
                pendingDestName = null;
                applyWidgetDest(name, lat, lon, 0);
            }
        }
    }

    // strona nawigacji moze sie jeszcze ladowac: ponawiamy przez
    // kilka sekund, az __widgetDest bedzie gotowe
    private void applyWidgetDest(final String name, final double lat,
            final double lon, final int attempt) {
        if (web == null || attempt > 20) return;
        String js = "window.__widgetDest ? window.__widgetDest("
                + org.json.JSONObject.quote(name) + "," + lat + "," + lon
                + ") : null";
        web.evaluateJavascript(js, value -> {
            if (value == null || "null".equals(value))
                handler.postDelayed(
                        () -> applyWidgetDest(name, lat, lon, attempt + 1), 500);
        });
    }

    private void configureWebView(WebView v) {
        WebSettings s = v.getSettings();
        s.setJavaScriptEnabled(true);
        // Bez cache: po aktualizacji APK WebView potrafil serwowac
        // stara strone z assets (stare grafiki znakow i rozmiary).
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        v.clearCache(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        // zabezpieczenia: tylko wlasne strony z assets, bez plikow
        // lokalnych, bez tresci mieszanej i bez ciasteczek firm trzecich
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(v, false);
        v.addJavascriptInterface(new NetBridge(v), "PanelNet");
    }

    // Przelaczenie dzialu bez przeladowania stron: nawigacja zostaje zywa
    // pod spodem, wiec trasa i jazda nie gina.
    private void switchSection(boolean weather) {
        if (ruhavikOpen) closeRuhavik();
        if (settingsOpen) {
            settingsOpen = false;
            settingsView.setVisibility(View.GONE);
        }
        weatherSection = weather;
        if (weather && !weatherLoaded) {
            weatherLoaded = true;
            webWeather.loadUrl("file:///android_asset/pogoda.html?v=1.55");
        }
        web.setVisibility(weather ? View.GONE : View.VISIBLE);
        webWeather.setVisibility(weather ? View.VISIBLE : View.GONE);
        if (!weather && web != null) web.evaluateJavascript(
                "window.__onRotate && window.__onRotate()", null);
    }

    private SharedPreferences prefs() {
        return SecurePrefs.get(this);
    }

    // Orientacja ekranu z przycisku w prawym stosie mapy:
    // auto / portrait / landscape, zapisana w SecurePrefs
    // (set_screen_orient, wiec wchodzi tez do kopii zapasowej).
    // Blokada orientacji aktywnosci dziala w calej aplikacji:
    // nawigacja, pogoda i ustawienia.
    private String screenOrientation() {
        String v = prefs().getString("set_screen_orient", "auto");
        if (!"portrait".equals(v) && !"landscape".equals(v)) v = "auto";
        return v;
    }

    private void applyScreenOrientation() {
        String v = screenOrientation();
        if ("portrait".equals(v)) {
            setRequestedOrientation(
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
        } else if ("landscape".equals(v)) {
            setRequestedOrientation(
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        } else {
            setRequestedOrientation(
                    ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
        }
    }

    private void applyKeepScreenOn() {
        if (navActive || prefs().getBoolean("set_keep_screen_on", false)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    private String settingsJson() {
        try {
            SharedPreferences p = prefs();
            org.json.JSONObject nav = new org.json.JSONObject();
            nav.put("voice", p.getBoolean("set_nav_voice", true));
            nav.put("metrolistPlayer", p.getBoolean("set_nav_metrolist", true));
            nav.put("radarWarn", p.getBoolean("set_nav_radar", true));
            nav.put("earlyLane", p.getBoolean("set_nav_early_lane", true));
            nav.put("routeSigns", p.getBoolean("set_nav_signs", true));
            nav.put("avoidTolls", p.getBoolean("set_nav_tolls", true));
            nav.put("avoidFerries", p.getBoolean("set_nav_ferries", false));
            nav.put("avoidUnpaved", p.getBoolean("set_nav_unpaved", false));
            nav.put("fuelPer100", parseDouble(p.getString("set_nav_fuel", "4"), 4));
            nav.put("tankLiters", parseDouble(p.getString("set_nav_tank", "12"), 12));
            nav.put("fullscreenAuto", p.getBoolean("set_nav_fullscreen_auto", false));
            nav.put("speedWarnKmh", parseDouble(p.getString("set_nav_speed_warn", "45"), 45));
            org.json.JSONObject weather = new org.json.JSONObject();
            weather.put("pill", p.getBoolean("set_weather_pill", true));
            weather.put("source", p.getString("set_weather_source", "auto"));
            weather.put("refreshMin",
                    (int) parseDouble(p.getString("set_weather_refresh", "15"), 15));
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("keepScreenOn", p.getBoolean("set_keep_screen_on", false));
            o.put("skin", skinIndex());
            o.put("transparency", skinTransparency());
            o.put("nav", nav);
            o.put("weather", weather);
            return o.toString();
        } catch (Exception e) { return "{}"; }
    }

    private static double parseDouble(String v, double def) {
        try { return Double.parseDouble(v); } catch (Exception e) { return def; }
    }

    private void pushSettingsToMap() {
        String js = "window.__applySettings && window.__applySettings("
                + org.json.JSONObject.quote(settingsJson()) + ")";
        if (web != null) web.evaluateJavascript(js, null);
        // pogoda czyta ustawienia przy zaladowaniu strony; po zmianie
        // w ustawieniach dostaje je od razu, jesli juz byla otwierana
        if (webWeather != null && weatherLoaded)
            webWeather.evaluateJavascript(js, null);
    }

    private void onSettingChanged(String key) {
        if ("set_keep_screen_on".equals(key)) applyKeepScreenOn();
        if ("set_flag_secure".equals(key)) applyFlagSecure();
        pushSettingsToMap();
        for (Runnable r : new java.util.ArrayList<>(setRefresh)) r.run();
    }

    private void doClearCache() {
        if (web != null) { web.clearCache(true); web.clearHistory(); }
        if (webWeather != null) { webWeather.clearCache(true); webWeather.clearHistory(); }
        if (webRuhavik != null) { webRuhavik.clearCache(true); webRuhavik.clearHistory(); }
        try { WebStorage.getInstance().deleteAllData(); } catch (Exception ignored) { }
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null); cm.flush();
        } catch (Exception ignored) { }
        Toast.makeText(this, "Pamięć podręczna wyczyszczona", Toast.LENGTH_SHORT).show();
    }

    private void showSettings() {
        if (ruhavikOpen) closeRuhavik();
        if (navFullscreen) setNavFullscreen(false, true);
        settingsOpen = true;
        web.setVisibility(View.GONE);
        webWeather.setVisibility(View.GONE);
        settingsView.setVisibility(View.VISIBLE);
        settingsView.scrollTo(0, 0);
    }

    private void backFromSettings() {
        settingsOpen = false;
        settingsView.setVisibility(View.GONE);
        web.setVisibility(weatherSection ? View.GONE : View.VISIBLE);
        webWeather.setVisibility(weatherSection ? View.VISIBLE : View.GONE);
        pushSettingsToMap();
        if (web != null) web.evaluateJavascript(
                "window.__onRotate && window.__onRotate()", null);
    }

    private void fitText(TextView v, int minSp, int maxSp) {
        v.setAutoSizeTextTypeUniformWithConfiguration(minSp, maxSp, 1,
                android.util.TypedValue.COMPLEX_UNIT_SP);
    }

    // Pelny ekran nawigacji: chowa paski systemowe (immersive), mapa na caly ekran.
    private void setNavFullscreen(boolean on, boolean notifyJs) {
        navFullscreen = on;
        if (progress != null && on) progress.setVisibility(View.GONE);
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        applySystemBars();
        if (notifyJs && web != null) {
            web.evaluateJavascript("window.__setFullscreenState && "
                    + "window.__setFullscreenState(" + on + ")", null);
        }
    }

    private void applySystemBars() {
        View decor = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(!navFullscreen);
            WindowInsetsController c = decor.getWindowInsetsController();
            if (c != null) {
                if (navFullscreen) {
                    c.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    c.hide(WindowInsets.Type.systemBars());
                } else c.show(WindowInsets.Type.systemBars());
            }
        } else if (navFullscreen) {
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        } else {
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && navFullscreen) applySystemBars();
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (navFullscreen) applySystemBars();
        if (web != null) web.evaluateJavascript(
                "window.__onRotate && window.__onRotate()", null);
        if (webWeather != null) webWeather.evaluateJavascript(
                "window.dispatchEvent(new Event('resize'))", null);
    }

    private void addSection(LinearLayout col, String title, String desc) {
        addSection(col, null, title, desc);
    }

    private void addSection(LinearLayout col, String icon, String title,
            String desc) {
        TextView t = new TextView(this);
        t.setText(title);
        if (icon != null) setIcon(t, icon, 19, AMBER);
        t.setTextColor(AMBER);
        t.setTextSize(17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setAllCaps(true);
        t.setLetterSpacing(0.06f);
        t.setPadding(dp(2), dp(20), dp(2), dp(2));
        col.addView(t);
        if (desc != null) {
            TextView d = new TextView(this);
            d.setText(desc);
            d.setTextColor(TEXT_DIM);
            d.setTextSize(13);
            d.setPadding(dp(2), 0, dp(2), dp(8));
            col.addView(d);
        }
    }

    private void addChoiceLabel(LinearLayout col, String text) {
        TextView lbl = new TextView(this);
        lbl.setText(text);
        lbl.setTextColor(TEXT_DIM);
        lbl.setTextSize(13);
        lbl.setPadding(dp(2), dp(10), dp(2), dp(2));
        col.addView(lbl);
    }

    // przyciski wyboru (jak segment), zawijane po 3 w rzedzie:
    // wybrany podswietlony
    private void addChoice(LinearLayout col, final String key, final String def,
            String[][] options) {
        final int perRow = 3;
        LinearLayout row = null;
        for (int i = 0; i < options.length; i++) {
            if (i % perRow == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                col.addView(row);
            }
            String[] opt = options[i];
            final String val = opt[0];
            final String icon = opt.length > 2 ? opt[2] : null;
            final Button b = new Button(this);
            b.setText(opt[1]);
            b.setTextSize(13);
            fitText(b, 10, 13);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setAllCaps(false);
            b.setGravity(Gravity.CENTER);
            b.setMaxLines(3);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(4), dp(10), dp(4), dp(10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                prefs().edit().putString(key, val).apply();
                onSettingChanged(key);
            });
            setRefresh.add(() -> {
                boolean sel = val.equals(prefs().getString(key, def));
                b.setBackground(makeBg(sel ? ACTIVE_FILL : CARD,
                        sel ? AMBER : BORDER2, 1));
                b.setTextColor(sel ? activeText() : TEXT_DIM);
                if (icon != null) setIconTop(b, icon, 18, sel ? activeText() : TEXT_DIM);
            });
            row.addView(b);
        }
        int rest = options.length % perRow;
        if (row != null && rest != 0 && options.length > perRow) {
            for (int i = rest; i < perRow; i++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                spacer.setLayoutParams(lp);
                row.addView(spacer);
            }
        }
    }


    // ---- skorki aplikacji (jak style widgetow, set_app_skin) ----
    private int skinIndex() {
        try {
            int i = Integer.parseInt(prefs().getString("set_app_skin", "0"));
            if (i == 0 || i == 1 || i == 2 || i == 4 || (i >= 7 && i <= 17)) return i;
            // zapisany wybor usunietej skorki: przelacz na obecna
            prefs().edit().putString("set_app_skin", "0").apply();
            return 0;
        } catch (Exception e) { return 0; }
    }

    // przezroczystosc tla paneli/przyciskow skorki: 0-80%, domyslnie 0.
    // Tekst zawsze kryjacy; alfa dotyczy tylko tla.
    private int skinTransparency() {
        try {
            int t = Integer.parseInt(
                    prefs().getString("set_skin_transparency", "0"));
            return Math.max(0, Math.min(80, t));
        } catch (Exception e) { return 0; }
    }

    // bazowa alfa tla skorki: szklane bardziej przezroczyste,
    // jasne kryja mocniej dla czytelnosci ciemnego tekstu
    private int skinBaseAlphaPct() {
        int i = skinIndex();
        if (i == 1) return 82;
        if (i == 7 || (i >= 12 && i <= 17)) return 80;
        if (i >= 8 && i <= 11) return 86;
        if (i == 2 || i == 4) return 96;
        return 98;
    }

    private boolean glassSkin() {
        int i = skinIndex();
        return i == 1 || i == 7 || (i >= 8 && i <= 17);
    }

    private int withSkinAlpha(int color) {
        int a = (color >>> 24) * skinBaseAlphaPct() / 100
                * (100 - skinTransparency()) / 100;
        return (a << 24) | (color & 0x00FFFFFF);
    }

    private static int mixColor(int color, int target, int pct) {
        int r = ((color >> 16) & 0xFF) * (100 - pct) / 100
                + ((target >> 16) & 0xFF) * pct / 100;
        int g = ((color >> 8) & 0xFF) * (100 - pct) / 100
                + ((target >> 8) & 0xFF) * pct / 100;
        int b = (color & 0xFF) * (100 - pct) / 100
                + (target & 0xFF) * pct / 100;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void applySkinColors() {
        int[] p = SKIN_PALETTE[skinIndex()];
        BG = p[0]; CARD = p[1]; ACTIVE_FILL = p[2]; AMBER = p[3];
        BORDER = p[4]; BORDER2 = p[5]; TEXT_MAIN = p[6];
        TEXT_DIM = p[7]; ON_ACCENT = p[8];
    }

    // zmiana skorki od razu: kolory natywne + przebudowa ustawien
    // i ekranu PIN + skorka w interfejsie mapy i pogody (przez
    // settingsJson w pushSettingsToMap)
    private void applySkin() {
        applySkinColors();
        if (rootView != null) rootView.setBackgroundColor(BG);
        if (web != null) web.setBackgroundColor(BG);
        if (webWeather != null) webWeather.setBackgroundColor(BG);
        if (progress != null)
            progress.setProgressTintList(ColorStateList.valueOf(AMBER));
        if (contentFrame != null && lockView != null) {
            boolean wasLocked = locked;
            contentFrame.removeView(lockView);
            buildLockView(contentFrame);
            if (wasLocked) {
                lockView.setVisibility(View.VISIBLE);
                lockView.bringToFront();
            }
        }
        rebuildSettings();
        pushSettingsToMap();
        // widgety maja styl skorki aplikacji
        NavWidgetProvider.updateAll(this);
    }

    // wybor skorki aplikacji z podgladem, jak przy widgetach:
    // miniaturka paska w skorce, klikniecie wybiera
    private void addSkinChoice(LinearLayout col) {
        String[][] skins = {
                {"0", "Obecna"},
                {"7", "Ciemne szkło"},
                {"1", "1. Glassmorphic"},
                {"2", "2. Luxury Gold"},
                {"4", "4. Minimal Dark"},
                {"8", "1. Czyste białe szkło"},
                {"9", "2. Mleczne szkło"},
                {"10", "3. Szronione szkło"},
                {"11", "4. Lekko szare szkło"},
                {"12", "5. Neutralne szkło"},
                {"13", "6. Przydymione szkło"},
                {"14", "7. Ciemne szkło"},
                {"15", "8. Grafitowe szkło"},
                {"16", "9. Czarne przezroczyste szkło"},
                {"17", "10. Czarny obsydian"}};
        for (String[] st : skins) {
            final String val = st[0];
            final int sIdx = Integer.parseInt(val);
            final LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(8), dp(6), dp(8), dp(8));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMargins(dp(4), dp(4), dp(4), dp(4));
            box.setLayoutParams(blp);
            final TextView name = new TextView(this);
            name.setTextSize(14);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setPadding(dp(2), 0, dp(2), dp(6));
            box.addView(name);
            // miniaturka paska aplikacji w tej skorce
            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(dp(8), dp(6), dp(8), dp(6));
            bar.setBackgroundResource(NavWidgetProvider.STYLE_BG[sIdx]);
            ImageView badge = new ImageView(this);
            badge.setImageResource(NavWidgetProvider.STYLE_BADGE[sIdx]);
            badge.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
            bar.addView(badge);
            int[] c = NavWidgetProvider.STYLE_TEXT[sIdx];
            TextView temp = new TextView(this);
            temp.setText("4,1 °C");
            temp.setTextColor(c[0]);
            temp.setTypeface(Typeface.DEFAULT_BOLD);
            temp.setTextSize(16);
            fitText(temp, 10, 16);
            temp.setPadding(dp(6), 0, dp(6), 0);
            bar.addView(temp);
            String[] labels = {"🧭 Nawigacja", "📍 RUHAVIK"};
            int[] tiles = {NavWidgetProvider.STYLE_TILE[sIdx],
                    NavWidgetProvider.STYLE_TILE2[sIdx]};
            for (int i = 0; i < 2; i++) {
                TextView btn = new TextView(this);
                btn.setText(labels[i]);
                btn.setTextColor(c[1]);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setTextSize(13);
                fitText(btn, 8, 13);
                btn.setGravity(Gravity.CENTER);
                btn.setMaxLines(1);
                btn.setPadding(dp(4), dp(9), dp(4), dp(9));
                btn.setBackgroundResource(tiles[i]);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(4), 0, dp(4), 0);
                btn.setLayoutParams(lp);
                bar.addView(btn);
            }
            box.addView(bar);
            setRefresh.add(() -> {
                int a = 255 * (100 - skinTransparency()) / 100;
                if (bar.getBackground() != null)
                    bar.getBackground().mutate().setAlpha(a);
                for (int i = 0; i < bar.getChildCount(); i++) {
                    View ch = bar.getChildAt(i);
                    if (ch instanceof TextView && ch.getBackground() != null)
                        ch.getBackground().mutate().setAlpha(a);
                }
            });
            box.setOnClickListener(v -> {
                if (val.equals(prefs().getString("set_app_skin", "0"))) return;
                prefs().edit().putString("set_app_skin", val).apply();
                int y = settingsView != null ? settingsView.getScrollY() : 0;
                applySkin();
                if (settingsView != null)
                    settingsView.post(() -> settingsView.scrollTo(0, y));
            });
            setRefresh.add(() -> {
                boolean sel = val.equals(
                        prefs().getString("set_app_skin", "0"));
                box.setBackground(makeBg(sel ? ACTIVE_FILL : CARD,
                        sel ? AMBER : BORDER2, sel ? 2 : 1));
                name.setText((sel ? "✓ " : "") + st[1]);
                name.setTextColor(sel ? activeText() : TEXT_DIM);
            });
            col.addView(box);
        }
    }

    // suwak przezroczystosci tla: 0-80% co 10%, zapis od razu.
    // skin=true: skorka aplikacji (mapa + ustawienia), false: widgety.
    private void addTransparencySlider(LinearLayout col, final boolean skin) {
        final String key = skin ? "set_skin_transparency"
                : "set_widget_transparency";
        final TextView lbl = new TextView(this);
        lbl.setTextSize(14);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        lbl.setPadding(dp(2), dp(12), dp(2), dp(2));
        col.addView(lbl);
        final SeekBar seek = new SeekBar(this);
        seek.setMax(8);
        seek.setProgress((skin ? skinTransparency()
                : NavWidgetProvider.transparency(prefs())) / 10);
        seek.setProgressTintList(ColorStateList.valueOf(AMBER));
        seek.setThumbTintList(ColorStateList.valueOf(AMBER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        seek.setLayoutParams(lp);
        col.addView(seek);
        final Runnable show = () -> {
            int pct = seek.getProgress() * 10;
            lbl.setText((skin ? "Przezroczystość tła skórki: "
                    : "Przezroczystość widgetów: ") + pct + "%");
            lbl.setTextColor(TEXT_MAIN);
        };
        show.run();
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int prog,
                    boolean fromUser) {
                if (!fromUser) return;
                prefs().edit().putString(key, String.valueOf(prog * 10)).apply();
                show.run();
                if (skin) {
                    pushSettingsToMap();
                    for (Runnable r : new java.util.ArrayList<>(setRefresh))
                        r.run();
                } else {
                    NavWidgetProvider.updateAll(MainActivity.this);
                    for (Runnable r : new java.util.ArrayList<>(setRefresh))
                        r.run();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });
        setRefresh.add(() -> {
            int pct = skin ? skinTransparency()
                    : NavWidgetProvider.transparency(prefs());
            if (seek.getProgress() * 10 != pct) seek.setProgress(pct / 10);
            show.run();
            seek.setProgressTintList(ColorStateList.valueOf(AMBER));
            seek.setThumbTintList(ColorStateList.valueOf(AMBER));
        });
    }

    private void addToggle(LinearLayout col, final String key,
                           final boolean def, String label) {
        addToggle(col, key, def, null, label);
    }

    private void addToggle(LinearLayout col, final String key,
                           final boolean def, final String icon, String label) {
        final Button b = new Button(this);
        b.setTextSize(14);
        fitText(b, 11, 14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setPadding(dp(10), dp(13), dp(10), dp(13));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            prefs().edit().putBoolean(key, !prefs().getBoolean(key, def)).apply();
            onSettingChanged(key);
        });
        b.setText(label);
        setRefresh.add(() -> {
            boolean on = prefs().getBoolean(key, def);
            setToggleIcons(b, icon, on, on ? activeText() : TEXT_DIM);
            b.setBackground(makeBg(on ? ACTIVE_FILL : CARD,
                    on ? AMBER : BORDER2, 1));
            b.setTextColor(on ? activeText() : TEXT_DIM);
        });
        col.addView(b);
    }

    // liczba z przecinkiem dziesietnym do wyswietlenia (2.75 -> "2,75", 5.0 -> "5")
    private static String fmtNum(double v) {
        String s = String.format(Locale.US, "%.2f", v);
        if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.replace('.', ',');
    }

    // pole do wpisania wlasnej liczby (np. spalanie, bak) z walidacja zakresu;
    // zapisuje sie przyciskiem Zapisz, klawiszem Gotowe albo po zejsciu z pola
    private void addNumberInput(LinearLayout col, final String key, final String def,
            String label, final String unit, final double min, final double max,
            final boolean decimal) {
        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(TEXT_DIM);
        lbl.setTextSize(13);
        lbl.setPadding(dp(2), dp(10), dp(2), dp(2));
        col.addView(lbl);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final EditText input = new EditText(this);
        input.setText(fmtNum(parseDouble(prefs().getString(key, def),
                parseDouble(def, min))));
        input.setTextColor(TEXT_MAIN);
        input.setHintTextColor(TEXT_DIM);
        input.setTextSize(17);
        input.setTypeface(Typeface.DEFAULT_BOLD);
        input.setSingleLine(true);
        input.setSelectAllOnFocus(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | (decimal ? InputType.TYPE_NUMBER_FLAG_DECIMAL : 0));
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setBackground(makeBg(CARD, AMBER, 1));
        input.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.setMargins(dp(4), dp(4), dp(4), dp(4));
        input.setLayoutParams(ilp);
        row.addView(input);

        TextView unitLbl = new TextView(this);
        unitLbl.setText(unit);
        unitLbl.setTextColor(TEXT_DIM);
        unitLbl.setTextSize(14);
        unitLbl.setPadding(dp(2), 0, dp(6), 0);
        row.addView(unitLbl);

        Button save = new Button(this);
        save.setText("Zapisz");
        save.setTextSize(14);
        fitText(save, 11, 14);
        save.setTypeface(Typeface.DEFAULT_BOLD);
        save.setAllCaps(false);
        save.setTextColor(ON_ACCENT);
        save.setBackground(makeBg(AMBER, AMBER, 1));
        save.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(dp(4), dp(4), dp(4), dp(4));
        save.setLayoutParams(slp);
        row.addView(save);
        col.addView(row);

        final TextView msg = new TextView(this);
        msg.setText("Wpisz własną wartość: od " + fmtNum(min) + " do "
                + fmtNum(max) + " " + unit + ".");
        msg.setTextColor(TEXT_DIM);
        msg.setTextSize(12);
        msg.setPadding(dp(5), 0, dp(2), dp(2));
        col.addView(msg);

        final Runnable doSave = () -> {
            String raw = input.getText().toString().trim().replace(" ", "");
            String norm = raw.replace(',', '.');
            boolean formatOk = decimal
                    ? norm.matches("\\d+(\\.\\d+)?")
                    : norm.matches("\\d+");
            double v = formatOk ? parseDouble(norm, Double.NaN) : Double.NaN;
            if (Double.isNaN(v) || v < min || v > max) {
                setIcon(msg, "alert", 15, 0xFFFCA5A5);
                msg.setText("Nie zapisano — wpisz liczbę od " + fmtNum(min)
                        + " do " + fmtNum(max) + " " + unit
                        + (decimal ? " (np. " + fmtNum(parseDouble(def, min)) + ")." : "."));
                msg.setTextColor(0xFFFCA5A5);
                return;
            }
            String stored = decimal
                    ? String.format(Locale.US, "%.2f", v)
                            .replaceAll("0+$", "").replaceAll("\\.$", "")
                    : String.valueOf(Math.round(v));
            prefs().edit().putString(key, stored).apply();
            input.setText(fmtNum(v));
            setIcon(msg, "check", 15, 0xFF86EFAC);
            msg.setText("Zapisano: " + fmtNum(v) + " " + unit + ".");
            msg.setTextColor(0xFF86EFAC);
            onSettingChanged(key);
        };
        save.setOnClickListener(v -> doSave.run());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doSave.run();
                input.clearFocus();
                return true;
            }
            return false;
        });
        input.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String cur = fmtNum(parseDouble(prefs().getString(key, def),
                        parseDouble(def, min)));
                if (!cur.equals(input.getText().toString().trim())) doSave.run();
            }
        });
    }

    private ScrollView buildSettings() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(18), dp(16), dp(24));
        scroll.addView(col);

        TextView title = new TextView(this);
        title.setText("Ustawienia");
        setIcon(title, "gear", 28, AMBER);
        title.setTextColor(AMBER);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Nawigacja 45 — zmiany zapisują się od razu na telefonie.");
        sub.setTextColor(TEXT_DIM);
        sub.setTextSize(13);
        sub.setPadding(dp(2), dp(6), dp(2), 0);
        col.addView(sub);

        addSection(col, "scooter", "Nawigacja motorowerowa",
                "Autostrady i drogi ekspresowe są zawsze omijane (motorower 50 cm³, maks. 45 km/h).");
        addToggle(col, "set_nav_voice", true, "speaker", "Komunikaty głosowe po polsku");
        addToggle(col, "set_nav_metrolist", true, "music", "Odtwarzacz Metrolist w nawigacji");
        addToggle(col, "set_nav_radar", true, "speedcam", "Ostrzeżenia o fotoradarach na trasie");
        addToggle(col, "set_nav_early_lane", true, "corner",
                "Wczesne zapowiedzi pasa i zjazdów");
        addToggle(col, "set_nav_signs", true, "alert",
                "Znaki drogowe na trasie (z OpenStreetMap)");
        TextView signsNote = new TextView(this);
        signsNote.setText("Znaki pochodzą z OpenStreetMap i mogą nie obejmować "
                + "wszystkich znaków przy drodze — zawsze patrz na prawdziwe znaki.");
        signsNote.setTextColor(TEXT_DIM);
        signsNote.setTextSize(13);
        signsNote.setPadding(dp(5), dp(2), dp(2), dp(2));
        col.addView(signsNote);
        addToggle(col, "set_nav_fullscreen_auto", false, "fullscreen",
                "Nawigacja zawsze na pełnym ekranie");
        addToggle(col, "set_nav_tolls", true, "car", "Unikaj dróg płatnych");
        addToggle(col, "set_nav_ferries", false, "ship", "Unikaj promów");
        addToggle(col, "set_nav_unpaved", false, "mountain", "Unikaj dróg gruntowych");
        addNumberInput(col, "set_nav_fuel", "4", "Spalanie motoroweru", "l/100 km", 0.5, 15, true);
        addNumberInput(col, "set_nav_tank", "12", "Pojemność baku", "litrów", 1, 30, true);
        addNumberInput(col, "set_nav_speed_warn", "45",
                "Ostrzegaj, gdy prędkość przekroczy", "km/h", 20, 120, false);

        addSection(col, "cloud-sun", "Pogoda",
                "Wejście do pogody jest tylko przez pigułkę temperatury na mapie.");
        addToggle(col, "set_weather_pill", true, "thermometer",
                "Temperatura na mapie");
        final TextView pillNote = new TextView(this);
        pillNote.setText("Pigułka wyłączona — pogoda jest wtedy niedostępna z mapy.");
        pillNote.setTextColor(0xFFFCA5A5);
        pillNote.setTextSize(13);
        pillNote.setPadding(dp(5), dp(2), dp(2), dp(2));
        col.addView(pillNote);
        setRefresh.add(() -> pillNote.setVisibility(
                prefs().getBoolean("set_weather_pill", true)
                        ? View.GONE : View.VISIBLE));
        addChoiceLabel(col, "Źródło temperatury");
        addChoice(col, "set_weather_source", "auto", new String[][]{
                {"auto", "Automatycznie"},
                {"imgw", "Tylko stacja IMGW"},
                {"icon", "Tylko model ICON"}});
        addChoiceLabel(col, "Odświeżanie temperatury");
        addChoice(col, "set_weather_refresh", "15", new String[][]{
                {"15", "Co 15 minut"},
                {"30", "Co 30 minut"},
                {"60", "Co 60 minut"}});

        addSection(col, "shield", "Bezpieczeństwo",
                "Blokada PIN-em (i odciskiem palca / twarzą, jeśli telefon je ma) "
                + "przy starcie i po powrocie z tła po minucie. Dane programu "
                + "(trasy, ulubione, ustawienia) są szyfrowane kluczem z telefonu. "
                + "To nie chroni przed osobą, która zna Twój PIN, ani przed kimś, "
                + "kto ma odblokowany telefon.");
        final Button pinBtn = new Button(this);
        pinBtn.setAllCaps(false);
        pinBtn.setTypeface(Typeface.DEFAULT_BOLD);
        pinBtn.setTextSize(14);
        fitText(pinBtn, 11, 14);
        pinBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        pinBtn.setPadding(dp(10), dp(13), dp(10), dp(13));
        LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pinLp.setMargins(dp(4), dp(4), dp(4), dp(4));
        pinBtn.setLayoutParams(pinLp);
        pinBtn.setOnClickListener(v -> changePinFlow());
        col.addView(pinBtn);
        final Button pinOffBtn = new Button(this);
        pinOffBtn.setText("Wyłącz blokadę PIN");
        pinOffBtn.setAllCaps(false);
        pinOffBtn.setTypeface(Typeface.DEFAULT_BOLD);
        pinOffBtn.setTextSize(14);
        fitText(pinOffBtn, 11, 14);
        pinOffBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        pinOffBtn.setPadding(dp(10), dp(13), dp(10), dp(13));
        pinOffBtn.setLayoutParams(pinLp);
        pinOffBtn.setTextColor(0xFFFCA5A5);
        pinOffBtn.setBackground(makeBg(CARD, 0xFFEF4444, 1));
        setIcon(pinOffBtn, "close", 20, 0xFFFCA5A5);
        pinOffBtn.setOnClickListener(v -> disablePinFlow());
        col.addView(pinOffBtn);
        setRefresh.add(() -> {
            boolean set = pinSet();
            pinBtn.setText(set ? "Blokada PIN: włączona — zmień PIN"
                               : "Ustaw PIN i włącz blokadę");
            setIcon(pinBtn, "shield", 20, set ? activeText() : TEXT_DIM);
            pinBtn.setBackground(makeBg(set ? ACTIVE_FILL : CARD,
                    set ? AMBER : BORDER2, 1));
            pinBtn.setTextColor(set ? activeText() : TEXT_DIM);
            pinOffBtn.setVisibility(set ? View.VISIBLE : View.GONE);
        });
        addToggle(col, "set_flag_secure", false, "shield",
                "Blokuj zrzuty ekranu i podgląd w ostatnich aplikacjach");
        TextView flagNote = new TextView(this);
        flagNote.setText("Uwaga: przy włączonej blokadzie zrzutów nie zrobisz też "
                + "własnych screenów programu.");
        flagNote.setTextColor(TEXT_DIM);
        flagNote.setTextSize(13);
        flagNote.setPadding(dp(5), dp(2), dp(2), dp(2));
        col.addView(flagNote);

        addSection(col, "save", "Kopia zapasowa",
                "Ręczna kopia w pamięci telefonu: zapisane i przejechane trasy, "
                + "ulubione, ostatnie cele i ustawienia (bez PIN-u blokady). "
                + "Plik kopii jest domyślnie szyfrowany hasłem, które podajesz "
                + "przy zapisie — bez hasła kopii nie wczytasz, więc zapamiętaj je.");
        final TextView backupInfo = new TextView(this);
        backupInfo.setTextColor(TEXT_DIM);
        backupInfo.setTextSize(13);
        backupInfo.setPadding(dp(5), dp(2), dp(2), dp(6));
        col.addView(backupInfo);
        setRefresh.add(() -> {
            long at = prefs().getLong("backup_last_at", 0);
            String name = prefs().getString("backup_last_name", null);
            backupInfo.setText(at > 0
                    ? "Ostatnia kopia: " + new java.text.SimpleDateFormat(
                            "d MMMM yyyy, HH:mm", new Locale("pl", "PL"))
                            .format(new java.util.Date(at))
                            + (name != null ? "\nPlik: " + name : "")
                    : "Ostatnia kopia: jeszcze nie zapisano żadnej.");
        });
        Button backupSaveBtn = new Button(this);
        backupSaveBtn.setText("Zapisz kopię w pamięci telefonu");
        setIcon(backupSaveBtn, "save", 20, AMBER);
        backupSaveBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        backupSaveBtn.setTextSize(14);
        fitText(backupSaveBtn, 11, 14);
        backupSaveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backupSaveBtn.setAllCaps(false);
        backupSaveBtn.setTextColor(AMBER);
        backupSaveBtn.setBackground(makeBg(CARD, AMBER, 1));
        backupSaveBtn.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams bkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bkLp.setMargins(dp(4), dp(4), dp(4), dp(4));
        backupSaveBtn.setLayoutParams(bkLp);
        backupSaveBtn.setOnClickListener(v -> backupExportFlow());
        col.addView(backupSaveBtn);
        Button backupLoadBtn = new Button(this);
        backupLoadBtn.setText("Wczytaj kopię z pamięci telefonu");
        setIcon(backupLoadBtn, "refresh", 20, AMBER);
        backupLoadBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        backupLoadBtn.setTextSize(14);
        fitText(backupLoadBtn, 11, 14);
        backupLoadBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backupLoadBtn.setAllCaps(false);
        backupLoadBtn.setTextColor(AMBER);
        backupLoadBtn.setBackground(makeBg(CARD, AMBER, 1));
        backupLoadBtn.setPadding(dp(10), dp(14), dp(10), dp(14));
        backupLoadBtn.setLayoutParams(bkLp);
        backupLoadBtn.setOnClickListener(v -> backupImportFlow());
        col.addView(backupLoadBtn);

        addSection(col, "refresh", "Aktualizacja programu",
                "Najprościej: kliknij link aktualizacji w czacie — program "
                + "sam pobierze nową wersję i zapyta o instalację. Możesz "
                + "też wybrać pobrany plik APK przyciskiem poniżej. Instalacja "
                + "idzie przez Shizuku, program zostaje na liście Android "
                + "Auto. Shizuku-Next musi działać; zgodę dajesz raz.");
        Button updateBtn = new Button(this);
        updateBtn.setText("Aktualizuj przez Shizuku");
        setIcon(updateBtn, "refresh", 20, AMBER);
        updateBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        updateBtn.setTextSize(14);
        fitText(updateBtn, 11, 14);
        updateBtn.setTypeface(Typeface.DEFAULT_BOLD);
        updateBtn.setAllCaps(false);
        updateBtn.setTextColor(AMBER);
        updateBtn.setBackground(makeBg(CARD, AMBER, 1));
        updateBtn.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams upLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        upLp.setMargins(dp(4), dp(4), dp(4), dp(4));
        updateBtn.setLayoutParams(upLp);
        updateBtn.setOnClickListener(v -> updateFlow());
        col.addView(updateBtn);

        addSection(col, "info", "Diagnostyka",
                "Błędy programu (jeśli były), od najnowszego. Kliknij "
                + "punkt, aby rozwinąć opis. Wpisy starsze niż 3 miesiące "
                + "kasują się same. Pokaż tę treść, gdy program "
                + "się zamknie — pomoże znaleźć przyczynę.");
        LinearLayout errorList = new LinearLayout(this);
        errorList.setOrientation(LinearLayout.VERTICAL);
        col.addView(errorList);
        buildErrorList(errorList);
        Button clearErrorsBtn = new Button(this);
        clearErrorsBtn.setText("Wyczyść listę");
        setIcon(clearErrorsBtn, "trash", 20, 0xFFFCA5A5);
        clearErrorsBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        clearErrorsBtn.setTextSize(14);
        fitText(clearErrorsBtn, 11, 14);
        clearErrorsBtn.setTypeface(Typeface.DEFAULT_BOLD);
        clearErrorsBtn.setAllCaps(false);
        clearErrorsBtn.setTextColor(0xFFFCA5A5);
        clearErrorsBtn.setBackground(makeBg(CARD, 0xFFEF4444, 1));
        clearErrorsBtn.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams ceLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ceLp.setMargins(dp(4), dp(4), dp(4), dp(4));
        clearErrorsBtn.setLayoutParams(ceLp);
        clearErrorsBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Wyczyścić listę błędów?")
                .setMessage("Usunie wszystkie zapisane błędy z Diagnostyki.")
                .setPositiveButton("Wyczyść", (d, w) -> {
                    NavApplication.clearHistory(this);
                    buildErrorList(errorList);
                })
                .setNegativeButton("Anuluj", null).show());
        col.addView(clearErrorsBtn);
        setRefresh.add(() -> buildErrorList(errorList));

        addSection(col, "layers", "Skórka aplikacji",
                "Wygląd całego programu i widgetów na ekranie głównym "
                + "(4×1, 4×2, 4×3 i 4×4) — widgety mają zawsze taki "
                + "sam styl jak skórka. Zmiana działa od razu.");
        addChoiceLabel(col, "Skórka aplikacji");
        addTransparencySlider(col, true);
        addTransparencySlider(col, false);
        addSkinChoice(col);

        addSection(col, "sun", "Nie gaś ekranu",
                "Ekran telefonu nie wygaśnie, dopóki program jest otwarty. Podczas jazdy ekran nie gaśnie zawsze.");
        addToggle(col, "set_keep_screen_on", false, "sun", "Nie gaś ekranu");

        addSection(col, "trash", "Pamięć podręczna",
                "Zapisane mapy i dane strony. Po wyczyszczeniu program pobierze je od nowa; ustawienia, ulubione i zapisane trasy zostaną.");
        Button clearBtn = new Button(this);
        clearBtn.setText("Wyczyść pamięć podręczną");
        setIcon(clearBtn, "trash", 20, 0xFFFCA5A5);
        clearBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        clearBtn.setTextSize(14);
        fitText(clearBtn, 11, 14);
        clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
        clearBtn.setAllCaps(false);
        clearBtn.setTextColor(0xFFFCA5A5);
        clearBtn.setBackground(makeBg(CARD, 0xFFEF4444, 1));
        clearBtn.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMargins(dp(4), dp(4), dp(4), dp(4));
        clearBtn.setLayoutParams(clp);
        clearBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Wyczyścić pamięć podręczną?")
                .setMessage("Usunie zapisane mapy i dane strony. Ustawienia zostaną.")
                .setPositiveButton("Wyczyść", (d, w) -> doClearCache())
                .setNegativeButton("Anuluj", null).show());
        col.addView(clearBtn);

        addSection(col, "car", "Android Auto",
                "Nawigacja motorowerowa z mapą i manewrami na ekranie auta. Tryby trasy i omijanie rond z telefonu nie przenoszą się do auta.");
        TextView aaInfo = new TextView(this);
        aaInfo.setText("Program jest instalowany spoza Google Play, więc Android Auto "
                + "pokaże go dopiero po włączeniu trybu dewelopera:\n\n"
                + "1. Na telefonie otwórz ustawienia Android Auto.\n"
                + "2. Przewiń na sam dół i stukaj 10 razy w napis „Wersja”.\n"
                + "3. W menu z trzema kropkami wybierz „Ustawienia dewelopera”.\n"
                + "4. Włącz „Nieznane źródła” (Unknown sources).\n"
                + "5. Podłącz telefon do auta — Nawigacja 45 pojawi się na ekranie auta.\n\n"
                + "Uwaga: nawigacja w aucie używa pozycji GPS telefonu.");
        aaInfo.setTextColor(TEXT_MAIN);
        aaInfo.setTextSize(14);
        aaInfo.setLineSpacing(0, 1.25f);
        aaInfo.setPadding(dp(2), dp(4), dp(2), dp(8));
        col.addView(aaInfo);

        addSection(col, "route", "O programie", null);
        String version = "1.4";
        try { version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (Exception ignored) { }
        TextView about = new TextView(this);
        setIcon(about, "route", 20, AMBER);
        about.setText("Nawigacja 45 © 2027 Marecki. "
                + "Wszelkie prawa zastrzeżone.\n"
                + "Wersja " + version + "\n"
                // Data wydania biezacej wersji: aktualizowac przy budowie.
                + "Aktualizacja: 1 stycznia 2027\n\n"
                + "Źródła danych:\n"
                + "• Trasa motorowerowa: Valhalla / OpenStreetMap (profil motor_scooter, bez autostrad i ekspresówek, maks. 45 km/h)\n"
                + "• Mapa i wyszukiwarka miejsc: OpenStreetMap / Nominatim\n"
                + "• Budynki 3D: OpenFreeMap / OpenMapTiles (dane OpenStreetMap)\n"
                + "• Punkty po drodze (stacje, jedzenie, sklepy, parkingi): OpenStreetMap / Overpass\n"
                + "• Fotoradary i odcinkowy pomiar: OpenStreetMap\n"
                + "• Pogoda: bieżąca temperatura ze stacji IMGW, prognoza model ICON / Open-Meteo");
        about.setTextColor(TEXT_MAIN);
        about.setTextSize(14);
        about.setLineSpacing(0, 1.25f);
        about.setPadding(dp(2), dp(4), dp(2), dp(8));
        col.addView(about);

        Button back = new Button(this);
        back.setText("Wróć do nawigacji");
        setIcon(back, "chev-left", 18, AMBER);
        back.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        back.setTextSize(14);
        fitText(back, 11, 14);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setAllCaps(false);
        back.setTextColor(AMBER);
        back.setBackground(makeBg(CARD, AMBER, 1));
        back.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(dp(3), dp(14), dp(3), dp(3));
        back.setLayoutParams(blp);
        back.setOnClickListener(v -> backFromSettings());
        col.addView(back);
        for (Runnable r : setRefresh) r.run();
        return scroll;
    }

    // Ikony taktyczne: bursztynowe ikony liniowe (res/drawable/ic_*.xml),
    // wspolny zestaw z dzialami HTML (assets/tactical-icons.js).
    // Nazwa ikony -> zasob; nieznana nazwa = brak ikony.
    private int iconRes(String name) {
        if (name == null) return 0;
        switch (name) {
            case "menu": return R.drawable.ic_menu;
            case "gear": return R.drawable.ic_gear;
            case "refresh": return R.drawable.ic_refresh;
            case "chev-up": return R.drawable.ic_chev_up;
            case "chev-down": return R.drawable.ic_chev_down;
            case "chev-left": return R.drawable.ic_chev_left;
            case "chev-right": return R.drawable.ic_chev_right;
            case "home": return R.drawable.ic_home;
            case "radar": return R.drawable.ic_radar;
            case "close": return R.drawable.ic_close;
            case "check": return R.drawable.ic_check;
            case "circle": return R.drawable.ic_circle;
            case "alert": return R.drawable.ic_alert;
            case "plane": return R.drawable.ic_plane;
            case "ship": return R.drawable.ic_ship;
            case "camera": return R.drawable.ic_camera;
            case "speedcam": return R.drawable.ic_speedcam;
            case "scooter": return R.drawable.ic_scooter;
            case "speaker": return R.drawable.ic_speaker;
            case "music": return R.drawable.ic_music;
            case "fullscreen": return R.drawable.ic_fullscreen;
            case "trash": return R.drawable.ic_trash;
            case "car": return R.drawable.ic_car;
            case "shield": return R.drawable.ic_shield;
            case "map": return R.drawable.ic_map;
            case "globe": return R.drawable.ic_globe;
            case "pin": return R.drawable.ic_pin;
            case "video": return R.drawable.ic_video;
            case "cloud": return R.drawable.ic_cloud;
            case "cloud-sun": return R.drawable.ic_cloud_sun;
            case "thermometer": return R.drawable.ic_thermometer;
            case "target": return R.drawable.ic_target;
            case "star": return R.drawable.ic_star;
            case "clock": return R.drawable.ic_clock;
            case "layers": return R.drawable.ic_layers;
            case "gauge": return R.drawable.ic_gauge;
            case "sun": return R.drawable.ic_sun;
            case "mountain": return R.drawable.ic_mountain;
            case "corner": return R.drawable.ic_corner;
            case "route": return R.drawable.ic_route;
            case "save": return R.drawable.ic_save;
            default: return 0;
        }
    }

    private android.graphics.drawable.Drawable iconDrawable(String name,
            int sizeDp, int tint) {
        int res = iconRes(name);
        if (res == 0) return null;
        android.graphics.drawable.Drawable d =
                getResources().getDrawable(res, null).mutate();
        d.setTint(tint);
        d.setBounds(0, 0, dp(sizeDp), dp(sizeDp));
        return d;
    }

    // Ikona po lewej napisu (przyciski, naglowki, wiersze menu).
    private void setIcon(TextView v, String name, int sizeDp, int tint) {
        v.setCompoundDrawables(iconDrawable(name, sizeDp, tint), null, null, null);
        v.setCompoundDrawablePadding(dp(8));
    }

    // Ikona nad napisem (przyciski wyboru w ustawieniach): napis ma
    // cala szerokosc przycisku, wiec nie wychodzi poza ramke.
    private void setIconTop(TextView v, String name, int sizeDp, int tint) {
        v.setCompoundDrawables(null, iconDrawable(name, sizeDp, tint), null, null);
        v.setCompoundDrawablePadding(dp(4));
    }

    // Ikona po lewej + znacznik stanu po prawej (przelaczniki ustawien):
    // wlaczony = bursztynowy ptaszek, wylaczony = przygaszone kolko.
    private void setToggleIcons(TextView v, String name, boolean on,
            int iconTint) {
        v.setCompoundDrawables(iconDrawable(name, 20, iconTint), null,
                iconDrawable(on ? "check" : "circle", 18,
                        on ? activeText() : TEXT_DIM), null);
        v.setCompoundDrawablePadding(dp(10));
    }

    // Sam przycisk-ikona (menu, ustawienia, odswiez, zwijanie paska).
    private void setIconOnly(Button b, String name, int sizeDp, int tint) {
        b.setText("");
        b.setCompoundDrawables(iconDrawable(name, sizeDp, tint), null, null, null);
        b.setCompoundDrawablePadding(0);
        b.setGravity(Gravity.CENTER);
    }

    // alfa gradientu widgetu skalowana tylko suwakiem
    // przezroczystosci (kolory gradientu maja juz swoja alfe)
    private int withSliderAlpha(int color) {
        int a = (color >>> 24) * (100 - skinTransparency()) / 100;
        return (a << 24) | (color & 0x00FFFFFF);
    }

    // v1.48: jasniejszy tekst/ikona aktywnego przycisku (jasne
    // skorki 8-11: ciemniejszy akcent dla kontrastu na ciemniejszym
    // wkleslym tle)
    private int activeText() {
        int i = skinIndex();
        if (i >= 8 && i <= 11) return mixColor(AMBER, 0xFF000000, 25);
        return mixColor(AMBER, 0xFFFFFFFF, 38);
    }

    private Drawable makeBg(int fill, int stroke, int strokeDp) {
        // v1.48: aktywny/wcisniety przycisk wyraznie wklesly i
        // mocniej wyrozniony; chwila nacisniecia kazdego przycisku
        // tez wklesla (state_pressed), zwykly zostaje wypukly
        // jak w v1.47, bez bialej obwodki.
        boolean active = fill == ACTIVE_FILL || fill == AMBER;
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                buildBg(fill, true, active ? 1 : 0));
        states.addState(new int[]{}, buildBg(fill, active, 0));
        return states;
    }

    private Drawable buildBg(int fill, boolean concave, int extraDark) {
        int[] grad = fill == CARD ? SKIN_TILE_GRADIENT[skinIndex()]
                : fill == BG ? SKIN_BG_GRADIENT[skinIndex()] : null;
        GradientDrawable d;
        if (grad != null) {
            int[] colors;
            if (concave) {
                // odwrocony, ciemniejszy gradient: ciemna gora,
                // jasniejszy dol
                colors = new int[]{
                        withSliderAlpha(mixColor(grad[2], 0xFF000000,
                                32 + extraDark * 12)),
                        withSliderAlpha(mixColor(grad[1], 0xFF000000,
                                26 + extraDark * 12)),
                        withSliderAlpha(mixColor(grad[0], 0xFF000000,
                                12 + extraDark * 12))};
            } else {
                colors = new int[]{withSliderAlpha(grad[0]),
                        withSliderAlpha(grad[1]),
                        withSliderAlpha(grad[2])};
            }
            d = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, colors);
            d.setShape(GradientDrawable.RECTANGLE);
            d.setCornerRadius(dp(5));
            d.setStroke(dp(1), grad[3]);
        } else {
            boolean glass = glassSkin();
            int[] colors;
            if (concave) {
                colors = new int[]{
                        withSkinAlpha(mixColor(fill, 0xFF000000,
                                48 + extraDark * 12)),
                        withSkinAlpha(mixColor(fill, 0xFF000000,
                                28 + extraDark * 12)),
                        withSkinAlpha(mixColor(fill, 0xFFFFFFFF, 12))};
            } else {
                int top = mixColor(fill, 0xFFFFFFFF, glass ? 30 : 16);
                int bottom = mixColor(fill, 0xFF000000, glass ? 26 : 18);
                colors = new int[]{withSkinAlpha(top),
                        withSkinAlpha(fill), withSkinAlpha(bottom)};
            }
            d = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, colors);
            d.setShape(GradientDrawable.RECTANGLE);
            d.setCornerRadius(dp(5));
            int edge = mixColor(colors[2], 0xFF000000, 45);
            d.setStroke(dp(1), ((concave ? 0xA6 : 0x73) << 24)
                    | (edge & 0x00FFFFFF));
        }
        if (concave) {
            // mocny cien wewnetrzny u gory + jasna krawedz u dolu,
            // bez cienia pod przyciskiem: fizycznie wcisniety klawisz
            GradientDrawable innerTop = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xA6000000, 0x59000000, 0x00000000});
            innerTop.setShape(GradientDrawable.RECTANGLE);
            innerTop.setCornerRadius(dp(5));
            GradientDrawable innerBottom = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x00000000, 0x00000000, 0x59FFFFFF});
            innerBottom.setShape(GradientDrawable.RECTANGLE);
            innerBottom.setCornerRadius(dp(5));
            return new LayerDrawable(
                    new Drawable[]{d, innerTop, innerBottom});
        }
        // v1.49: faza przycisku - jasna gorna krawedz i ciemna
        // dolna, mocniejszy cien-slab pod przyciskiem (grubosc)
        GradientDrawable bevelTop = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x59FFFFFF, 0x14FFFFFF, 0x00000000});
        bevelTop.setShape(GradientDrawable.RECTANGLE);
        bevelTop.setCornerRadius(dp(5));
        GradientDrawable bevelBottom = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x00000000, 0x00000000, 0x66000000});
        bevelBottom.setShape(GradientDrawable.RECTANGLE);
        bevelBottom.setCornerRadius(dp(5));
        GradientDrawable shadow = new GradientDrawable();
        shadow.setShape(GradientDrawable.RECTANGLE);
        shadow.setCornerRadius(dp(5));
        shadow.setColor(0x8C000000);
        LayerDrawable layers = new LayerDrawable(
                new Drawable[]{shadow, d, bevelTop, bevelBottom});
        layers.setLayerInset(0, 0, dp(4), 0, 0);
        layers.setLayerInset(1, 0, 0, 0, dp(4));
        layers.setLayerInset(2, 0, 0, 0, dp(4));
        layers.setLayerInset(3, 0, 0, 0, dp(4));
        return layers;
    }

    // Natywne pobieranie JSON dla nawigacji (Valhalla, Nominatim, Overpass).
    // Tylko biala lista hostow; wynik wraca przez window.__netCb(id, ok, body).
    public class NetBridge {
        private final WebView target;
        NetBridge(WebView target) { this.target = target; }

        // ustawienia dla lokalnej mapy (warstwy startowe, odswiezanie, jednostki)
        @JavascriptInterface
        public String getSettings() {
            return settingsJson();
        }

        @JavascriptInterface
        public void openSettings() {
            handler.post(() -> showSettings());
        }

        // wejscie do pogody TYLKO przez pigulke temperatury na
        // ekranie nawigacji (dolnego paska dzialow nie ma)
        @JavascriptInterface
        public void openWeather() {
            handler.post(() -> switchSection(true));
        }

        // przycisk RUHAVIK w prawym stosie mapy: otwarcie
        // zabezpieczone PIN-em przy kazdym wejsciu
        @JavascriptInterface
        public void openRuhavik() {
            handler.post(() -> requestRuhavik());
        }

        // przycisk „Nawigacja” na gorze ekranu pogody: powrot
        @JavascriptInterface
        public void closeWeather() {
            handler.post(() -> switchSection(false));
        }

        // orientacja ekranu: przycisk pion/poziom w stosie mapy
        @JavascriptInterface
        public String getScreenOrientation() {
            return screenOrientation();
        }

        @JavascriptInterface
        public void setScreenOrientation(final String mode) {
            String v = "portrait".equals(mode) || "landscape".equals(mode)
                    ? mode : "auto";
            prefs().edit().putString("set_screen_orient", v).apply();
            handler.post(() -> applyScreenOrientation());
        }

        // komunikaty glosowe nawigacji (polski TTS Androida)
        @JavascriptInterface
        public void speak(final String text) {
            handler.post(() -> speakPl(text));
        }

        @JavascriptInterface
        public void stopSpeak() {
            handler.post(() -> { if (tts != null) tts.stop(); });
        }

        // podczas jazdy ekran nie gasnie
        @JavascriptInterface
        public void setNavActive(boolean active) {
            navActive = active;
            handler.post(() -> {
                applyKeepScreenOn();
            });
        }

        // pelny ekran nawigacji (przycisk Pelny ekran na stronie nawigacji)
        @JavascriptInterface
        public void setNavFullscreen(final boolean on) {
            handler.post(() -> MainActivity.this.setNavFullscreen(on, false));
        }

        @JavascriptInterface
        public boolean isNavFullscreen() {
            return navFullscreen;
        }

        // ulubione i ostatnie cele (wspoldzielone z Android Auto)
        @JavascriptInterface
        public String getPlaces() {
            return prefs().getString("nav_places", "{\"fav\":[],\"recent\":[]}");
        }

        @JavascriptInterface
        public void savePlaces(String json) {
            if (json != null && json.length() < 200000) {
                prefs().edit().putString("nav_places", json).apply();
                handler.post(() -> NavWidgetProvider.updateAll(MainActivity.this));
            }
        }

        // dane dla widgetu ekranu glownego: temperatura z pigulki
        // i zasieg paliwa (szyfrowane ustawienia, jak reszta danych)
        @JavascriptInterface
        public void saveWidgetTemp(String text, String place) {
            if (text == null || text.isEmpty()) return;
            prefs().edit()
                    .putString(NavWidgetProvider.KEY_TEMP, text)
                    .putString(NavWidgetProvider.KEY_TEMP_PLACE,
                            place == null ? "" : place)
                    .putLong(NavWidgetProvider.KEY_TEMP_AT,
                            System.currentTimeMillis())
                    .apply();
            handler.post(() -> NavWidgetProvider.updateAll(MainActivity.this));
        }

        @JavascriptInterface
        public void saveWidgetFuel(double rangeKm) {
            prefs().edit()
                    .putFloat(NavWidgetProvider.KEY_FUEL_KM, (float) rangeKm)
                    .apply();
            handler.post(() -> NavWidgetProvider.updateAll(MainActivity.this));
        }



        // ---- odtwarzacz Metrolist (osobna aplikacja com.metrolist.music) ----
        // Sterowanie klawiszami multimedialnymi: trafiaja do aktywnej
        // sesji multimedialnej (grajacy Metrolist), bez osadzania aplikacji.
        private static final String METROLIST_PKG = "com.metrolist.music";

        @JavascriptInterface
        public boolean isMetrolistInstalled() {
            try {
                getPackageManager().getPackageInfo(METROLIST_PKG, 0);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        // czy muzyka faktycznie gra (dowolna sesja multimedialna,
        // w praktyce Metrolist) - do ikony play/pauza w panelu
        @JavascriptInterface
        public boolean isMusicPlaying() {
            try {
                AudioManager am = (AudioManager)
                        getSystemService(Context.AUDIO_SERVICE);
                return am != null && am.isMusicActive();
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public boolean metrolistControl(final String action) {
            try {
                AudioManager am = (AudioManager)
                        getSystemService(Context.AUDIO_SERVICE);
                if (am == null) return false;
                int key = 0;
                switch (action == null ? "" : action) {
                    case "prev": key = KeyEvent.KEYCODE_MEDIA_PREVIOUS; break;
                    case "playpause": key = KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE; break;
                    case "next": key = KeyEvent.KEYCODE_MEDIA_NEXT; break;
                    case "volup":
                        am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                                AudioManager.ADJUST_RAISE,
                                AudioManager.FLAG_SHOW_UI);
                        return true;
                    case "voldown":
                        am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                                AudioManager.ADJUST_LOWER,
                                AudioManager.FLAG_SHOW_UI);
                        return true;
                    default: return false;
                }
                long now = SystemClock.uptimeMillis();
                am.dispatchMediaKeyEvent(new KeyEvent(now, now,
                        KeyEvent.ACTION_DOWN, key, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(now, now,
                        KeyEvent.ACTION_UP, key, 0));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public boolean openMetrolist() {
            try {
                Intent i = getPackageManager()
                        .getLaunchIntentForPackage(METROLIST_PKG);
                if (i == null) return false;
                handler.post(() -> {
                    try { startActivity(i); } catch (Exception ignored) { }
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        // brak aplikacji: oficjalna strona wydan w przegladarce
        // (nic nie pobieramy ani nie instalujemy automatycznie)
        @JavascriptInterface
        public void openMetrolistReleases() {
            handler.post(() -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                            "https://github.com/MetrolistGroup/Metrolist/releases")));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                            "Nie udało się otworzyć strony Metrolist",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        private boolean isAllowedHost(String host) {
            return "nominatim.openstreetmap.org".equals(host)
                    || "valhalla1.openstreetmap.de".equals(host)
                    || "router.project-osrm.org".equals(host)
                    || "overpass-api.de".equals(host)
                    || "api.open-meteo.com".equals(host)
                    || "danepubliczne.imgw.pl".equals(host);
        }

        // POST JSON (router Valhalla dla nawigacji motorowerowej)
        @JavascriptInterface
        public void fetchPost(final String url, final String jsonBody, final int id) {
            new Thread(() -> {
                String body = null;
                boolean ok = false;
                int status = 0;
                try {
                    java.net.URL u = new java.net.URL(url);
                    if (isAllowedHost(u.getHost())) {
                        java.net.HttpURLConnection c =
                                (java.net.HttpURLConnection) u.openConnection();
                        c.setConnectTimeout(15000);
                        c.setReadTimeout(60000);
                        c.setRequestMethod("POST");
                        c.setDoOutput(true);
                        c.setRequestProperty("Content-Type", "application/json");
                        c.setRequestProperty("User-Agent",
                                "Nawigacja45/1.8 (+https://muse.ai)");
                        try (java.io.OutputStream os = c.getOutputStream()) {
                            os.write(jsonBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                        }
                        status = c.getResponseCode();
                        // tresc zwracamy tez przy bledzie (router Valhalla
                        // pisze w niej error_code, np. 154 = trasa >200 km)
                        java.io.InputStream stream = status == 200
                                ? c.getInputStream() : c.getErrorStream();
                        if (stream != null) {
                            java.io.ByteArrayOutputStream out =
                                    new java.io.ByteArrayOutputStream();
                            try (java.io.InputStream in = stream) {
                                byte[] buf = new byte[16384];
                                int n;
                                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                            }
                            body = out.toString("UTF-8");
                        }
                        ok = status == 200;
                        c.disconnect();
                    }
                } catch (Exception e) {
                    ok = false;
                }
                final boolean fok = ok;
                final String fbody = body;
                final int fstatus = status;
                handler.post(() -> {
                    String js = "window.__netCb && window.__netCb(" + id + "," + fok + ","
                            + (fbody == null ? "null" : org.json.JSONObject.quote(fbody))
                            + "," + fstatus + ",0)";
                    target.evaluateJavascript(js, null);
                });
            }).start();
        }

        @JavascriptInterface
        public void fetch(final String url, final int id) {
            new Thread(() -> {
                String body = null;
                boolean ok = false;
                int status = 0;
                int retrySec = 0;
                try {
                    java.net.URL u = new java.net.URL(url);
                    String host = u.getHost();
                    if (isAllowedHost(host)) {
                        java.net.HttpURLConnection c =
                                (java.net.HttpURLConnection) u.openConnection();
                        c.setConnectTimeout(10000);
                        c.setReadTimeout(30000);
                        c.setUseCaches(false);
                        c.setRequestProperty("User-Agent",
                                "Nawigacja45/1.8 (+https://muse.ai)");
                        status = c.getResponseCode();
                        String retry = c.getHeaderField("Retry-After");
                        if (retry != null) {
                            try { retrySec = Integer.parseInt(retry.trim()); }
                            catch (NumberFormatException ignored) { }
                        }
                        if (status == 200) {
                            java.io.ByteArrayOutputStream out =
                                    new java.io.ByteArrayOutputStream();
                            try (java.io.InputStream in = c.getInputStream()) {
                                byte[] buf = new byte[16384];
                                int n;
                                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                            }
                            body = out.toString("UTF-8");
                            ok = true;
                        }
                        c.disconnect();
                    }
                } catch (Exception e) {
                    ok = false;
                }
                final boolean fok = ok;
                final String fbody = body;
                final int fstatus = status;
                final int fretry = retrySec;
                handler.post(() -> {
                    String js = "window.__netCb && window.__netCb(" + id + "," + fok + ","
                            + (fbody == null ? "null" : org.json.JSONObject.quote(fbody))
                            + "," + fstatus + "," + fretry + ")";
                    target.evaluateJavascript(js, null);
                });
            }).start();
        }
    }

    private void speakPl(String text) {
        if (text == null || text.isEmpty()) return;
        if (tts == null) {
            tts = new android.speech.tts.TextToSpeech(this, status -> {
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    int r = tts.setLanguage(new Locale("pl", "PL"));
                    ttsReady = r != android.speech.tts.TextToSpeech.LANG_MISSING_DATA
                            && r != android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED;
                    if (ttsReady) tts.speak(text,
                            android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "nav");
                }
            });
        } else if (ttsReady) {
            tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "nav");
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ---- blokada programu: PIN (hash z sola) + biometria ----
    // Domyslnie wylaczona, dopoki Marecki sam nie ustawi PIN-u.
    // Blokada przy starcie i po powrocie z tla po minucie.
    private FrameLayout lockView;
    private EditText lockPinInput;
    private TextView lockMsg;
    private boolean locked = false;
    private long pausedAt = 0;
    private int pinFails = 0;
    private long pinLockoutUntil = 0;

    private boolean pinSet() {
        return prefs().contains("pin_hash");
    }

    private String pinHash(String pin, byte[] salt) throws Exception {
        javax.crypto.SecretKeyFactory f =
                javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(
                pin.toCharArray(), salt, 120000, 256);
        return android.util.Base64.encodeToString(
                f.generateSecret(spec).getEncoded(), android.util.Base64.NO_WRAP);
    }

    private boolean checkPin(String pin) {
        try {
            String saltB64 = prefs().getString("pin_salt", null);
            String hash = prefs().getString("pin_hash", null);
            if (saltB64 == null || hash == null || pin == null) return false;
            byte[] salt = android.util.Base64.decode(saltB64, android.util.Base64.NO_WRAP);
            String calc = pinHash(pin, salt);
            return java.security.MessageDigest.isEqual(
                    calc.getBytes("UTF-8"), hash.getBytes("UTF-8"));
        } catch (Exception e) { return false; }
    }

    private void savePin(String pin) {
        try {
            byte[] salt = new byte[16];
            new java.security.SecureRandom().nextBytes(salt);
            prefs().edit()
                    .putString("pin_salt", android.util.Base64.encodeToString(
                            salt, android.util.Base64.NO_WRAP))
                    .putString("pin_hash", pinHash(pin, salt))
                    .apply();
        } catch (Exception ignored) { }
    }

    private boolean biometricAvailable() {
        if (Build.VERSION.SDK_INT < 28) return false;
        try {
            android.hardware.biometrics.BiometricManager bm =
                    (android.hardware.biometrics.BiometricManager)
                            getSystemService(Context.BIOMETRIC_SERVICE);
            return bm != null && bm.canAuthenticate()
                    == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS;
        } catch (Exception e) { return false; }
    }

    private void showBiometric() { showBiometric(() -> unlock()); }

    private void showBiometric(final Runnable onSuccess) {
        if (!biometricAvailable()) return;
        try {
            android.hardware.biometrics.BiometricPrompt prompt =
                    new android.hardware.biometrics.BiometricPrompt.Builder(this)
                            .setTitle("Nawigacja 45")
                            .setSubtitle("Odblokuj odciskiem palca lub twarzą")
                            .setNegativeButton("Wpisz PIN",
                                    getMainExecutor(), (d, w) -> { })
                            .build();
            prompt.authenticate(new android.os.CancellationSignal(),
                    getMainExecutor(),
                    new android.hardware.biometrics.BiometricPrompt
                            .AuthenticationCallback() {
                        @Override public void onAuthenticationSucceeded(
                                android.hardware.biometrics.BiometricPrompt
                                        .AuthenticationResult result) {
                            onSuccess.run();
                        }
                    });
        } catch (Exception ignored) { }
    }

    private void buildLockView(FrameLayout content) {
        lockView = new FrameLayout(this);
        lockView.setBackgroundColor(BG);
        lockView.setVisibility(View.GONE);
        lockView.setClickable(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setPadding(dp(32), dp(24), dp(32), dp(24));
        TextView title = new TextView(this);
        title.setText("Nawigacja 45");
        title.setTextColor(AMBER);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        col.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Program jest zablokowany. Wpisz PIN.");
        sub.setTextColor(TEXT_DIM);
        sub.setTextSize(15);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(8), 0, dp(18));
        col.addView(sub);
        lockPinInput = new EditText(this);
        lockPinInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        lockPinInput.setHint("PIN");
        lockPinInput.setGravity(Gravity.CENTER);
        lockPinInput.setTextSize(24);
        lockPinInput.setTextColor(TEXT_MAIN);
        lockPinInput.setHintTextColor(TEXT_DIM);
        lockPinInput.setBackground(makeBg(CARD, BORDER, 1));
        lockPinInput.setPadding(dp(12), dp(14), dp(12), dp(14));
        col.addView(lockPinInput);
        lockMsg = new TextView(this);
        lockMsg.setTextColor(0xFFFCA5A5);
        lockMsg.setTextSize(14);
        lockMsg.setGravity(Gravity.CENTER);
        lockMsg.setPadding(0, dp(8), 0, dp(8));
        col.addView(lockMsg);
        Button unlockBtn = new Button(this);
        unlockBtn.setText("Odblokuj");
        unlockBtn.setAllCaps(false);
        unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
        unlockBtn.setTextSize(17);
        unlockBtn.setTextColor(ON_ACCENT);
        unlockBtn.setBackground(makeBg(AMBER, AMBER, 1));
        unlockBtn.setPadding(dp(12), dp(14), dp(12), dp(14));
        unlockBtn.setOnClickListener(v -> tryUnlock());
        col.addView(unlockBtn);
        if (biometricAvailable()) {
            Button bioBtn = new Button(this);
            bioBtn.setText("Odblokuj odciskiem palca / twarzą");
            bioBtn.setAllCaps(false);
            bioBtn.setTypeface(Typeface.DEFAULT_BOLD);
            bioBtn.setTextSize(15);
            bioBtn.setTextColor(AMBER);
            bioBtn.setBackground(makeBg(CARD, BORDER, 1));
            bioBtn.setPadding(dp(12), dp(13), dp(12), dp(13));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMargins(0, dp(10), 0, 0);
            bioBtn.setLayoutParams(blp);
            bioBtn.setOnClickListener(v -> showBiometric());
            col.addView(bioBtn);
        }
        lockPinInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { tryUnlock(); return true; }
            return false;
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        lockView.addView(col, lp);
        content.addView(lockView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void tryUnlock() {
        if (SystemClock.elapsedRealtime() < pinLockoutUntil) {
            lockMsg.setText("Za dużo błędnych prób — poczekaj chwilę.");
            return;
        }
        String pin = lockPinInput.getText().toString().trim();
        if (checkPin(pin)) {
            pinFails = 0;
            unlock();
        } else {
            pinFails++;
            lockPinInput.setText("");
            if (pinFails >= 5) {
                pinLockoutUntil = SystemClock.elapsedRealtime() + 30000;
                pinFails = 0;
                lockMsg.setText("Błędny PIN. Blokada prób na 30 sekund.");
            } else {
                lockMsg.setText("Błędny PIN.");
            }
        }
    }

    private void lock() {
        if (!pinSet() || lockView == null) return;
        locked = true;
        lockPinInput.setText("");
        lockMsg.setText("");
        lockView.setVisibility(View.VISIBLE);
        lockView.bringToFront();
        showBiometric();
    }

    private void unlock() {
        locked = false;
        if (lockView != null) lockView.setVisibility(View.GONE);
        if (lockPinInput != null) lockPinInput.setText("");
        applyWidgetAction();
        schedulePendingUpdateLink();
    }

    private void applyFlagSecure() {
        if (prefs().getBoolean("set_flag_secure", false))
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    // dialog z polem PIN; onOk dostaje wpisany PIN
    private void pinDialog(String title, String msg,
                           java.util.function.Consumer<String> onOk) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("PIN (min. 4 cyfry)");
        input.setGravity(Gravity.CENTER);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setView(input)
                .setPositiveButton("Dalej", (d, w) ->
                        onOk.accept(input.getText().toString().trim()))
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void changePinFlow() {
        if (pinSet()) {
            pinDialog("Zmień PIN", "Wpisz obecny PIN.", cur -> {
                if (!checkPin(cur)) {
                    Toast.makeText(this, "Błędny obecny PIN", Toast.LENGTH_SHORT).show();
                    return;
                }
                newPinFlow(null);
            });
        } else {
            newPinFlow(null);
        }
    }

    private void newPinFlow(final Runnable onDone) {
        pinDialog("Ustaw PIN", "Nowy PIN: min. 4 cyfry. Blokada włączy się "
                + "przy starcie programu i po powrocie z tła po minucie, "
                + "a RUHAVIK będzie go żądał przy każdym otwarciu.", pin1 -> {
            if (pin1 == null || pin1.length() < 4 || !pin1.matches("\\d+")) {
                Toast.makeText(this, "PIN musi mieć min. 4 cyfry",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            pinDialog("Powtórz PIN", "Wpisz ten sam PIN jeszcze raz.", pin2 -> {
                if (!pin1.equals(pin2)) {
                    Toast.makeText(this, "PIN-y się różnią — spróbuj jeszcze raz",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                savePin(pin1);
                Toast.makeText(this, "PIN ustawiony — blokada włączona",
                        Toast.LENGTH_SHORT).show();
                for (Runnable r : new java.util.ArrayList<>(setRefresh)) r.run();
                if (onDone != null) onDone.run();
            });
        });
    }

    private void disablePinFlow() {
        pinDialog("Wyłącz blokadę", "Wpisz obecny PIN, aby wyłączyć blokadę.", cur -> {
            if (!checkPin(cur)) {
                Toast.makeText(this, "Błędny PIN", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs().edit().remove("pin_hash").remove("pin_salt").apply();
            unlock();
            Toast.makeText(this, "Blokada wyłączona", Toast.LENGTH_SHORT).show();
            for (Runnable r : new java.util.ArrayList<>(setRefresh)) r.run();
        });
    }


    // ---- RUHAVIK: osobny WebView, otwarcie zawsze za PIN-em ----
    // Sesja logowania pamiętana (ciasteczka + DOM storage), hasła
    // program nie zbiera. Bez mostków programu (PanelNet) i bez
    // dostępu do plików; nawigacja tylko HTTPS w domenie Gurtam
    // (ruhavik.gurtam.space i strona logowania login.gurtam.space).
    private void buildRuhavikView(FrameLayout content) {
        ruhavikView = new FrameLayout(this);
        ruhavikView.setBackgroundColor(BG);
        ruhavikView.setVisibility(View.GONE);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(CARD);
        bar.setPadding(dp(8), dp(6), dp(8), dp(6));
        Button back = new Button(this);
        back.setText("‹ Nawigacja");
        back.setAllCaps(false);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setTextSize(15);
        fitText(back, 12, 15);
        back.setTextColor(AMBER);
        back.setBackground(makeBg(BG, BORDER, 1));
        back.setPadding(dp(12), dp(9), dp(12), dp(9));
        back.setOnClickListener(v -> closeRuhavik());
        bar.addView(back);
        TextView title = new TextView(this);
        title.setText("RUHAVIK");
        title.setTextColor(AMBER);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.06f);
        title.setPadding(dp(14), 0, 0, 0);
        bar.addView(title);
        View spacer = new View(this);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        ruhavikNightBtn = new Button(this);
        ruhavikNightBtn.setAllCaps(false);
        ruhavikNightBtn.setTypeface(Typeface.DEFAULT_BOLD);
        ruhavikNightBtn.setTextSize(14);
        fitText(ruhavikNightBtn, 11, 14);
        ruhavikNightBtn.setPadding(dp(12), dp(9), dp(12), dp(9));
        ruhavikNightBtn.setOnClickListener(v -> {
            boolean on = !ruhavikNight();
            prefs().edit().putBoolean("set_ruhavik_night", on).apply();
            applyRuhavikNight();
        });
        bar.addView(ruhavikNightBtn);
        col.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        webRuhavik = new WebView(this);
        webRuhavik.setBackgroundColor(BG);
        configureRuhavikWebView(webRuhavik);
        applyRuhavikNight();
        col.addView(webRuhavik, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        ruhavikView.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        content.addView(ruhavikView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void configureRuhavikWebView(WebView v) {
        WebSettings st = v.getSettings();
        st.setJavaScriptEnabled(true);
        st.setDomStorageEnabled(true);
        st.setDatabaseEnabled(true);
        st.setSupportZoom(true);
        st.setBuiltInZoomControls(true);
        st.setDisplayZoomControls(false);
        st.setUseWideViewPort(true);
        st.setLoadWithOverviewMode(true);
        st.setMediaPlaybackRequiresUserGesture(false);
        // zabezpieczenia: bez plików lokalnych, bez treści mieszanej,
        // bez geolokalizacji i bez mostków programu
        st.setAllowFileAccess(false);
        st.setAllowContentAccess(false);
        st.setAllowFileAccessFromFileURLs(false);
        st.setAllowUniversalAccessFromFileURLs(false);
        st.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        st.setGeolocationEnabled(false);
        if (Build.VERSION.SDK_INT >= 26) st.setSafeBrowsingEnabled(true);
        // sesja logowania: ciasteczka Ruhavika i jego logowania
        CookieManager.getInstance().setAcceptThirdPartyCookies(v, true);
        v.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view,
                    WebResourceRequest request) {
                return !isRuhavikUrl(request.getUrl());
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                applyRuhavikNightCss();
            }
        });
        v.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 || navFullscreen
                        ? View.GONE : View.VISIBLE);
            }
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin,
                    GeolocationPermissions.Callback callback) {
                callback.invoke(origin, false, false);
            }
        });
    }

    // Czarny tryb nocny RUHAVIK: wybor pamietany w SecurePrefs
    // (domyslnie wlaczony, o to prosil Marecki). Przyciemnianie
    // algorytmiczne WebView (Android 13+) / force dark (9-12);
    // motyw aplikacji jest ciemny, wiec WebView je stosuje.
    // Na starszym Androidzie (<9) zapasowo CSS odwracajacy jasne
    // tla z zachowaniem odcieni (czerwony wykrzyknik zostaje
    // czerwony), zdjecia i wideo odwracane z powrotem.
    private boolean ruhavikNight() {
        return prefs().getBoolean("set_ruhavik_night", true);
    }

    private void applyRuhavikNight() {
        boolean on = ruhavikNight();
        if (ruhavikNightBtn != null) {
            ruhavikNightBtn.setText(on ? "Noc: wł." : "Noc: wył.");
            ruhavikNightBtn.setTextColor(on ? activeText() : TEXT_DIM);
            ruhavikNightBtn.setBackground(
                    makeBg(on ? ACTIVE_FILL : BG, on ? AMBER : BORDER, 1));
        }
        if (webRuhavik == null) return;
        WebSettings st = webRuhavik.getSettings();
        if (Build.VERSION.SDK_INT >= 33) {
            st.setAlgorithmicDarkeningAllowed(on);
        } else if (Build.VERSION.SDK_INT >= 29) {
            st.setForceDark(on ? WebSettings.FORCE_DARK_ON
                    : WebSettings.FORCE_DARK_OFF);
        }
        applyRuhavikNightCss();
        webRuhavik.invalidate();
    }

    private void applyRuhavikNightCss() {
        if (webRuhavik == null) return;
        boolean on = ruhavikNight();
        // Algorytmiczne przyciemnienie WebView ciemni panele, ale
        // kafelki/canvas mapy Ruhavika zostaja jasne (screen
        // Mareckiego z v1.24), wiec mape przyciemniamy filtrem CSS
        // jak ciemny podklad w nawigacji. Filtr tylko na warstwie
        // kafelkow/canvasie mapy: znacznik obiektu i przyciski
        // mapy (osobne warstwy) zostaja czytelne. Na Androidzie
        // <9 cala strona idzie przez filtr html jak dotad.
        String cssText = Build.VERSION.SDK_INT < 29
                ? "html{filter:invert(1) hue-rotate(180deg);"
                  + "background:#000}img,video{filter:invert(1) hue-rotate(180deg)}"
                : ".leaflet-tile-pane,.maplibregl-canvas,"
                  + "canvas[class*=\"map\" i]{"
                  + "filter:invert(90%) hue-rotate(180deg) "
                  + "brightness(0.9) contrast(0.9)}";
        String js = "(function(){var id='nav45-night';"
                + "var old=document.getElementById(id);"
                + (on
                    ? "if(!old){var s=document.createElement('style');s.id=id;"
                      + "s.textContent='" + cssText + "';"
                      + "(document.head||document.documentElement).appendChild(s);}"
                      + "else{old.textContent='" + cssText + "';}"
                    : "if(old)old.remove();")
                + "})()";
        try { webRuhavik.evaluateJavascript(js, null); }
        catch (Exception ignored) { }
    }

    private boolean isRuhavikUrl(Uri uri) {
        if (uri == null || !"https".equals(uri.getScheme())) return false;
        String host = uri.getHost();
        return host != null && (host.equals("gurtam.space")
                || host.endsWith(".gurtam.space"));
    }

    // PIN wymagany przy każdym otwarciu, także gdy program był
    // już odblokowany; bez ustawionego PIN-u najpierw ustawienie
    private void requestRuhavik() {
        if (locked || ruhavikOpen) return;
        if (!pinSet()) {
            newPinFlow(() -> openRuhavikView());
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("PIN");
        input.setGravity(Gravity.CENTER);
        input.setTextSize(22);
        box.addView(input);
        final TextView msg = new TextView(this);
        msg.setTextColor(0xFFFCA5A5);
        msg.setTextSize(14);
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(0, dp(6), 0, 0);
        box.addView(msg);
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("RUHAVIK")
                .setMessage("Wpisz PIN, aby otworzyć RUHAVIK.")
                .setView(box)
                .setPositiveButton("Otwórz", null)
                .setNegativeButton("Anuluj", null);
        if (biometricAvailable())
            b.setNeutralButton("Odcisk / twarz", null);
        final AlertDialog dlg = b.create();
        dlg.setOnShowListener(d -> {
            dlg.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        if (SystemClock.elapsedRealtime() < pinLockoutUntil) {
                            msg.setText("Za dużo błędnych prób — poczekaj chwilę.");
                            return;
                        }
                        if (checkPin(input.getText().toString().trim())) {
                            pinFails = 0;
                            dlg.dismiss();
                            openRuhavikView();
                        } else {
                            pinFails++;
                            input.setText("");
                            if (pinFails >= 5) {
                                pinLockoutUntil =
                                        SystemClock.elapsedRealtime() + 30000;
                                pinFails = 0;
                                msg.setText("Błędny PIN. Blokada prób na 30 sekund.");
                            } else {
                                msg.setText("Błędny PIN.");
                            }
                        }
                    });
            if (biometricAvailable())
                dlg.getButton(AlertDialog.BUTTON_NEUTRAL)
                        .setOnClickListener(v -> showBiometric(() -> {
                            pinFails = 0;
                            dlg.dismiss();
                            openRuhavikView();
                        }));
        });
        dlg.show();
    }

    private void openRuhavikView() {
        applyRuhavikNight();
        ruhavikOpen = true;
        ruhavikView.setVisibility(View.VISIBLE);
        ruhavikView.bringToFront();
        if (locked && lockView != null) lockView.bringToFront();
        if (!ruhavikLoaded) {
            ruhavikLoaded = true;
            webRuhavik.loadUrl("https://ruhavik.gurtam.space/");
        }
        webRuhavik.onResume();
    }

    private void closeRuhavik() {
        ruhavikOpen = false;
        if (ruhavikView != null) ruhavikView.setVisibility(View.GONE);
        if (webRuhavik != null) webRuhavik.onPause();
        try { CookieManager.getInstance().flush(); } catch (Exception ignored) { }
        if (web != null) web.evaluateJavascript(
                "window.__onRotate && window.__onRotate()", null);
    }

    // ---- kopia zapasowa w pamieci telefonu (SAF) ----
    // Plik JSON: koperta {format, version, createdAt, encrypted, ...},
    // w srodku dane odszyfrowane z SecurePrefs (trasy, przejechane,
    // ulubione, ostatnie, ustawienia) + ustawienia strony nawigacji
    // z localStorage. Bez PIN-u blokady i bez kluczy Keystore.
    // Domyslnie plik szyfrowany haslem (AES-GCM, klucz PBKDF2).
    private String pendingBackupText;
    private static final String[] BACKUP_LOCAL_KEYS = {
            "nav_route_mode", "nav_avoid_junctions", "nav_heading_up",
            "nav_view_3d", "nav_track_show", "nav_fuel_start_l",
            "nav_bottom_collapsed", "nav_man_collapsed", "nav_music_collapsed"};
    private static final java.util.Set<String> BACKUP_BOOL_KEYS =
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "set_keep_screen_on", "set_flag_secure", "set_nav_voice",
                    "set_nav_metrolist", "set_nav_radar", "set_nav_early_lane",
                    "set_nav_signs", "set_nav_fullscreen_auto", "set_nav_tolls",
                    "set_nav_ferries", "set_nav_unpaved", "set_weather_pill",
                    "set_ruhavik_night"));

    private org.json.JSONObject backupPayload(org.json.JSONObject local) throws Exception {
        SharedPreferences p = prefs();
        org.json.JSONObject places;
        try {
            places = new org.json.JSONObject(
                    p.getString("nav_places", "{\"fav\":[],\"recent\":[]}"));
        } catch (Exception e) {
            places = new org.json.JSONObject("{\"fav\":[],\"recent\":[]}");
        }
        for (String k : new String[]{"fav", "recent", "routes", "tracks"})
            if (!places.has(k)) places.put(k, new org.json.JSONArray());
        org.json.JSONObject settings = new org.json.JSONObject();
        for (java.util.Map.Entry<String, ?> en : p.getAll().entrySet()) {
            String k = en.getKey();
            // tylko ustawienia; bez PIN-u, bez danych miejsc, bez metadanych kopii
            if (k != null && k.startsWith("set_")
                    && !"set_widget_style".equals(k))
                settings.put(k, String.valueOf(en.getValue()));
        }
        org.json.JSONObject payload = new org.json.JSONObject();
        payload.put("places", places);
        payload.put("settings", settings);
        payload.put("local", local != null ? local : new org.json.JSONObject());
        return payload;
    }

    private void collectLocalStorage(java.util.function.Consumer<org.json.JSONObject> cb) {
        if (web == null) { cb.accept(new org.json.JSONObject()); return; }
        StringBuilder keys = new StringBuilder();
        for (String k : BACKUP_LOCAL_KEYS) {
            if (keys.length() > 0) keys.append(',');
            keys.append(org.json.JSONObject.quote(k));
        }
        String js = "(function(){var o={};[" + keys + "].forEach(function(k){"
                + "try{var v=localStorage.getItem(k);if(v!==null)o[k]=v;}catch(e){}});"
                + "return JSON.stringify(o);})()";
        web.evaluateJavascript(js, value -> {
            org.json.JSONObject local = new org.json.JSONObject();
            try {
                Object v = new org.json.JSONTokener(value).nextValue();
                if (v instanceof String) local = new org.json.JSONObject((String) v);
            } catch (Exception ignored) { }
            cb.accept(local);
        });
    }

    private void backupExportFlow() {
        collectLocalStorage(local -> {
            final org.json.JSONObject payload;
            try { payload = backupPayload(local); }
            catch (Exception e) {
                Toast.makeText(this, "Nie udało się przygotować kopii",
                        Toast.LENGTH_LONG).show();
                return;
            }
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(20), dp(8), dp(20), dp(4));
            TextView info = new TextView(this);
            info.setText("Kopia zawiera zapisane i przejechane trasy, ulubione, "
                    + "ostatnie cele i ustawienia. Domyślnie plik jest szyfrowany "
                    + "hasłem — bez tego hasła kopii nie wczytasz.");
            info.setTextSize(14);
            box.addView(info);
            final EditText pass1 = new EditText(this);
            pass1.setHint("Hasło do kopii (min. 6 znaków)");
            pass1.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            box.addView(pass1);
            final EditText pass2 = new EditText(this);
            pass2.setHint("Powtórz hasło");
            pass2.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            box.addView(pass2);
            final CheckBox noPass = new CheckBox(this);
            noPass.setText("Zapisz bez hasła");
            box.addView(noPass);
            final TextView warn = new TextView(this);
            warn.setText("UWAGA: plik bez hasła będzie jawny — każdy, kto go "
                    + "otworzy, zobaczy Twoje trasy, ulubione i ustawienia.");
            warn.setTextColor(0xFFFCA5A5);
            warn.setTextSize(14);
            warn.setVisibility(View.GONE);
            box.addView(warn);
            noPass.setOnCheckedChangeListener((b, checked) -> {
                pass1.setEnabled(!checked);
                pass2.setEnabled(!checked);
                warn.setVisibility(checked ? View.VISIBLE : View.GONE);
            });
            AlertDialog dlg = new AlertDialog.Builder(this)
                    .setTitle("Zapisz kopię zapasową")
                    .setView(box)
                    .setPositiveButton("Wybierz miejsce zapisu", null)
                    .setNegativeButton("Anuluj", null)
                    .create();
            dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        boolean plain = noPass.isChecked();
                        String pw = pass1.getText().toString();
                        if (!plain) {
                            if (pw.length() < 6) {
                                Toast.makeText(this,
                                        "Hasło musi mieć min. 6 znaków",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (!pw.equals(pass2.getText().toString())) {
                                Toast.makeText(this, "Hasła się różnią",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                        dlg.dismiss();
                        prepareBackupFile(payload, plain ? null : pw.toCharArray());
                    }));
            dlg.show();
        });
    }

    private void prepareBackupFile(org.json.JSONObject payload, char[] password) {
        new Thread(() -> {
            try {
                java.util.Date now = new java.util.Date();
                String createdAt = new java.text.SimpleDateFormat(
                        "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(now);
                String version = "";
                try {
                    version = getPackageManager()
                            .getPackageInfo(getPackageName(), 0).versionName;
                } catch (Exception ignored) { }
                org.json.JSONObject env = new org.json.JSONObject();
                env.put("format", "nawigacja45-kopia");
                env.put("version", 1);
                env.put("createdAt", createdAt);
                env.put("appVersion", version);
                if (password != null) {
                    BackupCrypto.Encrypted enc =
                            BackupCrypto.encrypt(payload.toString(), password);
                    java.util.Arrays.fill(password, '\0');
                    env.put("encrypted", true);
                    env.put("kdf", "PBKDF2WithHmacSHA256");
                    env.put("iterations", enc.iterations);
                    env.put("salt", enc.saltB64);
                    env.put("iv", enc.ivB64);
                    env.put("data", enc.dataB64);
                } else {
                    env.put("encrypted", false);
                    env.put("payload", payload);
                }
                pendingBackupText = env.toString(2);
                String fileName = "nawigacja45-kopia-"
                        + new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                .format(now) + ".json";
                handler.post(() -> {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("application/json");
                    i.putExtra(Intent.EXTRA_TITLE, fileName);
                    try {
                        startActivityForResult(i, REQ_BACKUP_CREATE);
                    } catch (Exception e) {
                        pendingBackupText = null;
                        Toast.makeText(this,
                                "Nie udało się otworzyć wyboru miejsca zapisu",
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                if (password != null) java.util.Arrays.fill(password, '\0');
                handler.post(() -> Toast.makeText(this,
                        "Nie udało się przygotować kopii", Toast.LENGTH_LONG).show());
            }
        }).start();
    }


    // ---- aktualizacja przez Shizuku (prosta instalacja nowych wersji) ----
    // Plik APK wybierany z pamieci telefonu, sprawdzany (pakiet i wersja),
    // instalowany usluga uzytkownika Shizuku jako shell z wpisem
    // instalatora Google Play, wiec program zostaje na liscie Android Auto.
    private boolean shizukuAlive() {
        try {
            return rikka.shizuku.Shizuku.pingBinder();
        } catch (Throwable t) {
            return false;
        }
    }

    private void updateFlow() {
        if (updateRunning) return;
        if (!shizukuAlive()) {
            new AlertDialog.Builder(this)
                    .setTitle("Shizuku nie działa")
                    .setMessage("Uruchom Shizuku-Next i doprowadź je do stanu "
                            + "„Uruchamianie / Shizuku service is active”, "
                            + "a potem wróć tu i kliknij przycisk jeszcze raz.\n\n"
                            + "Po restarcie telefonu Shizuku trzeba uruchomić "
                            + "ponownie (albo włączyć w nim „Uruchamiaj przy "
                            + "starcie”).")
                    .setPositiveButton("OK", null).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/vnd.android.package-archive",
                "application/octet-stream"});
        try {
            startActivityForResult(i, REQ_UPDATE_APK);
        } catch (Exception e) {
            Toast.makeText(this, "Nie udało się otworzyć wyboru pliku",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void prepareUpdate(Uri uri) {
        showUpdateProgress("Kopiuję plik aktualizacji…");
        new Thread(() -> {
            String error = null;
            java.io.File dst = new java.io.File(getCacheDir(), "update.apk");
            try (java.io.InputStream in = getContentResolver().openInputStream(uri);
                 java.io.OutputStream out = new java.io.FileOutputStream(dst)) {
                if (in == null) throw new java.io.IOException("brak pliku");
                byte[] buf = new byte[65536];
                long total = 0;
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > 100L * 1024 * 1024)
                        throw new java.io.IOException("plik za duży");
                    out.write(buf, 0, n);
                }
            } catch (Exception e) {
                error = "Nie udało się odczytać wybranego pliku.";
            }
            final String ferror = error;
            handler.post(() -> {
                if (ferror != null) {
                    closeUpdateProgress();
                    showUpdateError(ferror);
                } else {
                    validateAndConfirmUpdate(dst, false);
                }
            });
        }).start();
    }

    // ---- pobieranie aktualizacji z linku (tylko muse.ai) ----
    private void downloadUpdate(String urlText) {
        try {
            downloadUpdateInner(urlText);
        } catch (Throwable t) {
            updateRunning = false;
            closeUpdateProgress();
            recordUpdateError("Pobieranie aktualizacji z linku", t);
            showUpdateError("Nie udało się pobrać aktualizacji z linku. "
                    + "Szczegóły zapisały się w Ustawieniach, "
                    + "w sekcji Diagnostyka.");
        }
    }

    private void downloadUpdateInner(String urlText) {
        if (updateRunning) return;
        java.net.URL first;
        try {
            first = new java.net.URL(urlText);
        } catch (Exception e) {
            showUpdateError("Link aktualizacji jest nieprawidłowy — "
                    + "poproś o nowy link.");
            return;
        }
        if (!isAllowedUpdateUrl(first)) {
            showUpdateError("Ten link nie prowadzi do dozwolonego źródła "
                    + "aktualizacji (muse.ai), więc go nie pobieram.");
            return;
        }
        if (!shizukuAlive()) {
            showUpdateDialog("Shizuku nie działa",
                    "Uruchom Shizuku-Next i doprowadź je do stanu "
                    + "„Uruchamianie / Shizuku service is active”, "
                    + "a potem kliknij link aktualizacji jeszcze raz.\n\n"
                    + "Po restarcie telefonu Shizuku trzeba uruchomić "
                    + "ponownie (albo włączyć w nim „Uruchamiaj przy "
                    + "starcie”).");
            return;
        }
        updateRunning = true;
        showUpdateProgress("Pobieram aktualizację…");
        new Thread(() -> {
            String error = null;
            java.io.File dst = new java.io.File(getCacheDir(), "update.apk");
            try {
                downloadApk(first, dst);
            } catch (UpdateDownloadException e) {
                error = e.getMessage();
            } catch (Throwable e) {
                recordUpdateError("Pobieranie aktualizacji (wątek)", e);
                error = "Nie udało się pobrać aktualizacji. Sprawdź "
                        + "internet i kliknij link jeszcze raz.";
            }
            final String ferror = error;
            handler.post(() -> {
                try {
                    updateRunning = false;
                    if (ferror != null) {
                        closeUpdateProgress();
                        showUpdateError(ferror);
                    } else {
                        validateAndConfirmUpdate(dst, true);
                    }
                } catch (Throwable t) {
                    updateRunning = false;
                    closeUpdateProgress();
                    recordUpdateError("Aktualizacja po pobraniu", t);
                }
            });
        }).start();
    }

    private static class UpdateDownloadException extends Exception {
        UpdateDownloadException(String msg) { super(msg); }
    }

    private boolean isAllowedUpdateUrl(java.net.URL u) {
        return u != null && "https".equalsIgnoreCase(u.getProtocol())
                && "muse.ai".equalsIgnoreCase(u.getHost());
    }

    // Pobiera APK, idac za przekierowaniami tylko w obrebie muse.ai.
    private void downloadApk(java.net.URL start, java.io.File dst)
            throws Exception {
        java.net.URL url = start;
        for (int hop = 0; hop <= 5; hop++) {
            if (!isAllowedUpdateUrl(url))
                throw new UpdateDownloadException(
                        "Link prowadzi poza dozwolone źródło (muse.ai), "
                        + "więc przerywam pobieranie.");
            java.net.HttpURLConnection conn =
                    (java.net.HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Nawigacja45");
            int code = conn.getResponseCode();
            if (code >= 300 && code < 400) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty())
                    throw new UpdateDownloadException(
                            "Serwer nie podał adresu pliku. Poproś o nowy link.");
                url = new java.net.URL(url, loc);
                continue;
            }
            if (code == 404 || code == 410)
                throw new UpdateDownloadException(
                        "Link aktualizacji wygasł albo plik zniknął — "
                        + "poproś o nowy link.");
            if (code != 200)
                throw new UpdateDownloadException(
                        "Serwer odmówił pobrania (kod " + code
                        + "). Spróbuj jeszcze raz albo poproś o nowy link.");
            long total = conn.getContentLengthLong();
            if (total > 100L * 1024 * 1024)
                throw new UpdateDownloadException(
                        "Plik aktualizacji jest za duży — to nie jest "
                        + "Nawigacja 45.");
            try (java.io.InputStream in = conn.getInputStream();
                 java.io.OutputStream out = new java.io.FileOutputStream(dst)) {
                byte[] buf = new byte[65536];
                long done = 0;
                int n, lastPct = -1;
                while ((n = in.read(buf)) > 0) {
                    done += n;
                    if (done > 100L * 1024 * 1024)
                        throw new UpdateDownloadException(
                                "Plik aktualizacji jest za duży — to nie "
                                + "jest Nawigacja 45.");
                    out.write(buf, 0, n);
                    if (total > 0) {
                        int pct = (int) (done * 100 / total);
                        if (pct != lastPct) {
                            lastPct = pct;
                            final int fpct = pct;
                            final long fdone = done, ftotal = total;
                            handler.post(() -> setUpdateDownloadProgress(
                                    fpct, fdone, ftotal));
                        }
                    }
                }
            } finally {
                conn.disconnect();
            }
            return;
        }
        throw new UpdateDownloadException(
                "Za dużo przekierowań przy pobieraniu — poproś o nowy link.");
    }

    private void setUpdateDownloadProgress(int pct, long done, long total) {
        if (updateBar != null) {
            updateBar.setIndeterminate(false);
            updateBar.setMax(100);
            updateBar.setProgress(pct);
        }
        if (updateStatus != null)
            updateStatus.setText("Pobieram aktualizację… " + pct + "% ("
                    + String.format(Locale.US, "%.1f", done / 1048576.0)
                    + " z "
                    + String.format(Locale.US, "%.1f", total / 1048576.0)
                    + " MB)");
    }

    private void showUpdateError(String msg) {
        showUpdateDialog("Nie mogę zaktualizować", msg);
    }

    // Sprawdza pobrany/wybrany APK (pakiet i nowsza wersja) i pyta
    // o instalacje. Watek glowny.
    private void validateAndConfirmUpdate(java.io.File dst, boolean fromLink) {
        try {
            validateAndConfirmUpdateInner(dst, fromLink);
        } catch (Throwable t) {
            updateRunning = false;
            closeUpdateProgress();
            recordUpdateError("Sprawdzanie pliku aktualizacji", t);
            showUpdateError("Nie udało się sprawdzić pliku aktualizacji. "
                    + "Szczegóły zapisały się w Ustawieniach, "
                    + "w sekcji Diagnostyka.");
        }
    }

    private void validateAndConfirmUpdateInner(java.io.File dst,
            boolean fromLink) {
        android.content.pm.PackageInfo info = getPackageManager()
                .getPackageArchiveInfo(dst.getAbsolutePath(), 0);
        long curCode = 0;
        String curName = "?";
        try {
            android.content.pm.PackageInfo cur = getPackageManager()
                    .getPackageInfo(getPackageName(), 0);
            curCode = cur.getLongVersionCode();
            curName = cur.versionName;
        } catch (Exception ignored) { }
        String error = null;
        if (info == null) {
            error = fromLink
                    ? "Pobrany plik nie jest plikiem APK — poproś o nowy link."
                    : "To nie jest plik APK — wybierz plik nowej wersji "
                            + "Nawigacji 45.";
        } else if (!getPackageName().equals(info.packageName)) {
            error = "To jest inny program (" + info.packageName + "). "
                    + (fromLink ? "Poproś o właściwy link."
                                : "Wybierz plik Nawigacji 45.");
        } else if (info.getLongVersionCode() <= curCode) {
            error = (fromLink ? "Link prowadzi do wersji " : "Wybrany plik to wersja ")
                    + info.versionName + ", a masz już " + curName
                    + ". " + (fromLink ? "Poproś o link do nowszej wersji."
                                       : "Wybierz nowszą wersję.");
        }
        closeUpdateProgress();
        if (error != null) {
            showUpdateError(error);
            return;
        }
        pendingUpdateApk = dst;
        pendingUpdateVersion = info.versionName;
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Zainstalować aktualizację?")
                .setMessage("Nawigacja 45: " + curName + " → "
                        + info.versionName + "\n\n"
                        + "Program zamknie się podczas instalacji. "
                        + "Po chwili otwórz go ponownie — trasy, "
                        + "ulubione i ustawienia zostaną.")
                .setPositiveButton("Instaluj", (d, w) -> startUpdateInstall())
                .setNegativeButton("Anuluj", null).show();
    }

    private void startUpdateInstall() {
        if (pendingUpdateApk == null || updateRunning) return;
        updateRunning = true;
        if (!shizukuAlive()) {
            updateRunning = false;
            new AlertDialog.Builder(this)
                    .setTitle("Shizuku nie działa")
                    .setMessage("Uruchom Shizuku-Next (stan „Uruchamianie / "
                            + "Shizuku service is active”) i kliknij "
                            + "przycisk jeszcze raz.")
                    .setPositiveButton("OK", null).show();
            return;
        }
        try {
            if (!shizukuListenerRegistered) {
                rikka.shizuku.Shizuku.addRequestPermissionResultListener(
                        shizukuPermListener());
                shizukuListenerRegistered = true;
            }
            if (rikka.shizuku.Shizuku.checkSelfPermission()
                    != PackageManager.PERMISSION_GRANTED) {
                showUpdateProgress("Czekam na zgodę Shizuku…");
                rikka.shizuku.Shizuku.requestPermission(REQ_SHIZUKU_PERM);
                return;
            }
        } catch (Throwable t) {
            updateRunning = false;
            closeUpdateProgress();
            new AlertDialog.Builder(this)
                    .setTitle("Shizuku nie odpowiada")
                    .setMessage("Nie udało się połączyć z Shizuku. "
                            + "Uruchom Shizuku-Next i spróbuj jeszcze raz. "
                            + "Awaryjnie zainstaluj plik przez KingInstaller "
                            + "z włączonym Shizuku.")
                    .setPositiveButton("OK", null).show();
            return;
        }
        bindUpdateService();
    }

    private void bindUpdateService() {
        showUpdateProgress("Instaluję wersję " + pendingUpdateVersion
                + "…\nProgram może się zamknąć — otwórz go potem ponownie.");
        try {
        rikka.shizuku.Shizuku.UserServiceArgs args =
                new rikka.shizuku.Shizuku.UserServiceArgs(
                        new android.content.ComponentName(getPackageName(),
                                UpdateService.class.getName()))
                        .daemon(false)
                        .processNameSuffix("update")
                        .debuggable(false)
                        .version(1);
        android.content.ServiceConnection conn =
                new android.content.ServiceConnection() {
            @Override
            public void onServiceConnected(android.content.ComponentName name,
                    android.os.IBinder binder) {
                IUpdateService svc = IUpdateService.Stub.asInterface(binder);
                new Thread(() -> {
                    String result;
                    try {
                        android.os.ParcelFileDescriptor pfd =
                                android.os.ParcelFileDescriptor.open(
                                        pendingUpdateApk,
                                        android.os.ParcelFileDescriptor.MODE_READ_ONLY);
                        result = svc.installApk(pfd);
                    } catch (Exception e) {
                        result = "Failure [BLAD: " + e.getMessage() + "]";
                    }
                    final String fresult = result == null ? "" : result.trim();
                    handler.post(() -> {
                        updateRunning = false;
                        closeUpdateProgress();
                        try {
                            rikka.shizuku.Shizuku.unbindUserService(
                                    args, this, true);
                        } catch (Throwable ignored) { }
                        if (fresult.startsWith("Success")) {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Zaktualizowano")
                                    .setMessage("Nawigacja 45 "
                                            + pendingUpdateVersion
                                            + " zainstalowana. Program zostaje "
                                            + "na liście Android Auto.")
                                    .setPositiveButton("OK", null).show();
                        } else {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Instalacja nie wyszła")
                                    .setMessage("Shizuku zgłosiło:\n" + fresult
                                            + "\n\nSprawdź, czy Shizuku-Next "
                                            + "działa, i spróbuj jeszcze raz. "
                                            + "Awaryjnie zainstaluj plik przez "
                                            + "KingInstaller z włączonym "
                                            + "Shizuku.")
                                    .setPositiveButton("OK", null).show();
                        }
                    });
                }).start();
            }

            @Override
            public void onServiceDisconnected(android.content.ComponentName name) {
            }
        };
            rikka.shizuku.Shizuku.bindUserService(args, conn);
        } catch (Throwable t) {
            updateRunning = false;
            closeUpdateProgress();
            new AlertDialog.Builder(this)
                    .setTitle("Instalacja nie wyszła")
                    .setMessage("Nie udało się połączyć z Shizuku. Uruchom "
                            + "Shizuku-Next i spróbuj jeszcze raz.")
                    .setPositiveButton("OK", null).show();
        }
    }

    // ---- diagnostyka: zapis ostatniego crasha ----
    // Handler tylko zapisuje treść błędu do pliku programu i oddaje
    // sterowanie poprzedniemu handlerowi; przy braku crasha nic nie robi.
    private void installCrashHandler() {
        // Wlasciwy handler instaluje NavApplication jeszcze przed
        // MainActivity; tu tylko pewnosc, ze jest zainstalowany.
        NavApplication.installCrashHandler(this);
    }

    /** Wypunktowana lista bledow: data, tytul, status naprawy;
     *  pelny opis zwiniety, rozwijany kliknieciem punktu. */
    private void buildErrorList(LinearLayout container) {
        container.removeAllViews();
        NavApplication.migrateLegacyError(this);
        org.json.JSONArray list = NavApplication.readHistory(this);
        if (list.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("Brak zapisanych błędów.");
            empty.setTextColor(TEXT_DIM);
            empty.setTextSize(13);
            empty.setPadding(dp(10), dp(10), dp(10), dp(10));
            empty.setBackground(makeBg(CARD, BORDER, 1));
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            eLp.setMargins(dp(4), dp(4), dp(4), dp(4));
            empty.setLayoutParams(eLp);
            container.addView(empty);
            return;
        }
        String current = NavApplication.appVersion(this);
        // Od najnowszego do najstarszego.
        for (int i = list.length() - 1; i >= 0; i--) {
            org.json.JSONObject e = list.optJSONObject(i);
            if (e == null) continue;
            String date = e.optString("date");
            if (date.isEmpty() && e.optLong("time") > 0) {
                date = NavApplication.formatDate(
                        new java.util.Date(e.optLong("time")));
            }
            String version = e.optString("version", "?");
            String where = e.optString("where", "Błąd");
            String title = e.optString("title", where);
            String detail = e.optString("detail");
            if (detail.length() > 6000) {
                detail = detail.substring(0, 6000) + "…";
            }
            String status = errorStatus(version, current);
            boolean fixed = compareVersions(version, current) < 0;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setBackground(makeBg(CARD, BORDER, 1));
            item.setPadding(dp(10), dp(8), dp(10), dp(8));
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            iLp.setMargins(dp(4), dp(4), dp(4), dp(4));
            item.setLayoutParams(iLp);

            // Zwinięty punkt: tylko data, krótki tytuł w jednej linijce
            // i status naprawy. Pełny tytuł wyjątku i stack trace
            // pokazuje dopiero rozwinięcie (detailView niżej). Tytuł
            // skracamy przy wyświetlaniu, więc stare wpisy z długim
            // tytułem też wyglądają na zwinięte.
            TextView head = new TextView(this);
            String headText = "▸ • " + (date.isEmpty() ? "data nieznana" : date);
            head.setText(headText);
            head.setTextColor(TEXT_MAIN);
            head.setTextSize(13);
            head.setSingleLine(true);
            head.setEllipsize(android.text.TextUtils.TruncateAt.END);
            item.addView(head);

            TextView titleView = new TextView(this);
            titleView.setText(shortErrorTitle(where, title, version));
            titleView.setTextColor(TEXT_MAIN);
            titleView.setTextSize(13);
            titleView.setSingleLine(true);
            titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            titleView.setPadding(dp(14), dp(2), 0, 0);
            item.addView(titleView);

            TextView statusView = new TextView(this);
            statusView.setText(status);
            statusView.setTextColor(fixed ? 0xFF8FD18B : 0xFFFCA5A5);
            statusView.setTextSize(13);
            statusView.setTypeface(Typeface.DEFAULT_BOLD);
            statusView.setPadding(0, dp(4), 0, 0);
            item.addView(statusView);

            TextView detailView = new TextView(this);
            detailView.setText(detail.isEmpty() ? title : detail);
            detailView.setTextColor(TEXT_DIM);
            detailView.setTextSize(11);
            detailView.setTextIsSelectable(true);
            detailView.setPadding(0, dp(6), 0, 0);
            detailView.setVisibility(View.GONE);
            item.addView(detailView);

            item.setOnClickListener(v -> {
                boolean show = detailView.getVisibility() != View.VISIBLE;
                detailView.setVisibility(show ? View.VISIBLE : View.GONE);
                head.setText((show ? "▾" : "▸")
                        + headText.substring(1));
            });
            container.addView(item);
        }
    }

    /** Krótki tytuł błędu do zwiniętego punktu Diagnostyki: jedna
     *  linijka, bez pełnej ścieżki klasy wyjątku. Pełny tytuł zostaje
     *  w rozwiniętym opisie. */
    private static String shortErrorTitle(String where, String title,
                                          String version) {
        String w = where == null ? "" : where.trim();
        String t = title == null ? "" : title.trim();
        String shortTitle;
        if (w.startsWith("Crash")) {
            shortTitle = "Crash programu";
        } else if (!w.isEmpty() && !w.equals("Błąd")) {
            shortTitle = w;
        } else {
            // Z tytułu wyjątku zostaw samą nazwę klasy, np.
            // "java.lang.RuntimeException: Unable to..." -> "RuntimeException".
            String first = t;
            int colon = first.indexOf(':');
            if (colon > 0) first = first.substring(0, colon).trim();
            int dot = first.lastIndexOf('.');
            if (dot >= 0 && dot + 1 < first.length()
                    && first.indexOf(' ') < 0) {
                first = first.substring(dot + 1);
            }
            shortTitle = first.isEmpty() ? "Błąd" : first;
        }
        if (shortTitle.length() > 48) {
            shortTitle = shortTitle.substring(0, 47).trim() + "…";
        }
        return shortTitle + " (v" + version + ")";
    }

    private String errorStatus(String version, String current) {
        int cmp = compareVersions(version, current);
        if (cmp < 0) {
            return "✓ Naprawiony — błąd z v" + version
                    + ", program zaktualizowany do v" + current;
        }
        if (cmp == 0) {
            return "✗ Nienaprawiony (bieżąca wersja v" + current + ")";
        }
        return "? Status nieznany — błąd z v" + version
                + ", bieżąca wersja v" + current;
    }

    /** Porownanie wersji "1.34" < "1.36"; nieznana wersja daje 1. */
    private static int compareVersions(String a, String b) {
        try {
            String[] pa = a.trim().split("\\.");
            String[] pb = b.trim().split("\\.");
            int n = Math.max(pa.length, pb.length);
            for (int i = 0; i < n; i++) {
                int va = i < pa.length
                        ? Integer.parseInt(pa[i].replaceAll("[^0-9].*$", ""))
                        : 0;
                int vb = i < pb.length
                        ? Integer.parseInt(pb[i].replaceAll("[^0-9].*$", ""))
                        : 0;
                if (va != vb) return va < vb ? -1 : 1;
            }
            return 0;
        } catch (Exception e) {
            return 1;
        }
    }

    private void showUpdateProgress(String text) {
        try {
            showUpdateProgressInner(text);
        } catch (Throwable t) {
            recordUpdateError("Dialog postępu aktualizacji", t);
        }
    }

    private void showUpdateProgressInner(String text) {
        if (isFinishing() || isDestroyed()) return;
        if (updateProgress != null && updateProgress.isShowing()) {
            if (updateBar != null) updateBar.setIndeterminate(true);
            if (updateStatus != null) updateStatus.setText(text);
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(18));
        ProgressBar bar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(true);
        bar.setProgressTintList(ColorStateList.valueOf(AMBER));
        bar.setLayoutParams(new LinearLayout.LayoutParams(dp(90),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        updateBar = bar;
        box.addView(bar);
        updateStatus = new TextView(this);
        updateStatus.setText(text);
        updateStatus.setTextSize(15);
        updateStatus.setPadding(dp(16), 0, 0, 0);
        box.addView(updateStatus);
        updateProgress = new AlertDialog.Builder(this)
                .setTitle("Aktualizacja przez Shizuku")
                .setView(box)
                .setCancelable(false)
                .show();
    }

    private void closeUpdateProgress() {
        if (updateProgress != null) {
            try { updateProgress.dismiss(); } catch (Exception ignored) { }
            updateProgress = null;
            updateBar = null;
            updateStatus = null;
        }
    }

    private void backupImportFlow() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/json", "text/plain", "application/octet-stream"});
        try {
            startActivityForResult(i, REQ_BACKUP_OPEN);
        } catch (Exception e) {
            Toast.makeText(this, "Nie udało się otworzyć wyboru pliku",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri uri = data != null ? data.getData() : null;
        if (resultCode != RESULT_OK || uri == null) {
            if (requestCode == REQ_BACKUP_CREATE) pendingBackupText = null;
            return;
        }
        if (requestCode == REQ_BACKUP_CREATE) {
            final String text = pendingBackupText;
            pendingBackupText = null;
            if (text == null) return;
            new Thread(() -> {
                boolean ok = false;
                try (java.io.OutputStream os =
                        getContentResolver().openOutputStream(uri, "wt")) {
                    if (os != null) {
                        os.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                        ok = true;
                    }
                } catch (Exception ignored) { }
                final boolean fok = ok;
                handler.post(() -> {
                    if (!fok) {
                        Toast.makeText(this, "Nie udało się zapisać kopii",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    String name = displayName(uri);
                    prefs().edit()
                            .putLong("backup_last_at", System.currentTimeMillis())
                            .putString("backup_last_name", name)
                            .apply();
                    for (Runnable r : new java.util.ArrayList<>(setRefresh)) r.run();
                    String folder = folderOf(uri);
                    new AlertDialog.Builder(this)
                            .setTitle("Kopia zapisana")
                            .setMessage("Plik: " + name
                                    + (folder != null ? "\nFolder: " + folder : "")
                                    + "\n\nZachowaj hasło do kopii — bez niego "
                                    + "pliku nie wczytasz.")
                            .setPositiveButton("OK", null)
                            .show();
                });
            }).start();
        } else if (requestCode == REQ_UPDATE_APK) {
            prepareUpdate(uri);
        } else if (requestCode == REQ_BACKUP_OPEN) {
            new Thread(() -> {
                String text = null;
                try (java.io.InputStream in =
                        getContentResolver().openInputStream(uri)) {
                    if (in != null) {
                        java.io.ByteArrayOutputStream out =
                                new java.io.ByteArrayOutputStream();
                        byte[] buf = new byte[16384];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                            if (out.size() > 25 * 1024 * 1024) break;
                        }
                        if (out.size() <= 25 * 1024 * 1024)
                            text = out.toString("UTF-8");
                    }
                } catch (Exception ignored) { }
                final String ftext = text;
                handler.post(() -> {
                    if (ftext == null) {
                        Toast.makeText(this, "Nie udało się odczytać pliku kopii",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    parseBackupFile(ftext);
                });
            }).start();
        }
    }

    private String displayName(Uri uri) {
        try (android.database.Cursor c = getContentResolver().query(uri,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.isEmpty()) return n;
            }
        } catch (Exception ignored) { }
        String seg = uri.getLastPathSegment();
        return seg != null ? seg : "kopia.json";
    }

    private String folderOf(Uri uri) {
        try {
            String docId = android.provider.DocumentsContract.getDocumentId(uri);
            if (docId == null) return null;
            int colon = docId.indexOf(':');
            String path = colon >= 0 ? docId.substring(colon + 1) : docId;
            int slash = path.lastIndexOf('/');
            if (slash <= 0) return "pamięć telefonu";
            return path.substring(0, slash);
        } catch (Exception e) {
            return null;
        }
    }

    private void parseBackupFile(String text) {
        final org.json.JSONObject env;
        try {
            env = new org.json.JSONObject(text);
            if (!"nawigacja45-kopia".equals(env.optString("format")))
                throw new Exception("format");
        } catch (Exception e) {
            new AlertDialog.Builder(this)
                    .setTitle("To nie jest kopia Nawigacji 45")
                    .setMessage("Wybrany plik nie jest kopią zapasową tego "
                            + "programu albo jest uszkodzony. Obecne dane "
                            + "nie zostały zmienione.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        if (env.optBoolean("encrypted", false)) {
            backupPasswordPrompt(env, false);
        } else {
            org.json.JSONObject payload = env.optJSONObject("payload");
            if (payload == null) {
                Toast.makeText(this, "Plik kopii jest uszkodzony",
                        Toast.LENGTH_LONG).show();
                return;
            }
            backupPreview(env, payload);
        }
    }

    private void backupPasswordPrompt(org.json.JSONObject env, boolean retry) {
        final EditText input = new EditText(this);
        input.setHint("Hasło do kopii");
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setGravity(Gravity.CENTER);
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(retry ? "Błędne hasło" : "Kopia jest zaszyfrowana")
                .setMessage(retry
                        ? "Hasło nie pasuje albo plik jest uszkodzony. "
                                + "Obecne dane nie zostały zmienione. Spróbuj jeszcze raz."
                        : "Wpisz hasło podane przy zapisie kopii.")
                .setView(input)
                .setPositiveButton("Odszyfruj", null)
                .setNegativeButton("Anuluj", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String pw = input.getText().toString();
                    if (pw.isEmpty()) return;
                    dlg.dismiss();
                    new Thread(() -> {
                        org.json.JSONObject payload = null;
                        try {
                            String plain = BackupCrypto.decrypt(
                                    env.getString("salt"), env.getString("iv"),
                                    env.getString("data"),
                                    env.optInt("iterations", BackupCrypto.ITERATIONS),
                                    pw.toCharArray());
                            payload = new org.json.JSONObject(plain);
                        } catch (Exception ignored) { }
                        final org.json.JSONObject fp = payload;
                        handler.post(() -> {
                            if (fp == null) backupPasswordPrompt(env, true);
                            else backupPreview(env, fp);
                        });
                    }).start();
                }));
        dlg.show();
    }

    private int arrLen(org.json.JSONObject o, String k) {
        org.json.JSONArray a = o != null ? o.optJSONArray(k) : null;
        return a != null ? a.length() : 0;
    }

    private void backupPreview(org.json.JSONObject env, org.json.JSONObject payload) {
        org.json.JSONObject places = payload.optJSONObject("places");
        org.json.JSONObject settings = payload.optJSONObject("settings");
        if (places == null || settings == null) {
            Toast.makeText(this, "Plik kopii jest uszkodzony — brak danych",
                    Toast.LENGTH_LONG).show();
            return;
        }
        String created = env.optString("createdAt", "");
        String createdTxt = created.length() >= 16
                ? created.substring(0, 10) + ", " + created.substring(11, 16)
                : "nieznana";
        String msg = "Data kopii: " + createdTxt + "\n"
                + "Zapisane trasy: " + arrLen(places, "routes") + "\n"
                + "Przejechane trasy: " + arrLen(places, "tracks") + "\n"
                + "Ulubione: " + arrLen(places, "fav") + "\n"
                + "Ostatnie cele: " + arrLen(places, "recent") + "\n"
                + "Ustawienia: " + settings.length() + "\n\n"
                + "Wczytanie nadpisze obecne trasy, ulubione i ustawienia. "
                + "PIN blokady zostaje bez zmian. Mapa odświeży się, więc "
                + "bieżąca jazda albo planowanie zostaną przerwane.";
        new AlertDialog.Builder(this)
                .setTitle("Wczytać tę kopię?")
                .setMessage(msg)
                .setPositiveButton("Wczytaj i nadpisz", (d, w) -> applyBackup(payload))
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void applyBackup(org.json.JSONObject payload) {
        try {
            org.json.JSONObject places = payload.getJSONObject("places");
            for (String k : new String[]{"fav", "recent", "routes", "tracks"})
                if (!places.has(k)) places.put(k, new org.json.JSONArray());
            org.json.JSONObject settings = payload.optJSONObject("settings");
            org.json.JSONObject local = payload.optJSONObject("local");
            SharedPreferences p = prefs();
            SharedPreferences.Editor e = p.edit();
            // kasujemy obecne ustawienia set_* (PIN i metadane kopii zostaja)
            for (String k : p.getAll().keySet())
                if (k != null && k.startsWith("set_")) e.remove(k);
            if (settings != null) {
                java.util.Iterator<String> it = settings.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    // stare kopie moga miec set_widget_style: ignorujemy
                    if (k == null || !k.startsWith("set_")
                            || "set_widget_style".equals(k)) continue;
                    String v = settings.optString(k, "");
                    if (BACKUP_BOOL_KEYS.contains(k))
                        e.putBoolean(k, Boolean.parseBoolean(v));
                    else
                        e.putString(k, v);
                }
            }
            e.putString("nav_places", places.toString());
            if (!e.commit()) throw new Exception("commit");
            // ustawienia strony nawigacji (localStorage), tylko znane klucze
            StringBuilder js = new StringBuilder("(function(){try{");
            for (String k : BACKUP_LOCAL_KEYS) {
                if (local != null && local.has(k) && !local.isNull(k)) {
                    js.append("localStorage.setItem(")
                            .append(org.json.JSONObject.quote(k)).append(',')
                            .append(org.json.JSONObject.quote(local.optString(k)))
                            .append(");");
                } else {
                    js.append("localStorage.removeItem(")
                            .append(org.json.JSONObject.quote(k)).append(");");
                }
            }
            js.append("}catch(e){}})()");
            if (web != null) {
                web.evaluateJavascript(js.toString(), v -> {
                    web.reload();
                    if (weatherLoaded && webWeather != null) webWeather.reload();
                });
            }
            applyKeepScreenOn();
            applyFlagSecure();
            applySkin();
            Toast.makeText(this, "Kopia wczytana", Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            new AlertDialog.Builder(this)
                    .setTitle("Nie udało się wczytać kopii")
                    .setMessage("Plik kopii jest uszkodzony. Sprawdź, czy to "
                            + "właściwy plik, i spróbuj jeszcze raz.")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    // po wczytaniu kopii ustawienia budujemy od nowa, zeby pola
    // (np. spalanie, bak) pokazywaly wartosci z kopii
    private void rebuildSettings() {
        if (contentFrame == null || settingsView == null) return;
        int idx = contentFrame.indexOfChild(settingsView);
        contentFrame.removeView(settingsView);
        setRefresh.clear();
        settingsView = buildSettings();
        settingsView.setVisibility(settingsOpen ? View.VISIBLE : View.GONE);
        contentFrame.addView(settingsView, Math.max(0, idx),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        if (lockView != null && locked) lockView.bringToFront();
        NavWidgetProvider.updateAll(this);
    }

    @Override
    public void onBackPressed() {
        if (locked) { /* blokada: wstecz nic nie robi */ }
        else if (ruhavikOpen) {
            if (webRuhavik != null && webRuhavik.canGoBack())
                webRuhavik.goBack();
            else closeRuhavik();
        }
        else if (navFullscreen) setNavFullscreen(false, true);
        else if (settingsOpen) backFromSettings();
        else if (weatherSection) switchSection(false);
        else super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        activityResumed = false;
        pausedAt = SystemClock.elapsedRealtime();
        try { CookieManager.getInstance().flush(); } catch (Exception ignored) { }
        if (web != null) web.onPause();
        if (webWeather != null) webWeather.onPause();
        if (webRuhavik != null) webRuhavik.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        if (!locked && pausedAt > 0
                && SystemClock.elapsedRealtime() - pausedAt > 60000) lock();
        if (!locked) { applyWidgetAction(); schedulePendingUpdateLink(); }
        if (web != null) web.onResume();
        if (webWeather != null) webWeather.onResume();
        if (webRuhavik != null && ruhavikOpen) webRuhavik.onResume();
        NavWidgetProvider.updateAll(this);
    }

    @Override
    protected void onDestroy() {
        if (shizukuListenerRegistered) {
            try {
                rikka.shizuku.Shizuku.removeRequestPermissionResultListener(
                        shizukuPermListener());
            } catch (Throwable ignored) { }
            shizukuListenerRegistered = false;
        }
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        if (webWeather != null) { webWeather.destroy(); webWeather = null; }
        if (webRuhavik != null) { webRuhavik.destroy(); webRuhavik = null; }
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }
}
