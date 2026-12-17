
package com.cart3r.angel;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class AngelGameMonitorService extends AccessibilityService {

    private static final String PREFS = "angel_motion";

    private static final String[] FREE_FIRE_PACKAGES = {
            "com.garena.ffvn",
            "com.dts.freefireth",
            "com.dts.freefiremax"
    };

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        CharSequence packageName = event.getPackageName();
        if (packageName == null) return;

        String currentPackage = packageName.toString();

        boolean isFreeFire = false;

        for (String gamePackage : FREE_FIRE_PACKAGES) {
            if (gamePackage.equals(currentPackage)) {
                isFreeFire = true;
                break;
            }
        }

        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("ff_foreground", isFreeFire)
                .putString("ff_package", currentPackage)
                .putString(
                        "ff_monitor_status",
                        isFreeFire ? "FREE FIRE DETECTED" : "OTHER APP"
                )
                .apply();
    }

    @Override
    public void onInterrupt() {
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("ff_foreground", false)
                .putString("ff_monitor_status", "MONITOR INTERRUPTED")
                .apply();
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putString("ff_monitor_status", "MONITOR READY")
                .apply();
    }
}
