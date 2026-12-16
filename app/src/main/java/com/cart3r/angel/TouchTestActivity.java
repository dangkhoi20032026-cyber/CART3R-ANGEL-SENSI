package com.cart3r.angel;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;

public class TouchTestActivity extends Activity {

    private static final String PREFS = "angel_motion";

    private SeekBar xBar, yBar;
    private TextView xLabel, yLabel, result;
    private TouchTestView testView;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 12);
        root.setBackgroundColor(Color.rgb(12, 12, 12));

        TextView title = new TextView(this);
        title.setText("ANGEL - TOUCH TEST");
        title.setTextColor(Color.rgb(255, 55, 65));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        xLabel = label(root, "STRETCH X");
        xBar = slider(root, prefs.getInt("stretch_x", 100));

        yLabel = label(root, "STRETCH Y");
        yBar = slider(root, prefs.getInt("stretch_y", 100));

        xBar.setOnSeekBarChangeListener(listener());
        yBar.setOnSeekBarChangeListener(listener());

        updateLabels();

        result = label(root, "Kéo ngón tay trong vùng bên dưới");

        testView = new TouchTestView();

        root.addView(testView, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        Button reset = new Button(this);
        reset.setText("XÓA ĐƯỜNG VẼ");
        reset.setOnClickListener(v -> testView.clear());
        root.addView(reset);

        Button back = new Button(this);
        back.setText("QUAY LẠI");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        setContentView(root);
    }

    private TextView label(LinearLayout parent, String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(14);
        v.setPadding(0, 8, 0, 5);
        parent.addView(v);
        return v;
    }

    private SeekBar slider(LinearLayout parent, int value) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(290);
        bar.setProgress(Math.max(0, Math.min(290, value - 10)));
        parent.addView(bar);
        return bar;
    }

    private SeekBar.OnSeekBarChangeListener listener() {
        return new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(
                SeekBar bar, int progress, boolean user
            ) {
                updateLabels();

                if (user) {
                    prefs.edit()
                        .putInt("stretch_x",
                            xBar.getProgress() + 10)
                        .putInt("stretch_y",
                            yBar.getProgress() + 10)
                        .apply();
                }

                if (testView != null) {
                    testView.invalidate();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        };
    }

    private void updateLabels() {
        int x = xBar.getProgress() + 10;
        int y = yBar.getProgress() + 10;

        xLabel.setText("X: " + (x / 100f) + "x");
        yLabel.setText("Y: " + (y / 100f) + "x");
    }

    private class TouchTestView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path original = new Path();
        Path transformed = new Path();

        float rawX, rawY;
        float mappedX, mappedY;
        boolean touching = false;

        TouchTestView() {
            super(TouchTestActivity.this);
            setBackgroundColor(Color.rgb(25, 25, 28));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1);
            paint.setColor(Color.DKGRAY);

            for (int x = 0; x < getWidth(); x += 40) {
                canvas.drawLine(x, 0, x, getHeight(), paint);
            }

            for (int y = 0; y < getHeight(); y += 40) {
                canvas.drawLine(0, y, getWidth(), y, paint);
            }

            paint.setColor(Color.GRAY);
            paint.setStrokeWidth(2);

            canvas.drawLine(cx, 0, cx, getHeight(), paint);
            canvas.drawLine(0, cy, getWidth(), cy, paint);

            paint.setStrokeWidth(5);
            paint.setColor(Color.WHITE);
            canvas.drawPath(original, paint);

            paint.setColor(Color.RED);
            canvas.drawPath(transformed, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(14);
            paint.setColor(Color.WHITE);
            canvas.drawText("TRANG: GOC", 12, 24, paint);

            paint.setColor(Color.RED);
            canvas.drawText("DO: SAU X/Y", 12, 46, paint);

            if (touching) {
                paint.setColor(Color.WHITE);
                canvas.drawCircle(rawX, rawY, 7, paint);

                paint.setColor(Color.RED);
                canvas.drawCircle(mappedX, mappedY, 7, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();

            float scaleX = (xBar.getProgress() + 10) / 100f;
            float scaleY = (yBar.getProgress() + 10) / 100f;

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            float tx = cx + (x - cx) * scaleX;
            float ty = cy + (y - cy) * scaleY;

            rawX = x;
            rawY = y;
            mappedX = tx;
            mappedY = ty;

            int action = event.getAction();

            if (action == MotionEvent.ACTION_DOWN) {
                original.reset();
                transformed.reset();

                original.moveTo(x, y);
                transformed.moveTo(tx, ty);

                touching = true;

            } else if (action == MotionEvent.ACTION_MOVE) {
                original.lineTo(x, y);
                transformed.lineTo(tx, ty);

            } else if (action == MotionEvent.ACTION_UP ||
                       action == MotionEvent.ACTION_CANCEL) {

                original.lineTo(x, y);
                transformed.lineTo(tx, ty);

                touching = false;
            }

            result.setText(
                "GOC: X=" + (int) x + " Y=" + (int) y +
                "\nSAU X/Y: X=" + (int) tx + " Y=" + (int) ty
            );

            invalidate();
            return true;
        }

        void clear() {
            original.reset();
            transformed.reset();
            invalidate();
        }
    }
}
