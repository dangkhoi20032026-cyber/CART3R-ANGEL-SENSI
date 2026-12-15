
package com.cart3r.angel;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    private int zone = 0;
    private boolean overlayOn = false;

    private LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        save.setOnClickListener(v -> {
            Toast.makeText(this, "Đã lưu cấu hình", Toast.LENGTH_SHORT).show();
        });

        addText("Lưu ý: Các thanh điều chỉnh là cấu hình tham khảo, không trực tiếp thay đổi độ nhạy Free Fire.");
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
}
