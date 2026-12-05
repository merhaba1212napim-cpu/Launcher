package com.kdt.mcgui;

import android.content.Context;

import net.kdt.pojavlaunch.R;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

/** Chooses between the modern look (default) and the classic green look, from the "legacyUi" setting. */
public final class UiTheme {
    public static final String PREF_LEGACY_UI = "legacyUi";

    private UiTheme() {}

    public static boolean isLegacy(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext())
                .getBoolean(PREF_LEGACY_UI, false);
    }

    /** The accent color used by progress bars, account bar and similar accents */
    public static int accentColor(Context context) {
        return ContextCompat.getColor(context, isLegacy(context) ? R.color.minebutton_color : R.color.modern_accent);
    }
}
