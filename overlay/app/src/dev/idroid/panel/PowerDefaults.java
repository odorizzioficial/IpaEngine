// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * What IpaEngine draws until the person chooses in the settings. 60 Hz: the iPhone 14 that iOS runs
 * as has a 60 Hz screen, and at the 90 or 120 of an Android phone the GPU works up to twice as much
 * for apps made for 60. 2x on a phone with little memory or an older processor: less than half of
 * the pixels of 3x. A choice that is there stays.
 */
final class PowerDefaults {
    /** An 8 GB phone says about 7.4 GB, a 6 GB one about 5.6. */
    private static final long LITTLE_MEMORY = 6_500_000_000L;

    private PowerDefaults() { }

    static void apply(Context c) {
        SharedPreferences panel = c.getSharedPreferences("panel", Context.MODE_PRIVATE);
        if (!panel.contains("refresh_mode") && !panel.contains("cap-60hz")) Gpu.RefreshMode.HZ60.save(c);
        SharedPreferences display = c.getSharedPreferences(PhoneDisplay.PREFS, Context.MODE_PRIVATE);
        if (display.contains(PhoneDisplay.SCALE)) return;
        Setup.CpuCheck cpu = Setup.checkCpu();
        boolean light = Setup.totalMemory(c) < LITTLE_MEMORY || cpu.missingRequired != null;
        display.edit().putInt(PhoneDisplay.SCALE, light ? 2 : 3).commit();
        Log.i("iDroid", "graphics for this phone: " + (light ? "2x" : "3x"));
    }
}
