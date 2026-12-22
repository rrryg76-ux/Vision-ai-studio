package com.angkuriz.visionai;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.*;
import java.io.IOException;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String HOST = "app.visionai.local";
    private WebView web;
    private ValueCallback<Uri[]> picker;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setFitsSystemWindows(true);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Saver(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            // Halaman dilayani dari dalam APK; tidak ada akses internet.
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                if (!HOST.equals(r.getUrl().getHost())) return null;
                String path = r.getUrl().getPath();
                if (path == null || path.equals("/")) path = "/index.html";
                String mime = path.endsWith(".html") ? "text/html"
                        : path.endsWith(".js") || path.endsWith(".mjs") ? "text/javascript"
                        : path.endsWith(".wasm") ? "application/wasm"
                        : path.endsWith(".json") ? "application/json" : "application/octet-stream";
                try {
                    return new WebResourceResponse(mime, "utf-8", getAssets().open(path.substring(1)));
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null,
                            new java.io.ByteArrayInputStream(new byte[0]));
                }
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !HOST.equals(r.getUrl().getHost());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                String[] types = p.getAcceptTypes();
                String type = types.length > 0 && (types[0].startsWith("video/") || types[0].startsWith("audio/")) ? types[0] : "*/*";
                Intent i = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type);
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                try { startActivityForResult(i, 1); }
                catch (Exception e) { picker = null; return false; }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/");
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (request != 1 || picker == null) return;
        Uri[] uris = null;
        if (result == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                uris = new Uri[data.getClipData().getItemCount()];
                for (int i = 0; i < uris.length; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) uris = new Uri[]{ data.getData() };
        }
        picker.onReceiveValue(uris);
        picker = null;
    }

    // Menulis hasil ekspor ke folder Download secara bertahap.
    private class Saver {
        private OutputStream out;
        private Uri uri;
        private boolean ok;

        @JavascriptInterface public boolean begin(String name) {
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name.replaceAll("[^A-Za-z0-9._ -]", "_"));
                uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                out = getContentResolver().openOutputStream(uri);
                return ok = out != null;
            } catch (Exception e) { return ok = false; }
        }
        @JavascriptInterface public boolean chunk(String base64) {
            try { out.write(Base64.decode(base64, Base64.DEFAULT)); return true; }
            catch (Exception e) { return ok = false; }
        }
        @JavascriptInterface public boolean end() {
            try { out.close(); return ok; }
            catch (Exception e) { return false; }
        }
    }
}
