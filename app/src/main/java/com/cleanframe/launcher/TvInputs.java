package com.cleanframe.launcher;

import android.content.Context;
import android.content.Intent;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Home rows that switch the TV to one of its HDMI inputs, such as a DVD player. Such a row's
 * package is {@code "input:hdmi1"}: {@link #PREFIX} and the port number.
 */
final class TvInputs {
    static final String PREFIX = "input:hdmi";
    private static final String TAG = "CleanFrameInputs";

    private TvInputs() {}

    static boolean isInput(String pkg) {
        return pkg != null && pkg.startsWith(PREFIX);
    }

    /** Switches to the HDMI port named by {@code pkg}. Returns false (with a toast) if it can't. */
    static boolean open(Context c, String pkg, String label) {
        int port;
        try {
            port = Integer.parseInt(pkg.substring(PREFIX.length()));
        } catch (NumberFormatException e) {
            port = 1;
        }
        TvInputInfo input = find(c, port);
        if (input != null) {
            Intent i = new Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input.getId()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                c.startActivity(i);
                return true;
            } catch (Exception e) {
                Log.w(TAG, "could not open " + input.getId(), e);
            }
        }
        Toast.makeText(c, "Couldn't switch to " + (label == null ? "HDMI " + port : label)
                + ". Use the Input button on the remote.", Toast.LENGTH_LONG).show();
        return false;
    }

    /**
     * The TV's input for HDMI {@code port}: one labelled with that number ("HDMI 1"), or else
     * the port-th HDMI socket in the TV's own order. Devices found over HDMI-CEC are listed as
     * children of a socket; the socket itself is used.
     */
    private static TvInputInfo find(Context c, int port) {
        TvInputManager tim = (TvInputManager) c.getSystemService(Context.TV_INPUT_SERVICE);
        if (tim == null) return null;
        List<TvInputInfo> hdmi = new ArrayList<>();
        for (TvInputInfo info : tim.getTvInputList()) {
            if (info.getType() != TvInputInfo.TYPE_HDMI || info.getParentId() != null) continue;
            hdmi.add(info);
            CharSequence l = info.loadLabel(c);
            String label = l == null ? "" : l.toString().toLowerCase(Locale.US).replace(" ", "");
            Log.i(TAG, "HDMI input " + info.getId() + " \"" + l + "\"");
            if (label.equals("hdmi" + port) || label.startsWith("hdmi" + port + "(")) return info;
        }
        Collections.sort(hdmi, new Comparator<TvInputInfo>() {
            @Override public int compare(TvInputInfo a, TvInputInfo b) { return a.getId().compareTo(b.getId()); }
        });
        return port >= 1 && port <= hdmi.size() ? hdmi.get(port - 1) : null;
    }
}
