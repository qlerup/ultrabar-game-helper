package dk.qlerup.gamehelper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.Base64;
import android.view.View;
import android.widget.FrameLayout;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** Render a draft without creating a live widget or changing saved settings. */
public final class StudioWidgetPreview extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String encoded = intent.getStringExtra("request");
        if (encoded == null || encoded.length() > 32768 || !isOrderedBroadcast()) return;
        Bitmap bitmap = null;
        try {
            JSONObject request = new JSONObject(new String(Base64.decode(encoded, Base64.URL_SAFE), StandardCharsets.UTF_8));
            int width = request.getInt("width"), height = request.getInt("height");
            if (width <= 0 || height <= 0 || width > 512 || height > 280) return;
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            draw(context, new Canvas(bitmap), request, width, height);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (bitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes) && bytes.size() <= 192 * 1024) {
                setResultData(Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP));
            }
        } catch (Exception ignored) {
            setResultData(null);
        } finally {
            if (bitmap != null) bitmap.recycle();
        }
    }

    private void draw(Context context, Canvas canvas, JSONObject request, int width, int height) throws Exception {
        FrameLayout parent = new FrameLayout(context);
        View view = GameWidget.render(context).apply(context, parent);
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, width, height);
        view.draw(canvas);
    }
}
