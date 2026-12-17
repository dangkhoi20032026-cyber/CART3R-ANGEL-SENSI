
package com.cart3r.angel;

public class TargetZone {

    private float centerX;
    private float centerY;
    private float radius;
    private boolean enabled;

    public TargetZone(float centerX, float centerY, float radius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = Math.max(1f, radius);
        this.enabled = true;
    }

    public float getCenterX() {
        return centerX;
    }

    public float getCenterY() {
        return centerY;
    }

    public float getRadius() {
        return radius;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setPosition(float x, float y) {
        centerX = x;
        centerY = y;
    }

    public void setRadius(float radius) {
        this.radius = Math.max(1f, radius);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean contains(float x, float y) {
        if (!enabled) return false;

        float dx = x - centerX;
        float dy = y - centerY;

        return dx * dx + dy * dy <= radius * radius;
    }
}
