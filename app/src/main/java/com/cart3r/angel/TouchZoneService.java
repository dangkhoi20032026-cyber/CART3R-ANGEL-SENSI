
package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class TouchZoneService extends Service {

    private WindowManager windowManager;
    private View overlay;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (overlay != null) {
            windowManager.removeView(overlay);
            overlay = null;
        }

        int zone = intent != null ? intent.getIntExtra("zone", 0) : 0;

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        overlay = new View(this);
        overlay.setBackgroundColor(0x33FF0000);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            zone == 0 ? WindowManager.LayoutParams.MATCH_PARENT
                      : getResources().getDisplayMetrics().widthPixels / 2,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = zone == 0
            ? Gravity.TOP | Gravity.START
            : Gravity.TOP | Gravity.RIGHT;

        windowManager.addView(overlay, params);

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (overlay != null && windowManager != null) {
            windowManager.removeView(overlay);
            overlay = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
