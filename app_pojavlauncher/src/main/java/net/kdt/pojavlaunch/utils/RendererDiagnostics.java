package net.kdt.pojavlaunch.utils;

import android.content.Context;
import android.content.res.Resources;

import net.kdt.pojavlaunch.Architecture;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Explains which renderers this device and build can use, and why the others are not offered.
 * The checks mirror Tools.getCompatibleRenderers, which decides what is actually listed.
 */
public final class RendererDiagnostics {
    private RendererDiagnostics() {}

    public static String build(Context context) {
        Resources resources = context.getResources();
        String[] ids = resources.getStringArray(R.array.renderer_values);
        String[] names = resources.getStringArray(R.array.renderer);
        boolean hasVulkan = Tools.checkVulkanSupport(context.getPackageManager());
        boolean hasZink = !(Architecture.is32BitsDevice() && Architecture.isx86Device());
        boolean hasGles3 = JREUtils.getDetectedVersion() >= 3;
        String nativeDir = Tools.NATIVE_LIB_DIR;
        boolean hasLtw = new File(nativeDir, "libltw.so").exists();
        boolean hasCustomLtw = new File(nativeDir, "libltw_custom.so").exists();
        boolean hasNg = new File(nativeDir, "libr_ng_gl4es.so").exists();

        List<String> usable = new ArrayList<>();
        List<String> unusable = new ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            String name = i < names.length ? names[i] : id;
            String reason = null;
            if (id.contains("vulkan") && !hasVulkan) reason = resources.getString(R.string.feature_reason_vulkan);
            else if (id.contains("zink") && !hasZink) reason = resources.getString(R.string.feature_reason_zink);
            else if (id.contains("ltw") && !hasGles3) reason = resources.getString(R.string.feature_reason_gles3);
            else if (id.equals("opengles3_ltw") && !hasLtw) reason = resources.getString(R.string.feature_reason_ltw);
            else if (id.equals("opengles3_ltw_custom") && !hasCustomLtw) reason = resources.getString(R.string.feature_reason_ltw_custom);
            else if (id.equals("opengles2_ng") && !hasNg) reason = resources.getString(R.string.feature_reason_ng);

            if (reason == null) usable.add(name);
            else unusable.add(name + " (" + reason + ")");
        }

        // Renderers dropped in as libr_<name>.so (see DropInRenderers)
        if (hasGles3 && nativeDir != null) {
            String custom = resources.getString(R.string.feature_custom_suffix);
            for (String name : DropInRenderers.namesFrom(new File(nativeDir).list())) {
                usable.add(name + " " + custom);
            }
        }

        String none = resources.getString(R.string.feature_diag_none);
        return resources.getString(R.string.feature_diag_usable, join(usable, none)) + "\n"
                + resources.getString(R.string.feature_diag_unusable, join(unusable, none));
    }

    private static String join(List<String> items, String emptyText) {
        if (items.isEmpty()) return emptyText;
        StringBuilder builder = new StringBuilder();
        for (String item : items) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(item);
        }
        return builder.toString();
    }
}
