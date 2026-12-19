package eg.istamea.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Re-arms prayer alarms after a reboot, an update, or a time change. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent intent) {
        try { AdhanScheduler.reschedule(c); } catch (Exception ignored) { }
    }
}
