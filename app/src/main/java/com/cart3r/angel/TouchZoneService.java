
package com.cart3r.angel;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class TouchZoneService extends Service {

    private static final String PREFS = "angel_motion";

    private WindowManager wm;
    private TextView floating;
    private TextView closeFloating;
    private LinearLayout panel;

    private WindowManager.LayoutParams buttonParams;
    private WindowManager.LayoutParams closeParams;

    private boolean panelVisible = false;
    private int startX, startY;
    private float downX, downY;
    private boolean dragging;

    private SharedPreferences prefs;
    private int zone = 0;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        zone = prefs.getInt("zone", 0);

        if (android.os.Build.VERSION.SDK_INT >= 23
                && !android.provider.Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "ANGEL cần quyền hiển thị trên ứng dụng khác",
                    Toast.LENGTH_LONG).show();
            stopSelf();
            return;
        }

        createFloatingButton();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("zone")) {
            zone = intent.getIntExtra("zone", zone);
            prefs.edit().putInt("zone", zone).apply();
        }
        return START_STICKY;
    }

    private int dp(int n) {
        return (int) (n * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable bg(
            int color, int radius, int stroke, int width) {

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
                Color.rgb(180, 0, 20),
                40,
                Color.rgb(255, 65, 75),
                2
        ));

        buttonParams = new WindowManager.LayoutParams(
                dp(56),
                dp(56),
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

                    int dx = (int) (e.getRawX() - downX);
                    int dy = (int) (e.getRawY() - downY);

                    if (Math.abs(dx) + Math.abs(dy) > dp(6)) {
                        dragging = true;
                    }

                    if (dragging) {
                        buttonParams.x = Math.max(0, startX + dx);
                        buttonParams.y = Math.max(0, startY + dy);

                        try {
                            wm.updateViewLayout(floating, buttonParams);

                            if (closeFloating != null
                                    && closeParams != null) {

                                closeParams.x =
                                        buttonParams.x + dp(60);

                                closeParams.y = buttonParams.y;

                                wm.updateViewLayout(
                                        closeFloating,
                                        closeParams
                                );
                            }

                        } catch (Exception ignored) { }
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                    if (!dragging) {
                        togglePanel();
                    }
                    return true;
            }

            return true;
        });

        wm.addView(floating, buttonParams);

        createCloseBubble();
    }

    // Nút X tắt ANGEL ngay cạnh bong bóng A
    private void createCloseBubble() {

        closeFloating = new TextView(this);
        closeFloating.setText("×");
        closeFloating.setTextColor(Color.WHITE);
        closeFloating.setTextSize(23);
        closeFloating.setTypeface(null, 1);
        closeFloating.setGravity(Gravity.CENTER);

        closeFloating.setBackground(bg(
                Color.rgb(90, 0, 0),
                24,
                Color.rgb(255, 80, 80),
                2
        ));

        closeParams = new WindowManager.LayoutParams(
                dp(34),
                dp(34),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        closeParams.gravity = Gravity.TOP | Gravity.START;
        closeParams.x = buttonParams.x + dp(60);
        closeParams.y = buttonParams.y;

        closeFloating.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Đã tắt ANGEL",
                    Toast.LENGTH_SHORT).show();
            stopSelf();
        });

        wm.addView(closeFloating, closeParams);
    }

    private void togglePanel() {
        if (panelVisible) {
            hidePanel();
        } else {
            showPanel();
        }
    }

    private void showPanel() {

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(false);
        scroll.setBackground(bg(
                Color.rgb(18, 18, 20),
                16,
                Color.rgb(190, 0, 25),
                2
        ));

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(
                dp(16), dp(14), dp(16), dp(14)
        );

        scroll.addView(panel);

        TextView title = new TextView(this);
        title.setText("CART3R / ANGEL");
        title.setTextColor(Color.rgb(255, 65, 75));
        title.setTextSize(18);
        title.setTypeface(null, 1);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(4));

        panel.addView(title);

        TextView sub = new TextView(this);
        sub.setText("FLOATING CONTROL PANEL");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(10);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, dp(10));

        panel.addView(sub);

        addSlider("STRETCH X", "stretch_x",
                10, 300, 100, true);

        addSlider("STRETCH Y", "stretch_y",
                10, 300, 100, true);

        addSlider("ACCELERATION", "acceleration",
                10, 100, 20, false);

        addSlider("SWIPE SPEED", "swipe_speed",
                1, 100, 50, false);

        addButton(
                zone == 0
                        ? "✓ TOÀN MÀN HÌNH"
                        : "TOÀN MÀN HÌNH",
                () -> {
                    zone = 0;
                    prefs.edit().putInt("zone", zone).apply();

                    Toast.makeText(this,
                            "Đã chọn toàn màn hình",
                            Toast.LENGTH_SHORT).show();

                    hidePanel();
                    showPanel();
                }
        );

        addButton(
                zone == 1
                        ? "✓ NỬA PHẢI MÀN HÌNH"
                        : "NỬA PHẢI MÀN HÌNH",
                () -> {
                    zone = 1;
                    prefs.edit().putInt("zone", zone).apply();

                    Toast.makeText(this,
                            "Đã chọn nửa phải màn hình",
                            Toast.LENGTH_SHORT).show();

                    hidePanel();
                    showPanel();
                }
        );

        addButton("ẨN BẢNG ANGEL", this::hidePanel);

        addButton("THOÁT ANGEL", () -> {
            hidePanel();
            stopSelf();
        });

        TextView note = new TextView(this);

        note.setText(
                "Các thanh trượt lưu thông số trong ANGEL. "
                + "Chúng chưa thay đổi tọa độ cảm ứng trong Free Fire."
        );

        note.setTextColor(Color.GRAY);
        note.setTextSize(10);
        note.setPadding(dp(2), dp(6), dp(2), 0);

        panel.addView(note);

        WindowManager.LayoutParams p =
                new WindowManager.LayoutParams(
                        dp(300),
                        Math.min(
                                (int) (
                                    getResources()
                                    .getDisplayMetrics()
                                    .heightPixels * 0.78f
                                ),
                                dp(560)
                        ),
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = dp(70);

        wm.addView(scroll, p);

        panel.setTag(scroll);
        panelVisible = true;
    }

    private void addSlider(
            String title,
            String key,
            int min,
            int max,
            int defaultValue,
            boolean multiplier) {

        TextView label = new TextView(this);
        label.setTextColor(Color.WHITE);
        label.setTextSize(13);
        label.setTypeface(null, 1);
        label.setPadding(0, dp(7), 0, 0);

        panel.addView(label);

        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);

        int current = prefs.getInt(key, defaultValue);
        current = Math.max(min, Math.min(max, current));

        bar.setProgress(current - min);

        panel.addView(
                bar,
                new LinearLayout.LayoutParams(-1, dp(34))
        );

        Runnable updateLabel = () -> {

            int value = bar.getProgress() + min;

            if (multiplier) {
                label.setText(
                        title + ": " + (value / 100.0f) + "x"
                );

            } else if ("acceleration".equals(key)) {
                label.setText(
                        title + ": " + (value / 10.0f) + "x"
                );

            } else {
                label.setText(title + ": " + value);
            }
        };

        updateLabel.run();

        bar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(
                    SeekBar seekBar,
                    int progress,
                    boolean fromUser) {

                int value = progress + min;

                updateLabel.run();

                if (fromUser) {
                    prefs.edit().putInt(key, value).apply();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void addButton(String label, Runnable action) {

        TextView b = new TextView(this);

        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setTypeface(null, 1);
        b.setGravity(Gravity.CENTER);

        b.setPadding(
                dp(8), dp(10), dp(8), dp(10)
        );

        b.setBackground(bg(
                Color.rgb(145, 0, 18),
                10,
                Color.rgb(220, 35, 50),
                1
        ));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(42));

        lp.bottomMargin = dp(7);

        panel.addView(b, lp);

        b.setOnClickListener(v -> action.run());
    }

    private void hidePanel() {

        if (panel != null) {

            try {
                Object tag = panel.getTag();

                if (tag instanceof ScrollView) {
                    wm.removeView((ScrollView) tag);
                }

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

        if (closeFloating != null) {
            try {
                wm.removeView(closeFloating);
            } catch (Exception ignored) { }

            closeFloating = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
