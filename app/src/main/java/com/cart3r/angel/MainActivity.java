package com.cart3r.angel;

import android.app.Activity;
import android.content.Intent;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.view.InputDevice;
import android.widget.*;
import java.io.File;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private int zone = 0;
    private boolean overlayOn = false;
    private LinearLayout layout;
    private TextView shizukuStatus;
    private TextView xValue, yValue, speedValue, swipeValue;
    private TextView touchResult, gameStatus;
    private SeekBar xBar, yBar, speedBar, swipeBar;

    private IInputCheckService inputCheckService;
    private boolean inputCheckBound = false;

    private final Shizuku.UserServiceArgs inputCheckArgs =
        new Shizuku.UserServiceArgs(
            new ComponentName(
                BuildConfig.APPLICATION_ID,
                InputCheckUserService.class.getName()
            )
        ).daemon(false)
         .processNameSuffix("inputcheck")
         .tag("angel-input-check")
         .version(1);

    private final ServiceConnection inputCheckConnection =
        new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                inputCheckService =
                    IInputCheckService.Stub.asInterface(service);
                inputCheckBound = true;
                runInputCheckRemote();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                inputCheckService = null;
                inputCheckBound = false;
            }
        };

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

        Button checkInputPermission = addButton("KIỂM TRA QUYỀN INPUT");
        checkInputPermission.setOnClickListener(v -> checkInputAccess());

        Button checkViaShizuku = addButton("KIỂM TRA INPUT QUA SHIZUKU");
        checkViaShizuku.setOnClickListener(v -> checkInputViaShizuku());

        touchResult = new TextView(this);
        touchResult.setTextColor(Color.rgb(255, 130, 140));
        touchResult.setTextSize(13);
        touchResult.setText("Chưa kiểm tra thiết bị.");
        touchResult.setPadding(0, 8, 0, 12);
        layout.addView(touchResult);

        addText("FREE FIRE MONITOR");

        gameStatus = new TextView(this);
        gameStatus.setTextColor(Color.rgb(255, 130, 140));
        gameStatus.setTextSize(14);
        gameStatus.setPadding(0, 8, 0, 12);
        layout.addView(gameStatus);
        refreshGameStatus();

        Button accessibility = addButton("MỞ CÀI ĐẶT TRỢ NĂNG");
        accessibility.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        );

        addText("TOUCH ZONE");

        Button full = addButton("TOÀN MÀN HÌNH");
        full.setOnClickListener(v -> {
            zone = 0;
            prefs.edit().putInt("zone", zone).apply();
            Toast.makeText(this, "Đã chọn toàn màn hình",
                Toast.LENGTH_SHORT).show();
        });

        Button right = addButton("NỬA PHẢI MÀN HÌNH");
        right.setOnClickListener(v -> {
            zone = 1;
            prefs.edit().putInt("zone", zone).apply();
            Toast.makeText(this, "Đã chọn nửa phải màn hình",
                Toast.LENGTH_SHORT).show();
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
        speedBar.setOnSeekBarChangeListener(
            sliderListener(speedValue, "ACCEL")
        );

        addText("SWIPE SPEED");
        swipeValue = addValueText();
        swipeBar = addSlider(1, 100, prefs.getInt("swipe_speed", 50));
        swipeBar.setOnSeekBarChangeListener(
            sliderListener(swipeValue, "SWIPE")
        );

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

            Toast.makeText(this, "Đã lưu cấu hình ANGEL",
                Toast.LENGTH_SHORT).show();
        });

        Button toggle = addButton("BẬT / TẮT ANGEL");
        toggle.setOnClickListener(v -> toggleOverlay());

        addText(
            "Các nút kiểm tra chỉ đọc thông tin Android và quyền truy cập. " +
            "Các thanh X/Y lưu cấu hình tham khảo, không trực tiếp thay đổi " +
            "luồng cảm ứng trong Free Fire."
        );
    }

    private void refreshGameStatus() {
        if (gameStatus == null) return;

        boolean active = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getBoolean("ff_foreground", false);

        String pkg = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString("ff_package", "");

        if (active) {
            gameStatus.setText("ĐÃ PHÁT HIỆN FREE FIRE\n" + pkg);
        } else {
            gameStatus.setText(
                "CHƯA PHÁT HIỆN FREE FIRE\nHãy bật ANGEL Game Monitor trong Trợ năng."
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshGameStatus();
    }

    private void checkTouchDevices() {
        StringBuilder result = new StringBuilder();
        result.append("THIẾT BỊ INPUT ANDROID\n\n");

        try {
            int[] ids = InputDevice.getDeviceIds();

            if (ids == null || ids.length == 0) {
                result.append("Android không trả về thiết bị input nào.");
            } else {
                for (int id : ids) {
                    InputDevice device = InputDevice.getDevice(id);
                    if (device == null) continue;

                    int sources = device.getSources();

                    boolean touchscreen =
                        (sources & InputDevice.SOURCE_TOUCHSCREEN)
                        == InputDevice.SOURCE_TOUCHSCREEN;

                    result.append(touchscreen ? "[TOUCHSCREEN] " : "[INPUT] ")
                        .append(device.getName())
                        .append("\nID: ").append(id)
                        .append(" | Vendor: ").append(device.getVendorId())
                        .append(" | Product: ").append(device.getProductId())
                        .append("\nSources: 0x")
                        .append(Integer.toHexString(sources))
                        .append("\n\n");
                }
            }
        } catch (Exception e) {
            result.append("LỖI: ").append(e.getMessage());
        }

        touchResult.setText(result.toString());
    }

    private void checkInputViaShizuku() {
        if (!Shizuku.pingBinder()) {
            touchResult.setText("Shizuku chưa chạy.");
            return;
        }

        if (Shizuku.checkSelfPermission()
                != PackageManager.PERMISSION_GRANTED) {
            touchResult.setText(
                "ANGEL chưa được cấp quyền Shizuku. " +
                "Hãy bấm KẾT NỐI SHIZUKU trước."
            );
            return;
        }

        touchResult.setText("Đang kết nối UserService qua Shizuku...");

        try {
            Shizuku.bindUserService(inputCheckArgs, inputCheckConnection);
        } catch (Exception e) {
            touchResult.setText(
                "Không khởi động được UserService: " + e.getMessage()
            );
        }
    }

    private void runInputCheckRemote() {
        new Thread(() -> {
            String result;

            try {
                result = inputCheckService == null
                    ? "UserService chưa kết nối."
                    : inputCheckService.checkInputNodes();
            } catch (Exception e) {
                result = "Lỗi kiểm tra qua Shizuku: " + e.getMessage();
            }

            final String output = result;
            runOnUiThread(() -> touchResult.setText(output));
        }).start();
    }

    private void checkInputAccess() {
        StringBuilder result = new StringBuilder();
        result.append("KIỂM TRA QUYỀN INPUT\n\n");

        boolean binderReady = false;
        boolean shizukuGranted = false;

        try {
            binderReady = Shizuku.pingBinder();
            shizukuGranted = binderReady &&
                Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Exception e) {
            result.append("Lỗi kiểm tra Shizuku: ")
                .append(e.getMessage()).append("\n");
        }

        result.append("Shizuku đang chạy: ")
            .append(binderReady ? "CÓ" : "KHÔNG")
            .append("\nQuyền Shizuku của ANGEL: ")
            .append(shizukuGranted ? "ĐÃ CẤP" : "CHƯA CẤP")
            .append("\n\n");

        File inputDir = new File("/dev/input");

        result.append("/dev/input tồn tại: ")
            .append(inputDir.exists() ? "CÓ" : "KHÔNG")
            .append("\nTiến trình ANGEL đọc được thư mục: ")
            .append(inputDir.canRead() ? "CÓ" : "KHÔNG")
            .append("\n\n");

        File[] nodes = inputDir.listFiles();

        if (nodes == null || nodes.length == 0) {
            result.append(
                "ANGEL không liệt kê được các nút /dev/input.\n"
            );
        } else {
            for (File node : nodes) {
                if (node.getName().startsWith("event")) {
                    result.append(node.getName())
                        .append(" | đọc: ")
                        .append(node.canRead() ? "CÓ" : "KHÔNG")
                        .append(" | ghi: ")
                        .append(node.canWrite() ? "CÓ" : "KHÔNG")
                        .append("\n");
                }
            }
        }

        result.append(
            "\nLƯU Ý: Đây là quyền của tiến trình ứng dụng ANGEL, " +
            "không phải quyền shell của Shizuku. Kết quả không xác nhận " +
            "khả năng điều khiển cảm ứng trong game."
        );

        touchResult.setText(result.toString());
    }

    private SeekBar.OnSeekBarChangeListener sliderListener(
            TextView label, String name) {

        return new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(
                    SeekBar bar, int value, boolean fromUser) {

                if ("X".equals(name) || "Y".equals(name)) {
                    label.setText(
                        name + ": " + (value / 100.0f) + "x"
                    );
                } else if ("SWIPE".equals(name)) {
                    label.setText("SWIPE SPEED: " + value);
                } else {
                    label.setText(
                        "ACCEL: " + (value / 10.0f) + "x"
                    );
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) { }

            @Override
            public void onStopTrackingTouch(SeekBar bar) { }
        };
    }

    private void refreshSliderLabels() {
        xValue.setText(
            "X: " + (xBar.getProgress() / 100.0f) + "x"
        );

        yValue.setText(
            "Y: " + (yBar.getProgress() / 100.0f) + "x"
        );

        speedValue.setText(
            "ACCEL: " + (speedBar.getProgress() / 10.0f) + "x"
        );

        swipeValue.setText(
            "SWIPE SPEED: " + swipeBar.getProgress()
        );
    }

    private void connectShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                updateShizukuStatus("SHIZUKU CHƯA CHẠY");
                return;
            }

            if (Shizuku.isPreV11()) {
                updateShizukuStatus(
                    "PHIÊN BẢN SHIZUKU KHÔNG HỖ TRỢ"
                );
                return;
            }

            if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                updateShizukuStatus(
                    "ĐÃ KẾT NỐI - ĐÃ CẤP QUYỀN"
                );
            } else {
                Shizuku.requestPermission(REQUEST_CODE);
                updateShizukuStatus(
                    "ĐANG CHỜ CẤP QUYỀN..."
                );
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
            android.content.res.ColorStateList.valueOf(
                Color.rgb(170, 0, 0)
            )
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

            Toast.makeText(this, "Đã bật ANGEL",
                Toast.LENGTH_SHORT).show();
        } else {
            stopService(service);
            overlayOn = false;

            Toast.makeText(this, "Đã tắt ANGEL",
                Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);

        if (inputCheckBound) {
            try {
                Shizuku.unbindUserService(
                    inputCheckArgs,
                    inputCheckConnection,
                    true
                );
            } catch (Exception ignored) {
            }

            inputCheckBound = false;
            inputCheckService = null;
        }

        super.onDestroy();
    }
}
