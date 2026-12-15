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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private int zone = 0;
    private boolean overlayOn = false;
    private LinearLayout layout;
    private TextView shizukuStatus;
    private TextView xValue, yValue, speedValue, swipeValue;
    private TextView touchResult;
    private SeekBar xBar, yBar, speedBar, swipeBar;

    private static final int REQUEST_CODE = 1001;
    private static final String PREFS = "angel_motion";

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

        android.content.SharedPreferences prefs =
            getSharedPreferences(PREFS, MODE_PRIVATE);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 24);
        layout.setBackgroundColor(Color.rgb(12, 12, 12));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("CART3R ANGEL SENSI");
        title.setTextColor(Color.rgb(255, 45, 60));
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

        Button checkTouch = addButton("KIỂM TRA CẢM ỨNG");
        checkTouch.setOnClickListener(v -> checkTouchDevices());

        touchResult = new TextView(this);
        touchResult.setTextColor(Color.rgb(255, 130, 140));
        touchResult.setTextSize(13);
        touchResult.setText("Chưa kiểm tra thiết bị cảm ứng.");
        touchResult.setPadding(0, 8, 0, 12);
        layout.addView(touchResult);

        addText("TOUCH ZONE");
        Button full = addButton("TOÀN MÀN HÌNH");
        full.setOnClickListener(v -> {
            zone = 0;
            prefs.edit().putInt("zone", zone).apply();
            Toast.makeText(this, "Đã chọn toàn màn hình", Toast.LENGTH_SHORT).show();
        });

        Button right = addButton("NỬA PHẢI MÀN HÌNH");
        right.setOnClickListener(v -> {
            zone = 1;
            prefs.edit().putInt("zone", zone).apply();
            Toast.makeText(this, "Đã chọn nửa phải màn hình", Toast.LENGTH_SHORT).show();
        });

        zone = prefs.getInt("zone", 0);

        addText("STRETCH X");
        xValue = addValueText();
        xBar = addSlider(10, 300, prefs.getInt("stretch_x", 100));
        xBar.setOnSeekBarChangeListener(sliderListener(xValue, "X"));

        addText("STRETCH Y");
        yValue = addValueText();
        yBar = addSlider(10, 300, prefs.getInt("stretch_y", 100));
        yBar.setOnSeekBarChangeListener(sliderListener(yValue, "Y"));

        addText("ACCELERATION");
        speedValue = addValueText();
        speedBar = addSlider(10, 100, prefs.getInt("acceleration", 20));
        speedBar.setOnSeekBarChangeListener(sliderListener(speedValue, "ACCEL"));

        addText("SWIPE SPEED");
        swipeValue = addValueText();
        swipeBar = addSlider(1, 100, prefs.getInt("swipe_speed", 50));
        swipeBar.setOnSeekBarChangeListener(sliderListener(swipeValue, "SWIPE"));

        refreshSliderLabels();

        Button save = addButton("LƯU CẤU HÌNH");
        save.setOnClickListener(v -> {
            prefs.edit()
                .putInt("stretch_x", xBar.getProgress())
                .putInt("stretch_y", yBar.getProgress())
                .putInt("acceleration", speedBar.getProgress())
                .putInt("swipe_speed", swipeBar.getProgress())
                .putInt("zone", zone)
                .apply();
            Toast.makeText(this, "Đã lưu cấu hình ANGEL", Toast.LENGTH_SHORT).show();
        });

        Button toggle = addButton("BẬT / TẮT ANGEL");
        toggle.setOnClickListener(v -> toggleOverlay());

        addText("Bộ xử lý toán học đã được thêm. Hiện tại ứng dụng chưa có nguồn nhận và cơ chế xuất sự kiện cảm ứng tương thích, nên các thông số chưa tác động trực tiếp lên Free Fire.");
    }

    private void checkTouchDevices() {
        if (!Shizuku.pingBinder()) {
            showTouchResult("Shizuku chưa chạy. Hãy mở Shizuku rồi thử lại.");
            return;
        }

        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            showTouchResult("ANGEL chưa được cấp quyền Shizuku. Nhấn KẾT NỐI SHIZUKU trước.");
            connectShizuku();
            return;
        }

        showTouchResult("ĐANG KIỂM TRA /dev/input ...");

        new Thread(() -> {
            Process process = null;
            StringBuilder output = new StringBuilder();

            try {
                String command =
                    "echo '--- DANH SÁCH /dev/input ---'; " +
                    "ls -l /dev/input 2>&1; " +
                    "echo; echo '--- THIẾT BỊ getevent ---'; " +
                    "getevent -pl 2>&1";

                process = Shizuku.newProcess(
                    new String[]{"sh", "-c", command},
                    null,
                    null
                );

                boolean finished = process.waitFor(8, TimeUnit.SECONDS);

                if (!finished) {
                    process.destroy();
                    output.append("Lệnh kiểm tra quá thời gian 8 giây.\n");
                }

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (output.length() < 12000) {
                            output.append(line).append('\n');
                        } else {
                            output.append("\\n... Đã rút gọn kết quả ...");
                            break;
                        }
                    }
                }

                if (output.length() == 0) {
                    output.append("Không nhận được dữ liệu. Có thể shell không được phép đọc thiết bị input.");
                }
            } catch (Exception e) {
                output.append("LỖI KIỂM TRA: ")
                      .append(e.getClass().getSimpleName())
                      .append(": ")
                      .append(e.getMessage());
            } finally {
                if (process != null) {
                    process.destroy();
                }
            }

            String result = output.toString();
            runOnUiThread(() -> showTouchResult(result));
        }).start();
    }

    private void showTouchResult(String value) {
        if (touchResult != null) {
            touchResult.setText(value);
        }
    }

    private SeekBar.OnSeekBarChangeListener sliderListener(TextView label, String name) {
        return new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                if ("X".equals(name) || "Y".equals(name)) {
                    label.setText(name + ": " + (value / 100.0f) + "x");
                } else if ("SWIPE".equals(name)) {
                    label.setText("SWIPE SPEED: " + value);
                } else {
                    label.setText("ACCEL: " + (value / 10.0f) + "x");
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        };
    }

    private void refreshSliderLabels() {
        xValue.setText("X: " + (xBar.getProgress() / 100.0f) + "x");
        yValue.setText("Y: " + (yBar.getProgress() / 100.0f) + "x");
        speedValue.setText("ACCEL: " + (speedBar.getProgress() / 10.0f) + "x");
        swipeValue.setText("SWIPE SPEED: " + swipeBar.getProgress());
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
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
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
        if (shizukuStatus != null) shizukuStatus.setText(value);
    }

    private void addText(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.WHITE);
        text.setTextSize(14);
        text.setPadding(0, 18, 0, 8);
        layout.addView(text);
    }

    private TextView addValueText() {
        TextView text = new TextView(this);
        text.setTextColor(Color.rgb(255, 90, 100));
        text.setTextSize(13);
        layout.addView(text);
        return text;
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

    private SeekBar addSlider(int max, int progress) {
        return addSlider(0, max, progress);
    }

    private SeekBar addSlider(int min, int max, int progress) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(Math.max(min, Math.min(max, progress)));
        layout.addView(bar);
        return bar;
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
            Toast.makeText(this, "Đã bật ANGEL", Toast.LENGTH_SHORT).show();
        } else {
            stopService(service);
            overlayOn = false;
            Toast.makeText(this, "Đã tắt ANGEL", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }
}
