
package com.cart3r.angel;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

public class AngelGameMonitorService extends AccessibilityService {

    private static final String PREFS = "angel_motion";

    private static final String FF_VN = "com.garena.ffvn";
    private static final String FF_GLOBAL = "com.dts.freefireth";
    private static final String FF_MAX = "com.dts.freefiremax";

    private SharedPreferences prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        prefs.edit()
                .putBoolean("ff_foreground", false)
                .putString("ff_package", "")
                .putString("ff_monitor_status", "connected")
                .apply();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        CharSequence packageName = event.getPackageName();
        if (packageName == null) return;

        String pkg = packageName.toString();

        boolean isFreeFire =
                FF_VN.equals(pkg)
                || FF_GLOBAL.equals(pkg)
                || FF_MAX.equals(pkg);

        if (isFreeFire) {
            prefs.edit()
                    .putBoolean("ff_foreground", true)
                    .putString("ff_package", pkg)
                    .putString("ff_last_detected_package", pkg)
                    .putString("ff_monitor_status", "connected")
                    .apply();

        } else {
            prefs.edit()
                    .putBoolean("ff_foreground", false)
                    .putString("ff_package", "")
                    .putString("ff_last_event_package", pkg)
                    .apply();
        }
    }

    @Override
    public void onInterrupt() {
        if (prefs != null) {
            prefs.edit()
                    .putBoolean("ff_foreground", false)
                    .putString("ff_package", "")
                    .putString("ff_monitor_status", "interrupted")
                    .apply();
        }
    }

    @Override
    public void onDestroy() {
        if (prefs != null) {
            prefs.edit()
                    .putBoolean("ff_foreground", false)
                    .putString("ff_package", "")
                    .putString("ff_monitor_status", "disconnected")
                    .apply();
        }

        super.onDestroy();
    }
}
