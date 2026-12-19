package eg.istamea.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Prayer times screen. */
public class PrayerActivity extends Activity {

    private PrayerTab tab;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);

        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        LinearLayout header = Ui.row(this);
        header.setBackgroundColor(Ui.PRIMARY);
        int hp = Ui.dp(this, 12);
        header.setPadding(hp, hp, hp, hp);
        TextView back = Ui.text(this, "‹ رجوع", 14, Ui.ON_PRIMARY);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        header.addView(back);
        header.addView(Ui.bold(this, "مواقيت الصلاة", 17, Ui.ON_PRIMARY), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, Ui.match());

        tab = new PrayerTab(this);
        root.addView(tab, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    @Override protected void onDestroy() {
        if (tab != null) tab.stopCountdown();
        super.onDestroy();
    }
}
