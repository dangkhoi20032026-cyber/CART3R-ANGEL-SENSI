
package com.cart3r.angel;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null
                || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(
                "angel_motion", Context.MODE_PRIVATE);

        boolean enabled = prefs.getBoolean("boot_enabled", false);

        if (!enabled) return;

        Intent launchIntent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());

        if (launchIntent == null) return;

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(launchIntent);
        } catch (Exception ignored) {
            // Android có thể hạn chế tự mở Activity từ nền.
        }
    }
}
