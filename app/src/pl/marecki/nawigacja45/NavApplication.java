package pl.marecki.nawigacja45;

import android.app.Application;
import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Handler crasha instalowany najwczesniej, jak sie da: jeszcze przed
 *  utworzeniem MainActivity (konstruktor, pola, onCreate), zeby crash
 *  przy zimnym starcie z deep linka tez zapisal sie do Diagnostyki.
 *
 *  Diagnostyka trzyma historie bledow (ostatnie 20) w pliku
 *  errors-history.json: data, wersja programu, krotki tytul i pelny
 *  opis. Stary pojedynczy zapis last-crash.txt jest przy pierwszym
 *  uruchomieniu przenoszony do listy, zeby nie zniknal. */
public class NavApplication extends Application {

    public NavApplication() {
    }
    private static boolean handlerInstalled = false;
    private static final int MAX_ERRORS = 20;
    static final String HISTORY_FILE = "errors-history.json";
    static final String LEGACY_FILE = "last-crash.txt";

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        installCrashHandler(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        installCrashHandler(this);
        migrateLegacyError(this);
    }

    public static synchronized void installCrashHandler(Context ctx) {
        if (handlerInstalled || ctx == null) return;
        try {
            final Context app = ctx.getApplicationContext() != null
                    ? ctx.getApplicationContext() : ctx;
            final Thread.UncaughtExceptionHandler prev =
                    Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
                recordError(app, "Crash, wątek: " + thread.getName(), error);
                if (prev != null) prev.uncaughtException(thread, error);
            });
            handlerInstalled = true;
        } catch (Throwable ignored) { }
    }

    static String appVersion(Context ctx) {
        try {
            String v = ctx.getPackageManager()
                    .getPackageInfo(ctx.getPackageName(), 0).versionName;
            return v == null ? "?" : v;
        } catch (Throwable ignored) {
            return "?";
        }
    }

    /** Dopisuje blad do historii Diagnostyki (nie nadpisuje poprzednich). */
    public static synchronized void recordError(Context ctx, String where,
                                                Throwable error) {
        try {
            if (ctx == null) return;
            migrateLegacyError(ctx);
            StringWriter sw = new StringWriter();
            if (error != null) error.printStackTrace(new PrintWriter(sw));
            String detail = sw.toString().trim();
            String title = firstLine(detail);
            if (title.isEmpty()) {
                title = error == null ? "Błąd" : error.getClass().getName();
            }
            JSONObject entry = new JSONObject();
            entry.put("time", System.currentTimeMillis());
            entry.put("date", formatDate(new Date()));
            entry.put("version", appVersion(ctx));
            entry.put("where", where == null ? "Błąd" : where);
            entry.put("title", title);
            entry.put("detail", detail);
            JSONArray list = readHistory(ctx);
            list.put(entry);
            while (list.length() > MAX_ERRORS) list.remove(0);
            writeHistory(ctx, list);
        } catch (Throwable ignored) { }
    }

    static String formatDate(Date d) {
        return new SimpleDateFormat("d MMMM yyyy, HH:mm:ss",
                new Locale("pl", "PL")).format(d);
    }

    private static String firstLine(String text) {
        if (text == null) return "";
        int nl = text.indexOf('\n');
        return (nl >= 0 ? text.substring(0, nl) : text).trim();
    }

    /** Lista bledow od najstarszego do najnowszego (pusta, gdy brak). */
    static synchronized JSONArray readHistory(Context ctx) {
        try {
            File f = new File(ctx.getFilesDir(), HISTORY_FILE);
            if (!f.exists()) return new JSONArray();
            String text = new String(Files.readAllBytes(f.toPath()),
                    StandardCharsets.UTF_8).trim();
            if (text.isEmpty()) return new JSONArray();
            JSONArray list = new JSONArray(text);
            JSONArray pruned = pruneOld(list);
            if (pruned.length() != list.length()) {
                try { writeHistory(ctx, pruned); } catch (Throwable ignored) { }
            }
            return pruned;
        } catch (Throwable ignored) {
            return new JSONArray();
        }
    }

    private static void writeHistory(Context ctx, JSONArray list)
            throws Exception {
        File f = new File(ctx.getFilesDir(), HISTORY_FILE);
        try (OutputStream os = new FileOutputStream(f)) {
            os.write(list.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Usuwa wpisy starsze niz 3 miesiace. Wpisy bez znanej daty
     *  zostaja (nie da sie ustalic, ze sa stare). */
    static JSONArray pruneOld(JSONArray list) {
        Calendar cutoff = Calendar.getInstance();
        cutoff.add(Calendar.MONTH, -3);
        long limit = cutoff.getTimeInMillis();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < list.length(); i++) {
            JSONObject e = list.optJSONObject(i);
            if (e == null) continue;
            long time = e.optLong("time");
            if (time <= 0) time = parseLegacyDate(e.optString("date"));
            if (time > 0 && time < limit) continue;
            kept.put(e);
        }
        return kept;
    }

    private static long parseLegacyDate(String date) {
        try {
            if (date == null || date.trim().isEmpty()) return 0;
            Date d = new SimpleDateFormat("d MMMM yyyy, HH:mm:ss",
                    new Locale("pl", "PL")).parse(date.trim());
            return d == null ? 0 : d.getTime();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Czysci historie bledow i stary pojedynczy zapis. */
    static synchronized void clearHistory(Context ctx) {
        try {
            new File(ctx.getFilesDir(), HISTORY_FILE).delete();
            new File(ctx.getFilesDir(), LEGACY_FILE).delete();
        } catch (Throwable ignored) { }
    }

    /** Przenosi stary last-crash.txt do listy (raz; plik potem znika).
     *  Format starego zapisu:
     *  "Nawigacja 45 1.34, 1 stycznia 2027, 19:47:46\nCrash, wątek: main\n\n<stack>" */
    static synchronized void migrateLegacyError(Context ctx) {
        try {
            if (ctx == null) return;
            File legacy = new File(ctx.getFilesDir(), LEGACY_FILE);
            if (!legacy.exists()) return;
            String text = new String(Files.readAllBytes(legacy.toPath()),
                    StandardCharsets.UTF_8).trim();
            legacy.delete();
            if (text.isEmpty()) return;
            String version = "?";
            String date = "";
            String where = "Błąd";
            String detail = text;
            String[] lines = text.split("\n", -1);
            if (lines.length > 0 && lines[0].startsWith("Nawigacja 45 ")) {
                String head = lines[0].substring("Nawigacja 45 ".length());
                int comma = head.indexOf(',');
                if (comma > 0) {
                    version = head.substring(0, comma).trim();
                    date = head.substring(comma + 1).trim();
                } else {
                    version = head.trim();
                }
                if (lines.length > 1) where = lines[1].trim();
                int blank = text.indexOf("\n\n");
                if (blank >= 0) detail = text.substring(blank + 2).trim();
            }
            String title = firstLine(detail);
            if (title.isEmpty()) title = where;
            JSONObject entry = new JSONObject();
            entry.put("time", parseLegacyDate(date));
            entry.put("date", date);
            entry.put("version", version);
            entry.put("where", where);
            entry.put("title", title);
            entry.put("detail", detail);
            JSONArray list = readHistory(ctx);
            // Nie dubluj, gdyby migracja zdazyla sie juz wykonac.
            boolean duplicate = false;
            for (int i = 0; i < list.length(); i++) {
                JSONObject e = list.optJSONObject(i);
                if (e != null && detail.equals(e.optString("detail"))) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                // Stary blad jest najstarszy: na poczatek listy.
                JSONArray merged = new JSONArray();
                merged.put(entry);
                for (int i = 0; i < list.length(); i++) merged.put(list.get(i));
                while (merged.length() > MAX_ERRORS) merged.remove(0);
                writeHistory(ctx, merged);
            }
        } catch (Throwable ignored) { }
    }
}
