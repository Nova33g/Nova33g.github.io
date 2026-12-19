package eg.istamea.app;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;

/** Offline audio: download surahs to the phone and listen without internet. */
public class DownloadsActivity extends BaseActivity {

    private int reciter;
    private LinearLayout list;

    @Override protected void build() {
        reciter = Prefs.lastReciter(this);
        if (reciter < 0) reciter = Data.globalIndex("m", 0);
        setHeader("التحميل", "استماع بدون إنترنت");
        headerAction("اختار قارئًا").setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickReciter(); }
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
        LinearLayout head = Ui.card(this);
        head.addView(Ui.bold(this, Data.reciters.get(reciter).name, 16, Ui.PRIMARY));
        head.addView(Ui.text(this, "التحميل بيحصل مرة واحدة، وبعدها السورة تشتغل من غير نت.", 11, Ui.MUTED));
        int downloaded = 0;
        long bytes = 0;
        for (int s = 1; s <= 114; s++) {
            if (Downloads.isDownloaded(this, reciter, s)) {
                downloaded++;
                bytes += Downloads.size(Downloads.file(this, reciter, s));
            }
        }
        head.addView(Ui.text(this, Arabic.digits(downloaded) + " سورة محفوظة · " + Downloads.humanSize(bytes), 12, Ui.TEXT));
        list.addView(head);
        list.addView(Ui.space(this, 8));

        for (int s = 1; s <= 114; s++) {
            final int surah = s;
            boolean has = Downloads.isDownloaded(this, reciter, s);
            LinearLayout row = Ui.item(this, "سورة " + Data.surahName(s),
                    has ? Downloads.humanSize(Downloads.size(Downloads.file(this, reciter, s))) : Arabic.digits(Data.surah(s).ayahs) + " آية",
                    has ? "محفوظة ✓" : "تنزيل");
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (Downloads.isDownloaded(DownloadsActivity.this, reciter, surah)) {
                        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(DownloadsActivity.this);
                        b.setTitle("سورة " + Data.surahName(surah));
                        b.setItems(new String[]{"اسمعها", "امسح التحميل"}, new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface d, int which) {
                                if (which == 0) {
                                    Player.get(DownloadsActivity.this).play(reciter, surah);
                                    startActivity(new android.content.Intent(DownloadsActivity.this, PlayerActivity.class));
                                } else {
                                    Downloads.delete(DownloadsActivity.this, reciter, surah);
                                    render();
                                }
                            }
                        });
                        b.show();
                    } else {
                        download(surah);
                    }
                }
            });
            list.addView(Ui.wrapped(this, row));
        }
    }

    private void download(final int surah) {
        toast("بنزّل سورة " + Data.surahName(surah) + "…");
        new Thread(new Runnable() {
            @Override public void run() {
                final String error = Downloads.fetch(DownloadsActivity.this, reciter, surah);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (error != null) toast("فشل: " + error);
                        else toast("خلصت — سورة " + Data.surahName(surah) + " بقت على الجهاز");
                        render();
                    }
                });
            }
        }).start();
    }

    private void pickReciter() {
        final String mode = Prefs.mode(this);
        final java.util.List<Data.Reciter> options = Data.byMode(mode);
        final String[] names = new String[options.size()];
        for (int i = 0; i < names.length; i++) names[i] = options.get(i).name;
        new android.app.AlertDialog.Builder(this)
                .setTitle(mode.equals("j") ? "قرّاء التجويد" : "قرّاء الترتيل")
                .setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        reciter = Data.reciters.indexOf(options.get(which));
                        render();
                    }
                })
                .show();
    }
}
