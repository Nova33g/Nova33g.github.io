package eg.istamea.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

/** Plays the adhan at prayer time, in the background, with a stop button. */
public class AdhanService extends Service {
    public static final String ACTION_STOP = "eg.istamea.app.ADHAN_STOP";
    private MediaPlayer mp;

    public static void play(Context c, String prayerKey, String prayerName) {
        Intent i = new Intent(c, AdhanService.class)
                .putExtra("key", prayerKey)
                .putExtra("name", prayerName);
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception ignored) { }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String name = intent != null ? intent.getStringExtra("name") : null;
        if (name == null) name = "الصلاة";
        startForeground(2, notification(name));

        if (mp == null) {
            try {
                mp = new MediaPlayer();
                mp.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build());
                String asset = "adhan_" + Prefs.adhanSound(this) + ".mp3";
                android.content.res.AssetFileDescriptor afd = getAssets().openFd(asset);
                mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
                mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override public void onCompletion(MediaPlayer m) { stopSelf(); }
                });
                mp.prepare();
                mp.start();
            } catch (Exception e) {
                stopSelf();
            }
        }
        return START_NOT_STICKY;
    }

    private Notification notification(String prayerName) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel("adhan", "الأذان", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("صوت الأذان عند دخول وقت الصلاة");
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
        Intent stop = new Intent(this, AdhanService.class).setAction(ACTION_STOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent stopPi = PendingIntent.getService(this, 11, stop, flags);

        Intent open = new Intent(this, MainActivity.class);
        PendingIntent content = PendingIntent.getActivity(this, 12, open, flags);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "adhan")
                : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
                .setContentTitle("حان الآن وقت صلاة " + prayerName)
                .setContentText("الله أكبر — اضغط لإيقاف الأذان")
                .setContentIntent(content)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف الأذان", stopPi).build());
        return b.build();
    }

    @Override public void onDestroy() {
        if (mp != null) {
            try { mp.stop(); mp.release(); } catch (Exception ignored) { }
            mp = null;
        }
        try { stopForeground(true); } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
