
package com.cart3r.angel;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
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

public class MainActivity extends Activity {

    private static final String PREFS = "angel_motion";

    private static final String OWNER_KEY = "CART3R_ANGEL_OWNER";
    private static final String USER_KEY = "CART3R_ANGEL_USER";

    // Sẽ điền Android ID của máy OWNER sau.
    private static final String OWNER_DEVICE_ID = "CHUA_DANG_KY";

    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView monitorStatus;
    private TextView shizukuStatus;
    private TextView accelerationValue;
    private TextView swipeValue;
    private SeekBar accelerationBar;
    private SeekBar swipeBar;
    private EditText passwordInput;

    private final int bg = Color.rgb(15, 16, 19);
    private final int panel = Color.rgb(27, 29, 34);
    private final int red = Color.rgb(190, 55, 65);
    private final int white = Color.rgb(238, 238, 240);
    private final int gray = Color.rgb(155, 158, 165);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(28));
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        showLogin();
    }

    // ===== ANDROID ID =====

    private String getAngelAndroidId() {
        String id = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ANDROID_ID
        );

        return id == null ? "KHONG_DOC_DUOC" : id;
    }

    private boolean isOwnerDevice() {
        String currentId = getAngelAndroidId();

        return !OWNER_DEVICE_ID.equals("CHUA_DANG_KY")
                && currentId.equalsIgnoreCase(OWNER_DEVICE_ID);
    }

    // ===== KEY CHECK =====

    private boolean checkAngelKey(String key) {
        if (key == null) return false;

        key = key.trim();

        if (isOwnerDevice()) {
            return OWNER_KEY.equals(key)
                    || USER_KEY.equals(key);
        }

        return USER_KEY.equals(key);
    }

    // ===== LOGIN SCREEN =====

    private void showLogin() {
        root.removeAllViews();

        TextView brand = new TextView(this);
        brand.setText("CART3R");
        brand.setTextColor(red);
        brand.setTextSize(14);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        TextView title = new TextView(this);
        title.setText("ANGEL SENSI");
        title.setTextColor(white);
        title.setTextSize(29);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SECURE ACCESS");
        subtitle.setTextColor(gray);
        subtitle.setTextSize(11);
        subtitle.setPadding(0, dp(4), 0, dp(25));
        root.addView(subtitle);

        addSection("NHẬP KEY");

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setTextColor(white);
        passwordInput.setHintTextColor(gray);
        passwordInput.setHint("Nhập key CART3R ANGEL");
        passwordInput.setTextSize(14);
        passwordInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        passwordInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        passwordInput.setBackground(background(panel, 10));

        root.addView(passwordInput,
                new LinearLayout.LayoutParams(-1, dp(52)));

        addButton("ĐĂNG NHẬP", v -> login());

        addSection("THÔNG TIN THIẾT BỊ");

        TextView deviceInfo = new TextView(this);
        deviceInfo.setText(
                "ANDROID ID:\n" + getAngelAndroidId()
        );
        deviceInfo.setTextColor(white);
        deviceInfo.setTextSize(12);
        deviceInfo.setPadding(dp(14), dp(14), dp(14), dp(14));
        deviceInfo.setBackground(background(panel, 10));
        root.addView(deviceInfo);

        addButton("SAO CHÉP ANDROID ID", v -> {
            String id = getAngelAndroidId();

            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(
                            Context.CLIPBOARD_SERVICE
                    );

            if (clipboard != null) {
                clipboard.setPrimaryClip(
                        ClipData.newPlainText("Android ID", id)
                );

                Toast.makeText(
                        this,
                        "Đã sao chép Android ID",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void login() {
        String key = passwordInput.getText().toString().trim();

        if (checkAngelKey(key)) {
            Toast.makeText(
                    this,
                    isOwnerDevice()
                            ? "ĐĂNG NHẬP OWNER THÀNH CÔNG"
                            : "ĐĂNG NHẬP USER THÀNH CÔNG",
                    Toast.LENGTH_SHORT
            ).show();

            buildUI();
        } else {
            Toast.makeText(
                    this,
                    OWNER_KEY.equals(key)
                            ? "OWNER KEY CHỈ DÀNH CHO MÁY CHỦ"
                            : "KEY KHÔNG HỢP LỆ",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // ===== MAIN SCREEN =====

    private void buildUI() {
        root.removeAllViews();

        TextView brand = new TextView(this);
        brand.setText("CART3R");
        brand.setTextColor(red);
        brand.setTextSize(13);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        TextView title = new TextView(this);
        title.setText("ANGEL SENSI");
        title.setTextColor(white);
        title.setTextSize(29);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView version = new TextView(this);
        version.setText("CONTROL CENTER / VERSION 2.0");
        version.setTextColor(gray);
        version.setTextSize(10);
        version.setPadding(0, dp(4), 0, dp(18));
        root.addView(version);

        addSection("QUẢN LÝ CẤU HÌNH");
        addButton("LƯU CẤU HÌNH", v -> saveConfig());
        addButton("TẢI CẤU HÌNH", v -> loadConfig());

        addSection("CHỌN TOUCH ZONE");
        addButton("TOÀN MÀN HÌNH", v -> selectZone("full"));
        addButton("NỬA PHẢI MÀN HÌNH", v -> selectZone("right"));
        addButton("NỬA TRÁI MÀN HÌNH", v -> selectZone("left"));

        addSection("ACCELERATION");

        accelerationValue = addValueText();

        accelerationBar = addSeekBar(
                prefs.getInt("acceleration", 20),
                100,
                value -> {
                    prefs.edit()
                            .putInt("acceleration", value)
                            .apply();

                    accelerationValue.setText("Giá trị: " + value);
                }
        );

        accelerationValue.setText(
                "Giá trị: " + accelerationBar.getProgress()
        );

        addSection("SWIPE SPEED");

        swipeValue = addValueText();

        swipeBar = addSeekBar(
                prefs.getInt("swipe_speed", 50),
                100,
                value -> {
                    prefs.edit()
                            .putInt("swipe_speed", value)
                            .apply();

                    swipeValue.setText("Giá trị: " + value);
                }
        );

        swipeValue.setText(
                "Giá trị: " + swipeBar.getProgress()
        );

        addSection("KHỞI ĐỘNG CÙNG ANDROID");

        boolean boot = prefs.getBoolean("boot_enabled", false);

        addButton(
                boot
                        ? "TẮT KHỞI ĐỘNG CÙNG ANDROID"
                        : "BẬT KHỞI ĐỘNG CÙNG ANDROID",
                v -> {
                    boolean next = !prefs.getBoolean(
                            "boot_enabled", false
                    );

                    prefs.edit()
                            .putBoolean("boot_enabled", next)
                            .apply();

                    Toast.makeText(
                            this,
                            next
                                    ? "Đã lưu tùy chọn khởi động"
                                    : "Đã tắt tùy chọn",
                            Toast.LENGTH_SHORT
                    ).show();

                    buildUI();
                }
        );

        addSection("KIỂM TRA SHIZUKU");

        shizukuStatus = addValueText();
        checkShizuku();

        addButton(
                "KIỂM TRA LẠI SHIZUKU",
                v -> checkShizuku()
        );

        addSection("FREE FIRE MONITOR");

        monitorStatus = addValueText();
        refreshGameStatus();

        addButton(
                "LÀM MỚI TRẠNG THÁI",
                v -> refreshGameStatus()
        );

        addButton("MỞ CÀI ĐẶT TRỢ NĂNG", v -> {
            Intent intent = new Intent(
                    Settings.ACTION_ACCESSIBILITY_SETTINGS
            );
            startActivity(intent);
        });

        addSection("TÀI KHOẢN");
        addButton("ĐĂNG XUẤT", v -> showLogin());

        addSection("THÔNG TIN ỨNG DỤNG");

        TextView info = new TextView(this);
        info.setText(
                "CART3R ANGEL SENSI\n"
                        + "Version: 2.0\n"
                        + "Package: com.cart3r.angel\n\n"
                        + "Acceleration và Swipe Speed hiện được lưu "
                        + "trong cấu hình ANGEL. Chúng chưa trực tiếp thay đổi "
                        + "luồng cảm ứng hoặc độ nhạy trong Free Fire."
        );
        info.setTextColor(gray);
        info.setTextSize(12);
        info.setPadding(dp(14), dp(14), dp(14), dp(14));
        info.setBackground(background(panel, 12));
        root.addView(info);
    }

    // ===== UI HELPERS =====

    private void addSection(String name) {
        TextView text = new TextView(this);
        text.setText(name);
        text.setTextColor(red);
        text.setTextSize(12);
        text.setTypeface(null, Typeface.BOLD);
        text.setPadding(0, dp(20), 0, dp(9));
        root.addView(text);
    }

    private void addButton(
            String name,
            View.OnClickListener listener
    ) {
        Button button = new Button(this);
        button.setText(name);
        button.setTextColor(white);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setBackground(background(panel, 10));
        button.setPadding(dp(14), dp(8), dp(14), dp(8));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(49));

        lp.bottomMargin = dp(7);

        root.addView(button, lp);
        button.setOnClickListener(listener);
    }

    private TextView addValueText() {
        TextView text = new TextView(this);
        text.setTextColor(white);
        text.setTextSize(12);
        text.setPadding(dp(12), dp(10), dp(12), dp(10));
        text.setBackground(background(panel, 9));

        root.addView(
                text,
                new LinearLayout.LayoutParams(-1, -2)
        );

        return text;
    }

    private SeekBar addSeekBar(
            int initial,
            int max,
            java.util.function.IntConsumer callback
    ) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(Math.max(0, Math.min(max, initial)));
        root.addView(bar);

        bar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(
                    SeekBar seekBar,
                    int value,
                    boolean fromUser
            ) {
                if (fromUser) {
                    callback.accept(value);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        return bar;
    }

    // ===== CONFIGURATION =====

    private void selectZone(String zone) {
        prefs.edit()
                .putString("touch_zone", zone)
                .apply();

        String name = zone.equals("full")
                ? "Toàn màn hình"
                : zone.equals("right")
                ? "Nửa phải màn hình"
                : "Nửa trái màn hình";

        Toast.makeText(
                this,
                "Đã chọn: " + name,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void saveConfig() {
        prefs.edit()
                .putInt(
                        "saved_acceleration",
                        prefs.getInt("acceleration", 20)
                )
                .putInt(
                        "saved_swipe_speed",
                        prefs.getInt("swipe_speed", 50)
                )
                .putString(
                        "saved_touch_zone",
                        prefs.getString("touch_zone", "full")
                )
                .apply();

        Toast.makeText(
                this,
                "Đã lưu cấu hình",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void loadConfig() {
        prefs.edit()
                .putInt(
                        "acceleration",
                        prefs.getInt("saved_acceleration", 20)
                )
                .putInt(
                        "swipe_speed",
                        prefs.getInt("saved_swipe_speed", 50)
                )
                .putString(
                        "touch_zone",
                        prefs.getString("saved_touch_zone", "full")
                )
                .apply();

        buildUI();

        Toast.makeText(
                this,
                "Đã tải cấu hình",
                Toast.LENGTH_SHORT
        ).show();
    }

    // ===== SHIZUKU =====

    private void checkShizuku() {
        if (shizukuStatus == null) return;

        try {
            Class<?> shizuku =
                    Class.forName("rikka.shizuku.Shizuku");

            boolean available = (boolean) shizuku
                    .getMethod("pingBinder")
                    .invoke(null);

            shizukuStatus.setText(
                    available
                            ? "Shizuku: ĐÃ KẾT NỐI"
                            : "Shizuku: CHƯA KẾT NỐI"
            );

        } catch (Exception e) {
            shizukuStatus.setText(
                    "Shizuku: CHƯA CÓ API / CHƯA KẾT NỐI"
            );
        }
    }

    // ===== FREE FIRE MONITOR =====

    private void refreshGameStatus() {
        if (monitorStatus == null) return;

        boolean active = prefs.getBoolean(
                "ff_foreground", false
        );

        String pkg = prefs.getString("ff_package", "");

        monitorStatus.setText(
                active
                        ? "ĐÃ PHÁT HIỆN FREE FIRE\n" + pkg
                        : "CHƯA PHÁT HIỆN FREE FIRE\n"
                        + "Kiểm tra dịch vụ ANGEL Game Monitor."
        );
    }

    // ===== DRAWABLE =====

    private GradientDrawable background(
            int color,
            int radius
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (prefs != null) {
            checkShizuku();
            refreshGameStatus();
        }
    }
}
