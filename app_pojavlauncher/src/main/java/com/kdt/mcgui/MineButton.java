package com.kdt.mcgui;

import androidx.core.content.ContextCompat;

import android.content.*;
import android.graphics.*;
import android.util.*;

import androidx.core.content.res.ResourcesCompat;

import net.kdt.pojavlaunch.R;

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
		boolean legacy = UiTheme.isLegacy(getContext());
		setBackground(ResourcesCompat.getDrawable(getResources(),
				legacy ? R.drawable.mine_button_background : R.drawable.modern_button_background, null));
		if (!legacy) setTextColor(ContextCompat.getColor(getContext(), R.color.primary_text));
		setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimensionPixelSize(R.dimen._13ssp));
		setOnTouchListener(PressAnimation.INSTANCE);
	}

}
