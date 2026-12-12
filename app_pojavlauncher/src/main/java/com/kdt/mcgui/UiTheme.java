package com.kdt.mcgui;

import android.content.Context;

import androidx.core.content.ContextCompat;

import net.kdt.pojavlaunch.R;

/** Colors that are not read from theme attributes, such as the accent used by progress bars. */
public final class UiTheme {

    private UiTheme() {}

    /** true when the old UI is selected (used by the classic buttons) */
    public static boolean isLegacy(Context context) {
        return net.kdt.pojavlaunch.utils.ThemeManager.isClassic();
    }

    /** The accent color used by progress bars, the account bar and similar highlights */
    public static int accentColor(Context context) {
        return ContextCompat.getColor(context, R.color.modern_accent);
    }
}
