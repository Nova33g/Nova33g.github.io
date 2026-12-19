package eg.istamea.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** App settings, favorites, downloads and per-day state. */
public final class Prefs {
    private static final String FILE = "istamea";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    private static SharedPreferences.Editor ed(Context c) { return sp(c).edit(); }

    // ---- look ----
    public static boolean night(Context c) { return sp(c).getBoolean("night", false); }
    public static void setNight(Context c, boolean on) { ed(c).putBoolean("night", on).apply(); }

    public static int fontSize(Context c) { return sp(c).getInt("fs", 1); }
    public static void setFontSize(Context c, int v) { ed(c).putInt("fs", v).apply(); }

    public static boolean quiet(Context c) { return sp(c).getBoolean("quiet", false); }
    public static void setQuiet(Context c, boolean on) { ed(c).putBoolean("quiet", on).apply(); }

    // ---- listening ----
    public static String mode(Context c) { return sp(c).getString("mode", "m"); }
    public static void setMode(Context c, String mode) { ed(c).putString("mode", mode).apply(); }

    public static int lastReciter(Context c) { return sp(c).getInt("reciter", -1); }
    public static int lastSurah(Context c) { return sp(c).getInt("surah", 1); }
    public static void setLast(Context c, int reciter, int surah) {
        ed(c).putInt("reciter", reciter).putInt("surah", surah).apply();
    }

    // ---- reading ----
    public static int readSurah(Context c) { return sp(c).getInt("readS", 1); }
    public static void setReadSurah(Context c, int n) { ed(c).putInt("readS", n).apply(); }

    // ---- place ----
    public static double lat(Context c) { return Double.longBitsToDouble(sp(c).getLong("lat", Double.doubleToLongBits(30.0444))); }
    public static double lon(Context c) { return Double.longBitsToDouble(sp(c).getLong("lon", Double.doubleToLongBits(31.2357))); }
    public static String placeName(Context c) { return sp(c).getString("place", "القاهرة"); }
    public static void setPlace(Context c, double lat, double lon, String name) {
        ed(c).putLong("lat", Double.doubleToLongBits(lat))
                .putLong("lon", Double.doubleToLongBits(lon))
                .putString("place", name).apply();
    }

    // ---- adhan ----
    public static boolean adhanOn(Context c) { return sp(c).getBoolean("adhan", true); }
    public static void setAdhanOn(Context c, boolean on) { ed(c).putBoolean("adhan", on).apply(); }

    public static int adhanSound(Context c) { return sp(c).getInt("sound", 1); }
    public static void setAdhanSound(Context c, int s) { ed(c).putInt("sound", s).apply(); }

    public static boolean notify(Context c) { return sp(c).getBoolean("notify", true); }
    public static void setNotify(Context c, boolean on) { ed(c).putBoolean("notify", on).apply(); }

    private static final String[] PRAYERS = {"fajr", "dhuhr", "asr", "maghrib", "isha"};

    public static Set<String> adhanPrayers(Context c) {
        Set<String> def = new HashSet<>();
        for (String p : PRAYERS) def.add(p);
        return new HashSet<>(sp(c).getStringSet("prayers", def));
    }

    public static boolean adhanFor(Context c, String key) { return adhanPrayers(c).contains(key); }

    public static void setAdhanFor(Context c, String key, boolean on) {
        Set<String> s = adhanPrayers(c);
        if (on) s.add(key); else s.remove(key);
        ed(c).putStringSet("prayers", s).apply();
    }

