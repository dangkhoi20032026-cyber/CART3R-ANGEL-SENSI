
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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class TouchZoneService extends Service {

    private WindowManager wm;
    private TextView floating;
    private LinearLayout panel;
    private WindowManager.LayoutParams buttonParams;
    private boolean panelVisible = false;

    private int startX, startY;
    private float downX, downY;
    private boolean dragging;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        createFloatingButton();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    private int dp(int n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable bg(int color, int radius,
                                int stroke, int width) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(width), stroke);
        return d;
    }

    private void createFloatingButton() {
        floating = new TextView(this);
        floating.setText("A");
        floating.setTextColor(Color.WHITE);
        floating.setTextSize(22);
        floating.setTypeface(null, 1);
        floating.setGravity(Gravity.CENTER);
        floating.setBackground(bg(
            Color.rgb(180, 0, 20), 40,
            Color.rgb(255, 65, 75), 2
        ));

        buttonParams = new WindowManager.LayoutParams(
            dp(56), dp(56),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );

        buttonParams.gravity = Gravity.TOP | Gravity.START;
        buttonParams.x = dp(16);
        buttonParams.y = dp(180);

        floating.setOnTouchListener((v, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX = buttonParams.x;
                    startY = buttonParams.y;
                    downX = e.getRawX();
                    downY = e.getRawY();
                    dragging = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    int dx = (int)(e.getRawX() - downX);
                    int dy = (int)(e.getRawY() - downY);

                    if (Math.abs(dx) + Math.abs(dy) > dp(6))
                        dragging = true;

                    if (dragging) {
                        buttonParams.x = Math.max(0, startX + dx);
                        buttonParams.y = Math.max(0, startY + dy);
                        wm.updateViewLayout(floating, buttonParams);
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                    if (!dragging) togglePanel();
                    return true;
            }
            return true;
        });

        wm.addView(floating, buttonParams);
    }

    private void togglePanel() {
        if (panelVisible) hidePanel();
        else showPanel();
    }

    private void showPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));
        panel.setBackground(bg(
            Color.rgb(18, 18, 20), 16,
            Color.rgb(190, 0, 25), 2
        ));

        TextView title = new TextView(this);
        title.setText("CART3R / ANGEL");
        title.setTextColor(Color.rgb(255, 65, 75));
        title.setTextSize(18);
        title.setTypeface(null, 1);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(10));
        panel.addView(title);

        TextView sub = new TextView(this);
        sub.setText("FLOATING CONTROL PANEL");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(10);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, dp(12));
        panel.addView(sub);

        addButton("TOÀN MÀN HÌNH", () ->
            Toast.makeText(this, "Đã chọn toàn màn hình",
                Toast.LENGTH_SHORT).show());

        addButton("NỬA PHẢI MÀN HÌNH", () ->
            Toast.makeText(this, "Đã chọn nửa phải",
                Toast.LENGTH_SHORT).show());

        addButton("ẨN BẢNG ANGEL", this::hidePanel);
        addButton("THOÁT ANGEL", () -> {
    hidePanel();
    stopSelf();

    android.os.Process.killProcess(
        android.os.Process.myPid()
    );
});

        TextView note = new TextView(this);
        note.setText("Bảng nổi hiển thị trên game. Các lựa chọn vùng hiện chỉ là giao diện, chưa thay đổi cảm ứng Free Fire.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(10);
        note.setPadding(dp(2), dp(8), dp(2), 0);
        panel.addView(note);

        WindowManager.LayoutParams p =
            new WindowManager.LayoutParams(
                dp(260),
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            );

        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = dp(90);

        wm.addView(panel, p);
        panelVisible = true;
    }

    private void addButton(String label, Runnable action) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setTypeface(null, 1);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(8), dp(12), dp(8), dp(12));
        b.setBackground(bg(
            Color.rgb(145, 0, 18), 10,
            Color.rgb(220, 35, 50), 1
        ));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(
                -1, dp(44)
            );
        lp.bottomMargin = dp(8);
        panel.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void hidePanel() {
        if (panel != null) {
            try {
                wm.removeView(panel);
            } catch (Exception ignored) { }
            panel = null;
        }
        panelVisible = false;
    }

    @Override
    public void onDestroy() {
        hidePanel();

        if (floating != null) {
            try {
                wm.removeView(floating);
            } catch (Exception ignored) { }
            floating = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
