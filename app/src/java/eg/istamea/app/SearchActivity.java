package eg.istamea.app;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Search across surahs, ayat, adhkar, hadith, names and reciters. */
public class SearchActivity extends BaseActivity {

    private LinearLayout results;
    private EditText field;

    @Override protected void build() {
        setHeader("البحث", "في المصحف والأذكار والأحاديث والأسماء");

        field = new EditText(this);
        field.setHint("اكتب كلمة…");
        field.setTextSize(15);
        field.setSingleLine(true);
        field.setTypeface(Ui.ui(this));
        field.setTextColor(Ui.TEXT);
        field.setHintTextColor(Ui.MUTED);
        field.setBackground(Ui.round(this, Ui.CARD, 14));
        field.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        field.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LinearLayout.LayoutParams flp = Ui.match();
        flp.setMargins(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 6));
        body.addView(field, flp);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { search(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });

        ScrollView scroll = new ScrollView(this);
        results = Ui.column(this);
        int p = Ui.dp(this, 12);
        results.setPadding(p, 0, p, Ui.dp(this, 24));
        scroll.addView(results);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void search(String raw) {
        results.removeAllViews();
        final String q = normalize(raw);
        if (q.length() < 2) {
            TextView hint = Ui.text(this, "اكتب حرفين على الأقل. البحث بيشتغل في السور والآيات والأذكار والأحاديث وأسماء الله والقرّاء.", 13, Ui.MUTED);
            hint.setPadding(0, Ui.dp(this, 20), 0, 0);
            results.addView(hint);
            return;
        }

        int total = 0;

        // surahs
        List<Data.Surah> surahHits = new ArrayList<>();
        for (Data.Surah s : Data.surahs) if (normalize(s.name).contains(q)) surahHits.add(s);
        if (!surahHits.isEmpty()) {
            results.addView(title("سور", surahHits.size()));
            for (final Data.Surah s : surahHits) {
                LinearLayout item = Ui.item(this, "سورة " + s.name, Arabic.digits(s.ayahs) + " آية", "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i = new Intent(SearchActivity.this, ReadingActivity.class);
                        i.putExtra("surah", s.number);
                        startActivity(i);
                    }
                });
                results.addView(Ui.wrapped(this, item));
                total++;
            }
        }

        // ayat
        int shown = 0;
        for (Data.QuranSurah s : Data.quran) {
            for (int i = 0; i < s.ayahs.size() && shown < 25; i++) {
                String text = s.ayahs.get(i);
                if (!normalize(text).contains(q)) continue;
                final int surah = s.n, ayah = i + 1;
                String snippet = text.length() > 110 ? text.substring(0, 110) + "…" : text;
                LinearLayout item = Ui.item(this, "سورة " + Data.surahName(s.n) + " · " + Arabic.digits(ayah), snippet, "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i2 = new Intent(SearchActivity.this, ReadingActivity.class);
                        i2.putExtra("surah", surah);
                        i2.putExtra("ayah", ayah);
                        startActivity(i2);
                    }
                });
                if (shown == 0) results.addView(title("آيات", -1));
                results.addView(Ui.wrapped(this, item));
                shown++;
                total++;
            }
            if (shown >= 25) break;
        }

        // adhkar
        int adh = 0;
        for (Data.AdhkarSection sec : Data.adhkar) {
            for (int i = 0; i < sec.items.size() && adh < 15; i++) {
                Data.Dhikr d = sec.items.get(i);
                if (!normalize(d.text).contains(q) && !normalize(sec.name).contains(q)) continue;
                final int secId = sec.id;
                String snippet = d.text.length() > 110 ? d.text.substring(0, 110) + "…" : d.text;
                LinearLayout item = Ui.item(this, sec.name, snippet, "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i2 = new Intent(SearchActivity.this, AdhkarDetailActivity.class);
                        i2.putExtra("id", secId);
                        startActivity(i2);
                    }
                });
                if (adh == 0) results.addView(title("أذكار", -1));
                results.addView(Ui.wrapped(this, item));
                adh++;
                total++;
            }
            if (adh >= 15) break;
        }

        // hadith
        int hd = 0;
        for (Data.HadithSet set : Data.hadith) {
            for (int i = 0; i < set.items.size() && hd < 10; i++) {
                Data.Hadith h = set.items.get(i);
                if (!normalize(h.text).contains(q)) continue;
                final String setId = set.id;
                String snippet = h.text.length() > 110 ? h.text.substring(0, 110) + "…" : h.text;
                LinearLayout item = Ui.item(this, set.name, snippet, "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i2 = new Intent(SearchActivity.this, HadithActivity.class);
                        i2.putExtra("set", setId);
                        startActivity(i2);
                    }
                });
                if (hd == 0) results.addView(title("أحاديث", -1));
                results.addView(Ui.wrapped(this, item));
                hd++;
                total++;
            }
            if (hd >= 10) break;
        }

        // asma
        int nm = 0;
        for (int i = 0; i < Data.asma.size() && nm < 10; i++) {
            Data.Asma a = Data.asma.get(i);
            if (!normalize(a.name).contains(q) && !normalize(a.meaning).contains(q)) continue;
            LinearLayout item = Ui.item(this, a.name, a.meaning, "›");
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { startActivity(new Intent(SearchActivity.this, AsmaActivity.class)); }
            });
            if (nm == 0) results.addView(title("أسماء الله", -1));
            results.addView(Ui.wrapped(this, item));
            nm++;
            total++;
        }

        // reciters
        int rc = 0;
        for (final Data.Reciter r : Data.reciters) {
            if (!normalize(r.name).contains(q)) continue;
            if (rc == 0) results.addView(title("قرّاء", -1));
            LinearLayout item = Ui.item(this, r.name, "j".equals(r.mode) ? "تجويد" : "ترتيل", "›");
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Player.get(SearchActivity.this).play(Data.reciters.indexOf(r), 1);
                    startActivity(new Intent(SearchActivity.this, PlayerActivity.class));
                }
            });
            results.addView(Ui.wrapped(this, item));
            rc++;
            total++;
            if (rc >= 10) break;
        }

        if (total == 0) {
            TextView empty = Ui.text(this, "مفيش نتائج لـ «" + raw.trim() + "»", 13, Ui.MUTED);
            empty.setPadding(0, Ui.dp(this, 20), 0, 0);
            results.addView(empty);
        }
    }

    private TextView title(String text, int count) {
        TextView t = Ui.bold(this, count > 0 ? text + " (" + Arabic.digits(count) + ")" : text, 14, Ui.PRIMARY);
        t.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 6));
        return t;
    }

    /** Strip diacritics and unify alef/ya/ta-marbuta so search ignores them. */
    private String normalize(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]", "")
                .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
                .replace('ة', 'ه').replace('ى', 'ي')
                .replace('﴿', ' ').replace('﴾', ' ')
                .trim();
    }
}
