package pl.marecki.nawigacja45;

import android.Manifest;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Widgety ekranu glownego Nawigacji 45 w czterech rozmiarach
 * (osobne pozycje na liscie widgetow, kazdy skalowalny):
 * 4x1 pasek (ikona 45, temperatura, Nawigacja/RUHAVIK),
 * 4x2 temperatura + przyciski + cele, 4x3 i 4x4 wieksze kafelki,
 * lista ulubionych/ostatnich celow i zasieg paliwa.
 * Dane z szyfrowanych ustawien programu (SecurePrefs): temperatura
 * i zasieg paliwa zapisuje program, cele czyta z nav_places.
 * Temperatura odswiezana co 30 minut przez system (updatePeriodMillis)
 * i przy otwarciu programu; bez danych pokazuje "-°C" (kreska).
 * Klikniecie otwiera MainActivity z extra; blokada PIN-u dziala
 * normalnie, widget jej nie omija.
 */
public class NavWidgetProvider extends AppWidgetProvider {

    public NavWidgetProvider() {
    }

    static final String EXTRA_TARGET = "widget_target"; // nav | ruhavik | dest
    static final String EXTRA_DEST_NAME = "widget_dest_name";
    static final String EXTRA_DEST_LAT = "widget_dest_lat";
    static final String EXTRA_DEST_LON = "widget_dest_lon";

    static final String KEY_TEMP = "widget_temp_text";
    static final String KEY_TEMP_PLACE = "widget_temp_place";
    static final String KEY_TEMP_AT = "widget_temp_at";
    static final String KEY_FUEL_KM = "widget_fuel_range_km";

    private static final Class<?>[] PROVIDERS = {
            NavWidgetProvider4x1.class, NavWidgetProvider.class,
            NavWidgetProvider4x3.class, NavWidgetProvider4x4.class};
    private static final int[] DEST_IDS = {
            R.id.w_dest1, R.id.w_dest2, R.id.w_dest3, R.id.w_dest4};
    private static final int[] DEST_NAME_IDS = {
            R.id.w_dest1_name, R.id.w_dest2_name,
            R.id.w_dest3_name, R.id.w_dest4_name};

    // stacje IMGW (ta sama lista co pigulka temperatury w programie)
    private static final Object[][] STATIONS = {
            {"Białystok", 53.132, 23.159},
            {"Bielsko Biała", 49.812, 19.029},
            {"Chojnice", 53.695, 17.561},
            {"Częstochowa", 50.812, 19.113},
            {"Elbląg", 54.199, 19.441},
            {"Gdańsk", 54.348, 18.654},
            {"Gorzów", 52.731, 15.24},
            {"Hel", 54.624, 18.728},
            {"Jelenia Góra", 50.903, 15.734},
            {"Kalisz", 51.747, 18.08},
            {"Kasprowy Wierch", 49.232, 19.982},
            {"Katowice", 50.214, 19.006},
            {"Kętrzyn", 54.076, 21.375},
            {"Kielce", 50.854, 20.61},
            {"Kłodzko", 50.434, 16.642},
            {"Koło", 52.202, 18.636},
            {"Kołobrzeg", 54.176, 15.576},
            {"Koszalin", 54.191, 16.177},
            {"Kozienice", 51.585, 21.55},
            {"Kraków", 50.047, 19.997},
            {"Krosno", 49.689, 21.753},
            {"Legnica", 51.205, 16.175},
            {"Lesko", 49.469, 22.33},
            {"Leszno", 51.844, 16.58},
            {"Lębork", 54.539, 17.747},
            {"Lublin", 51.251, 22.57},
            {"Łeba", 54.759, 17.555},
            {"Łódź", 51.769, 19.457},
            {"Mikołajki", 53.798, 21.577},
            {"Mława", 53.112, 20.383},
            {"Nowy Sącz", 49.625, 20.691},
            {"Olsztyn", 53.777, 20.477},
            {"Opole", 50.667, 17.924},
            {"Ostrołęka", 53.084, 21.567},
            {"Piła", 53.151, 16.738},
            {"Płock", 52.535, 19.714},
            {"Poznań", 52.408, 16.934},
            {"Przemyśl", 49.784, 22.789},
            {"Racibórz", 50.092, 18.22},
            {"Resko", 53.773, 15.406},
            {"Rzeszów", 50.013, 22.016},
            {"Sandomierz", 50.679, 21.75},
            {"Słubice", 52.356, 14.566},
            {"Sulejów", 51.355, 19.889},
            {"Suwałki", 54.103, 22.932},
            {"Szczecin", 53.43, 14.593},
            {"Szczecinek", 53.708, 16.694},
            {"Śnieżka", 50.736, 15.74},
            {"Świnoujście", 53.827, 14.336},
            {"Tarnów", 50.026, 20.964},
            {"Terespol", 52.077, 23.622},
            {"Toruń", 53.015, 18.597},
            {"Ustka", 54.581, 16.861},
            {"Warszawa", 52.232, 21.007},
            {"Wieluń", 51.22, 18.57},
            {"Włodawa", 51.541, 23.529},
            {"Wrocław", 51.126, 16.978},
            {"Zakopane", 49.276, 19.969},
            {"Zamość", 50.721, 23.26},
            {"Zielona Góra", 51.928, 15.549},
            {"Siedlce", 52.167, 22.283}};

    private int kind() {
        if (this instanceof NavWidgetProvider4x1) return 1;
        if (this instanceof NavWidgetProvider4x3) return 3;
        if (this instanceof NavWidgetProvider4x4) return 4;
        return 2;
    }

