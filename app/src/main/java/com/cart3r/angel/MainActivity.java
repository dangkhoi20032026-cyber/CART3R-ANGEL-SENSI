
package com.cart3r.angel;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private int zone = 0;
    private boolean overlayOn = false;
    private LinearLayout layout;
    private TextView shizukuStatus;

    private static final int REQUEST_CODE = 1001;

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> {
            if (requestCode == REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    updateShizukuStatus("ĐÃ CẤP QUYỀN SHIZUKU");
                } else {
                    updateShizukuStatus("CHƯA ĐƯỢC CẤP QUYỀN");
                }
            }
        };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Shizuku.addRequestPermissionResultListener(permissionListener);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 24);
        layout.setBackgroundColor(Color.rgb(12, 12, 12));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("CART3R ANGEL SENSI");
        title.setTextColor(Color.RED);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 25);
        layout.addView(title);

        addText("SHIZUKU CONNECTION");

        shizukuStatus = new TextView(this);
        shizukuStatus.setTextColor(Color.WHITE);
        shizukuStatus.setTextSize(15);
        layout.addView(shizukuStatus);

        Button connect = addButton("KẾT NỐI SHIZUKU");
        connect.setOnClickListener(v -> connectShizuku());

        updateShizukuStatus("ĐANG KIỂM TRA...");

        addText("TOUCH ZONE");

        Button full = addButton("TOÀN MÀN HÌNH");
        full.setOnClickListener(v -> zone = 0);

        Button right = addButton("NỬA PHẢI MÀN HÌNH");
        right.setOnClickListener(v -> zone = 1);

        addText("SENSITIVITY X");
        addSlider(1, 200, 100);

        addText("SENSITIVITY Y");
        addSlider(1, 200, 100);

        addText("SWIPE SPEED");
        addSlider(1, 100, 50);

        Button toggle = addButton("BẬT / TẮT TOUCH ZONE");
        toggle.setOnClickListener(v -> toggleOverlay());

        Button save = addButton("LƯU CẤU HÌNH");
        save.setOnClickListener(v ->
            Toast.makeText(this, "Đã lưu cấu hình", Toast.LENGTH_SHORT).show()
        );

        addText("Các thanh X/Y hiện là cấu hình tham khảo, chưa trực tiếp thay đổi độ nhạy Free Fire.");
    }

    private void connectShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                updateShizukuStatus("SHIZUKU CHƯA CHẠY");
                return;
            }

            if (Shizuku.isPreV11()) {
                updateShizukuStatus("PHIÊN BẢN SHIZUKU KHÔNG HỖ TRỢ");
                return;
            }

            if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                updateShizukuStatus("ĐÃ KẾT NỐI - ĐÃ CẤP QUYỀN");
            } else {
                Shizuku.requestPermission(REQUEST_CODE);
                updateShizukuStatus("ĐANG CHỜ CẤP QUYỀN...");
            }

        } catch (Exception e) {
            updateShizukuStatus("LỖI: " + e.getMessage());
        }
    }

    private void updateShizukuStatus(String value) {
        if (shizukuStatus != null) {
            shizukuStatus.setText(value);
        }
    }

    private void addText(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.WHITE);
        text.setTextSize(15);
        text.setPadding(0, 18, 0, 8);
        layout.addView(text);
    }

    private Button addButton(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(Color.rgb(170, 0, 0))
        );
        layout.addView(button);
        return button;
    }

    private void addSlider(int min, int max, int progress) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(progress - min);
        layout.addView(bar);
    }

    private void toggleOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
            return;
        }

        Intent service = new Intent(this, TouchZoneService.class);

        if (!overlayOn) {
            service.putExtra("zone", zone);
            startService(service);
            overlayOn = true;
            Toast.makeText(this, "Đã bật vùng chạm", Toast.LENGTH_SHORT).show();
        } else {
            stopService(service);
            overlayOn = false;
            Toast.makeText(this, "Đã tắt vùng chạm", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }
}
