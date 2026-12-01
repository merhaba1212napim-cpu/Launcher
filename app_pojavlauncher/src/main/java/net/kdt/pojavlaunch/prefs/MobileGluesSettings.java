package net.kdt.pojavlaunch.prefs;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.utils.DropInRenderers;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;

/**
 * Settings of the MobileGlues renderer. MobileGlues ships as libr_mobileglues.so, so it appears
 * in the renderer list as a drop-in renderer with the id custom_mobileglues. These options are
 * only shown while that renderer is selected, and are written to MobileGlues/config.json before
 * the library is loaded.
 */
public final class MobileGluesSettings {
    /** Renderer id of the MobileGlues drop-in library (libr_mobileglues.so) */
    public static final String RENDERER_ID = DropInRenderers.idFor("mobileglues");

    private MobileGluesSettings() {}

    public static boolean isSelected(String rendererId) {
        return RENDERER_ID.equals(rendererId);
    }

    /** Folder the MobileGlues library reads its config from (MG_DIR_PATH) */
    public static File dataDir() {
        return new File(Tools.DIR_DATA, "MobileGlues");
    }

    /** Writes config.json from the current preferences. Must run before the library is loaded. */
    public static void writeConfig() throws IOException {
        LinkedHashMap<String, Object> json = new LinkedHashMap<>();
        // enableANGLE: 0 = disable if possible, 1 = enable if possible, 2 = force disable, 3 = force enable
        json.put("enableANGLE", intPref("rs_mg_angle", 1));
        json.put("enableNoError", intPref("rs_mg_errorSetting", 0));
        json.put("enableExtComputeShader", boolPref("rs_mg_computeShaderext") ? 1 : 0);
        json.put("angleDepthClearFixMode", boolPref("rs_mg_angleDepthClearFixMode") ? 1 : 0);
        json.put("enableExtTimerQuery", boolPref("rs_mg_timerQueryExt") ? 1 : 0);
        json.put("enableExtDirectStateAccess", boolPref("rs_mg_dsaExt") ? 1 : 0);
        json.put("maxGlslCacheSize", intPref("rs_mg_glsl_cache", 128));

        File dir = dataDir();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Could not create " + dir.getAbsolutePath());
        }
        Tools.write(new File(dir, "config.json").getAbsolutePath(), Tools.GLOBAL_GSON.toJson(json));
    }

    private static boolean boolPref(String key) {
        return LauncherPreferences.DEFAULT_PREF.getBoolean(key, false);
    }

    private static int intPref(String key, int fallback) {
        try {
            String value = LauncherPreferences.DEFAULT_PREF.getString(key, String.valueOf(fallback));
            return Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
