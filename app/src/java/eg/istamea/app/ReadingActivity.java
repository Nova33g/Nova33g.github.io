package eg.istamea.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Reads one surah: ayah by ayah, with favorite, listen, share and font controls. */
public class ReadingActivity extends BaseActivity {

    private int surahNumber;
    private int focusAyah;
    private LinearLayout textBox;
    private ScrollView scroll;
    private TextView title;

    @Override protected void build() {
        surahNumber = getIntent().getIntExtra("surah", Prefs.readSurah(this));
        focusAyah = getIntent().getIntExtra("ayah", 0);
        if (surahNumber < 1 || surahNumber > 114) surahNumber = 1;
        Prefs.setReadSurah(this, surahNumber);

        setHeader("سورة " + Data.surahName(surahNumber), Arabic.digits(Data.quran(surahNumber).ayahs.size()) + " آية");

        headerAction("Aa").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { fontDialog(); }
        });
        headerAction("استمع").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { listen(); }
        });
        headerAction(Ui.isNight() ? "☀" : "☾").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.setNight(ReadingActivity.this, !Ui.isNight());
                recreate();
            }
        });

        scroll = new ScrollView(this);
        textBox = Ui.column(this);
        int p = Ui.dp(this, 16);
        textBox.setPadding(p, p, p, Ui.dp(this, 28));

        renderSurah();

        scroll.addView(textBox);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout nav = Ui.row(this);
        nav.setBackgroundColor(Ui.CARD);
        nav.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        TextView prev = Ui.chip(this, "‹ السابقة", false);
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go(-1); }
        });
        TextView next = Ui.chip(this, "التالية ›", false);
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go(1); }
        });
        nav.addView(prev, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(next, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(nav, Ui.match());
    }

    private void go(int delta) {
        int n = surahNumber + delta;
        if (n < 1 || n > 114) return;
        Intent i = new Intent(this, ReadingActivity.class);
        i.putExtra("surah", n);
        startActivity(i);
        finish();
    }

    private void listen() {
        int reciter = Prefs.lastReciter(this);
        if (reciter < 0 || reciter >= Data.reciters.size()) {
            Data.Reciter r = Data.byMode(Prefs.mode(this)).isEmpty() ? Data.reciters.get(0) : Data.byMode(Prefs.mode(this)).get(0);
            reciter = Data.reciters.indexOf(r);
        }
        Player.get(this).play(reciter, surahNumber);
        Prefs.bumpStat(this, "surah:" + surahNumber);
        startActivity(new Intent(this, PlayerActivity.class));
    }

    private void fontDialog() {
        final String[] labels = {"صغير", "متوسط", "كبير"};
        new AlertDialog.Builder(this)
                .setTitle("حجم الخط")
                .setSingleChoiceItems(labels, Prefs.fontSize(this), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        Prefs.setFontSize(ReadingActivity.this, which);
                        Ui.applyTheme(ReadingActivity.this);
                        d.dismiss();
                        recreate();
                    }
                })
                .show();
    }

    private void renderSurah() {
        textBox.removeAllViews();
        Data.QuranSurah s = Data.quran(surahNumber);
        if (s == null) return;

        if (surahNumber != 1 && surahNumber != 9) {
            TextView basmala = Ui.text(this, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", 21, Ui.PRIMARY);
            basmala.setTypeface(Ui.quran(this));
            basmala.setGravity(Gravity.CENTER);
            basmala.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
            textBox.addView(basmala);
        }

        for (int i = 0; i < s.ayahs.size(); i++) {
            final int number = i + 1;
            final String text = s.ayahs.get(i);
            TextView tv = Ui.text(this, text + "  ﴿" + Arabic.digits(number) + "﴾", 22, Ui.TEXT);
            tv.setTypeface(Ui.quran(this));
            tv.setLineSpacing(Ui.dp(this, 10), 1f);
            tv.setPadding(Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6));
            tv.setTextDirection(View.TEXT_DIRECTION_RTL);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { ayahMenu(number, text); }
            });
            textBox.addView(tv);
        }
    }

    private void ayahMenu(final int number, final String text) {
        final String id = "a:" + surahNumber + ":" + number;
        final boolean fav = Prefs.isFav(this, id);
        String[] items = {
                fav ? "إزالة من المفضلة" : "أضف للمفضلة",
                "استمع للسورة",
                "انسخ الآية",
                "شارك نص الآية"
        };
        new AlertDialog.Builder(this)
                .setTitle("سورة " + Data.surahName(surahNumber) + " · الآية " + Arabic.digits(number))
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        switch (which) {
                            case 0:
                                boolean added = Prefs.toggleFav(ReadingActivity.this, id);
                                toast(added ? "اتحفظت في المفضلة" : "اتشالت من المفضلة");
                                break;
                            case 1:
                                listen();
                                break;
                            case 2:
                                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                        getSystemService(CLIPBOARD_SERVICE);
                                cm.setPrimaryClip(android.content.ClipData.newPlainText("آية",
                                        text + " ﴿" + Arabic.digits(number) + "﴾ — سورة " + Data.surahName(surahNumber)));
                                toast("اتنسخت");
                                break;
                            default:
                                Intent send = new Intent(Intent.ACTION_SEND);
                                send.setType("text/plain");
                                send.putExtra(Intent.EXTRA_TEXT, text + " ﴿" + Arabic.digits(number) + "﴾\nسورة "
                                        + Data.surahName(surahNumber) + " — استمع صدقة جارية");
                                startActivity(Intent.createChooser(send, "مشاركة الآية"));
                        }
                    }
                })
                .show();
    }
}
