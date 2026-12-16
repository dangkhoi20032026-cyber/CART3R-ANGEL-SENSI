
package com.cart3r.angel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OwnerActivity extends Activity {

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private LinearLayout root;
    private EditText secretInput;
    private TextView resultView;
    private String ownerSecret = "";

    private final int BG = Color.rgb(15, 16, 19);
    private final int PANEL = Color.rgb(28, 30, 36);
    private final int RED = Color.rgb(220, 35, 60);
    private final int WHITE = Color.WHITE;
    private final int GRAY = Color.LTGRAY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(25));
        root.setBackgroundColor(BG);

        scroll.addView(root);
        setContentView(scroll);

        showLogin();
    }

    private void showLogin() {
        root.removeAllViews();

        title("CART3R");
        title("OWNER CONTROL");

        section("XÁC THỰC QUẢN TRỊ");

        secretInput = new EditText(this);
        secretInput.setSingleLine(true);
        secretInput.setTextColor(WHITE);
        secretInput.setHintTextColor(GRAY);
        secretInput.setHint("Nhập OWNER_SECRET");
        secretInput.setTextSize(14);
        secretInput.setBackground(bg(PANEL, 10));
        secretInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        secretInput.setInputType(129);

        root.addView(secretInput,
                new LinearLayout.LayoutParams(-1, dp(52)));

        button("ĐĂNG NHẬP OWNER", v -> authenticate());

        TextView info = text(
                "OWNER_SECRET được dùng để xác thực trực tiếp "
                + "với máy chủ. Ứng dụng không lưu secret vào bộ nhớ."
        );
        info.setTextColor(GRAY);
        root.addView(info);
    }

    private void authenticate() {
        String secret = secretInput.getText().toString().trim();

        if (secret.length() < 32) {
            toast("OWNER_SECRET không hợp lệ");
            return;
        }

        ownerSecret = secret;

        executor.execute(() -> {
            try {
                JSONObject data = AngelApi.ownerList(ownerSecret);

                if (!data.optBoolean("success", false)) {
                    throw new Exception("Xác thực OWNER thất bại");
                }

                runOnUiThread(() -> {
                    Toast.makeText(
                            this,
                            "OWNER XÁC THỰC THÀNH CÔNG",
                            Toast.LENGTH_SHORT
                    ).show();

                    showDashboard(data);
                });

            } catch (Exception e) {
                ownerSecret = "";

                runOnUiThread(() -> {
                    toast("Lỗi: " + e.getMessage());
                });
            }
        });
    }

    private void showDashboard(JSONObject initialData) {
        root.removeAllViews();

        title("CART3R");
        title("OWNER DASHBOARD");

        section("QUẢN LÝ USER KEY");

        button("TẠO USER KEY MỚI", v -> createKey());

        button("LÀM MỚI DANH SÁCH", v -> loadKeys());

        section("DANH SÁCH KEY");

        resultView = text("Đang tải danh sách...");
        root.addView(resultView);

        renderKeys(initialData);

        button("ĐĂNG XUẤT OWNER", v -> {
            ownerSecret = "";
            showLogin();
        });
    }

    private void createKey() {
        if (ownerSecret.isEmpty()) {
            toast("Chưa xác thực OWNER");
            return;
        }

        executor.execute(() -> {
            try {
                JSONObject result =
                        AngelApi.ownerCreate(ownerSecret);

                if (!result.optBoolean("success", false)) {
                    throw new Exception("Không tạo được key");
                }

                String key = result.getString("key");

                runOnUiThread(() -> {
                    showCreatedKey(key);
                    loadKeys();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        toast("Tạo key lỗi: " + e.getMessage())
                );
            }
        });
    }

    private void showCreatedKey(String key) {
        EditText output = new EditText(this);
        output.setText(key);
        output.setTextColor(WHITE);
        output.setTextIsSelectable(true);
        output.setPadding(dp(12), dp(12), dp(12), dp(12));
        output.setBackground(bg(PANEL, 10));

        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(dp(12), dp(8), dp(12), dp(8));
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(output);

        new AlertDialog.Builder(this)
                .setTitle("USER KEY MỚI")
                .setMessage(
                        "Key có thời hạn 24 giờ. "
                        + "Hãy sao chép và gửi cho người dùng. "
                        + "Key đầy đủ chỉ được hiển thị khi tạo."
                )
                .setView(layout)
                .setPositiveButton("SAO CHÉP", (dialog, which) -> {
                    ClipboardManager clipboard =
                            (ClipboardManager) getSystemService(
                                    Context.CLIPBOARD_SERVICE
                            );

                    clipboard.setPrimaryClip(
                            ClipData.newPlainText("USER KEY", key)
                    );

                    toast("Đã sao chép USER KEY");
                })
                .setNegativeButton("ĐÓNG", null)
                .show();
    }

    private void loadKeys() {
        if (ownerSecret.isEmpty()) return;

        executor.execute(() -> {
            try {
                JSONObject data =
                        AngelApi.ownerList(ownerSecret);

                runOnUiThread(() -> renderKeys(data));

            } catch (Exception e) {
                runOnUiThread(() ->
                        toast("Không tải được danh sách: "
                                + e.getMessage())
                );
            }
        });
    }

    private void renderKeys(JSONObject data) {
        if (resultView == null) return;

        JSONArray keys = data.optJSONArray("keys");

        if (keys == null || keys.length() == 0) {
            resultView.setText("Chưa có USER KEY nào.");
            return;
        }

        StringBuilder out = new StringBuilder();

        for (int i = 0; i < keys.length(); i++) {
            JSONObject item = keys.optJSONObject(i);
            if (item == null) continue;

            long id = item.optLong("id", 0);
            String role = item.optString("role", "USER");
            boolean active = item.optInt("active", 0) == 1;
            long created = item.optLong("created_at", 0);
            long expires = item.optLong("expires_at", 0);

            out.append("KEY ID: ").append(id).append("\n");
            out.append("ROLE: ").append(role).append("\n");
            out.append("TRẠNG THÁI: ")
                    .append(active ? "ĐANG HOẠT ĐỘNG" : "ĐÃ KHÓA")
                    .append("\n");
            out.append("TẠO LÚC: ")
                    .append(formatDate(created)).append("\n");
            out.append("HẾT HẠN: ")
                    .append(formatDate(expires)).append("\n");
            out.append("--------------------------\n");
        }

        resultView.setText(out.toString());

        // Tạo nút thu hồi riêng cho từng USER key đang hoạt động.
        for (int i = 0; i < keys.length(); i++) {
            JSONObject item = keys.optJSONObject(i);
            if (item == null) continue;

            long id = item.optLong("id", 0);
            boolean active = item.optInt("active", 0) == 1;
            String role = item.optString("role", "");

            if (id <= 0 || !active || !"USER".equals(role)) {
                continue;
            }

            button("THU HỒI USER KEY #" + id,
                    v -> confirmRevoke(id));
        }
    }

    private void confirmRevoke(long id) {
        new AlertDialog.Builder(this)
                .setTitle("THU HỒI KEY #" + id + "?")
                .setMessage(
                        "Người dùng sẽ mất quyền truy cập "
                        + "khi ứng dụng kiểm tra lại máy chủ."
                )
                .setNegativeButton("HỦY", null)
                .setPositiveButton("THU HỒI", (dialog, which) ->
                        revokeKey(id))
                .show();
    }

    private void revokeKey(long id) {
        executor.execute(() -> {
            try {
                JSONObject result =
                        AngelApi.ownerRevoke(ownerSecret, id);

                if (!result.optBoolean("success", false)) {
                    throw new Exception("Thu hồi thất bại");
                }

                runOnUiThread(() -> {
                    toast("Đã thu hồi key #" + id);
                    loadKeys();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        toast("Lỗi: " + e.getMessage())
                );
            }
        });
    }

    private String formatDate(long timestamp) {
        if (timestamp <= 0) return "Không xác định";

        return new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date(timestamp));
    }

    private void title(String value) {
        TextView t = text(value);
        t.setTextColor(RED);
        t.setTextSize(23);
        t.setTypeface(null, Typeface.BOLD);
        root.addView(t);
    }

    private void section(String value) {
        TextView t = text(value);
        t.setTextColor(RED);
        t.setTextSize(13);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(20), 0, dp(10));
        root.addView(t);
    }

    private TextView text(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(WHITE);
        t.setTextSize(13);
        t.setPadding(dp(12), dp(12), dp(12), dp(12));
        t.setBackground(bg(PANEL, 10));
        return t;
    }

    private void button(
            String value,
            View.OnClickListener listener
    ) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setBackground(bg(PANEL, 10));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(49));

        lp.bottomMargin = dp(8);

        root.addView(b, lp);
        b.setOnClickListener(listener);
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private void toast(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {
        ownerSecret = "";
        executor.shutdownNow();
        super.onDestroy();
    }
}
