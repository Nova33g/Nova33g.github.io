package eg.istamea.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** All 114 surahs for one reciter. */
public class SurahListActivity extends Activity {

    private int reciter;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);
        reciter = getIntent().getIntExtra("reciter", 0);
        if (Data.reciters.isEmpty()) { finish(); return; }
        if (reciter < 0 || reciter >= Data.reciters.size()) reciter = 0;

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
        TextView name = Ui.bold(this, Data.reciters.get(reciter).name, 17, 0xFFFFFFFF);
        TextView mode = Ui.text(this, "j".equals(Data.reciters.get(reciter).mode) ? "تجويد" : "ترتيل", 12, 0xFFDCEBE5);
        titles.addView(name);
        titles.addView(mode);
        header.addView(back);
        header.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, Ui.match());

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setAdapter(new SurahAdapter());
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int number = Data.surahs.get(position).number;
                Player.get(SurahListActivity.this).play(reciter, number);
                startActivity(new Intent(SurahListActivity.this, PlayerActivity.class));
            }
        });
        root.addView(list, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    private class SurahAdapter extends BaseAdapter {
        @Override public int getCount() { return Data.surahs.size(); }
        @Override public Object getItem(int i) { return Data.surahs.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            Data.Surah s = Data.surahs.get(position);
            LinearLayout row = Ui.row(SurahListActivity.this);
            row.setBackground(Ui.round(SurahListActivity.this, 0xFFFFFFFF, 12));
            int p = Ui.dp(SurahListActivity.this, 12);
            row.setPadding(p, p, p, p);

            TextView num = Ui.text(SurahListActivity.this, Arabic.digits(s.number), 12, Ui.GOLD);
            num.setGravity(Gravity.CENTER);
            num.setWidth(Ui.dp(SurahListActivity.this, 32));

            LinearLayout titles = Ui.column(SurahListActivity.this);
            TextView name = Ui.bold(SurahListActivity.this, "سورة " + s.name, 16, Ui.TEXT);
            TextView ayahs = Ui.text(SurahListActivity.this, Arabic.digits(s.ayahs) + " آية", 12, Ui.MUTED);
            titles.addView(name);
            titles.addView(ayahs);

            TextView play = Ui.text(SurahListActivity.this, "▶", 16, Ui.SECOND);

            row.addView(num);
            row.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(play);

            LinearLayout wrap = Ui.column(SurahListActivity.this);
            wrap.setPadding(0, Ui.dp(SurahListActivity.this, 3), 0, Ui.dp(SurahListActivity.this, 3));
            wrap.addView(row);
            return wrap;
        }
    }
}
