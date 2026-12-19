package eg.istamea.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Palette, fonts, spacing and simple views. Colours and scale follow the app theme. */
public final class Ui {
    // light
    public static int BG = 0xFFF4F8F5;
    public static int CARD = 0xFFFFFFFF;
    public static int PRIMARY = 0xFF3C6A64;
    public static int SECOND = 0xFF63968D;
    public static int GOLD = 0xFFBCA36C;
    public static int TEXT = 0xFF374845;
    public static int MUTED = 0xFF738486;
    public static int LINE = 0xFFDDE7E3;
    public static int SOFT = 0xFFEAF0ED;
    public static int HERO = 0xFFE7EFEA;
    public static int ON_PRIMARY = 0xFFFFFFFF;

    public static float scale = 1f;

    private static Typeface ui, uiBoldFace, quran;
    private static boolean night;

    public static boolean isNight() { return night; }

    /** Apply the saved theme and text size. Call at the start of every screen. */
    public static void applyTheme(Context c) {
        night = Prefs.night(c);
        int fs = Prefs.fontSize(c); // 0 small, 1 normal, 2 large
        scale = fs == 0 ? 0.92f : fs == 2 ? 1.18f : 1f;
        if (night) {
            BG = 0xFF121817;
            CARD = 0xFF1C2422;
            PRIMARY = 0xFF7FBFAF;
            SECOND = 0xFF9ACBBD;
            GOLD = 0xFFD8C08C;
            TEXT = 0xFFE7EFEA;
            MUTED = 0xFF9BB0AA;
            LINE = 0xFF2B3934;
            SOFT = 0xFF22302C;
            HERO = 0xFF1F2C29;
            ON_PRIMARY = 0xFF10201C;
        } else {
            BG = 0xFFF4F8F5;
            CARD = 0xFFFFFFFF;
            PRIMARY = 0xFF3C6A64;
            SECOND = 0xFF63968D;
            GOLD = 0xFFBCA36C;
            TEXT = 0xFF374845;
            MUTED = 0xFF738486;
            LINE = 0xFFDDE7E3;
            SOFT = 0xFFEAF0ED;
            HERO = 0xFFE7EFEA;
            ON_PRIMARY = 0xFFFFFFFF;
        }
    }

    public static Typeface ui(Context c) {
        if (ui == null) {
            try { ui = Typeface.createFromAsset(c.getAssets(), "Tajawal-Regular.ttf"); }
            catch (Exception e) { ui = Typeface.DEFAULT; }
        }
        return ui;
    }

    public static Typeface uiBold(Context c) {
        if (uiBoldFace == null) {
            try { uiBoldFace = Typeface.createFromAsset(c.getAssets(), "Tajawal-Bold.ttf"); }
            catch (Exception e) { uiBoldFace = Typeface.DEFAULT_BOLD; }
        }
        return uiBoldFace;
    }

    public static Typeface quran(Context c) {
        if (quran == null) {
            try { quran = Typeface.createFromAsset(c.getAssets(), "Amiri-Regular.ttf"); }
            catch (Exception e) { quran = Typeface.DEFAULT; }
        }
        return quran;
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable round(Context c, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable stroke(Context c, int color, int strokeColor, float radiusDp, float wDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        d.setStroke(dp(c, wDp), strokeColor);
        return d;
    }

    public static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp * scale);
        t.setTextColor(color);
        t.setTypeface(ui(c));
        t.setLineSpacing(dp(c, 3), 1f);
        return t;
    }

    public static TextView bold(Context c, String s, float sp, int color) {
        TextView t = text(c, s, sp, color);
        t.setTypeface(uiBold(c));
        return t;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(c, 1)));
        return v;
    }

    public static View space(Context c, float h) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, h)));
        return v;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lpW(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    public static LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        l.setBackground(round(c, CARD, 16));
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        l.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return l;
    }

    public static TextView pill(Context c, String label, boolean selected) {
        TextView t = text(c, label, 14, selected ? ON_PRIMARY : PRIMARY);
        t.setTypeface(uiBold(c));
        t.setGravity(Gravity.CENTER);
        int px = dp(c, 14), py = dp(c, 7);
        t.setPadding(px, py, px, py);
        t.setBackground(selected ? round(c, PRIMARY, 18) : stroke(c, SOFT, LINE, 18, 1));
        return t;
    }

    public static TextView chip(Context c, String label, boolean selected) {
        TextView t = text(c, label, 13, selected ? ON_PRIMARY : SECOND);
        t.setGravity(Gravity.CENTER);
        int px = dp(c, 10), py = dp(c, 5);
        t.setPadding(px, py, px, py);
        t.setBackground(selected ? round(c, SECOND, 14) : stroke(c, SOFT, LINE, 14, 1));
        return t;
    }

    /** A tappable tile used on the home grid. */
    public static LinearLayout tile(Context c, String title, String sub, View.OnClickListener l) {
        LinearLayout box = column(c);
        box.setBackground(round(c, CARD, 14));
        int p = dp(c, 12);
        box.setPadding(p, p, p, p);
        box.setGravity(Gravity.CENTER);
        TextView t = bold(c, title, 14, TEXT);
        t.setGravity(Gravity.CENTER);
        box.addView(t);
        if (sub != null) {
            TextView s = text(c, sub, 10, MUTED);
            s.setGravity(Gravity.CENTER);
            box.addView(s);
        }
        box.setOnClickListener(l);
        return box;
    }

    /** A standard list row: bold title, optional subtitle, optional badge. */
    public static LinearLayout item(Context c, String title, String sub, String badge) {
        LinearLayout row = row(c);
        row.setBackground(round(c, CARD, 12));
        int p = dp(c, 12);
        row.setPadding(p, p, p, p);
        LinearLayout titles = column(c);
        titles.addView(bold(c, title, 15, TEXT));
        if (sub != null && !sub.isEmpty()) titles.addView(text(c, sub, 11, MUTED));
        row.addView(titles, lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (badge != null && !badge.isEmpty()) {
            TextView b = text(c, badge, 11, SECOND);
            b.setPadding(dp(c, 8), 0, dp(c, 8), 0);
            row.addView(b);
        }
        return row;
    }

    public static LinearLayout wrapped(Context c, View inner) {
        LinearLayout wrap = column(c);
        wrap.setPadding(0, dp(c, 3), 0, dp(c, 3));
        wrap.addView(inner);
        return wrap;
    }
}
