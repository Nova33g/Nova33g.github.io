package eg.istamea.app;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Bundled content: reciters, surahs, adhkar, Quran text, hadith, asma, pages, wird. */
public final class Data {

    public static class Reciter {
        public final String name, base, mode;
        Reciter(String name, String base, String mode) { this.name = name; this.base = base; this.mode = mode; }
        public String url(int surah) { return base + String.format(java.util.Locale.US, "%03d", surah) + ".mp3"; }
    }

    public static class Surah {
        public final int number;
        public final String name;
        public final int ayahs;
        Surah(int number, String name, int ayahs) { this.number = number; this.name = name; this.ayahs = ayahs; }
    }

    public static class Dhikr {
        public final String text, source;
        public final int repeat;
        Dhikr(String text, String source, int repeat) { this.text = text; this.source = source; this.repeat = repeat; }
    }

    public static class AdhkarSection {
        public final int id;
        public final String name;
        public final List<Dhikr> items = new ArrayList<>();
        AdhkarSection(int id, String name) { this.id = id; this.name = name; }
    }

    public static class QuranSurah {
        public final int n;
        public final String name;
        public final String type;
        public final List<String> ayahs = new ArrayList<>();
        QuranSurah(int n, String name, String type) { this.n = n; this.name = name; this.type = type; }
    }

    public static class FamousItem {
        public final int surah;
        public final String type, base;
        FamousItem(int surah, String type, String base) { this.surah = surah; this.type = type; this.base = base; }
        public String url() { return base + String.format(java.util.Locale.US, "%03d", surah) + ".mp3"; }
    }

    public static class FamousGroup {
        public final String name;
        public final List<FamousItem> items = new ArrayList<>();
        FamousGroup(String name) { this.name = name; }
    }

    public static class Hadith {
        public final String text, source;
        Hadith(String text, String source) { this.text = text; this.source = source; }
    }

    public static class HadithSet {
        public final String id, name;
        public final List<Hadith> items = new ArrayList<>();
        HadithSet(String id, String name) { this.id = id; this.name = name; }
    }

    public static class Asma {
        public final String name, meaning;
        Asma(String name, String meaning) { this.name = name; this.meaning = meaning; }
    }

    public static class WirdItem {
        public final String id, name, detail;
        WirdItem(String id, String name, String detail) { this.id = id; this.name = name; this.detail = detail; }
    }

    public static final List<Reciter> reciters = new ArrayList<>();
    public static final List<Surah> surahs = new ArrayList<>();
    public static final List<AdhkarSection> adhkar = new ArrayList<>();
    public static final List<QuranSurah> quran = new ArrayList<>();
    public static final List<FamousGroup> famous = new ArrayList<>();
    public static final List<HadithSet> hadith = new ArrayList<>();
    public static final List<Asma> asma = new ArrayList<>();
    public static final List<WirdItem> wird = new ArrayList<>();
    public static final int[] pageSurah = new int[605];
    public static final int[] pageAyah = new int[605];
    public static final int PAGE_COUNT = 604;
    public static final List<int[]> ayahPool = new ArrayList<>();

    private static boolean loaded;

