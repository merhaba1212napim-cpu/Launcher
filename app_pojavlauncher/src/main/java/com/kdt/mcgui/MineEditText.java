package com.kdt.mcgui;

import android.content.Context;
import android.util.AttributeSet;

import androidx.core.content.res.ResourcesCompat;

import net.kdt.pojavlaunch.R;

/** Text field with the same rounded surface as the secondary buttons, so it follows the active theme. */
public class MineEditText extends androidx.appcompat.widget.AppCompatEditText {
	public MineEditText(Context ctx) {
		super(ctx);
		init();
	}

	public MineEditText(Context ctx, AttributeSet attrs) {
		super(ctx, attrs);
		init();
	}

	public void init() {
		setBackground(ResourcesCompat.getDrawable(getResources(),
				R.drawable.modern_button_background, getContext().getTheme()));
		int padding = (int) (getResources().getDisplayMetrics().density * 12);
		setPadding(padding, padding, padding, padding);
	}
}
