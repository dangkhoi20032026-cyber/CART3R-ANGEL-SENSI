
package com.cart3r.angel;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final String PREFS = "angel_motion";
    private static final String AUTH_PREFS = "angel_auth";
    private static final String TOKEN = "session_token";
    private static final String KEY_EXPIRY = "key_expires_at";
    private static final int SHIZUKU_REQUEST_CODE = 4201;

    private SharedPreferences prefs, authPrefs;
    private LinearLayout root, page, navigation;
    private TextView accountStatus, shizukuStatusView;
    private EditText passwordInput;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler handler = new Handler();

    private boolean checking = false;
    private int currentTab = 0;

    private final int BG = Color.rgb(12, 13, 17);
    private final int PANEL = Color.rgb(27, 29, 36);
    private final int RED = Color.rgb(230, 48, 65);
    private final int WHITE = Color.rgb(245, 245, 248);
    private final int GRAY = Color.rgb(175, 178, 188);

    private final String[] gamePackages = {
            "com.garena.ffvn",
            "com.dts.freefireth",
            "com.dts.freefiremax"
    };

    private final Shizuku.OnRequestPermissionResultListener
            shizukuPermissionListener =
            (requestCode, grantResult) -> {
                if (requestCode != SHIZUKU_REQUEST_CODE) return;

                toast(grantResult == PackageManager.PERMISSION_GRANTED
                        ? "ANGEL ĐÃ ĐƯỢC CẤP QUYỀN SHIZUKU"
                        : "ANGEL CHƯA ĐƯỢC CẤP QUYỀN SHIZUKU");

                updateShizukuStatus();
            };

    private final Runnable countdownTask = new Runnable() {
        @Override
        public void run() {
            if (!hasSession()) return;

            long expiry = authPrefs.getLong(KEY_EXPIRY, 0);
            long remaining = expiry - System.currentTimeMillis();

            if (remaining <= 0) {
                logoutLocal("KEY ĐÃ HẾT HẠN");
                return;
            }

            if (accountStatus != null) {
                accountStatus.setText(
                        "USER ACTIVE • CÒN LẠI " + formatTime(remaining)
                );
            }

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        authPrefs = getSharedPreferences(AUTH_PREFS, MODE_PRIVATE);

        Shizuku.addRequestPermissionResultListener(
                shizukuPermissionListener
        );

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(22));
        root.setBackgroundColor(BG);

        scroll.addView(root);
        setContentView(scroll);

        if (hasSession()) {
            verifySession();
        } else {
            showLogin();
        }
    }

    private boolean hasSession() {
        return !authPrefs.getString(TOKEN, "").isEmpty();
    }

    private String getToken() {
        return authPrefs.getString(TOKEN, "");
    }

    // ================= LOGIN =================

    private void showLogin() {
        handler.removeCallbacks(countdownTask);
        root.removeAllViews();
        root.setPadding(dp(22), dp(45), dp(22), dp(30));

        addText(root, "C A R T 3 R", 16, RED, true);
        addText(root, "ANGEL SENSI", 36, WHITE, true);
        addText(root, "SECURE CONTROL CENTER", 14, GRAY, false);

        addSpace(root, 35);
        addSection(root, "ĐĂNG NHẬP HỆ THỐNG");

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setTextColor(WHITE);
        passwordInput.setHintTextColor(GRAY);
        passwordInput.setHint("Nhập CART3R USER KEY");
        passwordInput.setTextSize(20);
        passwordInput.setPadding(dp(20), dp(12), dp(20), dp(12));
        passwordInput.setMinHeight(dp(75));
        passwordInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        passwordInput.setBackground(shape(PANEL, 13));

        root.addView(passwordInput, params(-1, dp(82)));

        addSpace(root, 14);
        addButton(root, "ĐĂNG NHẬP USER", RED, v -> login());

        addButton(root, "MỞ KHU VỰC OWNER", PANEL, v ->
                startActivity(new Intent(this, OwnerActivity.class)));

        addSpace(root, 20);
        addText(root,
                "USER KEY được xác thực trực tiếp với máy chủ CART3R.",
                14, GRAY, false);
    }

    private void login() {
        String key = passwordInput.getText().toString().trim();

        if (!key.startsWith("CART3R_") || key.length() < 15) {
            toast("USER KEY không đúng định dạng");
            return;
        }

        passwordInput.setEnabled(false);

        executor.execute(() -> {
            try {
                JSONObject result = AngelApi.login(key);

                String token = result.getString("token");
                String role = result.optString("role", "USER");
                long expiry = result.optLong("expires_at", 0);

                if (!result.optBoolean("success", false)
                        || !"USER".equals(role)
                        || token.isEmpty()
                        || expiry <= 0) {
                    throw new Exception(
                            "Phản hồi đăng nhập không hợp lệ");
                }

                authPrefs.edit()
                        .putString(TOKEN, token)
                        .putLong(KEY_EXPIRY, expiry)
                        .apply();

                runOnUiThread(() -> {
                    toast("ĐĂNG NHẬP THÀNH CÔNG");
                    buildUI();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    passwordInput.setEnabled(true);
                    toast("Đăng nhập thất bại: " + e.getMessage());
                });
            }
        });
    }

    // ================= SESSION =================

    private void verifySession() {
        if (checking) return;
        checking = true;

        executor.execute(() -> {
            try {
                JSONObject result = AngelApi.check(getToken());

                boolean valid = result.optBoolean("valid", false);
                long expiry = result.optLong("key_expires_at", 0);

                runOnUiThread(() -> {
                    checking = false;

                    if (!valid || expiry <= 0) {
                        logoutLocal("KEY KHÔNG CÒN HỢP LỆ");
                        return;
                    }

                    authPrefs.edit()
                            .putLong(KEY_EXPIRY, expiry)
                            .apply();

                    buildUI();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    checking = false;
                    showConnectionError(e.getMessage());
                });
            }
        });
    }

    private void showConnectionError(String message) {
        root.removeAllViews();
        root.setPadding(dp(22), dp(40), dp(22), dp(30));

        addText(root, "KHÔNG THỂ XÁC THỰC", 27, RED, true);
        addSpace(root, 12);

        addText(root,
                "Kiểm tra kết nối Internet rồi thử lại.\nChi tiết: "
                        + message,
                16, WHITE, false);

        addSpace(root, 15);
        addButton(root, "THỬ LẠI", RED, v -> verifySession());

        addButton(root, "ĐĂNG NHẬP BẰNG KEY", PANEL, v -> {
            authPrefs.edit().clear().apply();
            showLogin();
        });
    }

    private void logoutLocal(String message) {
        handler.removeCallbacks(countdownTask);
        authPrefs.edit().clear().apply();
        toast(message);
        showLogin();
    }

    private void logout() {
        String token = getToken();

        authPrefs.edit().clear().apply();
        handler.removeCallbacks(countdownTask);
        showLogin();

        executor.execute(() -> {
            try {
                AngelApi.logout(token);
            } catch (Exception ignored) {
            }
        });
    }

    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        return String.format(Locale.US,
                "%02d:%02d:%02d", hours, minutes, secs);
    }

    // ================= MAIN UI =================

    private void buildUI() {
        handler.removeCallbacks(countdownTask);

        root.removeAllViews();
        root.setPadding(dp(16), dp(20), dp(16), dp(20));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(18), dp(18), dp(18), dp(18));
        header.setBackground(shape(PANEL, 16));

        addText(header, "C A R T 3 R", 15, RED, true);
        addText(header, "ANGEL SENSI", 32, WHITE, true);
        addText(header, "CONTROL CENTER • V1.0", 13, GRAY, false);

        root.addView(header, params(-1, -2));
        addSpace(root, 14);

        accountStatus = new TextView(this);
        accountStatus.setTextColor(WHITE);
        accountStatus.setTextSize(14);
        accountStatus.setPadding(dp(16), dp(16), dp(16), dp(16));
        accountStatus.setBackground(shape(PANEL, 13));

        root.addView(accountStatus, params(-1, -2));

        long expiry = authPrefs.getLong(KEY_EXPIRY, 0);
        accountStatus.setText("USER ACTIVE • CÒN LẠI "
                + formatTime(Math.max(0,
                expiry - System.currentTimeMillis())));

        handler.post(countdownTask);
        addSpace(root, 15);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, params(-1, -2));

        navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(dp(3), dp(7), dp(3), dp(7));
        navigation.setBackground(shape(PANEL, 14));

        LinearLayout.LayoutParams navParams = params(-1, -2);
        navParams.topMargin = dp(12);
        root.addView(navigation, navParams);

        showTab(0);
    }

    private void showTab(int tab) {
        currentTab = tab;
        page.removeAllViews();
        navigation.removeAllViews();

        String[] names = {
                "TRANG CHỦ", "CẤU HÌNH", "THÔNG TIN", "THÊM"
        };

        for (int i = 0; i < names.length; i++) {
            final int index = i;

            TextView item = new TextView(this);
            item.setText(names[i]);
            item.setTextSize(11);
            item.setGravity(Gravity.CENTER);
            item.setTypeface(null, Typeface.BOLD);
            item.setMaxLines(2);
            item.setTextColor(currentTab == i ? RED : GRAY);
            item.setPadding(dp(3), dp(13), dp(3), dp(13));

            navigation.addView(item,
                    new LinearLayout.LayoutParams(0, -2, 1));

            item.setOnClickListener(v -> showTab(index));
        }

        if (tab == 0) showHome();
        if (tab == 1) showConfig();
        if (tab == 2) showInfo();
        if (tab == 3) showMore();
    }

    // ================= HOME =================

    private void showHome() {
        addSection(page, "SYSTEM STATUS");

        addInfoCard(page, "ANGEL SENSI",
                "Ứng dụng đang hoạt động");

        addInfoCard(page, "USER SESSION",
                "Phiên đăng nhập được xác thực qua máy chủ");

        addInfoCard(page, "FREE FIRE MONITOR",
                "Theo dõi trạng thái ứng dụng Free Fire cục bộ");

        addSpace(page, 8);

        addButton(page, "GAME SPACE", RED,
                v -> showGameSpace());

        // SPEED X GAME TURBO
        addButton(page, "SPEED X GAME TURBO", RED,
                v -> startActivity(
                        new Intent(this, SpeedXActivity.class)));

        addButton(page, "VÀO FREE FIRE", PANEL,
                v -> launchFreeFire());

        addButton(page, "BẬT BẢNG ANGEL", RED,
                v -> startAngelOverlay());

        addButton(page, "TẮT BẢNG ANGEL", PANEL,
                v -> stopAngelOverlay());

        addButton(page, "KIỂM TRA TÀI KHOẢN", PANEL,
                v -> verifySession());

        addButton(page, "MỞ KHU VỰC OWNER", PANEL,
                v -> startActivity(
                        new Intent(this, OwnerActivity.class)));

        addText(page,
                "ANGEL cung cấp công cụ hỗ trợ và theo dõi. "
                        + "Các profile không tự thay đổi luồng cảm ứng "
                        + "nội bộ của Free Fire.",
                12, GRAY, false);
    }

    // ================= GAME SPACE =================

    private void showGameSpace() {
        page.removeAllViews();

        addSection(page, "ANGEL / GAME SPACE");
        addText(page,
                "Quản lý và mở Free Fire đã cài trên thiết bị.",
                13, GRAY, false);

        addSpace(page, 12);

        int found = 0;

        for (String packageName : gamePackages) {
            try {
                ApplicationInfo info =
                        getPackageManager().getApplicationInfo(
                                packageName, 0);

                String appName = getPackageManager()
                        .getApplicationLabel(info).toString();

                addInfoCard(page, appName, packageName);

                addButton(page, "MỞ " + appName.toUpperCase(Locale.ROOT),
                        RED, v -> launchGame(packageName));

                found++;

            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }

        if (found == 0) {
            addInfoCard(page, "CHƯA TÌM THẤY FREE FIRE",
                    "Cài đặt game rồi nhấn quét lại.");
        }

        addButton(page, "QUÉT LẠI TRÒ CHƠI", PANEL,
                v -> showGameSpace());

        addButton(page, "QUAY LẠI TRANG CHỦ", PANEL,
                v -> showTab(0));
    }

    private void launchGame(String packageName) {
        try {
            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(packageName);

            if (launch == null) {
                toast("Không tìm thấy màn hình khởi chạy game");
                return;
            }

            startActivity(launch);

        } catch (Exception e) {
            toast("Không mở được game: " + e.getMessage());
        }
    }

    private void launchFreeFire() {
        for (String packageName : gamePackages) {
            try {
                Intent launch = getPackageManager()
                        .getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    startActivity(launch);
                    return;
                }
            } catch (Exception ignored) {
            }
        }

        toast("Không tìm thấy Free Fire trên thiết bị");
    }

    // ================= OVERLAY =================

    private void startAngelOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));

            startActivity(intent);
            toast("Hãy cấp quyền hiển thị trên ứng dụng khác");
            return;
        }

        Intent service = new Intent(this, TouchZoneService.class);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(service);
            } else {
                startService(service);
            }

            toast("ĐANG BẬT BẢNG ANGEL");

        } catch (Exception e) {
            toast("Không thể bật bảng: " + e.getMessage());
        }
    }

    private void stopAngelOverlay() {
        stopService(new Intent(this, TouchZoneService.class));
        toast("ĐÃ GỬI LỆNH TẮT BẢNG ANGEL");
    }

    // ================= CONFIG =================

    private void showConfig() {
        addSection(page, "SENSITIVITY CONFIG");

        addText(page,
                "Chọn cấu hình mẫu hoặc tự chỉnh X/Y. "
                        + "Giá trị tối đa trong ANGEL là 200.",
                13, GRAY, false);

        addSection(page, "SENSITIVITY PROFILE");

        addProfileButton(page, "NHẸ", 60, 60);
        addProfileButton(page, "MƯỢT", 100, 100);
        addProfileButton(page, "NHẠY", 150, 150);
        addProfileButton(page, "SUPER 10X", 200, 200);

        addSection(page, "CUSTOM X/Y");

        addSlider(page, "SENSI X", "sensi_x", 50, 200);
        addSlider(page, "SENSI Y", "sensi_y", 50, 200);

        addSection(page, "MOVEMENT CONFIG");

        addSlider(page, "ACCELERATION", "acceleration", 20, 100);
        addSlider(page, "SWIPE SPEED", "swipe_speed", 50, 100);

        addSection(page, "TOUCH ZONE");

        addZoneButton(page, "TOÀN MÀN HÌNH", "full");
        addZoneButton(page, "NỬA TRÁI", "left");
        addZoneButton(page, "NỬA PHẢI", "right");

        addSpace(page, 12);

        addButton(page, "LƯU CẤU HÌNH", RED,
                v -> saveConfig());

        addButton(page, "TẢI CẤU HÌNH ĐÃ LƯU", PANEL,
                v -> loadConfig());

        addText(page,
                "Profile được lưu cục bộ trong ANGEL, "
                        + "không tự ép Free Fire vượt giới hạn game.",
                12, GRAY, false);
    }

    private void addProfileButton(
            LinearLayout parent,
            String name,
            int x,
            int y
    ) {
        addButton(parent, name + " • X " + x + " / Y " + y,
                PANEL, v -> {
                    prefs.edit()
                            .putInt("sensi_x", x)
                            .putInt("sensi_y", y)
                            .putString("sensi_profile", name)
                            .apply();

                    toast("Đã chọn profile " + name);
                    showTab(1);
                });
    }

    private void addSlider(
            LinearLayout parent,
            String title,
            String key,
            int defaultValue,
            int maxValue
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(shape(PANEL, 13));

        LinearLayout.LayoutParams cardParams = params(-1, -2);
        cardParams.bottomMargin = dp(11);
        parent.addView(card, cardParams);

        TextView label = new TextView(this);
        label.setTextColor(WHITE);
        label.setTextSize(16);
        label.setTypeface(null, Typeface.BOLD);

        int initial = prefs.getInt(key, defaultValue);
        initial = Math.max(0, Math.min(maxValue, initial));

        label.setText(title + "     " + initial);
        card.addView(label);

        SeekBar seek = new SeekBar(this);
        seek.setMax(maxValue);
        seek.setProgress(initial);
        card.addView(seek);

        seek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar bar, int value, boolean fromUser) {
                        label.setText(title + "     " + value);

                        if (fromUser) {
                            prefs.edit().putInt(key, value).apply();
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar bar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar bar) {}
                });
    }

    private void addZoneButton(
            LinearLayout parent,
            String label,
            String value
    ) {
        boolean selected = prefs.getString(
                "touch_zone", "full").equals(value);

        addButton(parent,
                (selected ? "✓  " : "") + label,
                selected ? RED : PANEL,
                v -> {
                    prefs.edit().putString("touch_zone", value).apply();
                    toast("Đã chọn " + label);
                    showTab(1);
                });
    }

    private void saveConfig() {
        prefs.edit()
                .putInt("saved_sensi_x", prefs.getInt("sensi_x", 50))
                .putInt("saved_sensi_y", prefs.getInt("sensi_y", 50))
                .putInt("saved_acceleration",
                        prefs.getInt("acceleration", 20))
                .putInt("saved_swipe_speed",
                        prefs.getInt("swipe_speed", 50))
                .putString("saved_touch_zone",
                        prefs.getString("touch_zone", "full"))
                .putString("saved_sensi_profile",
                        prefs.getString("sensi_profile", "CUSTOM"))
                .apply();

        toast("ĐÃ LƯU CẤU HÌNH");
    }

    private void loadConfig() {
        prefs.edit()
                .putInt("sensi_x", prefs.getInt("saved_sensi_x", 50))
                .putInt("sensi_y", prefs.getInt("saved_sensi_y", 50))
                .putInt("acceleration",
                        prefs.getInt("saved_acceleration", 20))
                .putInt("swipe_speed",
                        prefs.getInt("saved_swipe_speed", 50))
                .putString("touch_zone",
                        prefs.getString("saved_touch_zone", "full"))
                .putString("sensi_profile",
                        prefs.getString("saved_sensi_profile", "CUSTOM"))
                .apply();

        toast("ĐÃ TẢI CẤU HÌNH");
        showTab(1);
    }

    // ================= INFO =================

    private void showInfo() {
        addSection(page, "ABOUT CART3R");

        addInfoCard(page, "APPLICATION", "CART3R ANGEL SENSI");
        addInfoCard(page, "PACKAGE", "com.cart3r.angel");
        addInfoCard(page, "VERSION", "1.0");
        addInfoCard(page, "CONFIGURATION",
                "Các giá trị cấu hình được lưu cục bộ.");
    }

    // ================= MORE / SHIZUKU =================

    private void showMore() {
        addSection(page, "SHIZUKU CONNECTION");

        shizukuStatusView = new TextView(this);
        shizukuStatusView.setTextColor(WHITE);
        shizukuStatusView.setTextSize(14);
        shizukuStatusView.setPadding(
                dp(16), dp(14), dp(16), dp(14));
        shizukuStatusView.setBackground(shape(PANEL, 13));

        page.addView(shizukuStatusView, params(-1, -2));
        updateShizukuStatus();

        addButton(page, "KIỂM TRA SHIZUKU", PANEL,
                v -> refreshShizukuStatus());

        addButton(page, "CẤP QUYỀN SHIZUKU CHO ANGEL", RED,
                v -> requestShizukuPermission());

        addButton(page, "MỞ ỨNG DỤNG SHIZUKU", PANEL,
                v -> openShizukuApp());

        addButton(page, "MỞ CÀI ĐẶT TRỢ NĂNG", PANEL,
                v -> startActivity(new Intent(
                        Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addButton(page, "MỞ KHU VỰC OWNER", PANEL,
                v -> startActivity(
                        new Intent(this, OwnerActivity.class)));

        addSection(page, "ACCOUNT");

        addButton(page, "KIỂM TRA PHIÊN", RED,
                v -> verifySession());

        addButton(page, "ĐĂNG XUẤT", PANEL,
                v -> logout());
    }

    private String getShizukuStatus() {
        try {
            if (!Shizuku.pingBinder()) {
                return "CHƯA KẾT NỐI DỊCH VỤ SHIZUKU";
            }

            if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                return "ĐÃ KẾT NỐI • ANGEL ĐÃ ĐƯỢC CẤP QUYỀN";
            }

            return "ĐÃ KẾT NỐI • ANGEL CHƯA ĐƯỢC CẤP QUYỀN";

        } catch (Exception e) {
            return "KHÔNG THỂ KIỂM TRA SHIZUKU";
        }
    }

    private void updateShizukuStatus() {
        if (shizukuStatusView != null) {
            shizukuStatusView.setText(getShizukuStatus());
        }
    }

    private void refreshShizukuStatus() {
        String status = getShizukuStatus();
        updateShizukuStatus();
        toast(status);
    }

    private void requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                toast("SHIZUKU CHƯA CHẠY. Hãy mở Shizuku và nhấn Start.");
                openShizukuApp();
                return;
            }

            if (Shizuku.isPreV11()) {
                toast("Phiên bản Shizuku này không được hỗ trợ.");
                return;
            }

            if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                toast("ANGEL ĐÃ CÓ QUYỀN SHIZUKU");
                updateShizukuStatus();
                return;
            }

            Shizuku.requestPermission(SHIZUKU_REQUEST_CODE);

        } catch (Exception e) {
            toast("Lỗi Shizuku: " + e.getMessage());
        }
    }

    private void openShizukuApp() {
        try {
            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(
                            "moe.shizuku.privileged.api");

            if (launch != null) {
                startActivity(launch);
            } else {
                startActivity(new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://shizuku.rikka.app/download/")));
            }

        } catch (Exception e) {
            toast("Không mở được Shizuku: " + e.getMessage());
        }
    }

    // ================= UI HELPERS =================

    private void addSection(LinearLayout parent, String title) {
        TextView text = new TextView(this);
        text.setText(title);
        text.setTextColor(RED);
        text.setTextSize(15);
        text.setTypeface(null, Typeface.BOLD);
        text.setPadding(0, dp(18), 0, dp(12));
        parent.addView(text);
    }

    private void addInfoCard(
            LinearLayout parent,
            String title,
            String description
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(16));
        card.setBackground(shape(PANEL, 13));

        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.bottomMargin = dp(11);
        parent.addView(card, lp);

        addText(card, title, 15, WHITE, true);
        addSpace(card, 7);
        addText(card, description, 14, GRAY, false);
    }

    private void addButton(
            LinearLayout parent,
            String title,
            int color,
            View.OnClickListener listener
    ) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextColor(WHITE);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(false);
        button.setMaxLines(2);
        button.setPadding(dp(10), dp(8), dp(10), dp(8));
        button.setBackground(shape(color, 13));

        LinearLayout.LayoutParams lp = params(-1, dp(62));
        lp.bottomMargin = dp(11);

        parent.addView(button, lp);
        button.setOnClickListener(listener);
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size + 2);
        text.setLineSpacing(dp(3), 1f);
        text.setIncludeFontPadding(true);

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        parent.addView(text);
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, params(1, dp(height)));
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private LinearLayout.LayoutParams params(
            int width, int height
    ) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateShizukuStatus();

        if (authPrefs != null && hasSession()) {
            verifySession();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(countdownTask);

        Shizuku.removeRequestPermissionResultListener(
                shizukuPermissionListener);

        executor.shutdown();
        super.onDestroy();
    }
}
