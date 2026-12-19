package eg.istamea.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

/** Keeps audio playing in the background with a media notification. */
public class PlayerService extends Service {
    public static final String ACTION_TOGGLE = "eg.istamea.app.TOGGLE";
    public static final String ACTION_NEXT = "eg.istamea.app.NEXT";
    public static final String ACTION_PREV = "eg.istamea.app.PREV";
    public static final String ACTION_STOP = "eg.istamea.app.STOP";

    private static volatile PlayerService instance;

    public static void start(Context c) {
        Intent i = new Intent(c, PlayerService.class);
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception ignored) { }
    }

    public static void stopNow(Context c) {
        try { c.stopService(new Intent(c, PlayerService.class)); } catch (Exception ignored) { }
    }

    static void refresh() {
        PlayerService s = instance;
        if (s != null) s.update();
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        Player p = Player.get(this);
        try {
            startForeground(1, p.buildNotification(this));
        } catch (Exception ignored) { }
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_TOGGLE.equals(action)) p.toggle();
        else if (ACTION_NEXT.equals(action)) p.next();
        else if (ACTION_PREV.equals(action)) p.prev();
        else if (ACTION_STOP.equals(action)) p.stop();
        return START_NOT_STICKY;
    }

    private void update() {
        try {
            Notification n = Player.get(this).buildNotification(this);
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (Player.get(this).isPlaying() || "paused".equals(Player.get(this).state()) || "loading".equals(Player.get(this).state())) {
                nm.notify(1, n);
            }
        } catch (Exception ignored) { }
    }

    @Override public void onDestroy() {
        instance = null;
        try { stopForeground(true); } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
