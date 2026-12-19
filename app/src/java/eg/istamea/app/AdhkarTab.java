package eg.istamea.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** Adhkar categories. */
public class AdhkarTab extends LinearLayout {

    private final Activity act;

    public AdhkarTab(Activity a) {
        super(a);
        this.act = a;
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);
        int p = Ui.dp(act, 12);
        setPadding(p, p, p, 0);

        TextView title = Ui.bold(act, "الأذكار والأدعية", 18, Ui.TEXT);
        addView(title);
        TextView note = Ui.text(act, Arabic.digits(Data.adhkar.size()) + " بابًا — كل ذكر بعدّاد، والعدد بيتحفظ لليوم", 12, Ui.MUTED);
        LinearLayout.LayoutParams nlp = Ui.match();
        nlp.bottomMargin = Ui.dp(act, 8);
        addView(note, nlp);

        LinearLayout wird = Ui.card(act);
        wird.setBackground(Ui.round(act, Ui.HERO, 14));
        wird.addView(Ui.text(act, "وردي اليومي", 11, Ui.SECOND));
        wird.addView(Ui.bold(act, "قائمة أذكار وأعمال اليوم", 14, Ui.TEXT));
        wird.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.startActivity(new Intent(act, WirdActivity.class));
            }
        });
        LinearLayout.LayoutParams wlp = Ui.match();
        wlp.bottomMargin = Ui.dp(act, 8);
        addView(wird, wlp);

        ListView list = new ListView(act);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setAdapter(new Adapter());
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent i = new Intent(act, AdhkarDetailActivity.class);
                i.putExtra("id", Data.adhkar.get(position).id);
                act.startActivity(i);
            }
        });
        addView(list, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private class Adapter extends BaseAdapter {
        @Override public int getCount() { return Data.adhkar.size(); }
        @Override public Object getItem(int i) { return Data.adhkar.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            Data.AdhkarSection s = Data.adhkar.get(position);
            LinearLayout row = Ui.row(act);
            row.setBackground(Ui.round(act, 0xFFFFFFFF, 12));
            int p = Ui.dp(act, 12);
            row.setPadding(p, p, p, p);

            LinearLayout titles = Ui.column(act);
            TextView name = Ui.bold(act, s.name, 15, Ui.TEXT);
            TextView count = Ui.text(act, Arabic.digits(s.items.size()) + " ذكر", 11, Ui.MUTED);
            titles.addView(name);
            titles.addView(count);

            TextView arrow = Ui.text(act, "›", 18, Ui.GOLD);
            arrow.setGravity(Gravity.CENTER);

            row.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(arrow);

            LinearLayout wrap = Ui.column(act);
            wrap.setPadding(0, Ui.dp(act, 3), 0, Ui.dp(act, 3));
            wrap.addView(row);
            return wrap;
        }
    }
}
