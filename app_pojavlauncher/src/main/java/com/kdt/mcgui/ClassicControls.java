package com.kdt.mcgui;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.constraintlayout.widget.ConstraintLayout;

import net.kdt.pojavlaunch.R;

/**
 * Adds the controls the old UI layouts do not have. The old layout files stay untouched;
 * these views get the same ids as in the new UI, so the existing click code works for both.
 */
public final class ClassicControls {

    private ClassicControls() {}

    private static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    /** Main screen: the UI switch at the top right, Worlds / GitHub / Exit along the bottom. */
    public static void addMainScreen(ConstraintLayout root) {
        Context c = root.getContext();

        MineButton legacy = new MineButton(c);
        legacy.setId(R.id.legacy_ui_button);
        legacy.setText(R.string.main_legacy_ui);
        legacy.setAllCaps(false);
        legacy.setTextSize(13);
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT, dp(c, 40));
        lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        lp.setMargins(0, dp(c, 12), dp(c, 16), 0);
        root.addView(legacy, lp);

        addBottomButton(root, R.id.worlds_button, R.string.main_worlds, Edge.START);
        addBottomButton(root, R.id.github_button, R.string.main_github, Edge.CENTER);
        addBottomButton(root, R.id.exit_button, R.string.main_exit, Edge.END);
    }

    private enum Edge { START, CENTER, END }

    private static void addBottomButton(ConstraintLayout root, int id, int text, Edge edge) {
        Context c = root.getContext();
        MineButton b = new MineButton(c);
        b.setId(id);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT, dp(c, 44));
        lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        lp.setMargins(dp(c, 16), 0, dp(c, 16), dp(c, 16));
        if (edge == Edge.START || edge == Edge.CENTER) lp.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        if (edge == Edge.END || edge == Edge.CENTER) lp.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        root.addView(b, lp);
    }

    /** Top bar: the Display / Java / Controls shortcuts after the gear, and "add account" before the account picker. */
    public static void addTopBar(ConstraintLayout root) {
        Context c = root.getContext();
        if (root.findViewById(R.id.setting_button) == null || root.findViewById(R.id.account_spinner) == null) return;

        int[] ids = {R.id.display_settings_button, R.id.java_settings_button, R.id.control_settings_button};
        int[] icons = {R.drawable.ic_top_display, R.drawable.ic_top_java, R.drawable.ic_menu_custom_controls};
        int previous = R.id.setting_button;
        for (int i = 0; i < ids.length; i++) {
            ImageButton b = new ImageButton(c);
            b.setId(ids[i]);
            b.setImageResource(icons[i]);
            b.setBackgroundResource(R.drawable.mine_button_background);
            b.setColorFilter(Color.WHITE);
            b.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int pad = dp(c, 9);
            b.setPadding(pad, pad, pad, pad);
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(dp(c, 46), dp(c, 46));
            lp.startToEnd = previous;
            lp.topToTop = R.id.setting_button;
            lp.setMarginStart(dp(c, 6));
            root.addView(b, lp);
            previous = ids[i];
        }

        MineButton add = new MineButton(c);
        add.setId(R.id.add_account_button);
        add.setText(R.string.main_add_account);
        add.setAllCaps(false);
        add.setTextSize(13);
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT, dp(c, 40));
        lp.endToStart = R.id.account_spinner;
        lp.topToTop = R.id.account_spinner;
        lp.bottomToBottom = R.id.account_spinner;
        lp.setMarginEnd(dp(c, 8));
        root.addView(add, lp);
    }
}
