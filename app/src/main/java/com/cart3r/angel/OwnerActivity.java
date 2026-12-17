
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
import android.text.InputType;
import android.view.View;
import android.view.Gravity;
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

    private volatile String ownerSecret = "";

    private final int BG = Color.rgb(12, 13, 17);
    private final int PANEL = Color.rgb(27, 29, 36);
    private final int RED = Color.rgb(230, 48, 65);
    private final int WHITE = Color.rgb(245, 245, 248);
    private final int GRAY = Color.rgb(175, 178, 188);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(25), dp(18), dp(30));
        root.setBackgroundColor(BG);

        scroll.addView(root);
        setContentView(scroll);

        showLogin();
    }

    // ================= LOGIN =================

    private void showLogin() {
        root.removeAllViews();
        resultView = null;

        title("C A R T 3 R");
        title("OWNER CONTROL");

        section("XÁC THỰC QUẢN TRỊ");

        secretInput = new EditText(this);
        secretInput.setSingleLine(true);
        secretInput.setTextColor(WHITE);
        secretInput.setHintTextColor(GRAY);
        secretInput.setHint("Nhập OWNER_SECRET");
        secretInput.setTextSize(20);
        secretInput.setBackground(bg(PANEL, 13));
        secretInput.setPadding(
                dp(20), dp(15), dp(20), dp(15)
        );
        secretInput.setMinHeight(dp(80));
        secretInput.setHorizontallyScrolling(true);
        secretInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        root.addView(secretInput, params(-1, dp(85)));

        space(14);

        button("ĐĂNG NHẬP OWNER", RED, v -> authenticate());

        addText(
                "OWNER_SECRET dùng để xác thực với máy chủ. "
                + "Không chia sẻ secret cho người khác.",
                14, GRAY, false
        );
    }

    private void authenticate() {
        String secret = secretInput.getText().toString().trim();

        if (secret.length() < 32) {
            toast("OWNER_SECRET không hợp lệ");
            return;
        }

        ownerSecret = secret;
        secretInput.setEnabled(false);

        executor.execute(() -> {
            try {
                JSONObject data = AngelApi.ownerList(ownerSecret);

                if (!data.optBoolean("success", false)) {
                    throw new Exception("Xác thực OWNER thất bại");
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    toast("OWNER XÁC THỰC THÀNH CÔNG");
                    showDashboard(data);
                });

            } catch (Exception e) {
                ownerSecret = "";

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (secretInput != null) {
                        secretInput.setEnabled(true);
                    }

                    toast("Lỗi: " + e.getMessage());
                });
            }
        });
    }

    // ================= DASHBOARD =================

    private void showDashboard(JSONObject initialData) {
        root.removeAllViews();

        title("C A R T 3 R");
        title("OWNER DASHBOARD");

        section("QUẢN LÝ USER KEY");

        button("TẠO USER KEY MỚI", RED, v -> createKey());

        button("LÀM MỚI DANH SÁCH", PANEL, v -> loadKeys());

        button("THU HỒI KEY THEO ID", RED,
                v -> showRevokeDialog());

        section("DANH SÁCH KEY");

        resultView = new TextView(this);
        resultView.setTextColor(WHITE);
        resultView.setTextSize(15);
        resultView.setLineSpacing(dp(4), 1f);
        resultView.setPadding(dp(15), dp(15), dp(15), dp(15));
        resultView.setBackground(bg(PANEL, 13));

        root.addView(resultView, params(-1, -2));

        renderKeys(initialData);

        button("ĐĂNG XUẤT OWNER", PANEL, v -> {
            ownerSecret = "";
            showLogin();
        });
    }

    // ================= CREATE KEY =================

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

                long id = result.optLong("id", 0);
                String key = result.optString("key", "");

                if (id <= 0 || key.isEmpty()) {
                    throw new Exception(
                            "Server chưa trả về KEY ID hoặc USER KEY hợp lệ"
                    );
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    showCreatedKey(id, key);
                    loadKeys();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        toast("Tạo key lỗi: " + e.getMessage());
                    }
                });
            }
        });
    }

    // ================= SHOW CREATED KEY =================

    private void showCreatedKey(long id, String key) {
        EditText output = new EditText(this);
        output.setText(key);
        output.setTextColor(WHITE);
        output.setTextSize(17);
        output.setTextIsSelectable(true);
        output.setSingleLine(true);
        output.setHorizontallyScrolling(true);
        output.setPadding(dp(15), dp(15), dp(15), dp(15));
        output.setMinHeight(dp(75));
        output.setBackground(bg(PANEL, 10));

        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(dp(12), dp(8), dp(12), dp(8));
        layout.setOrientation(LinearLayout.VERTICAL);

        TextView idView = new TextView(this);
        idView.setText("KEY ID: " + id);
        idView.setTextColor(RED);
        idView.setTextSize(24);
        idView.setTypeface(null, Typeface.BOLD);
        idView.setPadding(dp(5), dp(10), dp(5), dp(15));

        TextView hint = new TextView(this);
        hint.setText("USER KEY TƯƠNG ỨNG");
        hint.setTextColor(GRAY);
        hint.setTextSize(12);
        hint.setPadding(dp(5), 0, dp(5), dp(8));

        layout.addView(idView);
        layout.addView(hint);
        layout.addView(output);

        new AlertDialog.Builder(this)
                .setTitle("TẠO USER KEY THÀNH CÔNG")
                .setMessage(
                        "KEY ID: " + id
                        + "\n\nDùng ID này để thu hồi đúng key."
                        + "\nKey có thời hạn 24 giờ."
                )
                .setView(layout)
                .setNeutralButton("SAO CHÉP ID", (dialog, which) -> {
                    copyText("KEY ID", String.valueOf(id));
                    toast("Đã sao chép KEY ID #" + id);
                })
                .setPositiveButton("SAO CHÉP KEY", (dialog, which) -> {
                    copyText("USER KEY", key);
                    toast("Đã sao chép USER KEY");
                })
                .setNegativeButton("ĐÓNG", null)
                .show();
    }

    private void copyText(String label, String value) {
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(
                        Context.CLIPBOARD_SERVICE
                );

        if (clipboard != null) {
            clipboard.setPrimaryClip(
                    ClipData.newPlainText(label, value)
            );
        }
    }

    // ================= LOAD KEYS =================

    private void loadKeys() {
        if (ownerSecret.isEmpty()) {
            toast("Chưa xác thực OWNER");
            return;
        }

        executor.execute(() -> {
            try {
                JSONObject data =
                        AngelApi.ownerList(ownerSecret);

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        renderKeys(data);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        toast("Không tải được danh sách: "
                                + e.getMessage());
                    }
                });
            }
        });
    }

    // ================= RENDER KEYS =================

    private void renderKeys(JSONObject data) {
        if (resultView == null) return;

        JSONArray keys = data.optJSONArray("keys");

        if (keys == null || keys.length() == 0) {
            resultView.setText("CHƯA CÓ USER KEY NÀO.");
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

        int resultIndex = root.indexOfChild(resultView);

        while (root.getChildCount() > resultIndex + 1) {
            root.removeViewAt(resultIndex + 1);
        }

        for (int i = 0; i < keys.length(); i++) {
            JSONObject item = keys.optJSONObject(i);
            if (item == null) continue;

            long id = item.optLong("id", 0);
            boolean active = item.optInt("active", 0) == 1;
            String role = item.optString("role", "");

            if (id <= 0 || !active || !"USER".equals(role)) {
                continue;
            }

            button("THU HỒI USER KEY #" + id, RED,
                    v -> confirmRevoke(id));
        }
    }

    // ================= REVOKE BY ID =================

    private void showRevokeDialog() {
        EditText input = new EditText(this);
        input.setHint("Nhập ID của USER KEY");
        input.setTextColor(WHITE);
        input.setHintTextColor(GRAY);
        input.setTextSize(17);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setPadding(dp(15), dp(12), dp(15), dp(12));
        input.setBackground(bg(PANEL, 10));

        new AlertDialog.Builder(this)
                .setTitle("THU HỒI USER KEY")
                .setMessage("Nhập ID hiển thị trong danh sách key.")
                .setView(input)
                .setNegativeButton("HỦY", null)
                .setPositiveButton("TIẾP TỤC", (dialog, which) -> {
                    String value = input.getText().toString().trim();

                    if (value.isEmpty()) {
                        toast("Vui lòng nhập ID");
                        return;
                    }

                    try {
                        long id = Long.parseLong(value);

                        if (id <= 0) {
                            toast("ID không hợp lệ");
                            return;
                        }

                        confirmRevoke(id);

                    } catch (NumberFormatException e) {
                        toast("ID không hợp lệ");
                    }
                })
                .show();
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
        if (ownerSecret.isEmpty()) {
            toast("Chưa xác thực OWNER");
            return;
        }

        executor.execute(() -> {
            try {
                JSONObject result =
                        AngelApi.ownerRevoke(ownerSecret, id);

                if (!result.optBoolean("success", false)) {
                    throw new Exception("Máy chủ từ chối thu hồi key");
                }

                if (!result.optBoolean("revoked", false)) {
                    throw new Exception(
                            "KEY không tồn tại hoặc đã bị thu hồi"
                    );
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    toast("Đã thu hồi key #" + id);
                    loadKeys();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        toast("Thu hồi lỗi: " + e.getMessage());
                    }
                });
            }
        });
    }

    // ================= HELPERS =================

    // FIX: Hàm text() bị thiếu trong code cũ.
    private TextView text(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(WHITE);
        t.setTextSize(16);
        t.setIncludeFontPadding(true);
        return t;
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
        t.setTextSize(25);
        t.setTypeface(null, Typeface.BOLD);
        root.addView(t);
    }

    private void section(String value) {
        TextView t = text(value);
        t.setTextColor(RED);
        t.setTextSize(16);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(20), 0, dp(12));
        root.addView(t);
    }

    private void addText(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView t = text(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        root.addView(t);
    }

    private void button(
            String value,
            int color,
            View.OnClickListener listener
    ) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        b.setAllCaps(false);
        b.setMaxLines(2);
        b.setSingleLine(false);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(10), dp(8), dp(10), dp(8));
        b.setBackground(bg(color, 12));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(62));

        lp.bottomMargin = dp(11);

        root.addView(b, lp);
        b.setOnClickListener(listener);
    }

    private void space(int height) {
        View v = new View(this);
        root.addView(v, params(1, height));
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout.LayoutParams params(
            int width,
            int height
    ) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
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
