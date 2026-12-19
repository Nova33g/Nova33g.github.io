package eg.istamea.app;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Famous recitations: 12 reciters, murattal and mujawwad. */
public class FamousActivity extends BaseActivity {

    private LinearLayout list;
    private String mode = "مرتل";

    @Override protected void build() {
        setHeader("أشهر التلاوات", "تلاوات مختارة لكبار القرّاء");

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

        int murattal = 0, mujawwad = 0;
        java.util.HashSet<String> seenM = new java.util.HashSet<>(), seenJ = new java.util.HashSet<>();
        for (Data.FamousGroup g : Data.famous) {
            for (Data.FamousItem it : g.items) {
                if (isMujawwad(it)) {
                    if (seenJ.add(it.base)) mujawwad++;
                } else {
                    if (seenM.add(it.base)) murattal++;
                }
            }
        }

        LinearLayout chips = Ui.row(this);
        final TextView m1 = Ui.pill(this, "ترتيل " + Arabic.digits(murattal), "مرتل".equals(mode));
        final TextView m2 = Ui.pill(this, "تجويد " + Arabic.digits(mujawwad), "مجوّد".equals(mode));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        chips.addView(m1, lp);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        chips.addView(m2, lp2);
        list.addView(chips, Ui.match());
        list.addView(Ui.space(this, 8));

        TextView note = Ui.text(this, "تلاوات مختارة لكل قارئ من mp3quran.net. اختيار «الأشهر» اجتهاد وليس إحصاءً رسميًا.", 10, Ui.MUTED);
        list.addView(note);
        list.addView(Ui.space(this, 8));

        m1.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { mode = "مرتل"; render(); }
        });
        m2.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { mode = "مجوّد"; render(); }
        });

        for (Data.FamousGroup g : Data.famous) {
            int shown = 0;
            LinearLayout card = Ui.card(this);
            card.addView(Ui.bold(this, g.name, 15, Ui.PRIMARY));
            for (final Data.FamousItem it : g.items) {
                if (!mode.equals(isMujawwad(it) ? "مجوّد" : "مرتل")) continue;
                shown++;
                LinearLayout row = Ui.row(this);
                row.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
                row.addView(Ui.text(this, "سورة " + Data.surahName(it.surah), 14, Ui.TEXT),
                        Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView play = Ui.chip(this, "▶ اسمع", false);
                play.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Player.get(FamousActivity.this).playUrl(it.url(), "سورة " + Data.surahName(it.surah),
                                Data.reciters.isEmpty() ? "" : reciterName(it));
                        Prefs.bumpStat(FamousActivity.this, "famous:" + it.surah);
                        startActivity(new android.content.Intent(FamousActivity.this, PlayerActivity.class));
                    }
                });
                row.addView(play);
                card.addView(row);
            }
            if (shown > 0) {
                list.addView(card);
                list.addView(Ui.space(this, 8));
            }
        }
    }

    private boolean isMujawwad(Data.FamousItem it) {
        return it.type != null && it.type.contains("مجوّد");
    }

    private String reciterName(Data.FamousItem it) {
        for (Data.Reciter r : Data.reciters) if (r.base.equals(it.base)) return r.name;
        return "";
    }
}
