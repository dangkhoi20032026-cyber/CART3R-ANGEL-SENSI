
package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TouchZoneService extends Service {

    private WindowManager wm;
    private TextView floating;
    private LinearLayout panel;
    private WindowManager.LayoutParams buttonParams;
    private WindowManager.LayoutParams panelParams;
    private boolean panelVisible = false;

    private int dp(int n) {
        return (int) (n * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (floating != null) return START_STICKY;

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        floating = new TextView(this);
        floating.setText("A");
        floating.setTextColor(Color.WHITE);
        floating.setTextSize(22);
        floating.setGravity(Gravity.CENTER);
        floating.setElevation(dp(8));

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(180, 0, 20));
        circle.setStroke(dp(2), Color.rgb(255, 65, 75));
        floating.setBackground(circle);

        buttonParams = new WindowManager.LayoutParams(
                dp(56), dp(56),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        buttonParams.gravity = Gravity.TOP | Gravity.START;
        buttonParams.x = dp(16);
        buttonParams.y = dp(180);

        floating.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float downX, downY;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = buttonParams.x;
                        startY = buttonParams.y;
                        downX = e.getRawX();
                        downY = e.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (e.getRawX() - downX);
                        int dy = (int) (e.getRawY() - downY);

                        if (Math.abs(dx) + Math.abs(dy) > dp(5))
                            moved = true;

                        buttonParams.x = Math.max(0, startX + dx);
                        buttonParams.y = Math.max(0, startY + dy);
                        wm.updateViewLayout(floating, buttonParams);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) togglePanel();
                        return true;
                }
                return true;
            }
        });

        wm.addView(floating, buttonParams);
        return START_STICKY;
    }

    private void togglePanel() {
        if (panelVisible) {
            hidePanel();
        } else {
            showPanel();
        }
    }

    private void showPanel() {
        if (panel != null) return;

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));
        panel.setBackgroundColor(Color.rgb(15, 15, 15));

        GradientDrawable border = new GradientDrawable();
        border.setColor(Color.rgb(15, 15, 15));
        border.setCornerRadius(dp(14));
        border.setStroke(dp(2), Color.rgb(190, 0, 25));
        panel.setBackground(border);

        TextView title = new TextView(this);
        title.setText("CART3R ANGEL");
        title.setTextColor(Color.rgb(255, 55, 65));
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView status = new TextView(this);
        status.setText("ANGEL OVERLAY ĐANG HOẠT ĐỘNG");
        status.setTextColor(Color.WHITE);
        status.setTextSize(13);
        status.setPadding(0, dp(12), 0, dp(12));
        panel.addView(status);

        addPanelButton("VÙNG CHẠM: TOÀN MÀN HÌNH");
        addPanelButton("VÙNG CHẠM: NỬA PHẢI");
        addPanelButton("ĐÓNG BẢNG ĐIỀU KHIỂN");
        addPanelButton("TẮT ANGEL");

        panelParams = new WindowManager.LayoutParams(
                dp(260), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        panelParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        panelParams.y = dp(100);

        wm.addView(panel, panelParams);
        panelVisible = true;
    }

    private void addPanelButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(11);
        b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(160, 0, 20)
                )
        );

        panel.addView(b);

        if (label.equals("ĐÓNG BẢNG ĐIỀU KHIỂN")) {
            b.setOnClickListener(v -> hidePanel());
        } else if (label.equals("TẮT ANGEL")) {
            b.setOnClickListener(v -> stopSelf());
        } else {
            b.setOnClickListener(v ->
                    android.widget.Toast.makeText(
                            this,
                            "Đây là lựa chọn giao diện, chưa thay đổi cảm ứng Free Fire",
                            android.widget.Toast.LENGTH_SHORT
                    ).show()
            );
        }
    }

    private void hidePanel() {
        if (panel != null) {
            wm.removeView(panel);
            panel = null;
        }
        panelVisible = false;
    }

    @Override
    public void onDestroy() {
        hidePanel();

        if (floating != null && wm != null) {
            wm.removeView(floating);
            floating = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
