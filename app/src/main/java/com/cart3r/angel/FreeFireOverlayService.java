
package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class FreeFireOverlayService extends Service {

    private WindowManager wm;
    private View floatingButton;
    private View panel;
    private WindowManager.LayoutParams buttonParams;

    private boolean panelOpen = false;

    private final int bg = Color.rgb(20, 21, 26);
    private final int accent = Color.rgb(220, 55, 65);

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        showButton();
    }

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= 26) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void showButton() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "ANGEL cần quyền hiển thị trên ứng dụng khác",
                    Toast.LENGTH_LONG).show();
            stopSelf();
            return;
        }

        TextView button = new TextView(this);
        button.setText("A");
        button.setTextSize(20);
        button.setTextColor(Color.WHITE);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(circle(accent));

        buttonParams = new WindowManager.LayoutParams(
                dp(52),
                dp(52),
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        buttonParams.gravity = Gravity.TOP | Gravity.START;
        buttonParams.x = dp(20);
        buttonParams.y = dp(180);

        button.setOnTouchListener(new View.OnTouchListener() {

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

                        if (Math.abs(dx) > dp(5)
                                || Math.abs(dy) > dp(5)) {
                            moved = true;
                        }

                        buttonParams.x = startX + dx;
                        buttonParams.y = startY + dy;

                        try {
                            wm.updateViewLayout(
                                    floatingButton, buttonParams);
                        } catch (Exception ignored) {}

                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            togglePanel();
                        }
                        return true;
                }

                return false;
            }
        });

        floatingButton = button;

        try {
            wm.addView(floatingButton, buttonParams);
        } catch (Exception e) {
            stopSelf();
        }
    }

    private void togglePanel() {
        if (panelOpen) {
            closePanel();
        } else {
            showPanel();
        }
    }

    private void showPanel() {
        if (panelOpen) return;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(14));
        root.setBackground(round(bg, 16));

        TextView title = new TextView(this);
        title.setText("CART3R ANGEL");
        title.setTextColor(accent);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("FREE FIRE PROFILE");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(11);
        root.addView(subtitle);

        addSlider(root, "X SENSITIVITY", "sensi_x", 100);
        addSlider(root, "Y SENSITIVITY", "sensi_y", 100);
        addSlider(root, "ACCELERATION", "acceleration", 20);
        addSlider(root, "SWIPE SPEED", "swipe_speed", 50);

        addButton(root, "ĐẶT LẠI", () -> {
            FreeFireProfile.reset(this);
            Toast.makeText(this,
                    "Đã đặt lại hồ sơ",
                    Toast.LENGTH_SHORT).show();
            closePanel();
            showPanel();
        });

        addButton(root, "ĐÓNG BẢNG", this::closePanel);

        TextView note = new TextView(this);
        note.setText(
                "Cấu hình được lưu trong ANGEL. " +
                "Bạn tự áp dụng thông số trong cài đặt game."
        );
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(10);
        note.setPadding(0, dp(8), 0, 0);
        root.addView(note);

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        dp(300),
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        overlayType(),
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.CENTER;

        panel = root;

        try {
            wm.addView(panel, params);
            panelOpen = true;
        } catch (Exception e) {
            panel = null;
            Toast.makeText(this,
                    "Không mở được bảng ANGEL",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addSlider(
            LinearLayout root,
            String title,
            String key,
            int defaultValue
    ) {
        TextView label = new TextView(this);
        label.setTextColor(Color.WHITE);
        label.setText(title);
        label.setTextSize(12);
        label.setPadding(0, dp(12), 0, 0);
        root.addView(label);

        int current = getSharedPreferences(
                "angel_motion", MODE_PRIVATE
        ).getInt(key, defaultValue);

        TextView value = new TextView(this);
        value.setTextColor(Color.LTGRAY);
        value.setText("Giá trị: " + current);
        root.addView(value);

        SeekBar bar = new SeekBar(this);
        bar.setMax(300);
        bar.setProgress(Math.max(0, Math.min(300, current)));
        root.addView(bar);

        bar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(
                    SeekBar seekBar,
                    int progress,
                    boolean fromUser
            ) {
                value.setText("Giá trị: " + progress);

                if (fromUser) {
                    getSharedPreferences(
                            "angel_motion", MODE_PRIVATE
                    ).edit().putInt(key, progress).apply();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void addButton(
            LinearLayout root,
            String text,
            Runnable action
    ) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        root.addView(button);
        button.setOnClickListener(v -> action.run());
    }

    private void closePanel() {
        if (panel != null) {
            try {
                wm.removeView(panel);
            } catch (Exception ignored) {}
            panel = null;
        }
        panelOpen = false;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable circle(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setShape(GradientDrawable.OVAL);
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        closePanel();

        if (floatingButton != null) {
            try {
                wm.removeView(floatingButton);
            } catch (Exception ignored) {}
            floatingButton = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
