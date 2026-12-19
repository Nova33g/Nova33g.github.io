package eg.istamea.app;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Set;

/** Khatma: a plan to finish the Quran in N days, one page at a time. */
public class KhatmaActivity extends BaseActivity {

    private static final int[] PLANS = {7, 15, 30, 60, 90};

    private LinearLayout planRow, pageBox, progressBox;
    private int plan;

    @Override protected void build() {
        plan = Prefs.khatmaPlan(this);
        if (Prefs.khatmaStart(this) == 0) Prefs.setKhatmaStart(this, System.currentTimeMillis());
        setHeader("الختمة", "خطة ختم القرآن");

        ScrollView scroll = new ScrollView(this);
        LinearLayout body2 = Ui.column(this);
        int p = Ui.dp(this, 12);
        body2.setPadding(p, p, p, Ui.dp(this, 24));

        planRow = Ui.row(this);
        body2.addView(planRow);
        body2.addView(Ui.space(this, 12));

        progressBox = Ui.column(this);
        body2.addView(progressBox);
        body2.addView(Ui.space(this, 10));

        pageBox = Ui.column(this);
        body2.addView(pageBox);

        scroll.addView(body2);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
    }

    private void render() {
        planRow.removeAllViews();
        for (int days : PLANS) {
            final int d = days;
            TextView chip = Ui.chip(this, days == 7 ? "أسبوع" : Arabic.digits(days) + " يومًا", d == plan);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    plan = d;
                    Prefs.setKhatmaPlan(KhatmaActivity.this, d);
                    Prefs.setKhatmaStart(KhatmaActivity.this, System.currentTimeMillis());
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            planRow.addView(chip, lp);
        }

        int perDay = (int) Math.ceil(Data.PAGE_COUNT / (double) plan);
        long start = Prefs.khatmaStart(this);
        int dayIndex = (int) ((System.currentTimeMillis() - start) / 86400000L) + 1;
        if (dayIndex < 1) dayIndex = 1;
        if (dayIndex > plan) dayIndex = plan;
        int from = (dayIndex - 1) * perDay + 1;
        int to = Math.min(dayIndex * perDay, Data.PAGE_COUNT);
        int page = Prefs.khatmaPage(this);
        if (page < from || page > to) page = Math.min(Math.max(from, page), to);

        Set<String> done = Prefs.khatmaDone(this);

        progressBox.removeAllViews();
        LinearLayout card = Ui.card(this);
        card.addView(Ui.text(this, "يوم " + Arabic.digits(dayIndex) + " من " + Arabic.digits(plan)
                + " · " + Arabic.digits(perDay) + " صفحة يوميًا", 12, Ui.MUTED));
        card.addView(Ui.bold(this, "صفحات اليوم: " + Arabic.digits(from) + " - " + Arabic.digits(to), 15, Ui.TEXT));
        int doneToday = 0;
        for (int i = from; i <= to; i++) if (done.contains("p" + i)) doneToday++;
        card.addView(Ui.text(this, "خلصت " + Arabic.digits(doneToday) + " من " + Arabic.digits(to - from + 1)
                + " · إجمالي الختمة " + Arabic.digits(done.size()) + " / " + Arabic.digits(Data.PAGE_COUNT), 12, Ui.MUTED));
        LinearLayout bar = Ui.row(this);
        bar.setBackground(Ui.round(this, Ui.SOFT, 6));
        bar.setPadding(0, 0, 0, 0);
        View fill = new View(this);
        fill.setBackground(Ui.round(this, Ui.PRIMARY, 6));
        int height = Ui.dp(this, 8);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, height,
                Math.max(0.01f, done.size() / (float) Data.PAGE_COUNT));
        bar.addView(fill, flp);
        LinearLayout.LayoutParams blp = Ui.match();
        blp.topMargin = Ui.dp(this, 8);
        card.addView(bar, blp);
        progressBox.addView(card);

        pageBox.removeAllViews();
        LinearLayout pageCard = Ui.card(this);
        pageCard.addView(Ui.bold(this, "صفحة " + Arabic.digits(page), 15, Ui.PRIMARY));
        pageCard.addView(Ui.space(this, 6));
        pageCard.addView(pageText(page));
        LinearLayout actions = Ui.row(this);
        actions.setPadding(0, Ui.dp(this, 10), 0, 0);
        TextView prev = Ui.chip(this, "‹ السابقة", false);
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int pg = Prefs.khatmaPage(KhatmaActivity.this);
                if (pg > 1) { Prefs.setKhatmaPage(KhatmaActivity.this, pg - 1); render(); }
            }
        });
        TextView doneBtn = Ui.chip(this, "تم — التالية", true);
        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int pg = Prefs.khatmaPage(KhatmaActivity.this);
                Set<String> d = Prefs.khatmaDone(KhatmaActivity.this);
                d.add("p" + pg);
                Prefs.setKhatmaDone(KhatmaActivity.this, d);
                if (pg < Data.PAGE_COUNT) Prefs.setKhatmaPage(KhatmaActivity.this, pg + 1);
                render();
            }
        });
        TextView next = Ui.chip(this, "التالية ›", false);
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int pg = Prefs.khatmaPage(KhatmaActivity.this);
                if (pg < Data.PAGE_COUNT) { Prefs.setKhatmaPage(KhatmaActivity.this, pg + 1); render(); }
            }
        });
        actions.addView(prev, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        actions.addView(doneBtn, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        actions.addView(next, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        pageCard.addView(actions);
        pageBox.addView(pageCard);
    }

    private TextView pageText(int page) {
        StringBuilder sb = new StringBuilder();
        int surah = Data.pageSurah[page], ayah = Data.pageAyah[page];
        int endSurah = page < Data.PAGE_COUNT ? Data.pageSurah[page + 1] : 114;
        int endAyah = page < Data.PAGE_COUNT ? Data.pageAyah[page + 1] : 999;
        int guard = 0;
        while (guard++ < 60) {
            Data.QuranSurah qs = Data.quran(surah);
            if (qs == null) break;
            if (surah != endSurah) {
                sb.append("\n").append("سورة ").append(Data.surahName(surah)).append("\n");
                for (int i = ayah; i <= qs.ayahs.size(); i++) {
                    sb.append(qs.ayahs.get(i - 1)).append(" ﴿").append(Arabic.digits(i)).append("﴾ ");
                }
                surah++;
                ayah = 1;
            } else {
                for (int i = ayah; i < endAyah && i <= qs.ayahs.size(); i++) {
                    sb.append(qs.ayahs.get(i - 1)).append(" ﴿").append(Arabic.digits(i)).append("﴾ ");
                }
                break;
            }
        }
        TextView tv = Ui.text(this, sb.toString().trim(), 18, Ui.TEXT);
        tv.setTypeface(Ui.quran(this));
        tv.setLineSpacing(Ui.dp(this, 8), 1f);
        return tv;
    }
}
