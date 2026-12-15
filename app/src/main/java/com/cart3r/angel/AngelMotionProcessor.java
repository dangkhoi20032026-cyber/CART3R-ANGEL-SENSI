package com.cart3r.angel;

/**
 * Software touch-motion transform for deltas supplied by an authorized input source.
 * This class does not capture touchscreen events or inject events into other apps.
 */
public final class AngelMotionProcessor {
    private float accelerationMultiplier = 1.0f;
    private float stretchX = 1.0f;
    private float stretchY = 1.0f;
    private float smoothingFactor = 0.65f;

    private float smoothedSpeed;
    private float outputX;
    private float outputY;
    private boolean initialized;

    public synchronized void configure(float acceleration, float x,
                                        float y, float smoothing) {
        accelerationMultiplier = clamp(acceleration, 1.0f, 10.0f);
        stretchX = clamp(x, 0.1f, 3.0f);
        stretchY = clamp(y, 0.1f, 3.0f);
        smoothingFactor = clamp(smoothing, 0.05f, 1.0f);
    }

    /**
     * @param dx horizontal input delta
     * @param dy vertical input delta
     * @param elapsedMs milliseconds since previous sample
     * @return transformed delta as [x, y]
     */
    public synchronized float[] process(float dx, float dy, long elapsedMs) {
        float dt = Math.max(1.0f, (float) elapsedMs);
        float speed = (float) Math.hypot(dx, dy) / dt;

        // Low-pass filter for speed, following the 0.6 interpolation seen in
        // the analyzed Nebula pipeline. The easing curve below is an approximation.
        smoothedSpeed += (speed - smoothedSpeed) * 0.6f;

        float amount = clamp((smoothedSpeed - 1.0f) / 9.0f, 0.0f, 1.0f);
        float eased = amount * amount * (3.0f - 2.0f * amount);
        float acceleration = 1.0f
                + (accelerationMultiplier - 1.0f) * eased;

        float targetX = dx * acceleration * stretchX;
        float targetY = dy * acceleration * stretchY;

        if (!initialized) {
            outputX = targetX;
            outputY = targetY;
            initialized = true;
        } else {
            outputX += (targetX - outputX) * smoothingFactor;
            outputY += (targetY - outputY) * smoothingFactor;
        }

        return new float[] { outputX, outputY };
    }

    public synchronized void reset() {
        smoothedSpeed = 0.0f;
        outputX = 0.0f;
        outputY = 0.0f;
        initialized = false;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
