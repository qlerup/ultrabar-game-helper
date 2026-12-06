package dk.qlerup.gamehelper;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class GuideActivity extends Activity {
    private static final String PAGE = "file:///android_asset/index.html";
    private WebView guide;
    private LinearLayout card;
    private ValueAnimator motion;
    private String game;
    private boolean expanded;

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private boolean accept(Intent intent) {
        String requested = intent.getStringExtra("studio_game");
        if (intent.hasExtra("studio_game") && !StudioSettingsReceiver.enabled(this, requested)) return false;
        game = requested == null ? "rob-run" : requested;
        return true;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!accept(getIntent())) { finish(); return; }
        getWindow().getDecorView().setSystemUiVisibility(5894);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
        getWindow().setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        makeCard();
        boolean open = state == null ? !getIntent().hasExtra("studio_game") : state.getBoolean("expanded");
        resize(open, false);
        if (open && state != null) guide.restoreState(state);
    }

    private void makeCard() {
        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xff172126);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), 0xff526769);
        card.setBackground(bg);
        ImageView icon = new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageResource(getResources().getIdentifier(game.replace('-', '_'), "drawable", getPackageName()));
        card.addView(icon, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView status = new TextView(this);
        status.setText("Guide ready");
        status.setTextColor(0xffb3f7c0);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        card.setPadding(dp(6), dp(6), dp(6), dp(4));
        card.addView(status);
        card.setContentDescription("Open " + game.replace('-', ' ') + " guide");
        card.setFocusable(true);
        card.setOnClickListener(v -> resize(true, true));
    }

    private void openGuide() {
        guide = new WebView(this);
        guide.setBackgroundColor(0xff101718);
        guide.getSettings().setJavaScriptEnabled(true);
        guide.getSettings().setAllowContentAccess(false);
        guide.getSettings().setAllowFileAccessFromFileURLs(false);
        guide.getSettings().setAllowUniversalAccessFromFileURLs(false);
        guide.getSettings().setBlockNetworkLoads(true);
        guide.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                if (request.isForMainFrame() && "gamehelper:fold".equals(request.getUrl().toString()))
                    resize(false, true);
                return !PAGE.equals(request.getUrl().toString().split("#", 2)[0]);
            }
        });
        guide.loadUrl(PAGE + "#" + game);
    }

    private void resize(boolean full, boolean animate) {
        if (motion != null) motion.cancel();
        Point screen = new Point();
        getWindowManager().getDefaultDisplay().getRealSize(screen);
        int compact = Math.min(Math.round(screen.x * 0.30f), Math.min(screen.y, dp(144)));
        int width = full ? screen.x : compact;
        int height = full ? screen.y : compact;
        int startWidth = getWindow().getDecorView().getWidth();
        int startHeight = getWindow().getDecorView().getHeight();
        expanded = full;
        if (full && guide == null) openGuide();
        setContentView(full ? guide : card);
        if (!animate || startWidth <= 0) {
            getWindow().setLayout(width, height);
            return;
        }
        motion = ValueAnimator.ofFloat(0, 1);
        motion.setDuration(220);
        motion.addUpdateListener(a -> {
            float t = (float)a.getAnimatedValue();
            getWindow().setLayout(startWidth + Math.round((width-startWidth)*t),
                                  startHeight + Math.round((height-startHeight)*t));
        });
        motion.start();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (!accept(intent)) return;
        setIntent(intent);
        makeCard();
        boolean manual = !intent.hasExtra("studio_game");
        resize(manual, true);
        if (manual) guide.loadUrl(PAGE + "#" + game);
        else if (guide != null) { guide.destroy(); guide = null; }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("expanded", expanded);
        if (expanded && guide != null) guide.saveState(state);
    }

    @Override public void onBackPressed() {
        if (!expanded) { finish(); return; }
        guide.evaluateJavascript("window.backToKeys && window.backToKeys()", value -> {
            if (!"true".equals(value)) resize(false, true);
        });
    }
}
