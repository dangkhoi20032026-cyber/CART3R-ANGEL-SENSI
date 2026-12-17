
package com.cart3r.angel;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class GameSpaceActivity extends Activity {

    private final int BG = Color.rgb(12, 13, 17);
    private final int PANEL = Color.rgb(27, 29, 36);
    private final int RED = Color.rgb(230, 48, 65);
    private final int WHITE = Color.rgb(245, 245, 248);
    private final int GRAY = Color.rgb(175, 178, 188);

    private LinearLayout list;

    private final String[] gamePackages = {
            "com.garena.ffvn",
            "com.dts.freefireth",
            "com.dts.freefiremax"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(24));

        scroll.addView(root);
        setContentView(scroll);

        addText(root, "CART3R / ANGEL", 15, RED, true);
        addText(root, "GAME SPACE", 30, WHITE, true);
        addText(root,
                "Quản lý và mở trò chơi đã cài đặt",
                14, GRAY, false);

        addSpace(root, 22);

        addCard(root,
                "GAME LIBRARY",
                "Danh sách phiên bản Free Fire tìm thấy trên thiết bị.");

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        loadGames();

        addSpace(root, 12);

        addButton(root, "QUÉT LẠI TRÒ CHƠI", PANEL,
                v -> loadGames());

        addButton(root, "QUAY LẠI ANGEL", RED,
                v -> finish());
    }

    private void loadGames() {
        list.removeAllViews();

        int found = 0;

        for (String packageName : gamePackages) {
            try {
                ApplicationInfo info =
                        getPackageManager().getApplicationInfo(
                                packageName, 0
                        );

                String appName = getPackageManager()
                        .getApplicationLabel(info)
                        .toString();

                addGameCard(appName, packageName);
                found++;

            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }

        if (found == 0) {
            addCard(list,
                    "CHƯA TÌM THẤY FREE FIRE",
                    "Hãy cài đặt Free Fire rồi nhấn QUÉT LẠI.");
        }
    }

    private void addGameCard(
            String appName,
            String packageName
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(16));
        card.setBackground(shape(PANEL, 14));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);

        cardParams.bottomMargin = dp(12);
        list.addView(card, cardParams);

        addText(card, appName, 19, WHITE, true);
        addSpace(card, 5);

        addText(card, packageName, 12, GRAY, false);
        addSpace(card, 12);

        addButton(card, "VÀO GAME", RED,
                v -> launchGame(packageName));
    }

    private void launchGame(String packageName) {
        try {
            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(packageName);

            if (launch == null) {
                toast("Không tìm thấy màn hình khởi chạy game");
                return;
            }

            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);

        } catch (Exception e) {
            toast("Không mở được game: " + e.getMessage());
        }
    }

    private void addCard(
            LinearLayout parent,
            String title,
            String description
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(16));
        card.setBackground(shape(PANEL, 14));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

        lp.bottomMargin = dp(12);
        parent.addView(card, lp);

        addText(card, title, 16, WHITE, true);
        addSpace(card, 6);
        addText(card, description, 13, GRAY, false);
    }

    private void addButton(
            LinearLayout parent,
            String title,
            int color,
            View.OnClickListener listener
    ) {
        TextView button = new TextView(this);
        button.setText(title);
        button.setTextColor(WHITE);
        button.setTextSize(14);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(12), dp(15), dp(12), dp(15));
        button.setBackground(shape(color, 12));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

        lp.bottomMargin = dp(10);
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
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        parent.addView(text);
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space,
                new LinearLayout.LayoutParams(1, dp(height)));
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private void toast(String message) {
        Toast.makeText(this, message,
                Toast.LENGTH_SHORT).show();
    }
}
