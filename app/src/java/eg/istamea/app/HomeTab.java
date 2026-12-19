package eg.istamea.app;

import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.TimeZone;

/** Home: ayah of the day, next prayer, continue listening, and the section grid. */
public class HomeTab extends LinearLayout {

    private final MainActivity main;
    private LinearLayout body;
    private int aodOffset = 0;

    public HomeTab(MainActivity a) {
        super(a);
        this.main = a;
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);

        ScrollView scroll = new ScrollView(a);
        body = Ui.column(a);
        int p = Ui.dp(a, 12);
        body.setPadding(p, p, p, Ui.dp(a, 24));
        scroll.addView(body);
        addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
    }

    private void render() {
        body.removeAllViews();
        body.addView(ayahCard());
        body.addView(Ui.space(getContext(), 10));
        body.addView(prayerCard());
        body.addView(Ui.space(getContext(), 10));
        View cont = continueCard();
        if (cont != null) {
            body.addView(cont);
            body.addView(Ui.space(getContext(), 10));
        }
        body.addView(grid());
        body.addView(Ui.space(getContext(), 12));
        TextView foot = Ui.text(getContext(), "صدقة جارية على روح محمد، وعلى أرواح أمواتنا وأموات المسلمين.", 11, Ui.MUTED);
        foot.setGravity(Gravity.CENTER);
        body.addView(foot);
    }

    private View ayahCard() {
        android.content.Context c = getContext();
        LinearLayout card = Ui.card(c);
        card.setBackground(Ui.round(c, Ui.HERO, 16));

        LinearLayout top = Ui.row(c);
        top.addView(Ui.text(c, "آية اليوم", 11, Ui.SECOND), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView refresh = Ui.chip(c, "↻ تجديد", false);
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                aodOffset++;
                render();
            }
        });
        top.addView(refresh);
        card.addView(top);
        card.addView(Ui.space(c, 6));

        final int[] pick = Data.ayahOfDay(dayNumber(), aodOffset);
        final int surah = pick[0], from = pick[1];
        int to = Data.ayahRangeEnd(surah, from);
        Data.QuranSurah qs = Data.quran(surah);

        StringBuilder sb = new StringBuilder();
        for (int i = from; i <= to && i <= qs.ayahs.size(); i++) {
            sb.append(qs.ayahs.get(i - 1)).append(" ﴿").append(Arabic.digits(i)).append("﴾ ");
        }
        TextView text = Ui.text(c, sb.toString().trim(), 19, Ui.TEXT);
        text.setTypeface(Ui.quran(c));
        text.setLineSpacing(Ui.dp(c, 8), 1f);
        card.addView(text);

        String label = "سورة " + Data.surahName(surah) + " · "
                + (to == from ? "الآية " + Arabic.digits(from) : "الآيات " + Arabic.digits(from) + "-" + Arabic.digits(to));
        TextView src = Ui.text(c, label, 11, Ui.MUTED);
        src.setPadding(0, Ui.dp(c, 8), 0, 0);
        card.addView(src);

        LinearLayout actions = Ui.row(c);
        actions.setPadding(0, Ui.dp(c, 10), 0, 0);
        final String favId = "a:" + surah + ":" + from;
        final TextView fav = Ui.chip(c, Prefs.isFav(c, favId) ? "♥ في المفضلة" : "♡ أضف للمفضلة", Prefs.isFav(c, favId));
        fav.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean added = Prefs.toggleFav(getContext(), favId);
                fav.setText(added ? "♥ في المفضلة" : "♡ أضف للمفضلة");
                fav.setBackground(added ? Ui.round(getContext(), Ui.SECOND, 14)
                        : Ui.stroke(getContext(), Ui.SOFT, Ui.LINE, 14, 1));
                fav.setTextColor(added ? Ui.ON_PRIMARY : Ui.SECOND);
            }
        });
        TextView open = Ui.chip(c, "اقرأ السورة", false);
        open.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent i = new Intent(getContext(), ReadingActivity.class);
                i.putExtra("surah", surah);
                i.putExtra("ayah", from);
                getContext().startActivity(i);
            }
        });
        actions.addView(fav);
        actions.addView(Ui.space(c, 6));
        actions.addView(open);
        card.addView(actions);
        return card;
    }

    private long dayNumber() {
        Calendar c = Calendar.getInstance();
        long utc = c.getTimeInMillis() + c.get(Calendar.ZONE_OFFSET) + c.get(Calendar.DST_OFFSET);
        return Math.floorDiv(utc, 86400000L);
    }

    private View prayerCard() {
        android.content.Context c = getContext();
        LinearLayout card = Ui.card(c);
        PrayerCalc.Time next = PrayerCalc.next(System.currentTimeMillis(),
                Prefs.lat(c), Prefs.lon(c), TimeZone.getDefault());
        card.addView(Ui.text(c, "الصلاة القادمة · " + Prefs.placeName(c), 11, Ui.MUTED));
        if (next == null) {
            card.addView(Ui.bold(c, "تعذّر حساب المواقيت", 15, Ui.TEXT));
            return card;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(next.at);
        LinearLayout row = Ui.row(c);
        row.addView(Ui.bold(c, next.name, 20, Ui.PRIMARY), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(Ui.bold(c, Arabic.clockSeconds(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND)), 16, Ui.TEXT));
        card.addView(row);
        card.addView(Ui.text(c, "بعد " + Arabic.countdown(next.at - System.currentTimeMillis()), 12, Ui.MUTED));
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                getContext().startActivity(new Intent(getContext(), PrayerActivity.class));
            }
        });
        return card;
    }

    private View continueCard() {
        android.content.Context c = getContext();
        int reciter = Prefs.lastReciter(c);
        if (reciter < 0 || reciter >= Data.reciters.size()) return null;
        LinearLayout card = Ui.card(c);
        card.setBackground(Ui.round(c, Ui.HERO, 14));
        card.addView(Ui.text(c, "تابع الاستماع", 11, Ui.SECOND));
        card.addView(Ui.bold(c, "سورة " + Data.surahName(Prefs.lastSurah(c)), 15, Ui.TEXT));
        card.addView(Ui.text(c, Data.reciters.get(reciter).name, 12, Ui.MUTED));
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                getContext().startActivity(new Intent(getContext(), PlayerActivity.class));
            }
        });
        return card;
    }

    private View grid() {
        android.content.Context c = getContext();
        LinearLayout wrap = Ui.column(c);
        wrap.addView(Ui.bold(c, "الأقسام", 15, Ui.TEXT));
        wrap.addView(Ui.space(c, 8));

        Object[][] tiles = {
                {"المصحف", "١١٤ سورة", null, 1},
                {"الاستماع", "١٦٣ قارئًا", null, 2},
                {"الأذكار", "١٣٥ بابًا", null, 3},
                {"المواقيت", "بالثواني", PrayerActivity.class, -1},
                {"أشهر التلاوات", "١٢ قارئًا", FamousActivity.class, -1},
                {"المفضلة", "المحفوظ", FavoritesActivity.class, -1},
                {"الختمة", "خطة ختم", KhatmaActivity.class, -1},
                {"السبحة", "عدّاد", TasbihActivity.class, -1},
                {"القبلة", "بوصلة", QiblaActivity.class, -1},
                {"الحفظ", "تكرار", HifzActivity.class, -1},
                {"الأحاديث", "١٠٦ حديثًا", HadithActivity.class, -1},
                {"أسماء الله", "٩٩ اسمًا", AsmaActivity.class, -1},
                {"البحث", "في كل المحتوى", SearchActivity.class, -1},
                {"التحميل", "بدون إنترنت", DownloadsActivity.class, -1},
                {"وردي اليومي", "قائمة اليوم", WirdActivity.class, -1},
        };

        for (int i = 0; i < tiles.length; i += 3) {
            LinearLayout row = Ui.row(c);
            for (int j = i; j < i + 3 && j < tiles.length; j++) {
                final Object[] t = tiles[j];
                LinearLayout tile = Ui.tile(c, (String) t[0], (String) t[1], new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        int tab = (Integer) t[3];
                        if (tab >= 0) main.openTab(tab);
                        else getContext().startActivity(new Intent(getContext(), (Class<?>) t[2]));
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(Ui.dp(c, 3), Ui.dp(c, 3), Ui.dp(c, 3), Ui.dp(c, 3));
                row.addView(tile, lp);
            }
            wrap.addView(row, Ui.match());
        }
        return wrap;
    }
}
