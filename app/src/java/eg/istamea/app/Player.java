package eg.istamea.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Single audio player for Quran listening and one-off tracks, with a media notification. */
public final class Player {
    private static Player instance;

    public static synchronized Player get(Context c) {
        if (instance == null) instance = new Player(c.getApplicationContext());
        return instance;
    }

    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Runnable> listeners = new ArrayList<>();
    private MediaPlayer mp;
    private MediaSession session;

    private int reciter = -1;
    private int surah = 1;
    private String state = "idle"; // idle | loading | playing | paused | error
    private String singleTitle, singleSubtitle; // when playing a one-off track

    private Player(Context c) {
        this.ctx = c;
        if (Build.VERSION.SDK_INT >= 21) {
            session = new MediaSession(c, "istamea");
            session.setCallback(new MediaSession.Callback() {
                @Override public void onPlay() { toggle(); }
                @Override public void onPause() { if (isPlaying()) pause(); }
                @Override public void onSkipToNext() { next(); }
                @Override public void onSkipToPrevious() { prev(); }
                @Override public void onStop() { stop(); }
            });
        }
    }

    public void addListener(Runnable r) { if (!listeners.contains(r)) listeners.add(r); }

    public void removeListener(Runnable r) { listeners.remove(r); }

    private void changed() {
        main.post(new Runnable() {
            @Override public void run() {
                for (Runnable r : new ArrayList<>(listeners)) {
                    try { r.run(); } catch (Exception ignored) { }
                }
                PlayerService.refresh();
            }
        });
    }

    public String state() { return state; }
    public boolean isPlaying() { return "playing".equals(state); }
    public int reciterIndex() { return reciter; }
    public int surahNumber() { return surah; }

    public int position() {
        try { return mp != null ? mp.getCurrentPosition() : 0; } catch (Exception e) { return 0; }
    }

    public int duration() {
        try { return mp != null ? mp.getDuration() : 0; } catch (Exception e) { return 0; }
    }

    /** Play a surah, preferring a downloaded file when there is one. */
    public void play(int reciterIndex, int surahNumber) {
        Data.load(ctx);
        if (reciterIndex < 0 || reciterIndex >= Data.reciters.size()) return;
        reciter = reciterIndex;
        surah = surahNumber;
        singleTitle = null;
        singleSubtitle = null;
        Prefs.setLast(ctx, reciter, surah);
        Prefs.bumpStat(ctx, "surah:" + surahNumber);
        Prefs.bumpStat(ctx, "reciter:" + reciterIndex);
        File local = Downloads.file(ctx, reciterIndex, surahNumber);
        String source = local != null && local.exists() ? local.getAbsolutePath()
                : Data.reciters.get(reciter).url(surah);
        start(source);
    }

    /** Play any URL or local path once (famous recitations, adhkar audio, ...). */
    public void playUrl(String source, String title, String subtitle) {
        singleTitle = title;
        singleSubtitle = subtitle;
        start(source);
    }

    private void start(String source) {
        release();
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(source);
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override public void onPrepared(MediaPlayer m) {
                    state = "playing";
                    m.start();
                    if (session != null) session.setActive(true);
                    PlayerService.start(ctx);
                    changed();
                }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override public void onCompletion(MediaPlayer m) {
                    if (singleTitle == null && surah < 114) {
                        play(reciter, surah + 1);
                    } else {
                        state = "idle";
                        changed();
                        PlayerService.stopNow(ctx);
                    }
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override public boolean onError(MediaPlayer m, int what, int extra) {
                    state = "error";
                    changed();
                    PlayerService.stopNow(ctx);
                    return true;
                }
            });
            state = "loading";
            mp.prepareAsync();
            changed();
        } catch (Exception e) {
            state = "error";
            changed();
        }
    }

    public void toggle() {
        if ("playing".equals(state)) pause();
        else if ("paused".equals(state)) resume();
        else if ("idle".equals(state) || "error".equals(state)) {
            Data.load(ctx);
            if (singleTitle != null) return;
            int r = reciter >= 0 ? reciter : Prefs.lastReciter(ctx);
            if (r < 0 && !Data.reciters.isEmpty()) r = 0;
            play(r, surah > 0 ? surah : Prefs.lastSurah(ctx));
        }
    }

    public void pause() {
        if (mp != null && "playing".equals(state)) {
            try { mp.pause(); } catch (Exception ignored) { }
            state = "paused";
            changed();
        }
    }

    public void resume() {
        if (mp != null && "paused".equals(state)) {
            try { mp.start(); } catch (Exception ignored) { }
            state = "playing";
            changed();
        }
    }

    public void seek(int ms) {
        if (mp != null) {
            try { mp.seekTo(ms); } catch (Exception ignored) { }
            changed();
        }
    }

    public void next() {
        if (singleTitle != null) return;
        if (surah < 114) play(reciter, surah + 1);
    }

    public void prev() {
        if (singleTitle != null) return;
        if (surah > 1) play(reciter, surah - 1);
    }

    public void stop() {
        release();
        state = "idle";
        if (session != null) session.setActive(false);
        changed();
        PlayerService.stopNow(ctx);
    }

    private void release() {
        if (mp != null) {
            try { mp.reset(); mp.release(); } catch (Exception ignored) { }
            mp = null;
        }
    }

    public String title() {
        if (singleTitle != null) return singleTitle;
        Data.load(ctx);
        return "سورة " + Data.surahName(surah);
    }

    public String subtitle() {
        if (singleTitle != null) return singleSubtitle != null ? singleSubtitle : "";
        Data.load(ctx);
        if (reciter >= 0 && reciter < Data.reciters.size()) return Data.reciters.get(reciter).name;
        return "";
    }

    private PendingIntent serviceIntent(String action, int code) {
        Intent i = new Intent(ctx, PlayerService.class).setAction(action);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getService(ctx, code, i, flags);
    }

    public Notification buildNotification(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel("playback", "الاستماع", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, PlayerActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent content = PendingIntent.getActivity(c, 0, open, flags);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, "playback")
                : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(title())
                .setContentText(subtitle())
                .setContentIntent(content)
                .setOngoing(isPlaying())
                .setOnlyAlertOnce(true)
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_media_previous, "السابق", serviceIntent(PlayerService.ACTION_PREV, 1)).build())
                .addAction(new Notification.Action.Builder(
                        isPlaying() ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
                        isPlaying() ? "إيقاف مؤقت" : "تشغيل", serviceIntent(PlayerService.ACTION_TOGGLE, 2)).build())
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_media_next, "التالي", serviceIntent(PlayerService.ACTION_NEXT, 3)).build());
        if (Build.VERSION.SDK_INT >= 21 && session != null) {
            b.setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0, 1, 2));
        }
        return b.build();
    }
}
