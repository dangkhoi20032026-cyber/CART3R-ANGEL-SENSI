
package com.cart3r.angel;

import android.content.Context;
import android.content.SharedPreferences;

public final class AngelSensitivityProfile {

    private static final String PREFS = "angel_super_sensi";

    private AngelSensitivityProfile() {}

    public static void save(
            Context context,
            int x,
            int y,
            float multiplier,
            String profile
    ) {
        prefs(context).edit()
                .putInt("x", clamp(x, 0, 200))
                .putInt("y", clamp(y, 0, 200))
                .putFloat("multiplier",
                        clamp(multiplier, 1f, 10f))
                .putString("profile",
                        profile == null ? "CUSTOM" : profile)
                .apply();
    }

    public static int getX(Context context) {
        return prefs(context).getInt("x", 200);
    }

    public static int getY(Context context) {
        return prefs(context).getInt("y", 200);
    }

    public static float getMultiplier(Context context) {
        return prefs(context).getFloat("multiplier", 1f);
    }

    public static String getProfile(Context context) {
        return prefs(context).getString("profile", "CUSTOM");
    }

    public static float getConfiguredX(Context context) {
        return getX(context) * getMultiplier(context);
    }

    public static float getConfiguredY(Context context) {
        return getY(context) * getMultiplier(context);
    }

    public static void reset(Context context) {
        save(context, 200, 200, 1f, "DEFAULT");
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
