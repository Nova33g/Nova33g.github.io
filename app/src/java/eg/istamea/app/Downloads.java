package eg.istamea.app;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Set;

/** Offline audio: one file per reciter + surah under the app's external files dir. */
public final class Downloads {

    public static String key(int reciter, int surah) { return reciter + ":" + surah; }

    public static File file(Context c, int reciter, int surah) {
        File dir = c.getExternalFilesDir("audio");
        if (dir == null) dir = new File(c.getFilesDir(), "audio");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "r" + reciter + "_s" + String.format(java.util.Locale.US, "%03d", surah) + ".mp3");
    }

    public static boolean isDownloaded(Context c, int reciter, int surah) {
        File f = file(c, reciter, surah);
        return f.exists() && f.length() > 1024;
    }

    public static Set<String> keys(Context c) { return Prefs.downloads(c); }

    public static long size(File f) { return f.exists() ? f.length() : 0; }

    public static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " بايت";
        double kb = bytes / 1024.0;
        if (kb < 1024) return Arabic.digits((int) Math.round(kb)) + " ك.ب";
        return Arabic.digits((int) Math.round(kb / 1024)) + " ميجا";
    }

    /** Downloads one surah; returns null on success or an error message. */
    public static String fetch(Context c, int reciter, int surah) {
        File target = file(c, reciter, surah);
        File tmp = new File(target.getAbsolutePath() + ".part");
        HttpURLConnection conn = null;
        try {
            URL url = new URL(Data.reciters.get(reciter).url(surah));
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.connect();
            if (conn.getResponseCode() != 200) return "السيرفر رجّع " + conn.getResponseCode();
            InputStream in = conn.getInputStream();
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close();
            in.close();
            if (tmp.length() < 1024) { tmp.delete(); return "الملف ناقص"; }
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) { tmp.delete(); return "مش قادر أحفظ الملف"; }
            Prefs.addDownload(c, key(reciter, surah));
            return null;
        } catch (Exception e) {
            tmp.delete();
            return "فشل التنزيل";
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static void delete(Context c, int reciter, int surah) {
        File f = file(c, reciter, surah);
        if (f.exists()) f.delete();
        Prefs.removeDownload(c, key(reciter, surah));
    }
}
