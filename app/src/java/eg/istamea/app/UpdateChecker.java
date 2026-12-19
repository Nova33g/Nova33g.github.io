package eg.istamea.app;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Checks a small JSON file for a newer build and downloads its APK. */
public final class UpdateChecker {

    /** Update manifest: {"versionCode":2,"versionName":"1.1","url":"https://.../app.apk","notes":["..."]} */
    public static final String MANIFEST = "https://nova33g.github.io/app/latest.json";

    public static class Info {
        public int code;
        public String name = "";
        public String url = "";
        public List<String> notes = new ArrayList<>();
    }

    public static Info fetch() throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(MANIFEST).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("Cache-Control", "no-cache");
        conn.connect();
        int status = conn.getResponseCode();
        if (status != 200) throw new Exception("HTTP " + status);
        InputStream in = conn.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        conn.disconnect();

        Map<String, Object> m = Json.obj(Json.parse(new String(out.toByteArray(), "UTF-8")));
        Info info = new Info();
        info.code = Json.i(m, "versionCode", 0);
        info.name = Json.str(m, "versionName", "");
        info.url = Json.str(m, "url", "");
        Object notes = m.get("notes");
        if (notes instanceof List) {
            for (Object o : Json.arr(notes)) if (o instanceof String) info.notes.add((String) o);
        }
        return info;
    }

    public static void download(String url, java.io.File target) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.connect();
        if (conn.getResponseCode() != 200) throw new Exception("HTTP " + conn.getResponseCode());
        InputStream in = conn.getInputStream();
        java.io.FileOutputStream out = new java.io.FileOutputStream(target);
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.close();
        in.close();
        conn.disconnect();
    }
}
