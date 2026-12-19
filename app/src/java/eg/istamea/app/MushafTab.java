package eg.istamea.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** The mushaf: all 114 surahs with search and a continue-reading card. */
public class MushafTab extends LinearLayout {

    private final Activity act;
    private final List<Data.Surah> items = new ArrayList<>();
    private ListView list;
    private EditText search;

    public MushafTab(Activity a) {
        super(a);
        this.act = a;
        build();
        reload("");
    }

    private void build() {
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);
        int p = Ui.dp(act, 12);
        setPadding(p, p, p, 0);

        int last = Prefs.readSurah(act);
        LinearLayout card = Ui.card(act);
        card.setBackground(Ui.round(act, Ui.HERO, 14));
        card.addView(Ui.text(act, "تابع القراءة", 11, Ui.SECOND));
        card.addView(Ui.bold(act, "سورة " + Data.surahName(last), 15, Ui.TEXT));
        card.addView(Ui.text(act, Arabic.digits(Data.surah(last).ayahs) + " آية", 11, Ui.MUTED));
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent i = new Intent(act, ReadingActivity.class);
                i.putExtra("surah", Prefs.readSurah(act));
                act.startActivity(i);
            }
        });
        LinearLayout.LayoutParams clp = Ui.match();
        clp.bottomMargin = Ui.dp(act, 10);
        addView(card, clp);

        search = new EditText(act);
        search.setHint("ابحث عن سورة");
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setTypeface(Ui.ui(act));
        search.setTextColor(Ui.TEXT);
        search.setHintTextColor(Ui.MUTED);
        search.setBackground(Ui.round(act, Ui.CARD, 14));
        search.setPadding(Ui.dp(act, 12), Ui.dp(act, 8), Ui.dp(act, 12), Ui.dp(act, 8));
        search.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LinearLayout.LayoutParams slp = Ui.match();
        slp.bottomMargin = Ui.dp(act, 6);
        addView(search, slp);
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { reload(s.toString()); }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });

        list = new ListView(act);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setAdapter(new Adapter());
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent i = new Intent(act, ReadingActivity.class);
                i.putExtra("surah", items.get(position).number);
                act.startActivity(i);
            }
        });
        addView(list, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void reload(String q) {
        items.clear();
        String query = q.trim();
        for (Data.Surah s : Data.surahs) {
            if (!query.isEmpty() && !s.name.contains(query) && !Arabic.digits(s.number).contains(query)
                    && !String.valueOf(s.number).contains(query)) continue;
            items.add(s);
        }
        if (list != null && list.getAdapter() instanceof BaseAdapter) ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
    }

    private class Adapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int i) { return items.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            Data.Surah s = items.get(position);
            LinearLayout row = Ui.row(act);
            row.setBackground(Ui.round(act, Ui.CARD, 12));
            int p = Ui.dp(act, 12);
            row.setPadding(p, p, p, p);

            TextView num = Ui.text(act, Arabic.digits(s.number), 12, Ui.GOLD);
            num.setGravity(Gravity.CENTER);
            num.setWidth(Ui.dp(act, 32));

            LinearLayout titles = Ui.column(act);
            titles.addView(Ui.bold(act, "سورة " + s.name, 15, Ui.TEXT));
            titles.addView(Ui.text(act, Arabic.digits(s.ayahs) + " آية", 11, Ui.MUTED));

            row.addView(num);
            row.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout wrap = Ui.column(act);
            wrap.setPadding(0, Ui.dp(act, 3), 0, Ui.dp(act, 3));
            wrap.addView(row);
            return wrap;
        }
    }
}
