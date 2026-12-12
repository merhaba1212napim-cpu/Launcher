package com.kdt.mcgui;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;

import androidx.core.content.res.ResourcesCompat;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.utils.ThemeManager;

/**
 * Rounded button used across the launcher. It has the secondary look by default;
 * a screen can change the background and text color for a primary action.
 */
public class MineButton extends androidx.appcompat.widget.AppCompatButton {

    public MineButton(Context ctx) {
        this(ctx, null);
    }

    public MineButton(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        init();
    }

    public void init() {
        setTypeface(ResourcesCompat.getFont(getContext(), R.font.noto_sans_bold));
        // The theme is passed on purpose: the background reads theme attributes
        int background = net.kdt.pojavlaunch.utils.ThemeManager.isClassic()
                ? R.drawable.mine_button_background : R.drawable.modern_button_background;
        setBackground(ResourcesCompat.getDrawable(getResources(), background, getContext().getTheme()));
        setTextColor(ThemeManager.resolveColor(getContext(), R.attr.pojavPrimaryText));
        setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimensionPixelSize(R.dimen._13ssp));
        setOnTouchListener(PressAnimation.INSTANCE);
    }
}