    // ---- adhkar counters (reset daily) ----
    private static String today() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.YEAR) + "-" + (cal.get(Calendar.MONTH) + 1) + "-" + cal.get(Calendar.DAY_OF_MONTH);
    }

    public static int dhikrCount(Context c, int sectionId, int index) {
        return sp(c).getInt("d_" + today() + "_" + sectionId + "_" + index, 0);
    }

    public static void setDhikrCount(Context c, int sectionId, int index, int value) {
        ed(c).putInt("d_" + today() + "_" + sectionId + "_" + index, value).apply();
    }

    public static void resetSection(Context c, int sectionId, int size) {
        SharedPreferences.Editor e = ed(c);
        for (int i = 0; i < size; i++) e.remove("d_" + today() + "_" + sectionId + "_" + i);
        e.apply();
    }

    // ---- favorites ----
    public static Set<String> favs(Context c) {
        return new HashSet<>(sp(c).getStringSet("favs", new HashSet<String>()));
    }

    public static boolean isFav(Context c, String id) { return favs(c).contains(id); }

    public static boolean toggleFav(Context c, String id) {
        Set<String> s = favs(c);
        boolean added;
        if (s.contains(id)) { s.remove(id); added = false; } else { s.add(id); added = true; }
        ed(c).putStringSet("favs", s).apply();
        return added;
    }

    public static void removeFav(Context c, String id) {
        Set<String> s = favs(c);
        s.remove(id);
        ed(c).putStringSet("favs", s).apply();
    }

    // ---- downloads (offline audio) ----
    public static Set<String> downloads(Context c) {
        return new HashSet<>(sp(c).getStringSet("dl", new HashSet<String>()));
    }

    public static void addDownload(Context c, String key) {
        Set<String> s = downloads(c);
        s.add(key);
        ed(c).putStringSet("dl", s).apply();
    }

    public static void removeDownload(Context c, String key) {
        Set<String> s = downloads(c);
        s.remove(key);
        ed(c).putStringSet("dl", s).apply();
    }

    // ---- khatma ----
    public static int khatmaPlan(Context c) { return sp(c).getInt("kh.plan", 30); }
    public static void setKhatmaPlan(Context c, int days) { ed(c).putInt("kh.plan", days).apply(); }

    public static long khatmaStart(Context c) { return sp(c).getLong("kh.start", 0); }
    public static void setKhatmaStart(Context c, long ms) { ed(c).putLong("kh.start", ms).apply(); }

    public static int khatmaPage(Context c) { return sp(c).getInt("kh.page", 1); }
    public static void setKhatmaPage(Context c, int page) { ed(c).putInt("kh.page", page).apply(); }

    public static Set<String> khatmaDone(Context c) {
        return new HashSet<>(sp(c).getStringSet("kh.done", new HashSet<String>()));
    }

    public static void setKhatmaDone(Context c, Set<String> done) {
        ed(c).putStringSet("kh.done", done).apply();
    }

    // ---- tasbih ----
    public static int tasbihCount(Context c) { return sp(c).getInt("tb.count", 0); }
    public static int tasbihTotal(Context c) { return sp(c).getInt("tb.total", 0); }
    public static int tasbihTarget(Context c) { return sp(c).getInt("tb.target", 33); }
    public static int tasbihIndex(Context c) { return sp(c).getInt("tb.index", 0); }

    public static void setTasbih(Context c, int index, int count, int total, int target) {
        ed(c).putInt("tb.index", index).putInt("tb.count", count)
                .putInt("tb.total", total).putInt("tb.target", target).apply();
    }

    // ---- wird (daily) ----
    public static Set<String> wirdDone(Context c) {
        return new HashSet<>(sp(c).getStringSet("wd." + today(), new HashSet<String>()));
    }

    public static void setWirdDone(Context c, Set<String> done) {
        ed(c).putStringSet("wd." + today(), done).apply();
    }

    // ---- listening stats ----
    public static int stat(Context c, String key) { return sp(c).getInt("st." + key, 0); }

    public static void bumpStat(Context c, String key) {
        ed(c).putInt("st." + key, sp(c).getInt("st." + key, 0) + 1).apply();
    }

    // ---- updates ----
    public static int dismissedUpdate(Context c) { return sp(c).getInt("dismissed", 0); }
    public static void setDismissedUpdate(Context c, int code) { ed(c).putInt("dismissed", code).apply(); }
}
