package net.kdt.pojavlaunch.utils;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Small on-screen counter with the memory this app process uses (its proportional set size).
 * The game's JVM runs inside this process, so the number includes the game's memory.
 * It ignores touches, so it never gets in the way of the controls.
 */
public class MemoryOverlay {
    private static final long UPDATE_INTERVAL_MS = 1000;

    private final TextView mView;
    private final ActivityManager mActivityManager;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean mRunning = false;

    private final Runnable mTick = new Runnable() {
        @Override
        public void run() {
            if (!mRunning) return;
            update();
            if (mRunning) mHandler.postDelayed(this, UPDATE_INTERVAL_MS);
        }
    };

    public MemoryOverlay(Activity activity) {
        mActivityManager = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        mView = new TextView(activity);
        mView.setTextColor(Color.WHITE);
        mView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        mView.setShadowLayer(2f, 1f, 1f, Color.BLACK);
        mView.setBackgroundColor(0x66000000);
        mView.setClickable(false);
        mView.setFocusable(false);
        int horizontal = dp(activity, 6);
        int vertical = dp(activity, 2);
        mView.setPadding(horizontal, vertical, horizontal, vertical);
        mView.setText("-- MB");

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        ViewGroup content = activity.findViewById(android.R.id.content);
        content.addView(mView, params);
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }

    public void start() {
        if (mRunning) return;
        mRunning = true;
        mHandler.post(mTick);
    }

    public void stop() {
        mRunning = false;
        mHandler.removeCallbacks(mTick);
    }

    /** Stops updating and takes the view off the screen. */
    public void remove() {
        stop();
        View parent = (View) mView.getParent();
        if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(mView);
    }

    private void update() {
        if (mActivityManager == null) {
            mView.setText("RAM n/a");
            stop();
            return;
        }
        Debug.MemoryInfo[] infos = mActivityManager.getProcessMemoryInfo(
                new int[]{android.os.Process.myPid()});
        if (infos == null || infos.length == 0) return;
        int pssMb = infos[0].getTotalPss() / 1024; // getTotalPss() is in kilobytes
        mView.setText(String.format(Locale.US, "RAM %d MB", pssMb));
    }
}
