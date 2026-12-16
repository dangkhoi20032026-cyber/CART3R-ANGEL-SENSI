
package com.cart3r.angel;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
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

public class TouchZoneService extends Service {

    private static final String CHANNEL_ID = "angel_overlay_channel";
    private static final int NOTIFICATION_ID = 2026;

    private WindowManager windowManager;
    private View floatingButton;
    private View panel;
    private WindowManager.LayoutParams floatingParams;

    private boolean panelVisible = false;

    private final int backgroundColor = Color.rgb(20, 21, 25);
    private final int panelColor = Color.rgb(34, 36, 42);
    private final int accentColor = Color.rgb(190, 55, 65);
    private final int textColor = Color.rgb(240, 240, 240);

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager)
                getSystemService(WINDOW_SERVICE);
    }

    @Override
    public int onStartCommand(
            Intent intent,
            int flags,
            int startId
    ) {
        try {
            startAngelForeground();
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Không thể khởi động dịch vụ ANGEL",
                    Toast.LENGTH_LONG
            ).show();

            stopSelf();
            return START_NOT_STICKY;
        }

        if (intent != null && intent.hasExtra("zone")) {
            String zone = intent.getStringExtra("zone");

            getSharedPreferences("angel_motion", MODE_PRIVATE)
                    .edit()
                    .putString("touch_zone", zone)
                    .apply();
        }

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                    this,
                    "Hãy cấp quyền hiển thị trên ứng dụng khác",
                    Toast.LENGTH_LONG
            ).show();

            stopSelf();
            return START_NOT_STICKY;
        }

        if (floatingButton == null) {
            showFloatingButton();
        }

        return START_STICKY;
    }

    // ================= FOREGROUND =================

    private void startAngelForeground() {
        createNotificationChannel();

        Intent openIntent = new Intent(this, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                100,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_menu_view)
                    .setContentTitle("CART3R ANGEL SENSI")
                    .setContentText("Bảng ANGEL đang hoạt động")
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .build();
        } else {
            notification = new Notification.Builder(this)
                    .setSmallIcon(android.R.drawable.ic_menu_view)
                    .setContentTitle("CART3R ANGEL SENSI")
                    .setContentText("Bảng ANGEL đang hoạt động")
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .build();
        }

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "ANGEL Overlay",
                    NotificationManager.IMPORTANCE_LOW
            );

            channel.setDescription(
                    "Thông báo khi bảng ANGEL đang hoạt động"
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // ================= OVERLAY =================

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }

        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void showFloatingButton() {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        if (floatingButton != null) return;

        TextView button = new TextView(this);
        button.setText("A");
        button.setTextColor(Color.WHITE);
        button.setTextSize(19);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(circle(accentColor));

        floatingParams = new WindowManager.LayoutParams(
                dp(52),
                dp(52),
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        floatingParams.gravity = Gravity.TOP | Gravity.START;
        floatingParams.x = dp(18);
        floatingParams.y = dp(180);

        floatingButton = button;

        button.setOnTouchListener(new View.OnTouchListener() {

            private int startX;
            private int startY;
            private float downX;
            private float downY;
            private boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {

                    case MotionEvent.ACTION_DOWN:
                        startX = floatingParams.x;
                        startY = floatingParams.y;

                        downX = event.getRawX();
                        downY = event.getRawY();

                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (
                                event.getRawX() - downX
                        );

                        int dy = (int) (
                                event.getRawY() - downY
                        );

                        if (Math.abs(dx) > dp(5)
                                || Math.abs(dy) > dp(5)) {
                            moved = true;
                        }

                        floatingParams.x = startX + dx;
                        floatingParams.y = startY + dy;

                        try {
                            windowManager.updateViewLayout(
                                    floatingButton,
                                    floatingParams
                            );
                        } catch (Exception ignored) {
                        }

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

        try {
            windowManager.addView(
                    floatingButton,
                    floatingParams
            );
        } catch (Exception e) {
            floatingButton = null;
            stopSelf();
        }
    }

    // ================= PANEL =================

    private void togglePanel() {
        if (panelVisible) {
            closePanel();
        } else {
            showPanel();
        }
    }

    private void showPanel() {
        if (panelVisible) return;

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
                dp(16), dp(14), dp(16), dp(14)
        );
        container.setBackground(
                roundBackground(backgroundColor, 16)
        );

        TextView title = new TextView(this);
        title.setText("CART3R  /  ANGEL");
        title.setTextColor(accentColor);
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);
        container.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("CONTROL PANEL");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(10);
        container.addView(subtitle);

        addSlider(
                container,
                "ACCELERATION",
                "acceleration",
                20
        );

        addSlider(
                container,
                "SWIPE SPEED",
                "swipe_speed",
                50
        );

        addSection(container, "TOUCH ZONE");

        addActionButton(
                container,
                "TOÀN MÀN HÌNH",
                () -> saveZone("full")
        );

        addActionButton(
                container,
                "NỬA PHẢI MÀN HÌNH",
                () -> saveZone("right")
        );

        addActionButton(
                container,
                "NỬA TRÁI MÀN HÌNH",
                () -> saveZone("left")
        );

        TextView note = new TextView(this);

        note.setText(
                "Thông số được lưu trong ANGEL. "
                        + "Bảng này không trực tiếp thay đổi "
                        + "luồng cảm ứng trong Free Fire."
        );

        note.setTextColor(Color.LTGRAY);
        note.setTextSize(10);
        note.setPadding(0, dp(10), 0, dp(10));

        container.addView(note);

        addActionButton(
                container,
                "ĐÓNG BẢNG ANGEL",
                this::closePanel
        );

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        dp(290),
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        overlayType(),
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.CENTER;

        panel = container;

        try {
            windowManager.addView(panel, params);
            panelVisible = true;

        } catch (Exception e) {
            panel = null;
            panelVisible = false;

            Toast.makeText(
                    this,
                    "Không thể mở bảng ANGEL",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ================= SLIDERS =================

    private void addSlider(
            LinearLayout parent,
            String label,
            String key,
            int defaultValue
    ) {
        addSection(parent, label);

        TextView valueText = new TextView(this);
        valueText.setTextColor(Color.WHITE);
        valueText.setTextSize(12);

        SharedPreferences preferences =
                getSharedPreferences("angel_motion", MODE_PRIVATE);

        int current = preferences.getInt(key, defaultValue);

        valueText.setText("Giá trị: " + current);
        parent.addView(valueText);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(current);

        parent.addView(seekBar);

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar bar,
                            int progress,
                            boolean fromUser
                    ) {
                        valueText.setText(
                                "Giá trị: " + progress
                        );

                        if (fromUser) {
                            preferences.edit()
                                    .putInt(key, progress)
                                    .apply();
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar bar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar bar) {
                    }
                }
        );
    }

    // ================= BUTTONS =================

    private void addSection(
            LinearLayout parent,
            String label
    ) {
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(accentColor);
        text.setTextSize(11);
        text.setTypeface(null, Typeface.BOLD);
        text.setPadding(0, dp(12), 0, dp(5));

        parent.addView(text);
    }

    private void addActionButton(
            LinearLayout parent,
            String label,
            Runnable action
    ) {
        Button button = new Button(this);

        button.setText(label);
        button.setTextColor(textColor);
        button.setTextSize(11);
        button.setAllCaps(false);
        button.setBackground(
                roundBackground(panelColor, 9)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1,
                        dp(43)
                );

        params.bottomMargin = dp(6);

        parent.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    private void saveZone(String zone) {
        getSharedPreferences("angel_motion", MODE_PRIVATE)
                .edit()
                .putString("touch_zone", zone)
                .apply();

        Toast.makeText(
                this,
                "Đã lưu Touch Zone",
                Toast.LENGTH_SHORT
        ).show();
    }

    // ================= CLOSE =================

    private void closePanel() {
        if (panel != null) {
            try {
                windowManager.removeView(panel);
            } catch (Exception ignored) {
            }

            panel = null;
        }

        panelVisible = false;
    }

    private void removeFloatingButton() {
        if (floatingButton != null) {
            try {
                windowManager.removeView(floatingButton);
            } catch (Exception ignored) {
            }

            floatingButton = null;
        }
    }

    // ================= DRAWABLE =================

    private GradientDrawable roundBackground(
            int color,
            int radius
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setShape(GradientDrawable.OVAL);
        return drawable;
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    // ================= SERVICE LIFECYCLE =================

    @Override
    public void onDestroy() {
        closePanel();
        removeFloatingButton();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
