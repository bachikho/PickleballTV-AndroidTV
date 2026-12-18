package com.tv.pickleballlive;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private CursorOverlay cursorOverlay;
    private float cursorX = 500f, cursorY = 300f;
    private int speed = 25;
    private long lastKeyTime = 0;
    private final Handler hideHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideCursorRunnable = () -> {
        if (cursorOverlay != null) cursorOverlay.setVisibility(View.GONE);
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUI();

        FrameLayout rootLayout = new FrameLayout(this);
        webView = new WebView(this);
        cursorOverlay = new CursorOverlay(this);

        rootLayout.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        rootLayout.addView(cursorOverlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(rootLayout);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("https://stream.pickleballtv.com/live");

        resetHideTimer();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
            keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
            keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {

            resetHideTimer();
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                long now = SystemClock.uptimeMillis();
                speed = (now - lastKeyTime < 150) ? Math.min(speed + 10, 80) : 25;
                lastKeyTime = now;

                int maxW = webView.getWidth() > 0 ? webView.getWidth() : 1920;
                int maxH = webView.getHeight() > 0 ? webView.getHeight() : 1080;

                switch (keyCode) {
                    case KeyEvent.KEYCODE_DPAD_UP:
                        cursorY = Math.max(0, cursorY - speed);
                        break;
                    case KeyEvent.KEYCODE_DPAD_DOWN:
                        cursorY = Math.min(maxH, cursorY + speed);
                        break;
                    case KeyEvent.KEYCODE_DPAD_LEFT:
                        cursorX = Math.max(0, cursorX - speed);
                        break;
                    case KeyEvent.KEYCODE_DPAD_RIGHT:
                        cursorX = Math.min(maxW, cursorX + speed);
                        break;
                    case KeyEvent.KEYCODE_DPAD_CENTER:
                    case KeyEvent.KEYCODE_ENTER:
                        simulateClick(cursorX, cursorY);
                        break;
                }
                cursorOverlay.invalidate();
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void simulateClick(float x, float y) {
        long downTime = SystemClock.uptimeMillis();
        MotionEvent downEvent = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent upEvent = MotionEvent.obtain(downTime, downTime + 50, MotionEvent.ACTION_UP, x, y, 0);
        webView.dispatchTouchEvent(downEvent);
        webView.dispatchTouchEvent(upEvent);
        downEvent.recycle();
        upEvent.recycle();
    }

    private void resetHideTimer() {
        if (cursorOverlay != null) cursorOverlay.setVisibility(View.VISIBLE);
        hideHandler.removeCallbacks(hideCursorRunnable);
        hideHandler.postDelayed(hideCursorRunnable, 4000);
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private class CursorOverlay extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public CursorOverlay(Context context) {
            super(context);
            fillPaint.setColor(Color.parseColor("#CCFFD600"));
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setStrokeWidth(4f);
            strokePaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawCircle(cursorX, cursorY, 18f, fillPaint);
            canvas.drawCircle(cursorX, cursorY, 18f, strokePaint);
        }
    }
}
