
package com.cart3r.angel;

import android.content.Context;
import android.content.SharedPreferences;

public final class FreeFireProfile {

    private static final String PREFS = "angel_motion";

    private static final String KEY_X = "sensi_x";
    private static final String KEY_Y = "sensi_y";
    private static final String KEY_ACCELERATION = "acceleration";
    private static final String KEY_SWIPE_SPEED = "swipe_speed";

    private FreeFireProfile() {}

    public static void save(
            Context context,
            int x,
            int y,
            int acceleration,
            int swipeSpeed
    ) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        prefs.edit()
                .putInt(KEY_X, clamp(x))
                .putInt(KEY_Y, clamp(y))
                .putInt(KEY_ACCELERATION, clamp(acceleration))
                .putInt(KEY_SWIPE_SPEED, clamp(swipeSpeed))
                .apply();
    }

    public static int getX(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getInt(KEY_X, 100);
    }

    public static int getY(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getInt(KEY_Y, 100);
    }

    public static int getAcceleration(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getInt(KEY_ACCELERATION, 20);
    }

    public static int getSwipeSpeed(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getInt(KEY_SWIPE_SPEED, 50);
    }

    public static void reset(Context context) {
        save(context, 100, 100, 20, 50);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(300, value));
    }
}
