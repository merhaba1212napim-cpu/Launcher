package com.kdt.mcgui;

import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import net.kdt.pojavlaunch.prefs.LauncherPreferences;

/** Entrance and press animations for the launcher. Respects the "animations" switch and the speed setting. */
public final class UiAnim {

    private UiAnim() {}

    /** @return true when animations are switched on in the settings */
    public static boolean enabled() {
        return LauncherPreferences.PREF_ANIMATIONS;
    }

    /** Multiplier from the "animationSpeed" preference: slow, normal or fast */
    public static float speed() {
        String value = LauncherPreferences.DEFAULT_PREF.getString("animationSpeed", "normal");
        switch (value) {
            case "slow": return 1.6f;
            case "fast": return 0.6f;
            default: return 1f;
        }
    }

    public static long duration(long base) {
        return Math.round(base * speed());
    }

    /** Pops a view in with a small overshoot. */
    public static void popIn(View view, long delay) {
        if (!enabled()) return;
        view.setAlpha(0f);
        view.setScaleX(0.82f);
        view.setScaleY(0.82f);
        view.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(duration(delay))
                .setDuration(duration(460))
                .setInterpolator(new OvershootInterpolator(1.25f))
                .start();
    }

    /** Slides a view up into place while it fades in. */
    public static void slideUpIn(View view, long delay) {
        if (!enabled()) return;
        float density = view.getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(28 * density);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(duration(delay))
                .setDuration(duration(400))
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Shrinks the view while it is pressed and springs it back on release. */
    public static void pressable(View view) {
        view.setOnTouchListener(PressAnimation.INSTANCE);
    }
}
