
package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.TextView;

public class TouchZoneService extends Service {

    private WindowManager x;
    private TextView y;
    private WindowManager.LayoutParams z;

    @Override
    public int onStartCommand(Intent i, int f, int s) {
        if (y != null) return START_STICKY;

        x = (WindowManager) getSystemService(WINDOW_SERVICE);

        y = new TextView(this);
        y.setText("A");
        y.setTextColor(-1);
        y.setTextSize(22);
        y.setGravity(Gravity.CENTER);
        y.setElevation(d(8));

        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Color.rgb(180, 0, 20));
        g.setStroke(d(2), Color.rgb(255, 65, 75));
        y.setBackground(g);

        z = new WindowManager.LayoutParams(
            d(56), d(56),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        z.gravity = Gravity.TOP | Gravity.START;
        z.x = d(16);
        z.y = d(180);

        y.setOnTouchListener((v, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    a = z.x;
                    b = z.y;
                    c = e.getRawX();
                    h = e.getRawY();
                    m = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    int dx = (int)(e.getRawX() - c);
                    int dy = (int)(e.getRawY() - h);

                    if (Math.abs(dx) + Math.abs(dy) > d(5))
                        m = true;

                    z.x = Math.max(0, a + dx);
                    z.y = Math.max(0, b + dy);
                    x.updateViewLayout(y, z);
                    return true;

                case MotionEvent.ACTION_UP:
                    if (!m) {
                        Intent q = new Intent(
                            this, MainActivity.class
                        );
                        q.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(q);
                    }
                    return true;
            }
            return true;
        });

        x.addView(y, z);
        return START_STICKY;
    }

    private int a, b;
    private float c, h;
    private boolean m;

    private int d(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onDestroy() {
        if (y != null && x != null) {
            x.removeView(y);
            y = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }
}
