package eg.istamea.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** One adhkar section with a counter for every dhikr. */
public class AdhkarDetailActivity extends Activity {

    private int sectionId;
    private Data.AdhkarSection section;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);
        sectionId = getIntent().getIntExtra("id", 1);
        section = Data.section(sectionId);
        if (section == null && !Data.adhkar.isEmpty()) {
            section = Data.adhkar.get(0);
            sectionId = section.id;
        }

        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        LinearLayout header = Ui.row(this);
        header.setBackgroundColor(Ui.PRIMARY);
        int hp = Ui.dp(this, 12);
        header.setPadding(hp, hp, hp, hp);
        TextView back = Ui.text(this, "‹ رجوع", 14, 0xFFFFFFFF);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        LinearLayout titles = Ui.column(this);
        titles.addView(Ui.bold(this, section != null ? section.name : "الأذكار", 17, 0xFFFFFFFF));
        if (section != null) titles.addView(Ui.text(this, Arabic.digits(section.items.size()) + " ذكر", 11, 0xFFDCEBE5));
        header.addView(back);
        header.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, Ui.match());

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = Ui.column(this);
        int p = Ui.dp(this, 12);
        body.setPadding(p, p, p, Ui.dp(this, 24));

        if (section != null) {
            for (int i = 0; i < section.items.size(); i++) {
                body.addView(dhikrCard(section.items.get(i), i));
                body.addView(Ui.space(this, 8));
            }
            TextView reset = Ui.text(this, "تصفير عدّادات هذا الباب", 12, Ui.SECOND);
            reset.setGravity(Gravity.CENTER);
            reset.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            reset.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.resetSection(AdhkarDetailActivity.this, sectionId, section.items.size());
                    recreate();
                }
            });
            body.addView(reset);
        }

        scroll.addView(body);
        root.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private View dhikrCard(Data.Dhikr dhikr, final int index) {
        LinearLayout card = Ui.card(this);

        TextView text = Ui.text(this, dhikr.text, 17, Ui.TEXT);
        text.setTypeface(Ui.quran(this));
        text.setLineSpacing(Ui.dp(this, 6), 1f);
        card.addView(text);

        if (dhikr.source != null && !dhikr.source.isEmpty()) {
            TextView src = Ui.text(this, dhikr.source, 11, Ui.MUTED);
            src.setPadding(0, Ui.dp(this, 6), 0, 0);
            card.addView(src);
        }

        final int total = dhikr.repeat;
        final TextView counter = Ui.text(this, counterLabel(Prefs.dhikrCount(this, sectionId, index), total), 13, 0xFFFFFFFF);
        counter.setTypeface(Ui.uiBold(this));
        counter.setGravity(Gravity.CENTER);
        int px = Ui.dp(this, 16), py = Ui.dp(this, 8);
        counter.setPadding(px, py, px, py);
        counter.setBackground(Ui.round(this, Ui.SECOND, 20));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(this, 10);
        counter.setLayoutParams(clp);

        counter.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int now = Prefs.dhikrCount(AdhkarDetailActivity.this, sectionId, index);
                if (now >= total) {
                    Prefs.setDhikrCount(AdhkarDetailActivity.this, sectionId, index, 0);
                    now = 0;
                } else {
                    now++;
                    Prefs.setDhikrCount(AdhkarDetailActivity.this, sectionId, index, now);
                }
                counter.setText(counterLabel(now, total));
                counter.setBackground(Ui.round(AdhkarDetailActivity.this,
                        now >= total ? Ui.PRIMARY : Ui.SECOND, 20));
            }
        });

        LinearLayout bottom = Ui.row(this);
        bottom.addView(counter);
        bottom.addView(new View(this), Ui.lpW(0, 1, 1f));
        final String favId = "d:" + sectionId + ":" + index;
        final TextView save = Ui.chip(this, Prefs.isFav(this, favId) ? "♥ محفوظ" : "♡ احفظ", Prefs.isFav(this, favId));
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean added = Prefs.toggleFav(AdhkarDetailActivity.this, favId);
                save.setText(added ? "♥ محفوظ" : "♡ احفظ");
                save.setBackground(added ? Ui.round(AdhkarDetailActivity.this, Ui.SECOND, 14)
                        : Ui.stroke(AdhkarDetailActivity.this, Ui.SOFT, Ui.LINE, 14, 1));
                save.setTextColor(added ? Ui.ON_PRIMARY : Ui.SECOND);
            }
        });
        bottom.addView(save);
        card.addView(bottom);
        return card;
    }

    private String counterLabel(int now, int total) {
        return Arabic.digits(now) + " / " + Arabic.digits(total) + (now >= total ? "  ✓" : "");
    }
}
