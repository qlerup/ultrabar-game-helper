package dk.qlerup.gamehelper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class GameCheckReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (StudioSettingsReceiver.enabled(context, intent.getStringExtra("studio_game"))) {
            GameWidget.detected(context);
            // 18 acknowledges an inline update; older monitors launch only on 17.
            setResultCode(18);
        } else setResultCode(0);
    }
}
