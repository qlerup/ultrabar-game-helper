package dk.qlerup.gamehelper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class GameCheckReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        setResultCode(StudioSettingsReceiver.enabled(context, intent.getStringExtra("studio_game")) ? 17 : 0);
    }
}
