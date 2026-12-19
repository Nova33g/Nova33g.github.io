package eg.istamea.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Fires at prayer time: starts the adhan and re-arms the next alarms. */
public class AdhanReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent intent) {
        String key = intent != null ? intent.getStringExtra("key") : null;
        String name = intent != null ? intent.getStringExtra("name") : null;
        if (name == null) name = "الصلاة";
        if (Prefs.adhanOn(c) && key != null && Prefs.adhanFor(c, key)) {
            AdhanService.play(c, key, name);
        }
        AdhanScheduler.reschedule(c);
    }
}
