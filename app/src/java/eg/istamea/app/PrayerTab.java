package eg.istamea.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/** Prayer times with seconds, next-prayer countdown and adhan controls. */
public class PrayerTab extends LinearLayout {

    private final Activity act;
    private LinearLayout body;
    private TextView countdown;
    private final android.os.Handler ticker = new android.os.Handler(android.os.Looper.getMainLooper());

    public PrayerTab(Activity a) {
        super(a);
        this.act = a;
        setOrientation(VERTICAL);
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setBackgroundColor(Ui.BG);
        ScrollView scroll = new ScrollView(act);
        body = Ui.column(act);
        int p = Ui.dp(act, 12);
        body.setPadding(p, p, p, Ui.dp(act, 24));
        scroll.addView(body);
        addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        refresh();
    }

    public void refresh() {
        if (body == null) return;
        ticker.removeCallbacksAndMessages(null);
        body.removeAllViews();
        final TimeZone tz = TimeZone.getDefault();
        final double lat = Prefs.lat(act), lon = Prefs.lon(act);
        long now = System.currentTimeMillis();
        List<PrayerCalc.Time> today = PrayerCalc.day(now, lat, lon, tz);
        PrayerCalc.Time next = PrayerCalc.next(now, lat, lon, tz);

        // place
        LinearLayout placeCard = Ui.card(act);
        LinearLayout placeRow = Ui.row(act);
        LinearLayout placeTitles = Ui.column(act);
        placeTitles.addView(Ui.bold(act, Prefs.placeName(act), 18, Ui.TEXT));
        placeTitles.addView(Ui.text(act, "مواقيت اليوم — بتوقيت جهازك", 11, Ui.MUTED));
        TextView change = Ui.chip(act, "تغيير المدينة", false);
        change.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { choosePlace(); }
        });
        placeRow.addView(placeTitles, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        placeRow.addView(change);
        placeCard.addView(placeRow);
        body.addView(placeCard);
        body.addView(Ui.space(act, 10));

        // next prayer
        if (next != null) {
            Calendar c = Calendar.getInstance(tz);
            c.setTimeInMillis(next.at);
            LinearLayout nextCard = Ui.card(act);
            nextCard.setBackground(Ui.round(act, 0xFFE7EFEA, 16));
            nextCard.addView(Ui.text(act, "الصلاة القادمة", 12, Ui.SECOND));
            LinearLayout row = Ui.row(act);
            TextView name = Ui.bold(act, next.name, 22, Ui.PRIMARY);
            TextView time = Ui.bold(act, Arabic.clockSeconds(c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE), c.get(Calendar.SECOND)), 18, Ui.TEXT);
            row.addView(name);
            row.addView(new View(act), Ui.lpW(0, 1, 1f));
            row.addView(time);
            nextCard.addView(row);
            countdown = Ui.text(act, "بعد " + Arabic.countdown(next.at - now), 13, Ui.MUTED);
            nextCard.addView(countdown);
            body.addView(nextCard);
            body.addView(Ui.space(act, 10));
            startCountdown(next.at);
        }

        // times
        LinearLayout timesCard = Ui.card(act);
        timesCard.addView(Ui.bold(act, "مواقيت اليوم", 15, Ui.TEXT));
        timesCard.addView(Ui.space(act, 6));
        Calendar c2 = Calendar.getInstance(tz);
        for (int i = 0; i < today.size(); i++) {
            PrayerCalc.Time t = today.get(i);
            c2.setTimeInMillis(t.at);
            LinearLayout row = Ui.row(act);
            boolean isNext = next != null && t.key.equals(next.key) && t.at == next.at;
            TextView label = Ui.text(act, t.name, 15, isNext ? Ui.PRIMARY : Ui.TEXT);
            if (isNext) label.setTypeface(Ui.uiBold(act));
            TextView value = Ui.text(act, Arabic.clockSeconds(c2.get(Calendar.HOUR_OF_DAY),
                    c2.get(Calendar.MINUTE), c2.get(Calendar.SECOND)), 15, isNext ? Ui.PRIMARY : Ui.MUTED);
            row.addView(label);
            row.addView(new View(act), Ui.lpW(0, 1, 1f));
            row.addView(value);
            row.setPadding(0, Ui.dp(act, 7), 0, Ui.dp(act, 7));
            timesCard.addView(row);
            if (i < today.size() - 1) timesCard.addView(Ui.divider(act));
        }
        body.addView(timesCard);
        body.addView(Ui.space(act, 10));

        // adhan settings
        LinearLayout adhanCard = Ui.card(act);
        adhanCard.addView(Ui.bold(act, "الأذان", 15, Ui.TEXT));
        adhanCard.addView(Ui.space(act, 6));

        final CheckBox on = new CheckBox(act);
        on.setText("أذّن في وقت الصلاة (صوت كامل)");
        on.setTextSize(14);
        on.setTypeface(Ui.ui(act));
        on.setTextColor(Ui.TEXT);
        on.setChecked(Prefs.adhanOn(act));
        on.setButtonTintList(android.content.res.ColorStateList.valueOf(Ui.PRIMARY));
        on.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                Prefs.setAdhanOn(act, checked);
                AdhanScheduler.reschedule(act);
                if (checked) {
                    PrayerCalc.Time n = PrayerCalc.next(System.currentTimeMillis(), Prefs.lat(act), Prefs.lon(act), TimeZone.getDefault());
                    if (n != null) Toast.makeText(act, "الأذان شغال — الجاي: " + n.name, Toast.LENGTH_SHORT).show();
                }
            }
        });
        adhanCard.addView(on);

        LinearLayout chips = Ui.row(act);
        String[] keys = {"fajr", "dhuhr", "asr", "maghrib", "isha"};
        String[] names = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            final TextView chip = Ui.chip(act, names[i], Prefs.adhanFor(act, key));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(act, 2), 0, Ui.dp(act, 2), 0);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean now = !Prefs.adhanFor(act, key);
                    Prefs.setAdhanFor(act, key, now);
                    chip.setBackground(now ? Ui.round(act, Ui.SECOND, 14) : Ui.stroke(act, Ui.SOFT, Ui.LINE, 14, 1));
                    chip.setTextColor(now ? 0xFFFFFFFF : Ui.SECOND);
                    AdhanScheduler.reschedule(act);
                }
            });
            chips.addView(chip, lp);
        }
        LinearLayout.LayoutParams chipsLp = Ui.match();
        chipsLp.topMargin = Ui.dp(act, 8);
        adhanCard.addView(chips, chipsLp);

        LinearLayout soundRow = Ui.row(act);
        soundRow.setPadding(0, Ui.dp(act, 12), 0, 0);
        TextView sound = Ui.text(act, "نغمة الأذان: " + soundName(Prefs.adhanSound(act)), 13, Ui.TEXT);
        soundRow.addView(sound, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView pick = Ui.chip(act, "تغيير", false);
        pick.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { chooseSound(); }
        });
        soundRow.addView(pick);
        adhanCard.addView(soundRow);

        LinearLayout testRow = Ui.row(act);
        testRow.setPadding(0, Ui.dp(act, 10), 0, 0);
        TextView test = Ui.chip(act, "جرّب الأذان", false);
        test.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { AdhanService.play(act, "test", "تجربة"); }
        });
        TextView stop = Ui.chip(act, "إيقاف", false);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.stopService(new android.content.Intent(act, AdhanService.class));
            }
        });
        testRow.addView(test);
        testRow.addView(Ui.space(act, 6));
        testRow.addView(stop);
        adhanCard.addView(testRow);

        body.addView(adhanCard);

        TextView note = Ui.text(act, "لو الأذان ما اشتغلش في وقته، اتأكد إن التطبيق مسموح له بالإشعارات ومنع توفير البطارية.", 11, Ui.MUTED);
        note.setPadding(0, Ui.dp(act, 10), 0, 0);
        body.addView(note);
    }

    private String soundName(int index) {
        switch (index) {
            case 2: return "أذان ٢";
            case 3: return "أذان ٣";
            default: return "أذان ١";
        }
    }

    private void chooseSound() {
        final String[] labels = {"أذان ١", "أذان ٢", "أذان ٣"};
        new AlertDialog.Builder(act)
                .setTitle("نغمة الأذان")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        Prefs.setAdhanSound(act, which + 1);
                        refresh();
                    }
                })
                .show();
    }

    private void choosePlace() {
        final List<LocationHelper.City> cities = LocationHelper.cities();
        final String[] names = new String[cities.size() + 1];
        names[0] = "📍 موقعي الحالي (GPS)";
        for (int i = 0; i < cities.size(); i++) names[i + 1] = cities.get(i).name;

        new AlertDialog.Builder(act)
                .setTitle("اختار المدينة")
                .setItems(names, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        if (which == 0) {
                            useGps();
                        } else {
                            LocationHelper.City city = cities.get(which - 1);
                            Prefs.setPlace(act, city.lat, city.lon, city.name);
                            AdhanScheduler.reschedule(act);
                            refresh();
                        }
                    }
                })
                .show();
    }

    private void useGps() {
        if (!LocationHelper.hasPermission(act)) {
            act.requestPermissions(new String[]{
                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                    android.Manifest.permission.ACCESS_FINE_LOCATION}, 31);
            Toast.makeText(act, "بعد ما تسمح بالموقع، اضغط «موقعي الحالي» تاني", Toast.LENGTH_LONG).show();
            return;
        }
        boolean ok = LocationHelper.lastKnown(act, new LocationHelper.Callback() {
            @Override public void onPlace(double lat, double lon, String name) {
                Prefs.setPlace(act, lat, lon, name);
                AdhanScheduler.reschedule(act);
                refresh();
            }
        });
        if (!ok) Toast.makeText(act, "مش لاقي موقع محفوظ على الجهاز — اختار مدينتك من القائمة", Toast.LENGTH_LONG).show();
    }

    public void stopCountdown() {
        try { ticker.removeCallbacksAndMessages(null); } catch (Exception ignored) { }
    }

    private void startCountdown(final long target) {
        ticker.postDelayed(new Runnable() {
            @Override public void run() {
                if (countdown == null) return;
                long left = target - System.currentTimeMillis();
                if (left <= 0) {
                    refresh();
                    return;
                }
                countdown.setText("بعد " + Arabic.countdown(left));
                ticker.postDelayed(this, 1000);
            }
        }, 1000);
    }
}
