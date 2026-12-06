package dk.qlerup.gamehelper;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

/** Only the elapsed-time expiry for the public widget status is exposed. */
public final class WidgetStatus extends ContentProvider {
    @Override public boolean onCreate() {return true;}
    @Override public Bundle call(String method,String arg,Bundle extras) {
        Bundle result=new Bundle();
        if ("status".equals(method) && StudioSettingsReceiver.enabled(getContext(),"rob-run"))
            result.putLong("activeUntil",getContext().getSharedPreferences("widget",0).getLong("until",0));
        return result;
    }
    @Override public Cursor query(Uri uri,String[] fields,String filter,String[] args,String order){return null;}
    @Override public String getType(Uri uri){return null;}
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String filter,String[] args){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues values,String filter,String[] args){throw new UnsupportedOperationException();}
}
