package eg.istamea.app;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;

/** Device location, with a city list fallback. */
public final class LocationHelper {

    public static final class City {
        public final String name;
        public final double lat, lon;
        City(String name, double lat, double lon) { this.name = name; this.lat = lat; this.lon = lon; }
    }

    public interface Callback { void onPlace(double lat, double lon, String name); }

    public static boolean hasPermission(Context c) {
        if (Build.VERSION.SDK_INT < 23) return true;
        return c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /** Last known fix from any provider, if the permission is there. */
    public static boolean lastKnown(Context c, Callback cb) {
        if (!hasPermission(c)) return false;
        try {
            LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return false;
            Location best = null;
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l == null) continue;
                if (best == null || l.getTime() > best.getTime()) best = l;
            }
            if (best == null) return false;
            cb.onPlace(best.getLatitude(), best.getLongitude(), "موقعي الحالي");
            return true;
        } catch (SecurityException e) {
            return false;
        }
    }

    public static List<City> cities() {
        List<City> list = new ArrayList<>();
        // Egypt first
        list.add(new City("القاهرة", 30.0444, 31.2357));
        list.add(new City("الجيزة", 30.0131, 31.2089));
        list.add(new City("الإسكندرية", 31.2001, 29.9187));
        list.add(new City("المنصورة", 31.0409, 31.3785));
        list.add(new City("طنطا", 30.7865, 31.0004));
        list.add(new City("الزقازيق", 30.5877, 31.502));
        list.add(new City("بنها", 30.4667, 31.1833));
        list.add(new City("دمنهور", 31.0341, 30.4682));
        list.add(new City("بورسعيد", 31.2653, 32.3019));
        list.add(new City("السويس", 29.9668, 32.5498));
        list.add(new City("الإسماعيلية", 30.5965, 32.2715));
        list.add(new City("الفيوم", 29.3084, 30.8428));
        list.add(new City("بني سويف", 29.0661, 31.0994));
        list.add(new City("المنيا", 28.1099, 30.7503));
        list.add(new City("أسيوط", 27.1809, 31.1837));
        list.add(new City("سوهاج", 26.5591, 31.6957));
        list.add(new City("قنا", 26.1551, 32.716));
        list.add(new City("الأقصر", 25.6872, 32.6396));
        list.add(new City("أسوان", 24.0889, 32.8998));
        list.add(new City("الغردقة", 27.2579, 33.8116));
        list.add(new City("شرم الشيخ", 27.9158, 34.3299));
        list.add(new City("مرسى مطروح", 31.3543, 27.2373));
        list.add(new City("العريش", 31.1316, 33.7984));
        // Arab world and beyond
        list.add(new City("مكة المكرمة", 21.4225, 39.8262));
        list.add(new City("المدينة المنورة", 24.4672, 39.6111));
        list.add(new City("الرياض", 24.7136, 46.6753));
        list.add(new City("جدة", 21.4858, 39.1925));
        list.add(new City("دبي", 25.2048, 55.2708));
        list.add(new City("الكويت", 29.3759, 47.9774));
        list.add(new City("الدوحة", 25.2854, 51.531));
        list.add(new City("المنامة", 26.2285, 50.586));
        list.add(new City("مسقط", 23.588, 58.3829));
        list.add(new City("بغداد", 33.3152, 44.3661));
        list.add(new City("عمّان", 31.9454, 35.9284));
        list.add(new City("بيروت", 33.8938, 35.5018));
        list.add(new City("دمشق", 33.5138, 36.2765));
        list.add(new City("غزة", 31.5, 34.4667));
        list.add(new City("القدس", 31.7683, 35.2137));
        list.add(new City("طرابلس", 32.8872, 13.1913));
        list.add(new City("تونس", 36.8065, 10.1815));
        list.add(new City("الجزائر", 36.7538, 3.0588));
        list.add(new City("الدار البيضاء", 33.5731, -7.5898));
        list.add(new City("الخرطوم", 15.5007, 32.5599));
        list.add(new City("إسطنبول", 41.0082, 28.9784));
        list.add(new City("لندن", 51.5072, -0.1276));
        list.add(new City("باريس", 48.8566, 2.3522));
        list.add(new City("برلين", 52.52, 13.405));
        list.add(new City("نيويورك", 40.7128, -74.006));
        list.add(new City("شيكاغو", 41.8781, -87.6298));
        list.add(new City("لوس أنجلوس", 34.0522, -118.2437));
        list.add(new City("تورونتو", 43.6532, -79.3832));
        list.add(new City("كراتشي", 24.8607, 67.0011));
        list.add(new City("دلهي", 28.6139, 77.209));
        list.add(new City("جاكرتا", -6.2088, 106.8456));
        list.add(new City("كوالالمبور", 3.139, 101.6869));
        return list;
    }
}
