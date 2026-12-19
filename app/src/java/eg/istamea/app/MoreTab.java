package eg.istamea.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Everything else: sections, settings, update and about. */
public class MoreTab extends LinearLayout {

    private final Activity act;

    public MoreTab(Activity a) {
        super(a);
        this.act = a;
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);

        ScrollView scroll = new ScrollView(act);
        LinearLayout body = Ui.column(act);
        int p = Ui.dp(act, 12);
        body.setPadding(p, p, p, Ui.dp(act, 24));

        body.addView(sectionCard("القرآن", new Object[][]{
                {"المصحف", "١١٤ سورة", null},
                {"أشهر التلاوات", "١٢ قارئًا", FamousActivity.class},
                {"الحفظ", "تكرار بصوت الشيخ", HifzActivity.class},
                {"الختمة", "خطة ختم", KhatmaActivity.class},
                {"التحميل", "استماع بدون إنترنت", DownloadsActivity.class},
                {"المفضلة", "المحفوظ", FavoritesActivity.class},
                {"وردي القراءة", "صفحات وسلسلة", TrackActivity.class},
        }));

        body.addView(sectionCard("الذكر والصلاة", new Object[][]{
                {"الأذكار", "١٣٥ بابًا", null},
                {"وردي اليومي", "قائمة اليوم", WirdActivity.class},
                {"السبحة", "عدّاد", TasbihActivity.class},
                {"المواقيت", "بالثواني", PrayerActivity.class},
                {"القبلة", "بوصلة", QiblaActivity.class},
                {"أسماء الله", "٩٩ اسمًا", AsmaActivity.class},
        }));

        body.addView(sectionCard("المعرفة", new Object[][]{
                {"الأحاديث", "١٠٦ أحاديث", HadithActivity.class},
                {"البحث", "في كل المحتوى", SearchActivity.class},
                {"إحصائيات استماعي", "على الجهاز", StatsActivity.class},
                {"التحديثات", "اللي اتغير", ChangelogActivity.class},
                {"الدليل", "شرح الأقسام", GuideActivity.class},
        }));

        body.addView(settingsCard());
        body.addView(Ui.space(act, 10));
        body.addView(updateCard());
        body.addView(Ui.space(act, 10));
        body.addView(aboutCard());

