
package com.cart3r.angel;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;

public class TouchTestActivity extends Activity {

    private static final String PREFS = "angel_motion";
    private SeekBar xBar, yBar;
    private TextView xLabel, yLabel, result;
    private TouchTestView testView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        android.content.SharedPreferences prefs =
            getSharedPreferences(PREFS, MODE_PRIVATE);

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
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                updateLabels();
                if (testView != null) testView.invalidate();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        };
    }

    private void updateLabels() {
        int x = xBar.getProgress() + 10;
        int y = yBar.getProgress() + 10;
        xLabel.setText("X: " + (x / 100f) + "x");
        yLabel.setText("Y: " + (y / 100f) + "x");
    }

    private class TouchTestView extends View {
        Paint paint = new Paint(3);
        Path original = new Path();
        Path transformed = new Path();
        float rawX, rawY, mappedX, mappedY;
        boolean touching = false;

        TouchTestView() {
            super(TouchTestActivity.this);
            setBackgroundColor(Color.rgb(25, 25, 28));
        }

        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            paint.setColor(Color.DKGRAY);
            paint.setStrokeWidth(1);
            for (int x = 0; x < getWidth(); x += 40)
                c.drawLine(x, 0, x, getHeight(), paint);
            for (int y = 0; y < getHeight(); y += 40)
                c.drawLine(0, y, getWidth(), y, paint);

            paint.setColor(Color.GRAY);
            paint.setStrokeWidth(2);
            c.drawLine(cx, 0, cx, getHeight(), paint);
            c.drawLine(0, cy, getWidth(), cy, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5);

            paint.setColor(Color.WHITE);
            c.drawPath(original, paint);

            paint.setColor(Color.RED);
            c.drawPath(transformed, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(14);
            paint.setColor(Color.WHITE);
            c.drawText("TRẮNG: GỐC", 12, 24, paint);
            paint.setColor(Color.RED);
            c.drawText("ĐỎ: SAU X/Y", 12, 46, paint);

            if (touching) {
                paint.setColor(Color.WHITE);
                c.drawCircle(rawX, rawY, 7, paint);
                paint.setColor(Color.RED);
                c.drawCircle(mappedX, mappedY, 7, paint);
            }
        }

        public boolean onTouchEvent(android.view.MotionEvent e) {
            float x = e.getX();
            float y = e.getY();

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

            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                original.reset();
                transformed.reset();
                original.moveTo(x, y);
                transformed.moveTo(tx, ty);
                touching = true;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                original.lineTo(x, y);
                transformed.lineTo(tx, ty);
            } else if (e.getAction() == MotionEvent.ACTION_UP ||
                       e.getAction() == MotionEvent.ACTION_CANCEL) {
                original.lineTo(x, y);
                transformed.lineTo(tx, ty);
                touching = false;
            }

            result.setText(
                "GỐC: X=" + (int)x + " Y=" + (int)y +
                "\nSAU X/Y: X=" + (int)tx + " Y=" + (int)ty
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
