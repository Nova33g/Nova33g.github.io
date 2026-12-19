package eg.istamea.app;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Memorisation: play a surah a number of times with the text optionally hidden. */
public class HifzActivity extends BaseActivity {

    private int surah = 1;
    private int repeatTarget = 3;
    private int remaining = 0;
    private boolean hideText = false;
    private int reciter = -1;

    private LinearLayout textBox, controls;
    private TextView counterView;
    private final Runnable listener = new Runnable() {
        @Override public void run() { onPlayerChange(); }
    };
    private boolean wasPlaying = false;

    @Override protected void build() {
        setHeader("الحفظ", "كرّر السورة بصوت الشيخ");
        headerAction("اختر سورة").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickSurah(); }
        });
        headerAction("اختر قارئًا").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickReciter(); }
        });

        ScrollView scroll = new ScrollView(this);
        LinearLayout wrap = Ui.column(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, p, p, Ui.dp(this, 24));

        controls = Ui.column(this);
        wrap.addView(controls);
        wrap.addView(Ui.space(this, 10));

        textBox = Ui.column(this);
        wrap.addView(textBox);

        scroll.addView(wrap);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        reciter = Prefs.lastReciter(this);
        if (reciter < 0) reciter = Data.globalIndex("m", 0);
        render();
    }

    private void render() {
        controls.removeAllViews();
        LinearLayout card = Ui.card(this);
        card.addView(Ui.bold(this, "سورة " + Data.surahName(surah), 16, Ui.PRIMARY));
        card.addView(Ui.text(this, reciter >= 0 ? Data.reciters.get(reciter).name : "", 12, Ui.MUTED));

        LinearLayout repeats = Ui.row(this);
        repeats.setPadding(0, Ui.dp(this, 8), 0, 0);
        for (final int r : new int[]{3, 5, 10, 0}) {
            TextView chip = Ui.chip(this, r == 0 ? "بلا حد" : Arabic.digits(r) + " مرات", r == repeatTarget);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    repeatTarget = r;
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            repeats.addView(chip, lp);
        }
        card.addView(repeats);

        counterView = Ui.text(this, remaining > 0 ? "فاضل " + Arabic.digits(remaining) + " تكرار" : "جاهز", 12, Ui.MUTED);
        counterView.setPadding(0, Ui.dp(this, 8), 0, 0);
        card.addView(counterView);

        LinearLayout actions = Ui.row(this);
        actions.setPadding(0, Ui.dp(this, 10), 0, 0);
        TextView start = Ui.chip(this, "▶ ابدأ التكرار", true);
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                remaining = repeatTarget;
                playOnce();
            }
        });
        TextView stop = Ui.chip(this, "إيقاف", false);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                remaining = 0;
                Player.get(HifzActivity.this).stop();
                render();
            }
        });
        final TextView hide = Ui.chip(this, hideText ? "أظهر النص" : "أخفِ النص", hideText);
        hide.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideText = !hideText;
                render();
            }
        });
        actions.addView(start);
        actions.addView(Ui.space(this, 6));
        actions.addView(stop);
        actions.addView(Ui.space(this, 6));
        actions.addView(hide);
        card.addView(actions);
        controls.addView(card);

        textBox.removeAllViews();
        Data.QuranSurah qs = Data.quran(surah);
        if (hideText) {
            TextView hint = Ui.text(this, "النص مخفي — اسمع وحاول تقول مع الشيخ، وبعدين أظهره واتأكد.", 13, Ui.MUTED);
            hint.setGravity(Gravity.CENTER);
            textBox.addView(hint);
        } else {
            LinearLayout textCard = Ui.card(this);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < qs.ayahs.size(); i++) {
                sb.append(qs.ayahs.get(i)).append(" ﴿").append(Arabic.digits(i + 1)).append("﴾ ");
            }
            TextView tv = Ui.text(this, sb.toString().trim(), 19, Ui.TEXT);
            tv.setTypeface(Ui.quran(this));
            tv.setLineSpacing(Ui.dp(this, 8), 1f);
            textCard.addView(tv);
            textBox.addView(textCard);
        }
    }

    private void playOnce() {
        if (reciter < 0) return;
        Player.get(this).play(reciter, surah);
        wasPlaying = true;
    }

    private void onPlayerChange() {
        Player p = Player.get(this);
        boolean playing = p.isPlaying() || "loading".equals(p.state());
        if (wasPlaying && !playing && "idle".equals(p.state())) {
            wasPlaying = false;
            if (remaining > 0) {
                remaining--;
                if (counterView != null) counterView.setText(remaining > 0 ? "فاضل " + Arabic.digits(remaining) + " تكرار" : "خلصت التكرار");
                if (remaining > 0) playOnce();
            }
        }
    }

    private void pickSurah() {
        final String[] names = new String[Data.surahs.size()];
        for (int i = 0; i < names.length; i++) names[i] = "سورة " + Data.surahs.get(i).name;
        new android.app.AlertDialog.Builder(this)
                .setTitle("اختار سورة")
                .setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        surah = Data.surahs.get(which).number;
                        remaining = 0;
                        render();
                    }
                })
                .show();
    }

    private void pickReciter() {
        final java.util.List<Data.Reciter> list = Data.byMode(Prefs.mode(this));
        final String[] names = new String[list.size()];
        for (int i = 0; i < names.length; i++) names[i] = list.get(i).name;
        new android.app.AlertDialog.Builder(this)
                .setTitle("اختار قارئًا")
                .setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        reciter = Data.reciters.indexOf(list.get(which));
                        render();
                    }
                })
                .show();
    }

    @Override protected void onResume() {
        super.onResume();
        Player.get(this).addListener(listener);
    }

    @Override protected void onPause() {
        super.onPause();
        Player.get(this).removeListener(listener);
    }
}
