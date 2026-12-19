package eg.istamea.app;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;

/** Reading habit: pages read per day and the streak. */
public class TrackActivity extends BaseActivity {

    private LinearLayout box;

    @Override protected void build() {
        setHeader("وردي اليومي", "صفحات القراءة والأيام المتتالية");
        ScrollView scroll = new ScrollView(this);
        box = Ui.column(this);
        int p = Ui.dp(this, 12);
        box.setPadding(p, p, p, Ui.dp(this, 24));
        scroll.addView(box);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
    }

    private void render() {
        box.removeAllViews();
        int today = Prefs.stat(this, "pages:" + dayKey(0));
        int streak = streak();
        int total = Prefs.stat(this, "pages:total");

        LinearLayout card = Ui.card(this);
        card.addView(Ui.bold(this, Arabic.digits(today) + " صفحة النهارده", 20, Ui.PRIMARY));
        card.addView(Ui.text(this, "أطول سلسلة متتالية: " + Arabic.digits(streak) + " يوم · إجمالي "
                + Arabic.digits(total) + " صفحة", 12, Ui.MUTED));
        box.addView(card);
        box.addView(Ui.space(this, 10));

        LinearLayout add = Ui.row(this);
        for (final int n : new int[]{1, 5, 10}) {
            TextView chip = Ui.chip(this, "+ " + Arabic.digits(n) + " صفحة", false);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    for (int i = 0; i < n; i++) {
                        Prefs.bumpStat(TrackActivity.this, "pages:" + dayKey(0));
                        Prefs.bumpStat(TrackActivity.this, "pages:total");
                    }
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
            add.addView(chip, lp);
        }
        box.addView(add);
        box.addView(Ui.space(this, 12));

        LinearLayout week = Ui.card(this);
        week.addView(Ui.bold(this, "آخر ٧ أيام", 14, Ui.TEXT));
        for (int i = 6; i >= 0; i--) {
            int pages = Prefs.stat(this, "pages:" + dayKey(i));
            LinearLayout row = Ui.row(this);
            row.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            row.addView(Ui.text(this, dayLabel(i), 13, Ui.TEXT), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(Ui.text(this, pages > 0 ? Arabic.digits(pages) + " صفحة" : "—", 12,
                    pages > 0 ? Ui.SECOND : Ui.MUTED));
            week.addView(row);
        }
        box.addView(week);
    }

    private String dayKey(int daysAgo) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -daysAgo);
        return c.get(Calendar.YEAR) + "-" + (c.get(Calendar.MONTH) + 1) + "-" + c.get(Calendar.DAY_OF_MONTH);
    }

    private String dayLabel(int daysAgo) {
        if (daysAgo == 0) return "النهارده";
        if (daysAgo == 1) return "امبارح";
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -daysAgo);
        String[] names = {"الأحد", "الاتنين", "الثلاثا", "الأربع", "الخميس", "الجمعة", "السبت"};
        return names[c.get(Calendar.DAY_OF_WEEK) - 1];
    }

    private int streak() {
        int streak = 0;
        for (int i = 0; i < 400; i++) {
            int pages = Prefs.stat(this, "pages:" + dayKey(i));
            if (pages > 0) streak++;
            else if (i > 0) break;
        }
        return streak;
    }
}
