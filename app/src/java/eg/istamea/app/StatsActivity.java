package eg.istamea.app;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** What you listen to most, kept on the device. */
public class StatsActivity extends BaseActivity {

    @Override protected void build() {
        setHeader("إحصائيات استماعي", "على الجهاز فقط");

        ScrollView scroll = new ScrollView(this);
        LinearLayout body2 = Ui.column(this);
        int p = Ui.dp(this, 12);
        body2.setPadding(p, p, p, Ui.dp(this, 24));

        List<int[]> surahs = new ArrayList<>();
        List<int[]> reciters = new ArrayList<>();
        int total = 0;
        for (Data.Surah s : Data.surahs) {
            int n = Prefs.stat(this, "surah:" + s.number);
            if (n > 0) { surahs.add(new int[]{s.number, n}); total += n; }
        }
        for (int i = 0; i < Data.reciters.size(); i++) {
            int n = Prefs.stat(this, "reciter:" + i);
            if (n > 0) reciters.add(new int[]{i, n});
        }
        Comparator<int[]> byCount = new Comparator<int[]>() {
            @Override public int compare(int[] a, int[] b) { return b[1] - a[1]; }
        };
        Collections.sort(surahs, byCount);
        Collections.sort(reciters, byCount);

        LinearLayout head = Ui.card(this);
        head.addView(Ui.bold(this, Arabic.digits(total) + " مرة تشغيل", 18, Ui.PRIMARY));
        head.addView(Ui.text(this, "الإحصائية بتتحفظ على موبايلك ومش بتتبعت لأي مكان.", 11, Ui.MUTED));
        body2.addView(head);
        body2.addView(Ui.space(this, 10));

        body2.addView(section("أكثر السور", surahs, true));
        body2.addView(Ui.space(this, 10));
        body2.addView(section("أكثر القرّاء", reciters, false));

        scroll.addView(body2);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private View section(String title, List<int[]> rows, final boolean isSurah) {
        LinearLayout card = Ui.card(this);
        card.addView(Ui.bold(this, title, 15, Ui.TEXT));
        card.addView(Ui.space(this, 6));
        if (rows.isEmpty()) {
            card.addView(Ui.text(this, "لسه مفيش استماع مسجّل", 12, Ui.MUTED));
            return card;
        }
        int shown = 0;
        for (final int[] row : rows) {
            if (shown++ >= 10) break;
            LinearLayout line = Ui.row(this);
            line.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));
            String label = isSurah ? "سورة " + Data.surahName(row[0]) : Data.reciters.get(row[0]).name;
            line.addView(Ui.text(this, Arabic.digits(shown) + ". " + label, 14, Ui.TEXT),
                    Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            line.addView(Ui.text(this, Arabic.digits(row[1]) + " مرة", 12, Ui.MUTED));
            line.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (isSurah) {
                        android.content.Intent i = new android.content.Intent(StatsActivity.this, ReadingActivity.class);
                        i.putExtra("surah", row[0]);
                        startActivity(i);
                    } else {
                        Player.get(StatsActivity.this).play(row[0], 1);
                        startActivity(new android.content.Intent(StatsActivity.this, PlayerActivity.class));
                    }
                }
            });
            card.addView(line);
        }
        return card;
    }
}
