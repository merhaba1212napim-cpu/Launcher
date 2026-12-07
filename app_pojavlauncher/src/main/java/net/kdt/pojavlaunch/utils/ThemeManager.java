package net.kdt.pojavlaunch.utils;

import android.content.Context;
import android.util.TypedValue;

import net.kdt.pojavlaunch.R;

/**
 * The "darkMode" switch selects the dark overlay. Light is the base AppTheme, so it needs no overlay.
 * Surface colors are read through theme attributes (pojavBackground etc.), so layouts follow the theme.
 */
public final class ThemeManager {
    public static final String PREF_KEY = "darkMode";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    private ThemeManager() {}

    /** @return the style resource to apply over AppTheme, or 0 when the light theme is used as is */
    public static int overlayFor(String theme) {
        if (THEME_DARK.equals(theme)) return R.style.PojavThemeDark;
        return 0;
    }

    /** @return the color behind the given theme attribute for the context's current theme */
    public static int resolveColor(Context context, int attr) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attr, value, true)) return 0xFF000000;
        return value.data;
    }
}
