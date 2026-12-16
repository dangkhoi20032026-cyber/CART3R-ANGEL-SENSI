
package com.cart3r.angel;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;

public class AngelGameMonitorService extends AccessibilityService {

    private static final String PREFS = "angel_motion";

    private static final String FFVN = "com.garena.ffvn";
    private static final String GLOBAL_FF = "com.dts.freefireth";
    private static final String MAX_FF = "com.dts.freefiremax";

    private void updateStatus(String pkg) {

        if (pkg == null || pkg.isEmpty()) return;

        boolean active =
                FFVN.equals(pkg)
                || GLOBAL_FF.equals(pkg)
                || MAX_FF.equals(pkg);

        SharedPreferences prefs =
                getSharedPreferences(PREFS, MODE_PRIVATE);

        prefs.edit()
                .putBoolean("ff_foreground", active)
                .putString("ff_package", active ? pkg : "")
                .putString("ff_last_event_package", pkg)
                .apply();
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("ff_foreground", false)
                .putString("ff_package", "")
                .putString("ff_last_event_package", "")
                .apply();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null) return;

        if (event.getEventType()
                != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        CharSequence name = event.getPackageName();

        if (name == null) return;

        updateStatus(name.toString());
    }

    @Override
    public void onInterrupt() {

        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("ff_foreground", false)
                .putString("ff_package", "")
                .apply();
    }
}
