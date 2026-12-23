
package com.cart3r.angel;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.os.BatteryManager;
import android.content.Context;
import android.os.Build;
import android.view.WindowManager;
import android.util.DisplayMetrics;

import java.io.RandomAccessFile;
import java.util.Locale;

public class SpeedXActivity extends Activity {

    private static final int BG = Color.rgb(10, 10, 13);
    private static final int PANEL = Color.rgb(25, 25, 31);
    private static final int RED = Color.rgb(235, 35, 55);
    private LinearLayout root;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        prefs = getSharedPreferences("speedx_profiles", MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        title("SPEED X");
        subtitle("GAME TURBO • CART3R ANGEL");

        section("THÔNG TIN THIẾT BỊ");
        info("Thiết bị", Build.MANUFACTURER + " " + Build.MODEL);
        info("Android", Build.VERSION.RELEASE + " / SDK " + Build.VERSION.SDK_INT);
        info("RAM khả dụng", getAvailableRam());
        info("Pin", getBattery());
        info("Tần số màn hình", getRefreshRate());

        section("GAME PROFILE");
        info("Chế độ hiện tại", prefs.getString("profile", "Cân bằng"));

        addButton("TIẾT KIỆM PIN", v -> saveProfile("Tiết kiệm pin"));
        addButton("CÂN BẰNG", v -> saveProfile("Cân bằng"));
        addButton("ƯU TIÊN HIỂN THỊ", v -> saveProfile("Ưu tiên hiển thị"));

        section("CÔNG CỤ");
        addButton("KIỂM TRA CẢM ỨNG", v -> {
            try {
                startActivity(new android.content.Intent(
                        this, TouchTestActivity.class));
            } catch (Exception e) {
                Toast.makeText(this, "Không mở được Touch Test",
                        Toast.LENGTH_SHORT).show();
            }
        });

        addButton("LÀM MỚI THÔNG TIN", v -> {
            recreate();
        });

        addButton("QUAY LẠI", v -> finish());
    }

    private void title(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(30);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        root.addView(t);
    }

    private void subtitle(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(RED);
        t.setTextSize(12);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(5), 0, dp(20));
        root.addView(t);
    }

    private void section(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(RED);
        t.setTextSize(15);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, dp(18), 0, dp(9));
        root.addView(t);
    }

    private void info(String name, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(11), dp(14), dp(11));
        card.setBackground(background(PANEL, 12));

        TextView label = new TextView(this);
        label.setText(name);
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(12);

        TextView data = new TextView(this);
        data.setText(value);
        data.setTextColor(Color.WHITE);
        data.setTextSize(16);
        data.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        data.setPadding(0, dp(4), 0, 0);

        card.addView(label);
        card.addView(data);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                -1, -2);
        lp.bottomMargin = dp(8);
        root.addView(card, lp);
    }

    private void addButton(String text,
                           android.view.View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setBackground(background(RED, 12));
        b.setOnClickListener(listener);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                -1, dp(52));
        lp.bottomMargin = dp(9);
        root.addView(b, lp);
    }

    private void saveProfile(String profile) {
        prefs.edit().putString("profile", profile).apply();
        Toast.makeText(this, "Đã lưu profile: " + profile,
                Toast.LENGTH_SHORT).show();
        recreate();
    }

    private String getAvailableRam() {
        try {
            android.app.ActivityManager manager =
                    (android.app.ActivityManager)
                            getSystemService(Context.ACTIVITY_SERVICE);
            android.app.ActivityManager.MemoryInfo memory =
                    new android.app.ActivityManager.MemoryInfo();
            manager.getMemoryInfo(memory);
            return String.format(Locale.US, "%.2f GB",
                    memory.availMem / 1073741824.0);
        } catch (Exception e) {
            return "Không đọc được";
        }
    }

    private String getBattery() {
        try {
            BatteryManager bm = (BatteryManager)
                    getSystemService(BATTERY_SERVICE);
            int level = bm.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CAPACITY);
            return level + "%";
        } catch (Exception e) {
            return "Không đọc được";
        }
    }

    private String getRefreshRate() {
        try {
            float rate = getWindowManager()
                    .getDefaultDisplay().getRefreshRate();
            return String.format(Locale.US, "%.0f Hz", rate);
        } catch (Exception e) {
            return "Không đọc được";
        }
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }
}
