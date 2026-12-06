package dk.qlerup.gamehelper;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;

public final class GuideActivity extends Activity {
    private WebView view;
    private static final String PAGE = "file:///android_asset/index.html";

    private String game(Intent intent) {
        String id = intent.getStringExtra("studio_game");
        return id != null && id.matches("[a-z0-9][a-z0-9-]{0,47}") ? id : "";
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894);
        view = new WebView(this);
        view.setBackgroundColor(0xff171420);
        view.getSettings().setJavaScriptEnabled(true);
        view.getSettings().setAllowContentAccess(false);
        view.getSettings().setAllowFileAccessFromFileURLs(false);
        view.getSettings().setAllowUniversalAccessFromFileURLs(false);
        view.getSettings().setBlockNetworkLoads(true);
        view.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                return !PAGE.equals(request.getUrl().toString().split("#", 2)[0]);
            }
        });
        setContentView(view);
        if (state == null || view.restoreState(state) == null)
            view.loadUrl(PAGE + "#" + game(getIntent()));
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        view.loadUrl(PAGE + "#" + game(intent));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        view.saveState(state);
    }

    @Override public void onBackPressed() {
        view.evaluateJavascript("window.backToKeys && window.backToKeys()", value -> {
            if (!"true".equals(value)) finish();
        });
    }
}
