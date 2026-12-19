package eg.istamea.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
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

/** Reciter list with the ترتيل/تجويد choice and a search box. */
public class QuranTab extends LinearLayout {

    private final Activity act;
    private String mode;
    private EditText search;
    private ListView list;
    private TextView pillMurattal, pillMujawwad;
    private final List<Data.Reciter> items = new ArrayList<>();
    private final List<Integer> globalIndex = new ArrayList<>();

    public QuranTab(Activity a) {
        super(a);
        this.act = a;
        this.mode = Prefs.mode(a);
        build();
        reload("");
    }

    private void build() {
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);
        int p = Ui.dp(act, 12);
        setPadding(p, p, p, 0);

        // continue card
        final int last = Prefs.lastReciter(act);
        if (last >= 0 && last < Data.reciters.size()) {
            LinearLayout card = Ui.card(act);
            card.setBackground(Ui.round(act, 0xFFE7EFEA, 14));
            TextView t = Ui.bold(act, "تابع الاستماع", 13, Ui.SECOND);
            TextView s = Ui.text(act, "سورة " + Data.surah(Prefs.lastSurah(act)).name + " — "
                    + Data.reciters.get(last).name, 15, Ui.TEXT);
            card.addView(t);
            card.addView(s);
            card.setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) { act.startActivity(new Intent(act, PlayerActivity.class)); }
            });
            LinearLayout.LayoutParams lp = Ui.match();
            lp.bottomMargin = Ui.dp(act, 10);
            addView(card, lp);
        }

        // mode toggle with counts
        LinearLayout toggle = Ui.row(act);
        pillMurattal = Ui.pill(act, "ترتيل " + Arabic.digits(Data.countMode("m")), "m".equals(mode));
        pillMujawwad = Ui.pill(act, "تجويد " + Arabic.digits(Data.countMode("j")), "j".equals(mode));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        pillLp.setMargins(Ui.dp(act, 3), 0, Ui.dp(act, 3), 0);
        toggle.addView(pillMurattal, pillLp);
        LinearLayout.LayoutParams pillLp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        pillLp2.setMargins(Ui.dp(act, 3), 0, Ui.dp(act, 3), 0);
        toggle.addView(pillMujawwad, pillLp2);
        addView(toggle, Ui.match());

        pillMurattal.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View v) { setMode("m"); }
        });
        pillMujawwad.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View v) { setMode("j"); }
        });

        // search
        search = new EditText(act);
        search.setHint("ابحث باسم القارئ");
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setTypeface(Ui.ui(act));
        search.setTextColor(Ui.TEXT);
        search.setHintTextColor(Ui.MUTED);
        search.setBackground(Ui.round(act, 0xFFFFFFFF, 14));
        search.setPadding(Ui.dp(act, 12), Ui.dp(act, 8), Ui.dp(act, 12), Ui.dp(act, 8));
        search.setTextDirection(View.TEXT_DIRECTION_RTL);
        search.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LinearLayout.LayoutParams slp = Ui.match();
        slp.topMargin = Ui.dp(act, 10);
        slp.bottomMargin = Ui.dp(act, 6);
        addView(search, slp);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { reload(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });

        list = new ListView(act);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setAdapter(new ReciterAdapter());
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent i = new Intent(act, SurahListActivity.class);
                i.putExtra("reciter", globalIndex.get(position));
                act.startActivity(i);
            }
        });
        addView(list, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void setMode(String m) {
        mode = m;
        Prefs.setMode(act, m);
        pillMurattal.setBackground("m".equals(m) ? Ui.round(act, Ui.PRIMARY, 18) : Ui.stroke(act, Ui.SOFT, Ui.LINE, 18, 1));
        pillMurattal.setTextColor("m".equals(m) ? Color.WHITE : Ui.PRIMARY);
        pillMujawwad.setBackground("j".equals(m) ? Ui.round(act, Ui.PRIMARY, 18) : Ui.stroke(act, Ui.SOFT, Ui.LINE, 18, 1));
        pillMujawwad.setTextColor("j".equals(m) ? Color.WHITE : Ui.PRIMARY);
        reload(search.getText().toString());
    }

    private void reload(String query) {
        items.clear();
        globalIndex.clear();
        String q = query.trim();
        for (int i = 0; i < Data.reciters.size(); i++) {
            Data.Reciter r = Data.reciters.get(i);
            if (!r.mode.equals(mode)) continue;
            if (!q.isEmpty() && !r.name.contains(q)) continue;
            items.add(r);
            globalIndex.add(i);
        }
        if (list != null && list.getAdapter() instanceof BaseAdapter) ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
    }

    private class ReciterAdapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int i) { return items.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row = Ui.row(act);
            row.setBackground(Ui.round(act, 0xFFFFFFFF, 12));
            int p = Ui.dp(act, 12);
            row.setPadding(p, p, p, p);
            row.setLayoutParams(new ListView.LayoutParams(ListView.LayoutParams.MATCH_PARENT, ListView.LayoutParams.WRAP_CONTENT));

            TextView num = Ui.text(act, Arabic.digits(position + 1), 12, Ui.MUTED);
            num.setGravity(Gravity.CENTER);
            num.setWidth(Ui.dp(act, 30));

            TextView name = Ui.bold(act, items.get(position).name, 16, Ui.TEXT);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            nlp.setMargins(Ui.dp(act, 6), 0, Ui.dp(act, 6), 0);

            TextView play = Ui.text(act, "استمع ›", 13, Ui.SECOND);

            row.addView(num);
            row.addView(name, nlp);
            row.addView(play);

            LinearLayout wrap = Ui.column(act);
            wrap.setPadding(0, Ui.dp(act, 3), 0, Ui.dp(act, 3));
            wrap.addView(row);
            return wrap;
        }
    }
}
