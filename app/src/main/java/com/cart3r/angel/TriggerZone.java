
package com.cart3r.angel;

public class TriggerZone {

    private float x;
    private float y;
    private float width;
    private float height;
    private boolean enabled;

    public TriggerZone(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = Math.max(1f, width);
        this.height = Math.max(1f, height);
        this.enabled = true;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(float width, float height) {
        this.width = Math.max(1f, width);
        this.height = Math.max(1f, height);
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
}
