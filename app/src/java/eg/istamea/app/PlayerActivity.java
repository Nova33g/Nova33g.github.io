package eg.istamea.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Now-playing screen. */
public class PlayerActivity extends Activity {

    private TextView surahTitle, reciterName, elapsed, total, playButton, statusLine;
    private SeekBar seek;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private boolean dragging;
    private final Runnable listener = new Runnable() {
        @Override public void run() { render(); }
    };
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            render();
            ticker.postDelayed(this, 500);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.applyTheme(this);
        Data.load(this);
        Player p = Player.get(this);

        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        LinearLayout header = Ui.row(this);
        header.setBackgroundColor(Ui.PRIMARY);
        int hp = Ui.dp(this, 12);
        header.setPadding(hp, hp, hp, hp);
        TextView back = Ui.text(this, "‹ رجوع", 14, 0xFFFFFFFF);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        header.addView(back);
        header.addView(Ui.bold(this, "الاستماع", 17, 0xFFFFFFFF), Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, Ui.match());

        LinearLayout body = Ui.column(this);
        int pad = Ui.dp(this, 18);
        body.setPadding(pad, Ui.dp(this, 26), pad, pad);
        body.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView badge = Ui.text(this, "استمع صدقة جارية", 12, Ui.GOLD);
        badge.setGravity(Gravity.CENTER);
        surahTitle = Ui.bold(this, "", 24, Ui.TEXT);
        surahTitle.setGravity(Gravity.CENTER);
        surahTitle.setTypeface(Ui.quran(this));
        reciterName = Ui.text(this, "", 15, Ui.SECOND);
        reciterName.setGravity(Gravity.CENTER);
        statusLine = Ui.text(this, "", 12, Ui.MUTED);
        statusLine.setGravity(Gravity.CENTER);

        body.addView(badge);
        body.addView(Ui.space(this, 10));
        body.addView(surahTitle);
        body.addView(Ui.space(this, 6));
        body.addView(reciterName);
        body.addView(Ui.space(this, 4));
        body.addView(statusLine);
        body.addView(Ui.space(this, 22));

        seek = new SeekBar(this);
        seek.setMax(1000);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) { }
            @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                int d = Player.get(PlayerActivity.this).duration();
                Player.get(PlayerActivity.this).seek((int) (d * (bar.getProgress() / 1000.0)));
            }
        });
        body.addView(seek, Ui.match());

        LinearLayout times = Ui.row(this);
        elapsed = Ui.text(this, "٠٠:٠٠", 12, Ui.MUTED);
        total = Ui.text(this, "٠٠:٠٠", 12, Ui.MUTED);
        times.addView(elapsed);
        times.addView(new View(this), Ui.lpW(0, 1, 1f));
        times.addView(total);
        body.addView(times, Ui.match());
        body.addView(Ui.space(this, 18));

        LinearLayout controls = Ui.row(this);
        controls.setGravity(Gravity.CENTER);
        TextView prev = Ui.text(this, "⏮", 26, Ui.PRIMARY);
        playButton = Ui.text(this, "▶", 34, 0xFFFFFFFF);
        playButton.setGravity(Gravity.CENTER);
        playButton.setBackground(Ui.round(this, Ui.PRIMARY, 40));
        int size = Ui.dp(this, 78);
        TextView next = Ui.text(this, "⏭", 26, Ui.PRIMARY);

        LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams nextLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        prev.setGravity(Gravity.CENTER);
        next.setGravity(Gravity.CENTER);
        controls.addView(prev, prevLp);
        controls.addView(playButton, new LinearLayout.LayoutParams(size, size));
        controls.addView(next, nextLp);
        body.addView(controls, Ui.match());

        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Player.get(PlayerActivity.this).prev(); }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Player.get(PlayerActivity.this).next(); }
        });
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Player.get(PlayerActivity.this).toggle(); }
        });

        body.addView(Ui.space(this, 26));
        TextView hint = Ui.text(this, "التشغيل بيكمل في الخلفية — ولو النت قطع بيوقف، ويرجع يكمل لما ترجع تفتح.", 11, Ui.MUTED);
        hint.setGravity(Gravity.CENTER);
        body.addView(hint);

        root.addView(body, Ui.match());
        setContentView(root);

        p.addListener(listener);
        render();
    }

    private void render() {
        Player p = Player.get(this);
        surahTitle.setText(p.title());
        reciterName.setText(p.subtitle());
        String st = p.state();
        if ("loading".equals(st)) statusLine.setText("بيحمّل…");
        else if ("playing".equals(st)) statusLine.setText("شغال");
        else if ("paused".equals(st)) statusLine.setText("موقوف مؤقتاً");
        else if ("error".equals(st)) statusLine.setText("مشكلة في التشغيل — جرّب قارئ تاني");
        else statusLine.setText("جاهز");

        playButton.setText("playing".equals(st) ? "❚❚" : "▶");
        int d = p.duration(), pos = p.position();
        total.setText(Arabic.position(d));
        if (!dragging) {
            elapsed.setText(Arabic.position(pos));
            seek.setProgress(d > 0 ? (int) (1000.0 * pos / d) : 0);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        Player.get(this).addListener(listener);
        ticker.post(tick);
    }

    @Override protected void onPause() {
        super.onPause();
        Player.get(this).removeListener(listener);
        ticker.removeCallbacks(tick);
    }

    @Override protected void onDestroy() {
        Player.get(this).removeListener(listener);
        ticker.removeCallbacks(tick);
        super.onDestroy();
    }
}
