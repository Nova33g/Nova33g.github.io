package eg.istamea.app;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TimeZone;

/**
 * Prayer times computed on the device, to the second, using the same solar
 * calculation and method selection as the website (Egyptian General Authority
 * inside Egypt, Umm al-Qura in the Gulf, ISNA in the Americas, MWL elsewhere).
 */
public final class PrayerCalc {

    public static final class Time {
        public final String key;
        public final String name;
        public final long at; // epoch millis
        Time(String key, String name, long at) { this.key = key; this.name = name; this.at = at; }
    }

    private static final String[] KEYS = {"fajr", "sunrise", "dhuhr", "asr", "maghrib", "isha"};
    private static final String[] NAMES = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};

    private static double rad(double d) { return d * Math.PI / 180.0; }
    private static double deg(double r) { return r * 180.0 / Math.PI; }
    private static double mod(double a, double b) { return a - b * Math.floor(a / b); }

    private static final class Method {
        final double fajr, isha, ishaMin;
        Method(double fajr, double isha, double ishaMin) { this.fajr = fajr; this.isha = isha; this.ishaMin = ishaMin; }
    }

    private static Method method(double lat, double lon) {
        if (lat > 22 && lat < 31.7 && lon > 24.7 && lon < 36.9) return new Method(19.5, 17.5, 0);
        if (lat > 15 && lat < 32.5 && lon >= 36.9 && lon < 60) return new Method(18.5, 0, 90);
        if (lat > 15 && lon > -170 && lon < -50) return new Method(15, 15, 0);
        return new Method(18, 17, 0);
    }

    private static final class Sun {
        final double decl, eqt;
        Sun(double decl, double eqt) { this.decl = decl; this.eqt = eqt; }
    }

    private static Sun sun(double jd) {
        double t = jd - 2451545.0;
        double n = mod(357.529 + 0.98560028 * t, 360);
        double r = mod(280.459 + 0.98564736 * t, 360);
        double s = mod(r + 1.915 * Math.sin(rad(n)) + 0.02 * Math.sin(rad(2 * n)), 360);
        double i = 23.439 - 36e-8 * t;
        double o = mod(deg(Math.atan2(Math.cos(rad(i)) * Math.sin(rad(s)), Math.cos(rad(s)))) / 15.0, 24);
        double decl = deg(Math.asin(Math.sin(rad(i)) * Math.sin(rad(s))));
        double eqt = r / 15.0 - o;
        return new Sun(decl, eqt);
    }

    /** Hours after 00:00 UTC of {@code dayUtc} for the six events, in KEYS order. */
    private static double[] raw(long dayUtc, double lat, double lon) {
        Method m = method(lat, lon);
        double jd = dayUtc / 86400000.0 + 2440587.5 + 0.5 - lon / 360.0;
        Sun sun = sun(jd);
        double dhuhr = mod(12 - sun.eqt, 24) - lon / 15.0;

        double fajr = dhuhr - hourAngle(m.fajr, sun.decl, lat);
        double sunrise = dhuhr - hourAngle(0.833, sun.decl, lat);
        double asr = dhuhr + asrHour(sun.decl, lat);
        double maghrib = dhuhr + hourAngle(0.833, sun.decl, lat);
        double isha = m.ishaMin > 0 ? maghrib + m.ishaMin / 60.0 : dhuhr + hourAngle(m.isha, sun.decl, lat);

        double[] v = {fajr, sunrise, dhuhr, asr, maghrib, isha};
        for (double x : v) {
            if (Double.isNaN(x) || Double.isInfinite(x)) {
                sunrise = dhuhr - 6;
                maghrib = dhuhr + 6;
                fajr = sunrise - 1.5;
                isha = maghrib + 1.5;
                asr = dhuhr + 3.5;
                return new double[]{fajr, sunrise, dhuhr, asr, maghrib, isha};
            }
        }
        return v;
    }

    private static double hourAngle(double angle, double decl, double lat) {
        double cos = (-Math.sin(rad(angle)) - Math.sin(rad(decl)) * Math.sin(rad(lat)))
                / (Math.cos(rad(decl)) * Math.cos(rad(lat)));
        if (cos > 1) cos = 1;
        if (cos < -1) cos = -1;
        return deg(Math.acos(cos)) / 15.0;
    }

    private static double asrHour(double decl, double lat) {
        double u = deg(Math.atan(1.0 / (1.0 + Math.tan(rad(Math.abs(lat - decl))))));
        double cos = (Math.sin(rad(u)) - Math.sin(rad(lat)) * Math.sin(rad(decl)))
                / (Math.cos(rad(lat)) * Math.cos(rad(decl)));
        if (cos > 1) cos = 1;
        if (cos < -1) cos = -1;
        return deg(Math.acos(cos)) / 15.0;
    }

    private static long utcMidnight(int year, int month, int day) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.clear();
        c.set(year, month, day, 0, 0, 0);
        return c.getTimeInMillis();
    }

    /** Six events for the local calendar day containing {@code now}, sorted by time. */
    public static List<Time> day(long now, double lat, double lon, TimeZone tz) {
        Calendar local = Calendar.getInstance(tz);
        local.setTimeInMillis(now);
        int y = local.get(Calendar.YEAR), mo = local.get(Calendar.MONTH), d = local.get(Calendar.DAY_OF_MONTH);
        long base = utcMidnight(y, mo, d);

        List<Time> all = new ArrayList<>();
        Calendar lc = Calendar.getInstance(tz);
        Calendar uc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        for (int off = -1; off <= 1; off++) {
            long dayUtc = base + off * 86400000L;
            double[] hours = raw(dayUtc, lat, lon);
            uc.setTimeInMillis(dayUtc);
            long uDay = utcMidnight(uc.get(Calendar.YEAR), uc.get(Calendar.MONTH), uc.get(Calendar.DAY_OF_MONTH));
            for (int k = 0; k < 6; k++) {
                long at = dayUtc + Math.round(hours[k] * 3600000.0);
                lc.setTimeInMillis(at);
                long lDay = utcMidnight(lc.get(Calendar.YEAR), lc.get(Calendar.MONTH), lc.get(Calendar.DAY_OF_MONTH));
                long diffDays = Math.round((lDay - uDay) / 86400000.0);
                all.add(new Time(KEYS[k], NAMES[k], at - diffDays * 86400000L));
            }
        }
        Collections.sort(all, new Comparator<Time>() {
            @Override public int compare(Time a, Time b) { return Long.compare(a.at, b.at); }
        });

        Calendar start = Calendar.getInstance(tz);
        start.setTimeInMillis(now);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        long from = start.getTimeInMillis(), to = from + 86400000L;

        List<Time> today = new ArrayList<>();
        for (Time t : all) if (t.at >= from && t.at < to) today.add(t);
        return today;
    }

    /** Next upcoming prayer (sunrise excluded) at or after {@code now}. */
    public static Time next(long now, double lat, double lon, TimeZone tz) {
        List<Time> today = day(now, lat, lon, tz);
        for (Time t : today) {
            if (t.key.equals("sunrise")) continue;
            if (t.at > now) return t;
        }
        List<Time> tomorrow = day(now + 86400000L, lat, lon, tz);
        for (Time t : tomorrow) {
            if (t.key.equals("sunrise")) continue;
            if (t.at > now) return t;
        }
        return null;
    }
}
