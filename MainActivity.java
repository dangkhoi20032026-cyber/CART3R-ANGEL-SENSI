package com.cart3r.angel;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int red = Color.rgb(255, 45, 65);
    private final int bg = Color.rgb(12, 12, 16);
    private android.content.SharedPreferences prefs;
    private LinearLayout root;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        prefs = getSharedPreferences("angel", MODE_PRIVATE);
        build();
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 30);
        root.setBackgroundColor(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = makeText("CART3R", 32, Color.WHITE);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        TextView subtitle = makeText("ANGEL SENSI  •  TOUCH CONTROL", 13, red);
        subtitle.setPadding(0, 2, 0, 22);
        root.addView(subtitle);

        status = makeText("● READY", 14, Color.GREEN);
        root.addView(status);

        section("TOUCH ZONE");
        RadioGroup zones = new RadioGroup(this);
        zones.setOrientation(RadioGroup.VERTICAL);
        RadioButton full = radio("Toàn màn hình", 0);
        RadioButton right = radio("Nửa phải màn hình", 1);
        zones.addView(full);
        zones.addView(right);
        zones.check(prefs.getInt("zone", 0) == 0 ? full.getId() : right.getId());
        zones.setOnCheckedChangeListener((group, checkedId) -> {
            prefs.edit().putInt("zone", checkedId == right.getId() ? 1 : 0).apply();
        });
        root.addView(zones);

        section("SENSITIVITY PROFILE");
        addSlider("Độ nhạy X", "x", 1, 200, 100);
        addSlider("Độ nhạy Y", "y", 1, 200, 100);
        addSlider("Tốc độ vuốt", "swipe", 1, 100, 50);

        Button toggle = new Button(this);
        toggle.setText("BẬT / TẮT VÙNG HIỂN THỊ");
        toggle.setTextColor(Color.WHITE);
        toggle.setBackgroundTintList(ColorStateList.valueOf(red));
        toggle.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(permission);
                status.setText("● HÃY CẤP QUYỀN HIỂN THỊ TRÊN ỨNG DỤNG KHÁC");
                return;
            }
            Intent service = new Intent(this, TouchZoneService.class);
            service.setAction(TouchZoneService.ACTION_TOGGLE);
            startService(service);
            status.setText("● ĐÃ GỬI LỆNH BẬT / TẮT VÙNG");
        });
        root.addView(toggle);

        TextView note = makeText(
            "Lưu ý: X/Y và tốc độ hiện chỉ lưu cấu hình tham khảo, không trực tiếp thay đổi độ nhạy cảm ứng bên trong Free Fire. Vùng phủ chỉ hiển thị và không chặn thao tác chạm.",
            12, 0xffaaaaaa);
        note.setPadding(0, 20, 0, 0);
        root.addView(note);
    }

    private RadioButton radio(String label, int ignored) {
        RadioButton button = new RadioButton(this);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTextColor(Color.WHITE);
        return button;
    }

    private void section(String label) {
        TextView t = makeText(label, 14, red);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 26, 0, 10);
        root.addView(t);
    }

    private void addSlider(String label, String key, int min, int max, int def) {
        root.addView(makeText(label, 14, Color.WHITE));
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(prefs.getInt(key, def) - min);
        bar.setProgressTintList(ColorStateList.valueOf(red));
        bar.setThumbTintList(ColorStateList.valueOf(red));
        TextView value = makeText(String.valueOf(bar.getProgress() + min), 12, 0xffbbbbbb);
        root.addView(bar);
        root.addView(value);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seek, int progress, boolean fromUser) {
                value.setText(String.valueOf(progress + min));
                if (fromUser) prefs.edit().putInt(key, progress + min).apply();
            }
            public void onStartTrackingTouch(SeekBar seek) {}
            public void onStopTrackingTouch(SeekBar seek) {}
        });
    }
}
