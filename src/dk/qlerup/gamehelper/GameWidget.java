package dk.qlerup.gamehelper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.RemoteViews;

public final class GameWidget extends AppWidgetProvider {
    private static final String EXPIRE = "dk.qlerup.gamehelper.EXPIRE";
    private static final long TIMEOUT_MS = 30000;

    static boolean running(Context c) {
        long left = c.getSharedPreferences("widget", 0).getLong("until", 0) - SystemClock.elapsedRealtime();
        return left > 0 && left <= TIMEOUT_MS && StudioSettingsReceiver.enabled(c, "rob-run");
    }

    static RemoteViews render(Context c) {
        String pkg = c.getPackageName();
        RemoteViews view = new RemoteViews(pkg, c.getResources().getIdentifier("game_widget", "layout", pkg));
        boolean active = running(c);
        view.setImageViewResource(c.getResources().getIdentifier("artwork","id",pkg),
            c.getResources().getIdentifier(active ? "rob_run" : "idle_guide","drawable",pkg));
        view.setTextViewText(c.getResources().getIdentifier("title","id",pkg),active ? "ROB RUN" : "Game Helper");
        view.setTextViewText(c.getResources().getIdentifier("status","id",pkg), active ? "Game running" : "");
        view.setViewVisibility(c.getResources().getIdentifier("session_caption","id",pkg),
            active ? android.view.View.VISIBLE : android.view.View.GONE);
        view.setContentDescription(c.getResources().getIdentifier("tile","id",pkg),
            active ? "ROB RUN running. Open key guide" : "Game Helper. No game detected. Open guide");
        Intent open = new Intent(c, GuideActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        view.setOnClickPendingIntent(c.getResources().getIdentifier("tile","id",pkg),
            PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        return view;
    }

    private static void notifyClock(Context c) {
        c.sendBroadcast(new Intent("dk.qlerup.gamehelper.SESSION_CHANGED").setPackage("dk.qlerup.flipclock"));
    }

    static void refresh(Context c) {
        notifyClock(c);
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        manager.updateAppWidget(new ComponentName(c, GameWidget.class), render(c));
    }

    static void stopped(Context c) {
        c.getSharedPreferences("widget", 0).edit().remove("until").apply();
        refresh(c);
    }

    static void detected(Context c) {
        boolean alreadyRunning = running(c);
        long now = SystemClock.elapsedRealtime();
        SharedPreferences prefs = c.getSharedPreferences("widget", 0);
        long until = prefs.getLong("until", 0);
        if (alreadyRunning && until - now > TIMEOUT_MS / 2) return;
        prefs.edit().putLong("until", now + TIMEOUT_MS).apply();
        AlarmManager alarms = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent expire = new Intent(c, GameWidget.class).setAction(EXPIRE);
        alarms.setExact(AlarmManager.ELAPSED_REALTIME, now + TIMEOUT_MS,
            PendingIntent.getBroadcast(c, 0, expire, PendingIntent.FLAG_IMMUTABLE));
        if (alreadyRunning) notifyClock(c);
        else refresh(c);
    }

    @Override public void onReceive(Context c, Intent i) {
        if (EXPIRE.equals(i.getAction())) refresh(c);
        else super.onReceive(c, i);
    }
    @Override public void onUpdate(Context c, AppWidgetManager manager, int[] ids) {
        manager.updateAppWidget(ids, render(c));
    }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager manager, int id, Bundle options) {
        manager.updateAppWidget(id, render(c));
    }
}
