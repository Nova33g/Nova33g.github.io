package eg.istamea.app;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Set;

/** Daily wird checklist, reset each day. */
public class WirdActivity extends BaseActivity {

    private LinearLayout list;

    @Override protected void build() {
        setHeader("وردي اليومي", "علّم على اللي خلصته");
        headerAction("يوم جديد").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.setWirdDone(WirdActivity.this, new java.util.HashSet<String>());
                render();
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
        final Set<String> done = Prefs.wirdDone(this);

        LinearLayout head = Ui.card(this);
        head.addView(Ui.bold(this, "وردك النهارده", 16, Ui.PRIMARY));
        head.addView(Ui.text(this, Arabic.digits(done.size()) + " من " + Arabic.digits(Data.wird.size()) + " خلصت", 12, Ui.MUTED));
        list.addView(head);
        list.addView(Ui.space(this, 8));

        for (final Data.WirdItem item : Data.wird) {
            boolean on = done.contains(item.id);
            LinearLayout row = Ui.row(this);
            row.setBackground(Ui.round(this, on ? Ui.HERO : Ui.CARD, 12));
            int p = Ui.dp(this, 12);
            row.setPadding(p, p, p, p);

            TextView box = Ui.text(this, on ? "✓" : "", 15, Ui.ON_PRIMARY);
            box.setGravity(Gravity.CENTER);
            box.setBackground(Ui.round(this, on ? Ui.PRIMARY : Ui.SOFT, 8));
            box.setWidth(Ui.dp(this, 30));
            box.setHeight(Ui.dp(this, 30));

            LinearLayout titles = Ui.column(this);
            titles.addView(Ui.bold(this, item.name, 15, Ui.TEXT));
            titles.addView(Ui.text(this, item.detail, 11, Ui.MUTED));

            row.addView(box);
            row.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Set<String> d = Prefs.wirdDone(WirdActivity.this);
                    if (d.contains(item.id)) d.remove(item.id); else d.add(item.id);
                    Prefs.setWirdDone(WirdActivity.this, d);
                    render();
                }
            });
            list.addView(Ui.wrapped(this, row));
        }

        TextView note = Ui.text(this, "الورد بيتصفّر لوحده كل يوم.", 11, Ui.MUTED);
        note.setPadding(0, Ui.dp(this, 12), 0, 0);
        list.addView(note);
    }
}
