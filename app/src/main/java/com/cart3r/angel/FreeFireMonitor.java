
package com.cart3r.angel;

import android.content.Context;
import android.content.SharedPreferences;

public final class FreeFireMonitor {

    private static final String PREFS = "angel_motion";

    private static final String[] PACKAGES = {
            "com.garena.ffvn",
            "com.dts.freefireth",
            "com.dts.freefiremax"
    };

    private FreeFireMonitor() {}

    public static boolean isFreeFire(String packageName) {
        if (packageName == null) return false;

        for (String item : PACKAGES) {
            if (item.equals(packageName)) {
                return true;
            }
        }

        return false;
    }

    public static void update(
            Context context,
            String packageName
    ) {
        boolean active = isFreeFire(packageName);

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE
                );

        prefs.edit()
                .putBoolean("ff_foreground", active)
                .putString(
                        "ff_package",
                        active ? packageName : ""
                )
                .apply();
    }

    public static boolean isRunning(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getBoolean("ff_foreground", false);
    }

    public static String getPackage(Context context) {
        return context.getSharedPreferences(PREFS, 0)
                .getString("ff_package", "");
    }
}
