package net.kdt.pojavlaunch.utils;

import android.content.Context;
import android.util.TypedValue;

import net.kdt.pojavlaunch.R;

/**
 * Maps the "appTheme" preference to a theme overlay. The dark theme is the base AppTheme,
 * so it needs no overlay. Surface colors are read through theme attributes (pojavBackground etc.),
 * which is why layouts reference ?attr/... instead of fixed colors.
 */
public final class ThemeManager {
    public static final String PREF_KEY = "appTheme";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_GREEN = "green";

    private ThemeManager() {}

    /** @return the style resource to apply over AppTheme, or 0 when the base theme is used as is */
    public static int overlayFor(String theme) {
        if (THEME_LIGHT.equals(theme)) return R.style.ThemeOverlay_Pojav_Light;
        if (THEME_GREEN.equals(theme)) return R.style.ThemeOverlay_Pojav_Green;
        return 0;
    }

    /** @return the color behind the given theme attribute for the context's current theme */
    public static int resolveColor(Context context, int attr) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attr, value, true)) return 0xFF000000;
        return value.data;
    }
}
