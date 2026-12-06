package dk.qlerup.gamehelper;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Iterator;
import studio.settings.StudioSettingsBridge;

public final class StudioSettingsReceiver extends StudioSettingsBridge {
    static boolean enabled(Context context, String game) {
        return game != null && game.matches("[a-z][a-z0-9-]{0,47}") &&
            context.getSharedPreferences("auto_games", 0).getBoolean(game.replace('-', '_'), false);
    }

    protected JSONObject readValues(Context context, JSONObject schema) throws Exception {
        JSONObject values = new JSONObject();
        JSONArray fields = schema.getJSONArray("fields");
        SharedPreferences prefs = context.getSharedPreferences("auto_games", 0);
        for (int i = 0; i < fields.length(); i++) {
            String key = fields.getJSONObject(i).getString("key");
            values.put(key, prefs.getBoolean(key, false));
        }
        return values;
    }

    protected void applyValues(Context context, JSONObject values) throws Exception {
        SharedPreferences.Editor edit = context.getSharedPreferences("auto_games", 0).edit().clear();
        for (Iterator<String> keys = values.keys(); keys.hasNext();) {
            String key = keys.next();
            edit.putBoolean(key, values.getBoolean(key));
        }
        if (!edit.commit()) throw new java.io.IOException("Could not save game choices");
        GameWidget.refresh(context);
    }
}
