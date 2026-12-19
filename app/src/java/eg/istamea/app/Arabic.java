package eg.istamea.app;

/** Arabic digits and time formatting helpers. */
public final class Arabic {
    private static final char[] AR = {'٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'};

    public static String digits(int n) { return digits(String.valueOf(n)); }

    public static String digits(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            if (c >= '0' && c <= '9') b.append(AR[c - '0']);
            else b.append(c);
        }
        return b.toString();
    }

    /** h:mm with Arabic digits, 12-hour + ص/م. */
    public static String clock(int hour, int minute) {
        int h = hour % 12;
        if (h == 0) h = 12;
        return digits(h) + ":" + digits(pad(minute)) + " " + (hour < 12 ? "ص" : "م");
    }

    /** h:mm:ss with Arabic digits, 12-hour + ص/م (prayer times show seconds). */
    public static String clockSeconds(int hour, int minute, int second) {
        int h = hour % 12;
        if (h == 0) h = 12;
        return digits(h) + ":" + digits(pad(minute)) + ":" + digits(pad(second))
                + " " + (hour < 12 ? "ص" : "م");
    }

    public static String pad(int v) { return v < 10 ? "0" + v : String.valueOf(v); }

    /** Duration as س/د/ث. */
    public static String countdown(long ms) {
        long total = Math.max(0, ms / 1000);
        long h = total / 3600, m = (total % 3600) / 60, sec = total % 60;
        if (h > 0) return digits((int) h) + " س " + digits((int) m) + " د " + digits((int) sec) + " ث";
        if (m > 0) return digits((int) m) + " د " + digits((int) sec) + " ث";
        return digits((int) sec) + " ث";
    }

    /** Media position mm:ss with Arabic digits. */
    public static String position(int ms) {
        int total = Math.max(0, ms / 1000);
        int m = total / 60, sec = total % 60;
        return digits(pad(m)) + ":" + digits(pad(sec));
    }
}