    public static synchronized void load(Context ctx) {
        if (loaded) return;
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "reciters.json")))) {
                Map<String, Object> m = Json.obj(o);
                reciters.add(new Reciter(Json.str(m, "n", ""), Json.str(m, "u", ""), Json.str(m, "st", "m")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "surahs.json")))) {
                Map<String, Object> m = Json.obj(o);
                surahs.add(new Surah(Json.i(m, "i", 0), Json.str(m, "n", ""), Json.i(m, "a", 0)));
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "adhkar.json")))) {
                Map<String, Object> m = Json.obj(o);
                AdhkarSection sec = new AdhkarSection(Json.i(m, "id", 0), Json.str(m, "name", ""));
                for (Object io : Json.arr(m.get("items"))) {
                    Map<String, Object> im = Json.obj(io);
                    sec.items.add(new Dhikr(Json.str(im, "t", ""), Json.str(im, "s", ""), Math.max(1, Json.i(im, "n", 1))));
                }
                adhkar.add(sec);
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "quran.json")))) {
                Map<String, Object> m = Json.obj(o);
                QuranSurah s = new QuranSurah(Json.i(m, "n", 0), Json.str(m, "name", ""), Json.str(m, "type", ""));
                for (Object a : Json.arr(m.get("ayahs"))) s.ayahs.add((String) a);
                quran.add(s);
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "famous.json")))) {
                Map<String, Object> m = Json.obj(o);
                FamousGroup g = new FamousGroup(Json.str(m, "n", ""));
                for (Object io : Json.arr(m.get("i"))) {
                    Map<String, Object> im = Json.obj(io);
                    g.items.add(new FamousItem(Json.i(im, "s", 1), Json.str(im, "t", "مرتل"), Json.str(im, "u", "")));
                }
                famous.add(g);
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "hadith.json")))) {
                Map<String, Object> m = Json.obj(o);
                HadithSet set = new HadithSet(Json.str(m, "id", ""), Json.str(m, "name", ""));
                for (Object io : Json.arr(m.get("items"))) {
                    Map<String, Object> im = Json.obj(io);
                    set.items.add(new Hadith(Json.str(im, "t", ""), Json.str(im, "c", "")));
                }
                hadith.add(set);
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "asma.json")))) {
                List<Object> pair = Json.arr(o);
                asma.add(new Asma(String.valueOf(pair.get(0)), String.valueOf(pair.get(1))));
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            for (Object o : Json.arr(Json.parse(readAsset(ctx, "wird.json")))) {
                Map<String, Object> m = Json.obj(o);
                wird.add(new WirdItem(Json.str(m, "id", ""), Json.str(m, "name", ""), Json.str(m, "detail", "")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        try {
            List<Object> pages = Json.arr(Json.parse(readAsset(ctx, "pages.json")));
            for (int i = 0; i < pages.size() && i < PAGE_COUNT; i++) {
                List<Object> pair = Json.arr(pages.get(i));
                pageSurah[i + 1] = (int) Math.round((Double) pair.get(0));
                pageAyah[i + 1] = (int) Math.round((Double) pair.get(1));
            }
        } catch (Exception e) { e.printStackTrace(); }

        // ayah pool for "آية اليوم": every ayah outside الفاتحة with 4..28 words
        for (QuranSurah s : quran) {
            if (s.n == 1) continue;
            for (int i = 0; i < s.ayahs.size(); i++) {
                int words = s.ayahs.get(i).trim().split("\\s+").length;
                if (words >= 4 && words <= 28) ayahPool.add(new int[]{s.n, i + 1});
            }
        }
        loaded = true;
    }

    public static List<Reciter> byMode(String mode) {
        List<Reciter> out = new ArrayList<>();
        for (Reciter r : reciters) if (mode.equals(r.mode)) out.add(r);
        return out;
    }

    public static int countMode(String mode) {
        int n = 0;
        for (Reciter r : reciters) if (mode.equals(r.mode)) n++;
        return n;
    }

    public static int globalIndex(String mode, int positionInMode) {
        int k = 0;
        for (int i = 0; i < reciters.size(); i++) {
            if (mode.equals(reciters.get(i).mode)) {
                if (k == positionInMode) return i;
                k++;
            }
        }
        return -1;
    }

    public static Surah surah(int number) {
        for (Surah s : surahs) if (s.number == number) return s;
        return surahs.isEmpty() ? null : surahs.get(0);
    }

    public static QuranSurah quran(int n) {
        for (QuranSurah s : quran) if (s.n == n) return s;
        return quran.isEmpty() ? null : quran.get(0);
    }

    public static String surahName(int n) {
        Surah s = surah(n);
        return s != null ? s.name : "";
    }

    public static AdhkarSection section(int id) {
        for (AdhkarSection s : adhkar) if (s.id == id) return s;
        return null;
    }

    public static HadithSet hadithSet(String id) {
        for (HadithSet s : hadith) if (s.id.equals(id)) return s;
        return hadith.isEmpty() ? null : hadith.get(0);
    }

    /** Ayah of the day: stable for a given day number, with a rotating offset. */
    public static int[] ayahOfDay(long dayNumber, int offset) {
        if (ayahPool.isEmpty()) return new int[]{2, 255};
        int idx = (int) Math.abs((dayNumber * 2654435761L) % ayahPool.size());
        idx = (idx + offset) % ayahPool.size();
        if (idx < 0) idx += ayahPool.size();
        return ayahPool.get(idx);
    }

    /** The ayah plus following ones, up to about 12-18 words (max 3 extra ayahs). */
    public static int ayahRangeEnd(int surah, int from) {
        QuranSurah s = quran(surah);
        if (s == null) return from;
        int end = from;
        int words = s.ayahs.get(from - 1).trim().split("\\s+").length;
        while (words < 12 && end - from < 3 && end < s.ayahs.size()) {
            int extra = s.ayahs.get(end).trim().split("\\s+").length;
            if (words + extra > 18) break;
            words += extra;
            end++;
        }
        return end;
    }

    private static String readAsset(Context ctx, String name) throws Exception {
        InputStream in = ctx.getAssets().open(name);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return new String(out.toByteArray(), "UTF-8");
    }
}
