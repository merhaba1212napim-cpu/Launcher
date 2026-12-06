package com.kdt.mcgui;

import android.view.MotionEvent;
import android.view.View;

/** Shrinks a view a little while it is pressed and springs it back on release. Never consumes the touch. */
public final class PressAnimation implements View.OnTouchListener {
    public static final PressAnimation INSTANCE = new PressAnimation();

    private PressAnimation() {}

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                view.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
                break;
            default:
                break;
        }
        return false;
    }
}
