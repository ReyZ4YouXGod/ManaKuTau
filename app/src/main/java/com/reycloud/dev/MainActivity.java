package com.reycloud.dev;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.*;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    WebView wv;
    SwipeRefreshLayout srl;
    ProgressBar pb;
    static final String HOME = "https://reyweb.xyzid.store";

    @SuppressLint("SetJavaScriptEnabled")
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_main);
        wv  = findViewById(R.id.webview);
        srl = findViewById(R.id.swipe);
        pb  = findViewById(R.id.progress);
        BottomNavigationView nav = findViewById(R.id.bottomNav);

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setBuiltInZoomControls(false);
        ws.setAllowFileAccess(true);
        ws.setSupportMultipleWindows(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);
        ws.setUserAgentString(ws.getUserAgentString() + " WebViewApp/ReyCloud");

        wv.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String u, android.graphics.Bitmap f) {
                pb.setVisibility(View.VISIBLE); srl.setRefreshing(false);
            }
            @Override public void onPageFinished(WebView v, String u) {
                pb.setVisibility(View.GONE); srl.setRefreshing(false);
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("http") || u.startsWith("https")) { v.loadUrl(u); return true; }
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch(Exception ignored) {}
                return true;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) wv.loadData(
                    "<html><body style='background:#111;color:#fff;font-family:sans-serif;height:100vh;display:flex;align-items:center;justify-content:center;text-align:center'><div><h2>📡 Tidak ada koneksi</h2><p>Periksa internet kamu</p><button onclick='location.reload()' style='padding:14px 28px;background:#FF6600;color:#fff;border:none;border-radius:10px;font-size:16px;cursor:pointer'>Coba Lagi</button></div></body></html>",
                    "text/html","utf-8");
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> fc, FileChooserParams p) {
                try { startActivityForResult(Intent.createChooser(p.createIntent(),"Pilih File"), 1); }
                catch(Exception e) { Toast.makeText(MainActivity.this,"Tidak bisa buka file",Toast.LENGTH_SHORT).show(); }
                return true;
            }
        });

        srl.setColorSchemeColors(android.graphics.Color.parseColor("#FF6600"));
        srl.setOnRefreshListener(() -> wv.reload());

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if      (id == R.id.nav_back)    { if(wv.canGoBack()) wv.goBack(); else Toast.makeText(this,"Tidak ada halaman sebelumnya",Toast.LENGTH_SHORT).show(); }
            else if (id == R.id.nav_home)    { wv.loadUrl(HOME); }
            else if (id == R.id.nav_reload)  { wv.reload(); }
            else if (id == R.id.nav_forward) { if(wv.canGoForward()) wv.goForward(); }
            else if (id == R.id.nav_share)   {
                Intent sh = new Intent(Intent.ACTION_SEND);
                sh.setType("text/plain");
                sh.putExtra(Intent.EXTRA_TEXT, wv.getUrl());
                startActivity(Intent.createChooser(sh,"Share via"));
            }
            return true;
        });

        wv.loadUrl(HOME);
    }

    @Override public boolean onKeyDown(int k, KeyEvent e) {
        if (k == KeyEvent.KEYCODE_BACK && wv.canGoBack()) { wv.goBack(); return true; }
        return super.onKeyDown(k, e);
    }
}