        scroll.addView(body);
        addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private View sectionCard(String title, Object[][] rows) {
        LinearLayout card = Ui.card(act);
        card.addView(Ui.bold(act, title, 14, Ui.PRIMARY));
        card.addView(Ui.space(act, 4));
        for (Object[] row : rows) {
            final Object target = row[2];
            final String label = (String) row[0];
            LinearLayout line = Ui.row(act);
            line.setPadding(0, Ui.dp(act, 9), 0, Ui.dp(act, 9));
            LinearLayout titles = Ui.column(act);
            titles.addView(Ui.text(act, label, 14, Ui.TEXT));
            titles.addView(Ui.text(act, (String) row[1], 10, Ui.MUTED));
            line.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            line.addView(Ui.text(act, "›", 16, Ui.GOLD));
            line.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (target instanceof Class) {
                        act.startActivity(new Intent(act, (Class<?>) target));
                    } else if ("المصحف".equals(label)) {
                        if (act instanceof MainActivity) ((MainActivity) act).openTab(1);
                    } else if ("الأذكار".equals(label)) {
                        if (act instanceof MainActivity) ((MainActivity) act).openTab(3);
                    }
                }
            });
            card.addView(line);
            card.addView(Ui.divider(act));
        }
        LinearLayout wrap = Ui.column(act);
        wrap.setPadding(0, 0, 0, Ui.dp(act, 10));
        wrap.addView(card);
        return wrap;
    }

    private View settingsCard() {
        LinearLayout card = Ui.card(act);
        card.addView(Ui.bold(act, "الشكل والقراءة", 14, Ui.PRIMARY));
        card.addView(Ui.space(act, 6));

        final TextView night = Ui.chip(act, Ui.isNight() ? "الوضع الليلي: مفتوح" : "الوضع الليلي: مقفول", Ui.isNight());
        night.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.setNight(act, !Ui.isNight());
                act.recreate();
            }
        });
        card.addView(night);

        LinearLayout fontRow = Ui.row(act);
        fontRow.setPadding(0, Ui.dp(act, 10), 0, 0);
        fontRow.addView(Ui.text(act, "حجم الخط", 13, Ui.TEXT), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        String[] sizes = {"صغير", "متوسط", "كبير"};
        for (int i = 0; i < sizes.length; i++) {
            final int which = i;
            TextView chip = Ui.chip(act, sizes[i], Prefs.fontSize(act) == i);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setFontSize(act, which);
                    act.recreate();
                }
            });
            fontRow.addView(chip);
            fontRow.addView(Ui.space(act, 4));
        }
        card.addView(fontRow);

        card.addView(Ui.space(act, 10));
        card.addView(rowButton("إعدادات الإشعارات", new View.OnClickListener() {
            @Override public void onClick(View v) { openNotificationSettings(); }
        }));
        card.addView(rowButton("منع توفير البطارية (عشان الأذان ما يتأجلش)", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    act.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                } catch (Exception e) {
                    Toast.makeText(act, "مش متاح على الجهاز", Toast.LENGTH_SHORT).show();
                }
            }
        }));
        return card;
    }

    private View updateCard() {
        LinearLayout card = Ui.card(act);
        LinearLayout row = Ui.row(act);
        LinearLayout titles = Ui.column(act);
        titles.addView(Ui.bold(act, "التحديثات", 15, Ui.TEXT));
        titles.addView(Ui.text(act, "النسخة الحالية " + Arabic.digits(BuildConfig.VERSION_NAME), 12, Ui.MUTED));
        TextView check = Ui.chip(act, "تحقق الآن", false);
        check.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { checkUpdate(); }
        });
        row.addView(titles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(check);
        card.addView(row);
        TextView note = Ui.text(act, "لما تنزل نسخة جديدة، التطبيق يقولك اللي اتغير، وبزرار واحد ينزّل النسخة ويثبتها فوق القديمة.", 11, Ui.MUTED);
        note.setPadding(0, Ui.dp(act, 8), 0, 0);
        card.addView(note);
        return card;
    }

    private View aboutCard() {
        LinearLayout card = Ui.card(act);
        card.setBackground(Ui.round(act, Ui.isNight() ? Ui.HERO : 0xFFFBF6E9, 16));
        TextView t = Ui.bold(act, "استمع صدقة جارية", 17, Ui.PRIMARY);
        t.setGravity(Gravity.CENTER);
        TextView s = Ui.text(act, "قرآن كريم بأصوات كبار القرّاء (ترتيل وتجويد)، وأذكار وأحاديث وأسماء الله، ومواقيت الصلاة مع أذان حقيقي.", 12, Ui.TEXT);
        s.setGravity(Gravity.CENTER);
        TextView credit = Ui.text(act, "إهداء وتنفيذ", 10, Ui.MUTED);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, Ui.dp(act, 8), 0, 0);
        TextView who = Ui.bold(act, "المهندس مصطفى 👑", 17, Ui.GOLD);
        who.setGravity(Gravity.CENTER);
        TextView src = Ui.text(act, "التلاوات من mp3quran.net وquranicaudio.com · الأذكار من حصن المسلم · المواقيت محسوبة على الجهاز", 10, Ui.MUTED);
        src.setGravity(Gravity.CENTER);
        src.setPadding(0, Ui.dp(act, 8), 0, 0);
        card.addView(t);
        card.addView(Ui.space(act, 4));
        card.addView(s);
        card.addView(credit);
        card.addView(who);
        card.addView(src);
        return card;
    }

    private TextView rowButton(String label, View.OnClickListener l) {
        TextView b = Ui.text(act, label, 13, Ui.SECOND);
        b.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 8));
        b.setOnClickListener(l);
        return b;
    }

    private void openNotificationSettings() {
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, act.getPackageName());
            act.startActivity(i);
        } catch (Exception e) {
            try { act.startActivity(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception ignored) { }
        }
    }

    private void checkUpdate() {
        Toast.makeText(act, "بنتأكد من التحديث…", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    final UpdateChecker.Info info = UpdateChecker.fetch();
                    act.runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (info.code > BuildConfig.VERSION_CODE) UpdateUi.offer(act, info, true);
                            else Toast.makeText(act, "أنت على أحدث نسخة", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (final Exception e) {
                    act.runOnUiThread(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(act, "مش قادر أوصل لسيرفر التحديثات الآن", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }
}
