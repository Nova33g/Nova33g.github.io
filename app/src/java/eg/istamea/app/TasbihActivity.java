package eg.istamea.app;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tasbih counter with presets and targets. */
public class TasbihActivity extends BaseActivity {

    private static final String[] PHRASES = {
            "سبحان الله", "الحمد لله", "لا إله إلا الله", "الله أكبر", "أستغفر الله",
            "اللهم صل وسلم على نبينا محمد"
    };
    private static final int[] TARGETS = {33, 100, 0};

    private TextView countView, totalView, phraseView;
    private LinearLayout phraseRow, targetRow;
    private int index, count, total, target;

    @Override protected void build() {
        index = Prefs.tasbihIndex(this);
        count = Prefs.tasbihCount(this);
        total = Prefs.tasbihTotal(this);
        target = Prefs.tasbihTarget(this);

        setHeader("السبحة", "عدّاد التسبيح");
        headerAction("تصفير").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                count = 0;
                save();
                render();
            }
        });

        LinearLayout wrap = Ui.column(this);
        int p = Ui.dp(this, 14);
        wrap.setPadding(p, p, p, p);

        phraseRow = Ui.row(this);
        targetRow = Ui.row(this);
        wrap.addView(phraseRow);
        wrap.addView(Ui.space(this, 14));

        LinearLayout card = Ui.card(this);
        card.setGravity(Gravity.CENTER);
        phraseView = Ui.bold(this, PHRASES[index], 20, Ui.PRIMARY);
        phraseView.setGravity(Gravity.CENTER);
        phraseView.setTypeface(Ui.quran(this));
        countView = Ui.bold(this, Arabic.digits(count), 56, Ui.TEXT);
        countView.setGravity(Gravity.CENTER);
        totalView = Ui.text(this, "", 12, Ui.MUTED);
        totalView.setGravity(Gravity.CENTER);

        TextView tap = Ui.bold(this, "اضغط للعدّ", 15, Ui.ON_PRIMARY);
        tap.setGravity(Gravity.CENTER);
        tap.setBackground(Ui.round(this, Ui.PRIMARY, 40));
        tap.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 18));
        tap.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                count++;
                total++;
                if (target > 0 && count > target) count = 1;
                save();
                render();
                if (target > 0 && count == target) toast("تمّ العدد — تقبّل الله");
            }
        });

        card.addView(phraseView);
        card.addView(Ui.space(this, 8));
        card.addView(countView);
        card.addView(Ui.space(this, 4));
        card.addView(totalView);
        card.addView(Ui.space(this, 16));
        card.addView(tap, Ui.match());
        wrap.addView(card);
        wrap.addView(Ui.space(this, 12));
        wrap.addView(targetRow);

        body.addView(wrap, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
    }

    private void save() { Prefs.setTasbih(this, index, count, total, target); }

    private void render() {
        if (phraseView == null) return;
        phraseView.setText(PHRASES[index]);
        countView.setText(Arabic.digits(count));
        totalView.setText("الإجمالي اليوم: " + Arabic.digits(total));

        phraseRow.removeAllViews();
        for (int i = 0; i < PHRASES.length; i++) {
            final int which = i;
            TextView chip = Ui.chip(this, PHRASES[i], i == index);
            chip.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    index = which;
                    count = 0;
                    save();
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 2), Ui.dp(this, 2), Ui.dp(this, 2), Ui.dp(this, 2));
            phraseRow.addView(chip, lp);
        }

        targetRow.removeAllViews();
        for (int i = 0; i < TARGETS.length; i++) {
            final int t = TARGETS[i];
            TextView chip = Ui.chip(this, t == 0 ? "بلا حد" : Arabic.digits(t), t == target);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    target = t;
                    count = 0;
                    save();
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
            targetRow.addView(chip, lp);
        }
    }
}
