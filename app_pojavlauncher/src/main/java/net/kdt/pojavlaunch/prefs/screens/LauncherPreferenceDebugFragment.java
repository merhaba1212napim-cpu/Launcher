package net.kdt.pojavlaunch.prefs.screens;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import net.kdt.pojavlaunch.BuildConfig;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.multirt.MultiRTUtils;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.utils.GLInfoUtils;

import java.io.File;

/** Read-only device, renderer and log information, for bug reports. */
public class LauncherPreferenceDebugFragment extends LauncherPreferenceFragment {
    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_debug);
        Context context = getContext();
        if (context == null) return;

        requirePreference("debug_launcher").setSummary("Enhanced Launcher " + BuildConfig.VERSION_NAME);
        requirePreference("debug_device").setSummary(Build.MANUFACTURER + " " + Build.MODEL);
        requirePreference("debug_android").setSummary("Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")");
        requirePreference("debug_abi").setSummary(Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "unknown");
        requirePreference("debug_renderer").setSummary(LauncherPreferences.PREF_RENDERER);

        GLInfoUtils.GLInfo gl = GLInfoUtils.getGlInfo();
        requirePreference("debug_gpu").setSummary(gl == null ? "unknown"
                : gl.vendor + " / " + gl.renderer + " (OpenGL ES " + gl.glesMajorVersion + ")");

        StringBuilder runtimes = new StringBuilder();
        for (net.kdt.pojavlaunch.multirt.Runtime runtime : MultiRTUtils.getRuntimes()) {
            if (runtimes.length() > 0) runtimes.append(", ");
            runtimes.append(runtime.name);
        }
        requirePreference("debug_runtimes").setSummary(runtimes.length() == 0 ? "-" : runtimes.toString());

        File log = new File(Tools.DIR_GAME_HOME, "latestlog.txt");
        requirePreference("debug_log").setSummary(log.exists()
                ? (log.length() / 1024) + " KB, " + log.getAbsolutePath()
                : getString(R.string.feature_debug_log_missing));

        requirePreference("debug_share_log").setOnPreferenceClickListener(preference -> {
            Tools.shareLog(context);
            return true;
        });
    }
}
