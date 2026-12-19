package eg.istamea.app;

import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Saved ayat, surahs and adhkar. */
public class FavoritesActivity extends BaseActivity {

    private LinearLayout list;

    @Override protected void build() {
        setHeader("المفضلة", null);
        headerAction("مسح الكل").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(FavoritesActivity.this);
                b.setMessage("تمسح كل المفضلة؟");
                b.setPositiveButton("امسح", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        for (String id : Prefs.favs(FavoritesActivity.this)) Prefs.removeFav(FavoritesActivity.this, id);
                        render();
                    }
                });
                b.setNegativeButton("إلغاء", null);
                b.show();
            }
        });

        ScrollView scroll = new ScrollView(this);
        list = Ui.column(this);
        int p = Ui.dp(this, 12);
        list.setPadding(p, p, p, Ui.dp(this, 24));
        scroll.addView(list);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
    }

    private void render() {
        list.removeAllViews();
        List<String> ayat = new ArrayList<>(), suwar = new ArrayList<>(), adhkar = new ArrayList<>();
        for (String id : Prefs.favs(this)) {
            if (id.startsWith("a:")) ayat.add(id);
            else if (id.startsWith("s:")) suwar.add(id);
            else if (id.startsWith("d:")) adhkar.add(id);
        }
        java.util.Collections.sort(ayat);
        java.util.Collections.sort(suwar);
        java.util.Collections.sort(adhkar);

        if (ayat.isEmpty() && suwar.isEmpty() && adhkar.isEmpty()) {
            TextView empty = Ui.text(this, "مفيش حاجة محفوظة لسه.\nمن المصحف اضغط على أي آية واختار «أضف للمفضلة»، ومن الأذكار هتلاقي زرار الحفظ.", 14, Ui.MUTED);
            empty.setPadding(0, Ui.dp(this, 30), 0, 0);
            list.addView(empty);
            return;
        }

        if (!ayat.isEmpty()) {
            list.addView(sectionTitle("آيات محفوظة", ayat.size()));
            for (final String id : ayat) {
                String[] parts = id.split(":");
                final int surah = Integer.parseInt(parts[1]);
                final int ayah = Integer.parseInt(parts[2]);
                Data.QuranSurah s = Data.quran(surah);
                String text = ayah <= s.ayahs.size() ? s.ayahs.get(ayah - 1) : "";
                LinearLayout item = Ui.item(this, "سورة " + Data.surahName(surah) + " · " + Arabic.digits(ayah),
                        shorten(text), "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i = new Intent(FavoritesActivity.this, ReadingActivity.class);
                        i.putExtra("surah", surah);
                        i.putExtra("ayah", ayah);
                        startActivity(i);
                    }
                });
                list.addView(Ui.wrapped(this, item));
            }
        }

        if (!suwar.isEmpty()) {
            list.addView(sectionTitle("سور محفوظة", suwar.size()));
            for (final String id : suwar) {
                final int n = Integer.parseInt(id.substring(2));
                LinearLayout item = Ui.item(this, "سورة " + Data.surahName(n),
                        Arabic.digits(Data.surah(n).ayahs) + " آية", "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i = new Intent(FavoritesActivity.this, ReadingActivity.class);
                        i.putExtra("surah", n);
                        startActivity(i);
                    }
                });
                list.addView(Ui.wrapped(this, item));
            }
        }

        if (!adhkar.isEmpty()) {
            list.addView(sectionTitle("أذكار محفوظة", adhkar.size()));
            for (final String id : adhkar) {
                String[] parts = id.split(":");
                final int sec = Integer.parseInt(parts[1]);
                int idx = Integer.parseInt(parts[2]);
                Data.AdhkarSection section = Data.section(sec);
                if (section == null || idx >= section.items.size()) continue;
                LinearLayout item = Ui.item(this, section.name, shorten(section.items.get(idx).text), "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i = new Intent(FavoritesActivity.this, AdhkarDetailActivity.class);
                        i.putExtra("id", sec);
                        startActivity(i);
                    }
                });
                list.addView(Ui.wrapped(this, item));
            }
        }
    }

    private TextView sectionTitle(String title, int count) {
        TextView t = Ui.bold(this, title + " (" + Arabic.digits(count) + ")", 14, Ui.PRIMARY);
        t.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 6));
        return t;
    }

    private String shorten(String text) {
        if (text == null) return "";
        return text.length() > 90 ? text.substring(0, 90) + "…" : text;
    }
}
