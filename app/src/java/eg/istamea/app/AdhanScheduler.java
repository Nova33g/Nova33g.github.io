package eg.istamea.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.List;
import java.util.TimeZone;

/** Schedules exact alarms for the enabled prayers and fires the adhan. */
public final class AdhanScheduler {

    public static void reschedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        cancelAll(c, am);
        if (!Prefs.adhanOn(c)) return;

        long now = System.currentTimeMillis();
        TimeZone tz = TimeZone.getDefault();
        double lat = Prefs.lat(c), lon = Prefs.lon(c);
        for (int d = 0; d < 4; d++) {
            List<PrayerCalc.Time> times = PrayerCalc.day(now + d * 86400000L, lat, lon, tz);
            for (PrayerCalc.Time t : times) {
                if ("sunrise".equals(t.key)) continue;
                if (!Prefs.adhanFor(c, t.key)) continue;
                if (t.at <= now + 30000L) continue;
                PendingIntent pi = pending(c, t);
                try {
                    if (Build.VERSION.SDK_INT >= 21) {
                        PendingIntent show = PendingIntent.getActivity(c, requestCode(t) + 1,
                                new Intent(c, MainActivity.class), flags());
                        am.setAlarmClock(new AlarmManager.AlarmClockInfo(t.at, show), pi);
                    } else {
                        am.setExact(AlarmManager.RTC_WAKEUP, t.at, pi);
                    }
                } catch (Exception ignored) { }
            }
        }
    }

    private static int flags() {
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        return f;
    }

    private static int requestCode(PrayerCalc.Time t) {
        return (int) ((t.at / 60000L) % 1000000L) * 10 + index(t.key);
    }

    private static int index(String key) {
        if ("fajr".equals(key)) return 0;
        if ("dhuhr".equals(key)) return 1;
        if ("asr".equals(key)) return 2;
        if ("maghrib".equals(key)) return 3;
        return 4;
    }

    private static PendingIntent pending(Context c, PrayerCalc.Time t) {
        Intent i = new Intent(c, AdhanReceiver.class)
                .putExtra("key", t.key)
                .putExtra("name", t.name);
        return PendingIntent.getBroadcast(c, requestCode(t), i, flags());
    }

    private static void cancelAll(Context c, AlarmManager am) {
        long now = System.currentTimeMillis();
        TimeZone tz = TimeZone.getDefault();
        double lat = Prefs.lat(c), lon = Prefs.lon(c);
        for (int d = 0; d < 5; d++) {
            for (PrayerCalc.Time t : PrayerCalc.day(now + d * 86400000L, lat, lon, tz)) {
                try { am.cancel(pending(c, t)); } catch (Exception ignored) { }
            }
        }
    }
}