    private static int kindOf(Class<?> cls) {
        if (cls == NavWidgetProvider4x1.class) return 1;
        if (cls == NavWidgetProvider4x3.class) return 3;
        if (cls == NavWidgetProvider4x4.class) return 4;
        return 2;
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id, kind());
        maybeRefreshTemp(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context,
            AppWidgetManager manager, int id, Bundle options) {
        updateOne(context, manager, id, kind());
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            for (Class<?> cls : PROVIDERS) {
                int[] ids = manager.getAppWidgetIds(
                        new ComponentName(context, cls));
                for (int id : ids) updateOne(context, manager, id, kindOf(cls));
            }
        } catch (Exception ignored) { }
    }

    private static int layoutFor(int kind) {
        switch (kind) {
            case 1: return R.layout.widget_nav_4x1;
            case 3: return R.layout.widget_nav_4x3;
            case 4: return R.layout.widget_nav_4x4;
            default: return R.layout.widget_nav_4x2;
        }
    }

    private static int destSlots(int kind) {
        return kind == 1 ? 0 : kind == 2 ? 2 : kind == 3 ? 3 : 4;
    }

    // ---- style widgetow: zawsze takie jak skorka aplikacji (set_app_skin) ----
    // 0 obecny, 1 Glassmorphic, 2 Luxury Gold, 4 Minimal Dark,
    // 7 Ciemne szklo, 8-17 szklane 1-10 z grafiki Mareckiego.
    // Indeksy 3, 5 i 6 po usunietych stylach zostaja
    // puste (zasoby obecnego), zapisany wybor przelacza sie na obecny.
    // Ten sam styl dla 4x1, 4x2, 4x3 i 4x4.
    static final String KEY_STYLE = "set_app_skin";
    static final int[] STYLE_BG = {
            R.drawable.widget_bg, R.drawable.widget_bg_glass,
            R.drawable.widget_bg_luxury, R.drawable.widget_bg,
            R.drawable.widget_bg_minimal, R.drawable.widget_bg,
            R.drawable.widget_bg, R.drawable.widget_bg_darkglass,
            R.drawable.widget_bg_glass1, R.drawable.widget_bg_glass2, R.drawable.widget_bg_glass3, R.drawable.widget_bg_glass4, R.drawable.widget_bg_glass5, R.drawable.widget_bg_glass6, R.drawable.widget_bg_glass7, R.drawable.widget_bg_glass8, R.drawable.widget_bg_glass9, R.drawable.widget_bg_glass10};
    static final int[] STYLE_TILE = {
            R.drawable.widget_tile_sel, R.drawable.widget_tile_glass_sel,
            R.drawable.widget_tile_luxury_sel, R.drawable.widget_tile_sel,
            R.drawable.widget_tile_minimal_sel, R.drawable.widget_tile_sel,
            R.drawable.widget_tile_sel, R.drawable.widget_tile_darkglass_sel,
            R.drawable.widget_tile_glass1_sel, R.drawable.widget_tile_glass2_sel, R.drawable.widget_tile_glass3_sel, R.drawable.widget_tile_glass4_sel, R.drawable.widget_tile_glass5_sel, R.drawable.widget_tile_glass6_sel, R.drawable.widget_tile_glass7_sel, R.drawable.widget_tile_glass8_sel, R.drawable.widget_tile_glass9_sel, R.drawable.widget_tile_glass10_sel};
    // przycisk RUHAVIK (w ciemnym szkle ciemniejszy)
    static final int[] STYLE_TILE2 = {
            R.drawable.widget_tile_sel, R.drawable.widget_tile_glass_sel,
            R.drawable.widget_tile_luxury_sel, R.drawable.widget_tile_sel,
            R.drawable.widget_tile_minimal_sel, R.drawable.widget_tile_sel,
            R.drawable.widget_tile_sel, R.drawable.widget_tile2_darkglass_sel,
            R.drawable.widget_tile_glass1_sel, R.drawable.widget_tile_glass2_sel, R.drawable.widget_tile_glass3_sel, R.drawable.widget_tile_glass4_sel, R.drawable.widget_tile_glass5_sel, R.drawable.widget_tile_glass6_sel, R.drawable.widget_tile_glass7_sel, R.drawable.widget_tile_glass8_sel, R.drawable.widget_tile_glass9_sel, R.drawable.widget_tile_glass10_sel};
    static final int[] STYLE_DEST = {
            R.drawable.widget_dest_sel, R.drawable.widget_dest_glass_sel,
            R.drawable.widget_dest_luxury_sel, R.drawable.widget_dest_sel,
            R.drawable.widget_dest_minimal_sel, R.drawable.widget_dest_sel,
            R.drawable.widget_dest_sel, R.drawable.widget_dest_darkglass_sel,
            R.drawable.widget_dest_glass1_sel, R.drawable.widget_dest_glass2_sel, R.drawable.widget_dest_glass3_sel, R.drawable.widget_dest_glass4_sel, R.drawable.widget_dest_glass5_sel, R.drawable.widget_dest_glass6_sel, R.drawable.widget_dest_glass7_sel, R.drawable.widget_dest_glass8_sel, R.drawable.widget_dest_glass9_sel, R.drawable.widget_dest_glass10_sel};
    static final int[] STYLE_BADGE = {
            R.drawable.ic_launcher_foreground, R.drawable.widget_badge_glass,
            R.drawable.widget_badge_luxury, R.drawable.ic_launcher_foreground,
            R.drawable.widget_badge_minimal, R.drawable.ic_launcher_foreground,
            R.drawable.ic_launcher_foreground, R.drawable.widget_badge_darkglass,
            R.drawable.widget_badge_glass1, R.drawable.widget_badge_glass2, R.drawable.widget_badge_glass3, R.drawable.widget_badge_glass4, R.drawable.widget_badge_glass5, R.drawable.widget_badge_glass6, R.drawable.widget_badge_glass7, R.drawable.widget_badge_glass8, R.drawable.widget_badge_glass9, R.drawable.widget_badge_glass10};
    // kolory tekstu: temperatura, przyciski, cele, tytul, przygaszony
    static final int[][] STYLE_TEXT = {
            {0xFFF0EBDB, 0xFFF0EBDB, 0xFFF0EBDB, 0xFFE8A33D, 0xFFA8A794},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFE9B8, 0xFFEDE6D6},
            {0xFFE8C97A, 0xFFF0D48A, 0xFFE8C97A, 0xFFE8C97A, 0xFFB89B5E},
            {0xFFF0EBDB, 0xFFF0EBDB, 0xFFF0EBDB, 0xFFE8A33D, 0xFFA8A794},
            {0xFFFFFFFF, 0xFFF5E9D0, 0xFFF5E9D0, 0xFFE8A33D, 0xFFB8A888},
            {0xFFF0EBDB, 0xFFF0EBDB, 0xFFF0EBDB, 0xFFE8A33D, 0xFFA8A794},
            {0xFFF0EBDB, 0xFFF0EBDB, 0xFFF0EBDB, 0xFFE8A33D, 0xFFA8A794},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFBEC3CD},
            {0xFF171B1F, 0xFF171B1F, 0xFF171B1F, 0xFF2B343B, 0xFF59636C},
            {0xFF20231F, 0xFF20231F, 0xFF20231F, 0xFF3A3F3A, 0xFF62665E},
            {0xFF14242E, 0xFF14242E, 0xFF14242E, 0xFF24506B, 0xFF4D6574},
            {0xFF1C1F22, 0xFF1C1F22, 0xFF1C1F22, 0xFF33383D, 0xFF5B6167},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFE2E3E4},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFD7D8D9},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF2F3F5, 0xFFC9CED6},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFEEF0F2, 0xFFBCC2CA},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFB9BFC7},
            {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF5F6F7, 0xFFAEB4BA}};

    // warianty tla co 10% przezroczystosci (suwak widgetow):
    // RemoteViews nie umie zmieniac alfy tla w locie, wiec tlo,
    // przyciski i cele maja gotowe drawable z przeskalowana alfa
    // gradientu (ramka zostaje, tekst zawsze kryjacy).
    static final int[][] STYLE_BG_T = {
            {R.drawable.widget_bg_t10, R.drawable.widget_bg_t20, R.drawable.widget_bg_t30, R.drawable.widget_bg_t40, R.drawable.widget_bg_t50, R.drawable.widget_bg_t60, R.drawable.widget_bg_t70, R.drawable.widget_bg_t80},
            {R.drawable.widget_bg_glass_t10, R.drawable.widget_bg_glass_t20, R.drawable.widget_bg_glass_t30, R.drawable.widget_bg_glass_t40, R.drawable.widget_bg_glass_t50, R.drawable.widget_bg_glass_t60, R.drawable.widget_bg_glass_t70, R.drawable.widget_bg_glass_t80},
            {R.drawable.widget_bg_luxury_t10, R.drawable.widget_bg_luxury_t20, R.drawable.widget_bg_luxury_t30, R.drawable.widget_bg_luxury_t40, R.drawable.widget_bg_luxury_t50, R.drawable.widget_bg_luxury_t60, R.drawable.widget_bg_luxury_t70, R.drawable.widget_bg_luxury_t80},
            {R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg},
            {R.drawable.widget_bg_minimal_t10, R.drawable.widget_bg_minimal_t20, R.drawable.widget_bg_minimal_t30, R.drawable.widget_bg_minimal_t40, R.drawable.widget_bg_minimal_t50, R.drawable.widget_bg_minimal_t60, R.drawable.widget_bg_minimal_t70, R.drawable.widget_bg_minimal_t80},
            {R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg},
            {R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg, R.drawable.widget_bg},
            {R.drawable.widget_bg_darkglass_t10, R.drawable.widget_bg_darkglass_t20, R.drawable.widget_bg_darkglass_t30, R.drawable.widget_bg_darkglass_t40, R.drawable.widget_bg_darkglass_t50, R.drawable.widget_bg_darkglass_t60, R.drawable.widget_bg_darkglass_t70, R.drawable.widget_bg_darkglass_t80},
            {R.drawable.widget_bg_glass1_t10, R.drawable.widget_bg_glass1_t20, R.drawable.widget_bg_glass1_t30, R.drawable.widget_bg_glass1_t40, R.drawable.widget_bg_glass1_t50, R.drawable.widget_bg_glass1_t60, R.drawable.widget_bg_glass1_t70, R.drawable.widget_bg_glass1_t80},
            {R.drawable.widget_bg_glass2_t10, R.drawable.widget_bg_glass2_t20, R.drawable.widget_bg_glass2_t30, R.drawable.widget_bg_glass2_t40, R.drawable.widget_bg_glass2_t50, R.drawable.widget_bg_glass2_t60, R.drawable.widget_bg_glass2_t70, R.drawable.widget_bg_glass2_t80},
            {R.drawable.widget_bg_glass3_t10, R.drawable.widget_bg_glass3_t20, R.drawable.widget_bg_glass3_t30, R.drawable.widget_bg_glass3_t40, R.drawable.widget_bg_glass3_t50, R.drawable.widget_bg_glass3_t60, R.drawable.widget_bg_glass3_t70, R.drawable.widget_bg_glass3_t80},
            {R.drawable.widget_bg_glass4_t10, R.drawable.widget_bg_glass4_t20, R.drawable.widget_bg_glass4_t30, R.drawable.widget_bg_glass4_t40, R.drawable.widget_bg_glass4_t50, R.drawable.widget_bg_glass4_t60, R.drawable.widget_bg_glass4_t70, R.drawable.widget_bg_glass4_t80},
            {R.drawable.widget_bg_glass5_t10, R.drawable.widget_bg_glass5_t20, R.drawable.widget_bg_glass5_t30, R.drawable.widget_bg_glass5_t40, R.drawable.widget_bg_glass5_t50, R.drawable.widget_bg_glass5_t60, R.drawable.widget_bg_glass5_t70, R.drawable.widget_bg_glass5_t80},
            {R.drawable.widget_bg_glass6_t10, R.drawable.widget_bg_glass6_t20, R.drawable.widget_bg_glass6_t30, R.drawable.widget_bg_glass6_t40, R.drawable.widget_bg_glass6_t50, R.drawable.widget_bg_glass6_t60, R.drawable.widget_bg_glass6_t70, R.drawable.widget_bg_glass6_t80},
            {R.drawable.widget_bg_glass7_t10, R.drawable.widget_bg_glass7_t20, R.drawable.widget_bg_glass7_t30, R.drawable.widget_bg_glass7_t40, R.drawable.widget_bg_glass7_t50, R.drawable.widget_bg_glass7_t60, R.drawable.widget_bg_glass7_t70, R.drawable.widget_bg_glass7_t80},
            {R.drawable.widget_bg_glass8_t10, R.drawable.widget_bg_glass8_t20, R.drawable.widget_bg_glass8_t30, R.drawable.widget_bg_glass8_t40, R.drawable.widget_bg_glass8_t50, R.drawable.widget_bg_glass8_t60, R.drawable.widget_bg_glass8_t70, R.drawable.widget_bg_glass8_t80},
            {R.drawable.widget_bg_glass9_t10, R.drawable.widget_bg_glass9_t20, R.drawable.widget_bg_glass9_t30, R.drawable.widget_bg_glass9_t40, R.drawable.widget_bg_glass9_t50, R.drawable.widget_bg_glass9_t60, R.drawable.widget_bg_glass9_t70, R.drawable.widget_bg_glass9_t80},
            {R.drawable.widget_bg_glass10_t10, R.drawable.widget_bg_glass10_t20, R.drawable.widget_bg_glass10_t30, R.drawable.widget_bg_glass10_t40, R.drawable.widget_bg_glass10_t50, R.drawable.widget_bg_glass10_t60, R.drawable.widget_bg_glass10_t70, R.drawable.widget_bg_glass10_t80}};
    static final int[][] STYLE_TILE_T = {
            {R.drawable.widget_tile_t10_sel, R.drawable.widget_tile_t20_sel, R.drawable.widget_tile_t30_sel, R.drawable.widget_tile_t40_sel, R.drawable.widget_tile_t50_sel, R.drawable.widget_tile_t60_sel, R.drawable.widget_tile_t70_sel, R.drawable.widget_tile_t80_sel},
            {R.drawable.widget_tile_glass_t10_sel, R.drawable.widget_tile_glass_t20_sel, R.drawable.widget_tile_glass_t30_sel, R.drawable.widget_tile_glass_t40_sel, R.drawable.widget_tile_glass_t50_sel, R.drawable.widget_tile_glass_t60_sel, R.drawable.widget_tile_glass_t70_sel, R.drawable.widget_tile_glass_t80_sel},
            {R.drawable.widget_tile_luxury_t10_sel, R.drawable.widget_tile_luxury_t20_sel, R.drawable.widget_tile_luxury_t30_sel, R.drawable.widget_tile_luxury_t40_sel, R.drawable.widget_tile_luxury_t50_sel, R.drawable.widget_tile_luxury_t60_sel, R.drawable.widget_tile_luxury_t70_sel, R.drawable.widget_tile_luxury_t80_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile_minimal_t10_sel, R.drawable.widget_tile_minimal_t20_sel, R.drawable.widget_tile_minimal_t30_sel, R.drawable.widget_tile_minimal_t40_sel, R.drawable.widget_tile_minimal_t50_sel, R.drawable.widget_tile_minimal_t60_sel, R.drawable.widget_tile_minimal_t70_sel, R.drawable.widget_tile_minimal_t80_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile_darkglass_t10_sel, R.drawable.widget_tile_darkglass_t20_sel, R.drawable.widget_tile_darkglass_t30_sel, R.drawable.widget_tile_darkglass_t40_sel, R.drawable.widget_tile_darkglass_t50_sel, R.drawable.widget_tile_darkglass_t60_sel, R.drawable.widget_tile_darkglass_t70_sel, R.drawable.widget_tile_darkglass_t80_sel},
            {R.drawable.widget_tile_glass1_t10_sel, R.drawable.widget_tile_glass1_t20_sel, R.drawable.widget_tile_glass1_t30_sel, R.drawable.widget_tile_glass1_t40_sel, R.drawable.widget_tile_glass1_t50_sel, R.drawable.widget_tile_glass1_t60_sel, R.drawable.widget_tile_glass1_t70_sel, R.drawable.widget_tile_glass1_t80_sel},
            {R.drawable.widget_tile_glass2_t10_sel, R.drawable.widget_tile_glass2_t20_sel, R.drawable.widget_tile_glass2_t30_sel, R.drawable.widget_tile_glass2_t40_sel, R.drawable.widget_tile_glass2_t50_sel, R.drawable.widget_tile_glass2_t60_sel, R.drawable.widget_tile_glass2_t70_sel, R.drawable.widget_tile_glass2_t80_sel},
            {R.drawable.widget_tile_glass3_t10_sel, R.drawable.widget_tile_glass3_t20_sel, R.drawable.widget_tile_glass3_t30_sel, R.drawable.widget_tile_glass3_t40_sel, R.drawable.widget_tile_glass3_t50_sel, R.drawable.widget_tile_glass3_t60_sel, R.drawable.widget_tile_glass3_t70_sel, R.drawable.widget_tile_glass3_t80_sel},
            {R.drawable.widget_tile_glass4_t10_sel, R.drawable.widget_tile_glass4_t20_sel, R.drawable.widget_tile_glass4_t30_sel, R.drawable.widget_tile_glass4_t40_sel, R.drawable.widget_tile_glass4_t50_sel, R.drawable.widget_tile_glass4_t60_sel, R.drawable.widget_tile_glass4_t70_sel, R.drawable.widget_tile_glass4_t80_sel},
            {R.drawable.widget_tile_glass5_t10_sel, R.drawable.widget_tile_glass5_t20_sel, R.drawable.widget_tile_glass5_t30_sel, R.drawable.widget_tile_glass5_t40_sel, R.drawable.widget_tile_glass5_t50_sel, R.drawable.widget_tile_glass5_t60_sel, R.drawable.widget_tile_glass5_t70_sel, R.drawable.widget_tile_glass5_t80_sel},
            {R.drawable.widget_tile_glass6_t10_sel, R.drawable.widget_tile_glass6_t20_sel, R.drawable.widget_tile_glass6_t30_sel, R.drawable.widget_tile_glass6_t40_sel, R.drawable.widget_tile_glass6_t50_sel, R.drawable.widget_tile_glass6_t60_sel, R.drawable.widget_tile_glass6_t70_sel, R.drawable.widget_tile_glass6_t80_sel},
            {R.drawable.widget_tile_glass7_t10_sel, R.drawable.widget_tile_glass7_t20_sel, R.drawable.widget_tile_glass7_t30_sel, R.drawable.widget_tile_glass7_t40_sel, R.drawable.widget_tile_glass7_t50_sel, R.drawable.widget_tile_glass7_t60_sel, R.drawable.widget_tile_glass7_t70_sel, R.drawable.widget_tile_glass7_t80_sel},
            {R.drawable.widget_tile_glass8_t10_sel, R.drawable.widget_tile_glass8_t20_sel, R.drawable.widget_tile_glass8_t30_sel, R.drawable.widget_tile_glass8_t40_sel, R.drawable.widget_tile_glass8_t50_sel, R.drawable.widget_tile_glass8_t60_sel, R.drawable.widget_tile_glass8_t70_sel, R.drawable.widget_tile_glass8_t80_sel},
            {R.drawable.widget_tile_glass9_t10_sel, R.drawable.widget_tile_glass9_t20_sel, R.drawable.widget_tile_glass9_t30_sel, R.drawable.widget_tile_glass9_t40_sel, R.drawable.widget_tile_glass9_t50_sel, R.drawable.widget_tile_glass9_t60_sel, R.drawable.widget_tile_glass9_t70_sel, R.drawable.widget_tile_glass9_t80_sel},
            {R.drawable.widget_tile_glass10_t10_sel, R.drawable.widget_tile_glass10_t20_sel, R.drawable.widget_tile_glass10_t30_sel, R.drawable.widget_tile_glass10_t40_sel, R.drawable.widget_tile_glass10_t50_sel, R.drawable.widget_tile_glass10_t60_sel, R.drawable.widget_tile_glass10_t70_sel, R.drawable.widget_tile_glass10_t80_sel}};
    static final int[][] STYLE_TILE2_T = {
            {R.drawable.widget_tile_t10_sel, R.drawable.widget_tile_t20_sel, R.drawable.widget_tile_t30_sel, R.drawable.widget_tile_t40_sel, R.drawable.widget_tile_t50_sel, R.drawable.widget_tile_t60_sel, R.drawable.widget_tile_t70_sel, R.drawable.widget_tile_t80_sel},
            {R.drawable.widget_tile_glass_t10_sel, R.drawable.widget_tile_glass_t20_sel, R.drawable.widget_tile_glass_t30_sel, R.drawable.widget_tile_glass_t40_sel, R.drawable.widget_tile_glass_t50_sel, R.drawable.widget_tile_glass_t60_sel, R.drawable.widget_tile_glass_t70_sel, R.drawable.widget_tile_glass_t80_sel},
            {R.drawable.widget_tile_luxury_t10_sel, R.drawable.widget_tile_luxury_t20_sel, R.drawable.widget_tile_luxury_t30_sel, R.drawable.widget_tile_luxury_t40_sel, R.drawable.widget_tile_luxury_t50_sel, R.drawable.widget_tile_luxury_t60_sel, R.drawable.widget_tile_luxury_t70_sel, R.drawable.widget_tile_luxury_t80_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile_minimal_t10_sel, R.drawable.widget_tile_minimal_t20_sel, R.drawable.widget_tile_minimal_t30_sel, R.drawable.widget_tile_minimal_t40_sel, R.drawable.widget_tile_minimal_t50_sel, R.drawable.widget_tile_minimal_t60_sel, R.drawable.widget_tile_minimal_t70_sel, R.drawable.widget_tile_minimal_t80_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel, R.drawable.widget_tile_sel},
            {R.drawable.widget_tile2_darkglass_t10_sel, R.drawable.widget_tile2_darkglass_t20_sel, R.drawable.widget_tile2_darkglass_t30_sel, R.drawable.widget_tile2_darkglass_t40_sel, R.drawable.widget_tile2_darkglass_t50_sel, R.drawable.widget_tile2_darkglass_t60_sel, R.drawable.widget_tile2_darkglass_t70_sel, R.drawable.widget_tile2_darkglass_t80_sel},
            {R.drawable.widget_tile_glass1_t10_sel, R.drawable.widget_tile_glass1_t20_sel, R.drawable.widget_tile_glass1_t30_sel, R.drawable.widget_tile_glass1_t40_sel, R.drawable.widget_tile_glass1_t50_sel, R.drawable.widget_tile_glass1_t60_sel, R.drawable.widget_tile_glass1_t70_sel, R.drawable.widget_tile_glass1_t80_sel},
            {R.drawable.widget_tile_glass2_t10_sel, R.drawable.widget_tile_glass2_t20_sel, R.drawable.widget_tile_glass2_t30_sel, R.drawable.widget_tile_glass2_t40_sel, R.drawable.widget_tile_glass2_t50_sel, R.drawable.widget_tile_glass2_t60_sel, R.drawable.widget_tile_glass2_t70_sel, R.drawable.widget_tile_glass2_t80_sel},
            {R.drawable.widget_tile_glass3_t10_sel, R.drawable.widget_tile_glass3_t20_sel, R.drawable.widget_tile_glass3_t30_sel, R.drawable.widget_tile_glass3_t40_sel, R.drawable.widget_tile_glass3_t50_sel, R.drawable.widget_tile_glass3_t60_sel, R.drawable.widget_tile_glass3_t70_sel, R.drawable.widget_tile_glass3_t80_sel},
            {R.drawable.widget_tile_glass4_t10_sel, R.drawable.widget_tile_glass4_t20_sel, R.drawable.widget_tile_glass4_t30_sel, R.drawable.widget_tile_glass4_t40_sel, R.drawable.widget_tile_glass4_t50_sel, R.drawable.widget_tile_glass4_t60_sel, R.drawable.widget_tile_glass4_t70_sel, R.drawable.widget_tile_glass4_t80_sel},
            {R.drawable.widget_tile_glass5_t10_sel, R.drawable.widget_tile_glass5_t20_sel, R.drawable.widget_tile_glass5_t30_sel, R.drawable.widget_tile_glass5_t40_sel, R.drawable.widget_tile_glass5_t50_sel, R.drawable.widget_tile_glass5_t60_sel, R.drawable.widget_tile_glass5_t70_sel, R.drawable.widget_tile_glass5_t80_sel},
            {R.drawable.widget_tile_glass6_t10_sel, R.drawable.widget_tile_glass6_t20_sel, R.drawable.widget_tile_glass6_t30_sel, R.drawable.widget_tile_glass6_t40_sel, R.drawable.widget_tile_glass6_t50_sel, R.drawable.widget_tile_glass6_t60_sel, R.drawable.widget_tile_glass6_t70_sel, R.drawable.widget_tile_glass6_t80_sel},
            {R.drawable.widget_tile_glass7_t10_sel, R.drawable.widget_tile_glass7_t20_sel, R.drawable.widget_tile_glass7_t30_sel, R.drawable.widget_tile_glass7_t40_sel, R.drawable.widget_tile_glass7_t50_sel, R.drawable.widget_tile_glass7_t60_sel, R.drawable.widget_tile_glass7_t70_sel, R.drawable.widget_tile_glass7_t80_sel},
            {R.drawable.widget_tile_glass8_t10_sel, R.drawable.widget_tile_glass8_t20_sel, R.drawable.widget_tile_glass8_t30_sel, R.drawable.widget_tile_glass8_t40_sel, R.drawable.widget_tile_glass8_t50_sel, R.drawable.widget_tile_glass8_t60_sel, R.drawable.widget_tile_glass8_t70_sel, R.drawable.widget_tile_glass8_t80_sel},
            {R.drawable.widget_tile_glass9_t10_sel, R.drawable.widget_tile_glass9_t20_sel, R.drawable.widget_tile_glass9_t30_sel, R.drawable.widget_tile_glass9_t40_sel, R.drawable.widget_tile_glass9_t50_sel, R.drawable.widget_tile_glass9_t60_sel, R.drawable.widget_tile_glass9_t70_sel, R.drawable.widget_tile_glass9_t80_sel},
            {R.drawable.widget_tile_glass10_t10_sel, R.drawable.widget_tile_glass10_t20_sel, R.drawable.widget_tile_glass10_t30_sel, R.drawable.widget_tile_glass10_t40_sel, R.drawable.widget_tile_glass10_t50_sel, R.drawable.widget_tile_glass10_t60_sel, R.drawable.widget_tile_glass10_t70_sel, R.drawable.widget_tile_glass10_t80_sel}};
    static final int[][] STYLE_DEST_T = {
            {R.drawable.widget_dest_t10_sel, R.drawable.widget_dest_t20_sel, R.drawable.widget_dest_t30_sel, R.drawable.widget_dest_t40_sel, R.drawable.widget_dest_t50_sel, R.drawable.widget_dest_t60_sel, R.drawable.widget_dest_t70_sel, R.drawable.widget_dest_t80_sel},
            {R.drawable.widget_dest_glass_t10_sel, R.drawable.widget_dest_glass_t20_sel, R.drawable.widget_dest_glass_t30_sel, R.drawable.widget_dest_glass_t40_sel, R.drawable.widget_dest_glass_t50_sel, R.drawable.widget_dest_glass_t60_sel, R.drawable.widget_dest_glass_t70_sel, R.drawable.widget_dest_glass_t80_sel},
            {R.drawable.widget_dest_luxury_t10_sel, R.drawable.widget_dest_luxury_t20_sel, R.drawable.widget_dest_luxury_t30_sel, R.drawable.widget_dest_luxury_t40_sel, R.drawable.widget_dest_luxury_t50_sel, R.drawable.widget_dest_luxury_t60_sel, R.drawable.widget_dest_luxury_t70_sel, R.drawable.widget_dest_luxury_t80_sel},
            {R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel},
            {R.drawable.widget_dest_minimal_t10_sel, R.drawable.widget_dest_minimal_t20_sel, R.drawable.widget_dest_minimal_t30_sel, R.drawable.widget_dest_minimal_t40_sel, R.drawable.widget_dest_minimal_t50_sel, R.drawable.widget_dest_minimal_t60_sel, R.drawable.widget_dest_minimal_t70_sel, R.drawable.widget_dest_minimal_t80_sel},
            {R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel},
            {R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel, R.drawable.widget_dest_sel},
            {R.drawable.widget_dest_darkglass_t10_sel, R.drawable.widget_dest_darkglass_t20_sel, R.drawable.widget_dest_darkglass_t30_sel, R.drawable.widget_dest_darkglass_t40_sel, R.drawable.widget_dest_darkglass_t50_sel, R.drawable.widget_dest_darkglass_t60_sel, R.drawable.widget_dest_darkglass_t70_sel, R.drawable.widget_dest_darkglass_t80_sel},
            {R.drawable.widget_dest_glass1_t10_sel, R.drawable.widget_dest_glass1_t20_sel, R.drawable.widget_dest_glass1_t30_sel, R.drawable.widget_dest_glass1_t40_sel, R.drawable.widget_dest_glass1_t50_sel, R.drawable.widget_dest_glass1_t60_sel, R.drawable.widget_dest_glass1_t70_sel, R.drawable.widget_dest_glass1_t80_sel},
            {R.drawable.widget_dest_glass2_t10_sel, R.drawable.widget_dest_glass2_t20_sel, R.drawable.widget_dest_glass2_t30_sel, R.drawable.widget_dest_glass2_t40_sel, R.drawable.widget_dest_glass2_t50_sel, R.drawable.widget_dest_glass2_t60_sel, R.drawable.widget_dest_glass2_t70_sel, R.drawable.widget_dest_glass2_t80_sel},
            {R.drawable.widget_dest_glass3_t10_sel, R.drawable.widget_dest_glass3_t20_sel, R.drawable.widget_dest_glass3_t30_sel, R.drawable.widget_dest_glass3_t40_sel, R.drawable.widget_dest_glass3_t50_sel, R.drawable.widget_dest_glass3_t60_sel, R.drawable.widget_dest_glass3_t70_sel, R.drawable.widget_dest_glass3_t80_sel},
            {R.drawable.widget_dest_glass4_t10_sel, R.drawable.widget_dest_glass4_t20_sel, R.drawable.widget_dest_glass4_t30_sel, R.drawable.widget_dest_glass4_t40_sel, R.drawable.widget_dest_glass4_t50_sel, R.drawable.widget_dest_glass4_t60_sel, R.drawable.widget_dest_glass4_t70_sel, R.drawable.widget_dest_glass4_t80_sel},
            {R.drawable.widget_dest_glass5_t10_sel, R.drawable.widget_dest_glass5_t20_sel, R.drawable.widget_dest_glass5_t30_sel, R.drawable.widget_dest_glass5_t40_sel, R.drawable.widget_dest_glass5_t50_sel, R.drawable.widget_dest_glass5_t60_sel, R.drawable.widget_dest_glass5_t70_sel, R.drawable.widget_dest_glass5_t80_sel},
            {R.drawable.widget_dest_glass6_t10_sel, R.drawable.widget_dest_glass6_t20_sel, R.drawable.widget_dest_glass6_t30_sel, R.drawable.widget_dest_glass6_t40_sel, R.drawable.widget_dest_glass6_t50_sel, R.drawable.widget_dest_glass6_t60_sel, R.drawable.widget_dest_glass6_t70_sel, R.drawable.widget_dest_glass6_t80_sel},
            {R.drawable.widget_dest_glass7_t10_sel, R.drawable.widget_dest_glass7_t20_sel, R.drawable.widget_dest_glass7_t30_sel, R.drawable.widget_dest_glass7_t40_sel, R.drawable.widget_dest_glass7_t50_sel, R.drawable.widget_dest_glass7_t60_sel, R.drawable.widget_dest_glass7_t70_sel, R.drawable.widget_dest_glass7_t80_sel},
            {R.drawable.widget_dest_glass8_t10_sel, R.drawable.widget_dest_glass8_t20_sel, R.drawable.widget_dest_glass8_t30_sel, R.drawable.widget_dest_glass8_t40_sel, R.drawable.widget_dest_glass8_t50_sel, R.drawable.widget_dest_glass8_t60_sel, R.drawable.widget_dest_glass8_t70_sel, R.drawable.widget_dest_glass8_t80_sel},
            {R.drawable.widget_dest_glass9_t10_sel, R.drawable.widget_dest_glass9_t20_sel, R.drawable.widget_dest_glass9_t30_sel, R.drawable.widget_dest_glass9_t40_sel, R.drawable.widget_dest_glass9_t50_sel, R.drawable.widget_dest_glass9_t60_sel, R.drawable.widget_dest_glass9_t70_sel, R.drawable.widget_dest_glass9_t80_sel},
            {R.drawable.widget_dest_glass10_t10_sel, R.drawable.widget_dest_glass10_t20_sel, R.drawable.widget_dest_glass10_t30_sel, R.drawable.widget_dest_glass10_t40_sel, R.drawable.widget_dest_glass10_t50_sel, R.drawable.widget_dest_glass10_t60_sel, R.drawable.widget_dest_glass10_t70_sel, R.drawable.widget_dest_glass10_t80_sel}};

    private static int styleIndex(SharedPreferences p) {
        try {
            int i = Integer.parseInt(p.getString(KEY_STYLE, "0"));
            // stary osobny wybor stylu widgetu juz nie obowiazuje
            if (p.contains("set_widget_style"))
                p.edit().remove("set_widget_style").apply();
            if (i == 0 || i == 1 || i == 2 || i == 4 || (i >= 7 && i <= 17)) return i;
            // zapisany wybor usunietej skorki: przelacz na obecna
            p.edit().putString(KEY_STYLE, "0").apply();
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    static int transparency(SharedPreferences p) {
        try {
            int t = Integer.parseInt(
                    p.getString("set_widget_transparency", "0"));
            t = Math.max(0, Math.min(80, t));
            return (t / 10) * 10;
        } catch (Exception e) { return 0; }
    }

    private static void applyStyle(RemoteViews v, SharedPreferences p, int kind) {
        int s = styleIndex(p);
        int t = transparency(p) / 10; // 0 = bez przezroczystosci
        v.setInt(R.id.w_root, "setBackgroundResource",
                t == 0 ? STYLE_BG[s] : STYLE_BG_T[s][t - 1]);
        v.setInt(R.id.w_nav, "setBackgroundResource",
                t == 0 ? STYLE_TILE[s] : STYLE_TILE_T[s][t - 1]);
        v.setInt(R.id.w_ruhavik, "setBackgroundResource",
                t == 0 ? STYLE_TILE2[s] : STYLE_TILE2_T[s][t - 1]);
        v.setImageViewResource(R.id.w_icon, STYLE_BADGE[s]);
        int[] c = STYLE_TEXT[s];
        v.setTextColor(R.id.w_temp, c[0]);
        v.setTextColor(R.id.w_nav, c[1]);
        v.setTextColor(R.id.w_ruhavik, c[1]);
        if (kind >= 2) {
            v.setTextColor(R.id.w_title, c[3]);
            v.setTextColor(R.id.w_station, c[4]);
        }
        if (kind >= 3) v.setTextColor(R.id.w_fuel, c[4]);
        for (int i = 0; i < destSlots(kind); i++) {
            v.setInt(DEST_IDS[i], "setBackgroundResource",
                    t == 0 ? STYLE_DEST[s] : STYLE_DEST_T[s][t - 1]);
            v.setTextColor(DEST_NAME_IDS[i], c[2]);
        }
    }

    private static void updateOne(Context context,
            AppWidgetManager manager, int widgetId, int kind) {
        RemoteViews v = new RemoteViews(context.getPackageName(), layoutFor(kind));
        SharedPreferences p = SecurePrefs.get(context);
        applyStyle(v, p, kind);
        String temp = p.getString(KEY_TEMP, null);
        v.setTextViewText(R.id.w_temp,
                temp == null || temp.isEmpty() ? "—°C" : temp);
        if (kind >= 2) {
            String place = p.getString(KEY_TEMP_PLACE, "");
            v.setTextViewText(R.id.w_station,
                    place == null || place.isEmpty()
                            ? "Nawigacja 45" : place);
        }
        if (kind >= 3) {
            float km = p.getFloat(KEY_FUEL_KM, -1f);
            v.setTextViewText(R.id.w_fuel, km >= 0
                    ? "⛽ Zasięg paliwa ok. " + Math.round(km) + " km"
                    : "⛽ Zasięg paliwa: brak danych");
        }
        v.setOnClickPendingIntent(R.id.w_nav, openIntent(context, "nav", null, 10));
        v.setOnClickPendingIntent(R.id.w_ruhavik,
                openIntent(context, "ruhavik", null, 11));
        v.setOnClickPendingIntent(R.id.w_root, openIntent(context, "nav", null, 12));

        List<String[]> dests = readDests(p);
        int slots = destSlots(kind);
        for (int i = 0; i < slots; i++) {
            if (i < dests.size()) {
                String[] d = dests.get(i);
                v.setViewVisibility(DEST_IDS[i], View.VISIBLE);
                v.setTextViewText(DEST_NAME_IDS[i],
                        ("fav".equals(d[3]) ? "★ " : "◷ ") + shortName(d[0]));
                v.setOnClickPendingIntent(DEST_IDS[i],
                        openIntent(context, "dest", d, 20 + i));
            } else if (i == 0) {
                v.setViewVisibility(DEST_IDS[i], View.VISIBLE);
                v.setTextViewText(DEST_NAME_IDS[i],
                        "Brak ulubionych i ostatnich celów");
                v.setOnClickPendingIntent(DEST_IDS[i],
                        openIntent(context, "nav", null, 20));
            } else {
                v.setViewVisibility(DEST_IDS[i], View.GONE);
            }
        }
        manager.updateAppWidget(widgetId, v);
    }

    private static String shortName(String name) {
        if (name == null) return "Cel";
        String s = name.split(",")[0].trim();
        return s.isEmpty() ? name : s;
    }

    // ulubione, potem ostatnie; bez duplikatow; maks. 4
    private static List<String[]> readDests(SharedPreferences p) {
        List<String[]> out = new ArrayList<>();
        try {
            org.json.JSONObject o = new org.json.JSONObject(
                    p.getString("nav_places", "{\"fav\":[],\"recent\":[]}"));
            for (String key : new String[]{"fav", "recent"}) {
                org.json.JSONArray a = o.optJSONArray(key);
                if (a == null) continue;
                for (int i = 0; i < a.length() && out.size() < 4; i++) {
                    org.json.JSONObject d = a.optJSONObject(i);
                    if (d == null || !d.has("lat") || !d.has("lon")) continue;
                    String name = d.optString("name", "Cel");
                    double lat = d.optDouble("lat"), lon = d.optDouble("lon");
                    boolean dup = false;
                    for (String[] e : out) {
                        if (Math.abs(Double.parseDouble(e[1]) - lat) < 0.001
                                && Math.abs(Double.parseDouble(e[2]) - lon) < 0.001)
                            dup = true;
                    }
                    if (!dup) out.add(new String[]{name,
                            String.valueOf(lat), String.valueOf(lon), key});
                }
            }
        } catch (Exception ignored) { }
        return out;
    }

    private static PendingIntent openIntent(Context context, String target,
            String[] dest, int requestCode) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setAction("pl.marecki.nawigacja45.action.WIDGET_OPEN");
        intent.putExtra(EXTRA_TARGET, target);
        if (dest != null) {
            intent.putExtra(EXTRA_DEST_NAME, dest[0]);
            intent.putExtra(EXTRA_DEST_LAT, Double.parseDouble(dest[1]));
            intent.putExtra(EXTRA_DEST_LON, Double.parseDouble(dest[2]));
        }
        // unikalny data URI: extras roznych przyciskow sie nie mieszaja
        intent.setData(Uri.parse("nav45widget://" + target + "/" + requestCode
                + (dest != null ? "/" + dest[1] + "," + dest[2] : "")));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
    }

    // ---- temperatura w tle: co 30 minut system budzi provider
    // (updatePeriodMillis), pobieramy tylko gdy dane starsze niz
    // 25 minut; pozycja z ostatniej znanej lokalizacji, bez GPS ----

    private void maybeRefreshTemp(Context context) {
        SharedPreferences p = SecurePrefs.get(context);
        long at = p.getLong(KEY_TEMP_AT, 0);
        if (System.currentTimeMillis() - at < 25 * 60 * 1000L) return;
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED
                && context.checkSelfPermission(
                        Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) return;
        final PendingResult pending = goAsync();
        final Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                refreshTemp(app);
            } catch (Exception ignored) {
            } finally {
                if (pending != null) pending.finish();
            }
        }).start();
    }

    private static void refreshTemp(Context context) throws Exception {
        LocationManager lm = (LocationManager)
                context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        Location best = null;
        for (String prov : new String[]{LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location l = lm.getLastKnownLocation(prov);
                if (l != null && (best == null || l.getTime() > best.getTime()))
                    best = l;
            } catch (Exception ignored) { }
        }
        if (best == null) return;
        double lat = best.getLatitude(), lon = best.getLongitude();
        String source = SecurePrefs.get(context)
                .getString("set_weather_source", "auto");
        String text = null, place = "";
        if (!"icon".equals(source)) {
            String body = httpGet("https://danepubliczne.imgw.pl/api/data/synop");
            if (body != null) {
                org.json.JSONArray rows = new org.json.JSONArray(body);
                java.util.Map<String, org.json.JSONObject> byName =
                        new java.util.HashMap<>();
                for (int i = 0; i < rows.length(); i++) {
                    org.json.JSONObject r = rows.optJSONObject(i);
                    if (r != null) byName.put(r.optString("stacja"), r);
                }
                double bestDist = 50;
                for (Object[] st : STATIONS) {
                    org.json.JSONObject r = byName.get((String) st[0]);
                    if (r == null || r.isNull("temperatura")) continue;
                    float[] d = new float[1];
                    Location.distanceBetween(lat, lon,
                            (Double) st[1], (Double) st[2], d);
                    if (d[0] / 1000.0 < bestDist) {
                        // swiezosc pomiaru: maks. 3 godziny (jak w programie)
                        String[] parts = r.optString("data_pomiaru", "").split("-");
                        if (parts.length != 3) continue;
                        java.util.Calendar c = java.util.Calendar.getInstance(
                                java.util.TimeZone.getTimeZone("UTC"));
                        c.set(Integer.parseInt(parts[0]),
                                Integer.parseInt(parts[1]) - 1,
                                Integer.parseInt(parts[2]),
                                r.optInt("godzina_pomiaru", 0), 0, 0);
                        long ageH = (System.currentTimeMillis()
                                - c.getTimeInMillis()) / 3600000L;
                        if (ageH < -1 || ageH > 3) continue;
                        bestDist = d[0] / 1000.0;
                        text = fmtTemp(r.optDouble("temperatura"), 1);
                        place = "stacja IMGW " + st[0];
                    }
                }
            }
        }
        if (text == null && !"imgw".equals(source)) {
            String body = httpGet("https://api.open-meteo.com/v1/forecast?latitude="
                    + lat + "&longitude=" + lon
                    + "&current=temperature_2m&models=icon_seamless&timezone=auto");
            if (body != null) {
                org.json.JSONObject cur = new org.json.JSONObject(body)
                        .optJSONObject("current");
                if (cur != null && !cur.isNull("temperature_2m")) {
                    text = fmtTemp(cur.optDouble("temperature_2m"), 0);
                    place = "model ICON";
                }
            }
        }
        if (text == null) return;
        SecurePrefs.get(context).edit()
                .putString(KEY_TEMP, text)
                .putString(KEY_TEMP_PLACE, place)
                .putLong(KEY_TEMP_AT, System.currentTimeMillis())
                .apply();
        updateAll(context);
    }

    private static String fmtTemp(double v, int dec) {
        return String.format(new Locale("pl", "PL"), "%." + dec + "f°C", v);
    }

    private static String httpGet(String url) {
        try {
            java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                    new java.net.URL(url).openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent", "Nawigacja45/1.17");
            if (c.getResponseCode() != 200) { c.disconnect(); return null; }
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            try (java.io.InputStream in = c.getInputStream()) {
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            c.disconnect();
            return out.toString("UTF-8");
        } catch (Exception e) {
            return null;
        }
    }
}
