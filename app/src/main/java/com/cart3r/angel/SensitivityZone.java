
package com.cart3r.angel;

public class SensitivityZone {

    private float x;
    private float y;
    private float width;
    private float height;
    private float sensitivityX;
    private float sensitivityY;
    private boolean enabled;

    public SensitivityZone(
            float x,
            float y,
            float width,
            float height,
            float sensitivityX,
            float sensitivityY
    ) {
        this.x = x;
        this.y = y;
        this.width = Math.max(1f, width);
        this.height = Math.max(1f, height);
        this.sensitivityX = clamp(sensitivityX, 0f, 10f);
        this.sensitivityY = clamp(sensitivityY, 0f, 10f);
        this.enabled = true;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public float getSensitivityX() { return sensitivityX; }
    public float getSensitivityY() { return sensitivityY; }
    public boolean isEnabled() { return enabled; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(float width, float height) {
        this.width = Math.max(1f, width);
        this.height = Math.max(1f, height);
    }

    public void setSensitivity(float x, float y) {
        sensitivityX = clamp(x, 0f, 10f);
        sensitivityY = clamp(y, 0f, 10f);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean contains(float touchX, float touchY) {
        return enabled
                && touchX >= x
                && touchX <= x + width
                && touchY >= y
                && touchY <= y + height;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
