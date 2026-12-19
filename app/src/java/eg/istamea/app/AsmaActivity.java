package eg.istamea.app;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The 99 names with short meanings, searchable. */
public class AsmaActivity extends BaseActivity {

    private LinearLayout list;
    private EditText search;

    @Override protected void build() {
        setHeader("أسماء الله الحسنى", Arabic.digits(Data.asma.size()) + " اسمًا");

        search = new EditText(this);
        search.setHint("ابحث عن اسم أو معنى");
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setTypeface(Ui.ui(this));
        search.setTextColor(Ui.TEXT);
        search.setHintTextColor(Ui.MUTED);
        search.setBackground(Ui.round(this, Ui.CARD, 14));
        search.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 12), Ui.dp(this, 8));
        search.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LinearLayout.LayoutParams slp = Ui.match();
        slp.setMargins(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 6));
        body.addView(search, slp);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { render(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });

        ScrollView scroll = new ScrollView(this);
        list = Ui.column(this);
        int p = Ui.dp(this, 12);
        list.setPadding(p, 0, p, Ui.dp(this, 24));
        scroll.addView(list);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        render("");
    }

    private void render(String query) {
        list.removeAllViews();
        String q = query.trim();
        int shown = 0;
        for (int i = 0; i < Data.asma.size(); i++) {
            Data.Asma a = Data.asma.get(i);
            if (!q.isEmpty() && !a.name.contains(q) && !a.meaning.contains(q)) continue;
            shown++;
            LinearLayout card = Ui.card(this);
            LinearLayout top = Ui.row(this);
            top.addView(Ui.bold(this, a.name, 18, Ui.PRIMARY), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(Ui.text(this, Arabic.digits(i + 1), 11, Ui.GOLD));
            card.addView(top);
            card.addView(Ui.text(this, a.meaning, 13, Ui.MUTED));
            final String id = "n:" + i;
            LinearLayout actions = Ui.row(this);
            actions.setPadding(0, Ui.dp(this, 8), 0, 0);
            final TextView fav = Ui.chip(this, Prefs.isFav(this, id) ? "♥ محفوظ" : "♡ احفظ", Prefs.isFav(this, id));
            fav.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean added = Prefs.toggleFav(AsmaActivity.this, id);
                    ((TextView) v).setText(added ? "♥ محفوظ" : "♡ احفظ");
                    ((TextView) v).setBackground(added ? Ui.round(AsmaActivity.this, Ui.SECOND, 14)
                            : Ui.stroke(AsmaActivity.this, Ui.SOFT, Ui.LINE, 14, 1));
                    ((TextView) v).setTextColor(added ? Ui.ON_PRIMARY : Ui.SECOND);
                }
            });
            actions.addView(fav);
            card.addView(actions);
            list.addView(card);
            list.addView(Ui.space(this, 6));
        }
        if (shown == 0) {
            TextView empty = Ui.text(this, "مفيش اسم بالبحث ده", 13, Ui.MUTED);
            empty.setPadding(0, Ui.dp(this, 20), 0, 0);
            list.addView(empty);
        }
    }
}
