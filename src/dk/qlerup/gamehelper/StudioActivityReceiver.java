package dk.qlerup.gamehelper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Only an enabled game in this package can update the inline guide. */
public final class StudioActivityReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!(context.getPackageName() + ".STUDIO_ACTIVITY").equals(intent.getAction())) return;
        if (!"rob_run".equals(intent.getStringExtra("setting")) || !intent.hasExtra("active")) return;
        if (!StudioSettingsReceiver.enabled(context, "rob-run")) return;
        if (intent.getBooleanExtra("active", false)) GameWidget.detected(context);
        else GameWidget.stopped(context);
        setResultCode(18);
    }
}
