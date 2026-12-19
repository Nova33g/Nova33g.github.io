package eg.istamea.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Common screen frame: themed background, a header with back + title, and a body. */
public abstract class BaseActivity extends Activity {

    protected LinearLayout root;
    protected LinearLayout headerRow;
    protected LinearLayout body;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);

        root = Ui.column(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        LinearLayout header = Ui.row(this);
        header.setBackgroundColor(Ui.PRIMARY);
        int hp = Ui.dp(this, 12);
        header.setPadding(hp, hp, hp, hp);

        TextView back = Ui.text(this, "‹ رجوع", 14, Ui.ON_PRIMARY);
        back.setPadding(0, Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 4));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        header.addView(back);

        headerRow = Ui.row(this);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(headerRow, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, Ui.match());

        body = Ui.column(this);
        root.addView(body, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        build();
    }

    protected abstract void build();

    protected void setHeader(String title, String sub) {
        headerRow.removeAllViews();
        LinearLayout t = Ui.column(this);
        t.addView(Ui.bold(this, title, 17, Ui.ON_PRIMARY));
        if (sub != null && !sub.isEmpty()) t.addView(Ui.text(this, sub, 11, 0xFFDCEBE5));
        headerRow.addView(t, Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
    }

    protected TextView headerAction(String label) {
        TextView v = Ui.text(this, label, 13, Ui.ON_PRIMARY);
        v.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        headerRow.addView(v);
        return v;
    }

    protected void toast(String s) {
        android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show();
    }
}
