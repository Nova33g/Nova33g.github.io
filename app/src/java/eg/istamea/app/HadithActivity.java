package eg.istamea.app;

import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Hadith collections: selected, الأربعون النووية, القدسية. */
public class HadithActivity extends BaseActivity {

    private LinearLayout list;
    private String setId = null;

    @Override protected void build() {
        if (getIntent().hasExtra("set")) setId = getIntent().getStringExtra("set");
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
        if (setId == null) {
            setHeader("الأحاديث", Arabic.digits(Data.hadith.size()) + " مجموعات");
            for (final Data.HadithSet set : Data.hadith) {
                LinearLayout item = Ui.item(this, set.name, Arabic.digits(set.items.size()) + " حديثًا", "›");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent i = new Intent(HadithActivity.this, HadithActivity.class);
                        i.putExtra("set", set.id);
                        startActivity(i);
                    }
                });
                list.addView(Ui.wrapped(this, item));
            }
            return;
        }

        Data.HadithSet set = Data.hadithSet(setId);
        setHeader(set.name, Arabic.digits(set.items.size()) + " حديثًا");
        for (int i = 0; i < set.items.size(); i++) {
            final Data.Hadith h = set.items.get(i);
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, Arabic.digits(i + 1), 11, Ui.GOLD));
            TextView text = Ui.text(this, h.text, 15, Ui.TEXT);
            text.setTypeface(Ui.quran(this));
            text.setLineSpacing(Ui.dp(this, 6), 1f);
            card.addView(text);
            if (h.source != null && !h.source.isEmpty()) {
                TextView src = Ui.text(this, h.source, 10, Ui.MUTED);
                src.setPadding(0, Ui.dp(this, 6), 0, 0);
                card.addView(src);
            }
            LinearLayout actions = Ui.row(this);
            actions.setPadding(0, Ui.dp(this, 8), 0, 0);
            final String id = "h:" + setId + ":" + i;
            final TextView fav = Ui.chip(this, Prefs.isFav(this, id) ? "♥ محفوظ" : "♡ احفظ", Prefs.isFav(this, id));
            fav.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean added = Prefs.toggleFav(HadithActivity.this, id);
                    ((TextView) v).setText(added ? "♥ محفوظ" : "♡ احفظ");
                    ((TextView) v).setBackground(added ? Ui.round(HadithActivity.this, Ui.SECOND, 14)
                            : Ui.stroke(HadithActivity.this, Ui.SOFT, Ui.LINE, 14, 1));
                    ((TextView) v).setTextColor(added ? Ui.ON_PRIMARY : Ui.SECOND);
                }
            });
            TextView share = Ui.chip(this, "شارك", false);
            share.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, h.text + "\n" + h.source + "\n— استمع صدقة جارية");
                    startActivity(Intent.createChooser(send, "مشاركة الحديث"));
                }
            });
            actions.addView(fav);
            actions.addView(Ui.space(this, 6));
            actions.addView(share);
            card.addView(actions);
            list.addView(card);
            list.addView(Ui.space(this, 8));
        }
    }
}
