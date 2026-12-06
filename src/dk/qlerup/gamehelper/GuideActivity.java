package dk.qlerup.gamehelper;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public final class GuideActivity extends Activity {
    private static final String PAGE = "file:///android_asset/index.html";
    private WebView guide;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        // Older desktop monitors may still send an activity intent. Update the tile only.
        if (getIntent().hasExtra("studio_game")) {
            if (StudioSettingsReceiver.enabled(this, getIntent().getStringExtra("studio_game")))
                GameWidget.detected(this);
            finish();
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(5894);
        guide = new WebView(this);
        guide.setBackgroundColor(0xff101718);
        guide.getSettings().setJavaScriptEnabled(true);
        guide.getSettings().setAllowContentAccess(false);
        guide.getSettings().setAllowFileAccessFromFileURLs(false);
        guide.getSettings().setAllowUniversalAccessFromFileURLs(false);
        guide.getSettings().setBlockNetworkLoads(true);
        guide.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                if (request.isForMainFrame() && "gamehelper:fold".equals(request.getUrl().toString())) finish();
                return !PAGE.equals(request.getUrl().toString().split("#", 2)[0]);
            }
        });
        setContentView(guide);
        if (state == null || guide.restoreState(state) == null) guide.loadUrl(PAGE + "#rob-run");
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (guide != null) guide.saveState(state);
    }
    @Override public void onBackPressed() {
        guide.evaluateJavascript("window.backToKeys && window.backToKeys()", value -> {
            if (!"true".equals(value)) finish();
        });
    }
}
