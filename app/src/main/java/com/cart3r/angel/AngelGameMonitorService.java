package com.cart3r.angel;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;
import android.widget.Toast;

public class AngelGameMonitorService extends AccessibilityService {

    private static final String PREFS = "angel_motion";

    private static final String GLOBAL_FF =
            "com.dts.freefireth";

    private static final String MAX_FF =
            "com.dts.freefiremax";

    private boolean lastWasFreeFire = false;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null) return;

        CharSequence packageName = event.getPackageName();

        if (packageName == null) return;

        String pkg = packageName.toString();

        boolean isFreeFire =
                GLOBAL_FF.equals(pkg) ||
                MAX_FF.equals(pkg);

        if (isFreeFire == lastWasFreeFire) return;

        lastWasFreeFire = isFreeFire;

        SharedPreferences prefs =
                getSharedPreferences(PREFS, MODE_PRIVATE);

        prefs.edit()
                .putBoolean("ff_foreground", isFreeFire)
                .putString(
                        "ff_package",
                        isFreeFire ? pkg : ""
                )
                .apply();

        Toast.makeText(
                this,
                isFreeFire
                        ? "ANGEL: Đã phát hiện Free Fire"
                        : "ANGEL: Free Fire không còn ở phía trước",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    public void onInterrupt() {

        lastWasFreeFire = false;

        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("ff_foreground", false)
                .putString("ff_package", "")
                .apply();
    }
}
