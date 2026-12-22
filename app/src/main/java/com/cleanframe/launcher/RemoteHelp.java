package com.cleanframe.launcher;

import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

/**
 * Keeps Android's Wireless debugging switched on, so the TV can be looked after from far away
 * (over Tailscale). Android turns it off after a restart or a Wi-Fi change. This only works
 * once the setup script has granted WRITE_SECURE_SETTINGS over adb; without it, it does nothing.
 */
final class RemoteHelp {
    private static final String TAG = "CleanFrameRemote";
    private static final String ADB_WIFI = "adb_wifi_enabled";

    private RemoteHelp() {}

    static void keepWirelessDebugging(Context c) {
        if (c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") != PackageManager.PERMISSION_GRANTED) return;
        try {
            if (Settings.Global.getInt(c.getContentResolver(), ADB_WIFI, 0) != 1) {
                Settings.Global.putInt(c.getContentResolver(), ADB_WIFI, 1);
                Log.i(TAG, "wireless debugging switched back on");
            }
        } catch (Exception e) {
            Log.w(TAG, "could not switch on wireless debugging", e);
        }
    }
}
