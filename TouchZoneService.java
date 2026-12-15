package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

public class TouchZoneService extends Service {
    public static final String ACTION_TOGGLE = "com.cart3r.angel.TOGGLE";
    private WindowManager windowManager;
    private View overlay;

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (overlay != null) {
            windowManager.removeView(overlay);
            overlay = null;
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        int zone = getSharedPreferences("angel", MODE_PRIVATE).getInt("zone", 0);
        FrameLayout frame = new FrameLayout(this);
        GradientDrawable border = new GradientDrawable();
        border.setColor(0x18ff2d41);
        border.setStroke(3, 0x99ff2d41);
        border.setCornerRadius(18);

        View shape = new View(this);
        shape.setBackground(border);
        int width = zone == 0 ? WindowManager.LayoutParams.MATCH_PARENT
            : getResources().getDisplayMetrics().widthPixels / 2;
        FrameLayout.LayoutParams child = new FrameLayout.LayoutParams(
            width, FrameLayout.LayoutParams.MATCH_PARENT,
            zone == 0 ? Gravity.CENTER : Gravity.RIGHT);
        frame.addView(shape, child);

        int type = android.os.Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        windowManager.addView(frame, params);
        overlay = frame;
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        if (overlay != null) {
            windowManager.removeView(overlay);
            overlay = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
