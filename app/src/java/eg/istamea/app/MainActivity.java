package eg.istamea.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tabs: الرئيسية، المصحف، الاستماع، الأذكار، المزيد. */
public class MainActivity extends Activity {

    private FrameLayout content;
    private final TextView[] buttons = new TextView[5];
    private final View[] tabs = new View[5];
    private int current = -1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);

        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        LinearLayout header = Ui.column(this);
        header.setBackgroundColor(Ui.PRIMARY);
        int hp = Ui.dp(this, 12);
        header.setPadding(hp, hp, hp, Ui.dp(this, 10));
        TextView title = Ui.bold(this, "استمع صدقة جارية", 19, Ui.ON_PRIMARY);
        title.setGravity(Gravity.CENTER);
        TextView sub = Ui.text(this, "صدقة جارية على روح محمد، وعلى أمواتنا وأموات المسلمين", 11, 0xFFDCEBE5);
        sub.setGravity(Gravity.CENTER);
        header.addView(title);
        header.addView(sub);
        root.addView(header, Ui.match());

        content = new FrameLayout(this);
        root.addView(content, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout bar = Ui.row(this);
        bar.setBackgroundColor(Ui.CARD);
        bar.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        String[] labels = {"الرئيسية", "المصحف", "الاستماع", "الأذكار", "المزيد"};
        for (int i = 0; i < 5; i++) {
            final int index = i;
            TextView b = Ui.text(this, labels[i], 13, Ui.MUTED);
            b.setGravity(Gravity.CENTER);
            b.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { show(index); }
            });
            buttons[i] = b;
            bar.addView(b, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(bar, Ui.match());

        setContentView(root);
        show(0);
        askNotificationPermission();
        try { AdhanScheduler.reschedule(this); } catch (Exception ignored) { }
        maybeCheckUpdate();
    }

    private void show(int index) {
        if (current == index) return;
        current = index;
        content.removeAllViews();
        if (tabs[index] == null) {
            try {
                switch (index) {
                    case 0: tabs[index] = new HomeTab(this); break;
                    case 1: tabs[index] = new MushafTab(this); break;
                    case 2: tabs[index] = new QuranTab(this); break;
                    case 3: tabs[index] = new AdhkarTab(this); break;
                    default: tabs[index] = new MoreTab(this); break;
                }
            } catch (Throwable t) {
                android.util.Log.e("istamea", "tab failed", t);
                LinearLayout fallback = Ui.column(this);
                fallback.setPadding(24, 24, 24, 24);
                fallback.addView(Ui.text(this, "مشكلة في تحميل القسم — اقفل التطبيق وافتحه تاني.", 15, Ui.TEXT));
                tabs[index] = fallback;
            }
        }
        content.addView(tabs[index], new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        for (int i = 0; i < 5; i++) {
            buttons[i].setTextColor(i == index ? Ui.PRIMARY : Ui.MUTED);
            buttons[i].setTypeface(i == index ? Ui.uiBold(this) : Ui.ui(this));
        }
    }

    public void openTab(int index) { show(index); }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            try { requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 21); } catch (Exception ignored) { }
        }
    }

    private void maybeCheckUpdate() {
        if (Prefs.dismissedUpdate(this) >= BuildConfig.VERSION_CODE) return;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    final UpdateChecker.Info info = UpdateChecker.fetch();
                    if (info.code > BuildConfig.VERSION_CODE) {
                        runOnUiThread(new Runnable() {
                            @Override public void run() { UpdateUi.offer(MainActivity.this, info, false); }
                        });
                    }
                } catch (Exception ignored) { }
            }
        }).start();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        show(0);
    }
}
