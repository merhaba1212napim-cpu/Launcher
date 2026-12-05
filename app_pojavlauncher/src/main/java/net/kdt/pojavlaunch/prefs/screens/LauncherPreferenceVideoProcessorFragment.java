package net.kdt.pojavlaunch.prefs.screens;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceManager;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.CustomSeekBarPreference;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.prefs.MobileGluesSettings;
import net.kdt.pojavlaunch.contracts.OpenDocumentWithExtension;
import net.kdt.pojavlaunch.utils.CustomRenderers;
import net.kdt.pojavlaunch.utils.DropInRenderers;
import net.kdt.pojavlaunch.utils.RendererDiagnostics;

import java.io.IOException;
import java.util.List;

/**
 * "Video processor" sub-screen: which renderer to use, and how much the image is scaled.
 * The scaling presets only write the existing resolutionRatio value, so the game's render
 * scale behaves exactly as it does when the slider is moved by hand.
 */
public class LauncherPreferenceVideoProcessorFragment extends LauncherPreferenceFragment {
    private static final String[] PRESET_PERCENTS = {"50", "67", "80", "100"};

    private final ActivityResultLauncher<Object> mPickRenderer = registerForActivityResult(
            new OpenDocumentWithExtension("so"), this::onRendererFilePicked);

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_video_processor);

        int resolution = (int) (LauncherPreferences.PREF_SCALE_FACTOR * 100);
        if (resolution < 25) resolution = 100; // #724 bug fix, kept from the original screen

        CustomSeekBarPreference resolutionSeekbar = requirePreference("resolutionRatio",
                CustomSeekBarPreference.class);
        resolutionSeekbar.setSuffix(" %");
        resolutionSeekbar.setValue(resolution);

        ListPreference presetPreference = requirePreference("upscalePreset", ListPreference.class);
        presetPreference.setValue(closestPreset(resolution));
        presetPreference.setOnPreferenceChangeListener((preference, newValue) -> {
            Context context = getContext();
            if (context == null) return false;
            int percent = Integer.parseInt((String) newValue);
            PreferenceManager.getDefaultSharedPreferences(context).edit()
                    .putInt("resolutionRatio", percent).apply();
            resolutionSeekbar.setValue(percent);
            return true;
        });

        ListPreference rendererListPreference = requirePreference("renderer", ListPreference.class);
        Tools.RenderersList renderersList = Tools.getCompatibleRenderers(getContext());
        rendererListPreference.setEntries(renderersList.rendererDisplayNames);
        rendererListPreference.setEntryValues(renderersList.rendererIds.toArray(new String[0]));

        if (getContext() != null) {
            requirePreference("rendererDiagnostics").setSummary(RendererDiagnostics.build(getContext()));
        }

        // Renderer-specific settings: only the group of the selected renderer is shown
        rendererListPreference.setOnPreferenceChangeListener((preference, newValue) -> {
            updateRendererGroups((String) newValue);
            return true;
        });
        updateRendererGroups(LauncherPreferences.PREF_RENDERER);

        requirePreference("customRendererAdd").setOnPreferenceClickListener(preference -> {
            Context context = getContext();
            if (context == null) return true;
            Toast.makeText(context, R.string.feature_custom_renderer_warning, Toast.LENGTH_LONG).show();
            mPickRenderer.launch("so");
            return true;
        });
        requirePreference("customRendererManage").setOnPreferenceClickListener(preference -> {
            showManageDialog();
            return true;
        });

        requirePreference("shaderCacheClear").setOnPreferenceClickListener(preference -> {
            Context context = getContext();
            if (context == null) return true;
            deleteRecursively(Tools.DIR_SHADER_CACHE);
            Tools.DIR_SHADER_CACHE.mkdirs();
            Toast.makeText(context, R.string.feature_shader_cache_cleared, Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void onRendererFilePicked(Uri uri) {
        Context context = getContext();
        if (uri == null || context == null) return;
        // Copying and checking can take a moment, so it runs off the UI thread
        new Thread(() -> {
            String result;
            try {
                String name = CustomRenderers.importFrom(context, uri);
                result = context.getString(R.string.feature_custom_renderer_added, name);
            } catch (IOException e) {
                result = e.getMessage() != null ? e.getMessage() : "Renderer eklenemedi";
            }
            String message = result;
            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                // The renderer list is cached and read on the UI thread, so reset it here
                Tools.resetRendererCache();
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                if (isAdded()) refreshRendererList();
            });
        }).start();
    }

    private void refreshRendererList() {
        Context context = getContext();
        if (context == null) return;
        Tools.RenderersList list = Tools.getCompatibleRenderers(context);
        ListPreference renderer = requirePreference("renderer", ListPreference.class);
        renderer.setEntries(list.rendererDisplayNames);
        renderer.setEntryValues(list.rendererIds.toArray(new String[0]));
    }

    private void showManageDialog() {
        Context context = getContext();
        if (context == null) return;
        List<String> names = CustomRenderers.installedNames();
        if (names.isEmpty()) {
            Toast.makeText(context, R.string.feature_custom_renderer_none, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.feature_custom_renderer_manage_title)
                .setItems(names.toArray(new String[0]), (dialog, which) -> confirmRemove(names.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmRemove(String name) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.feature_custom_renderer_delete_title)
                .setMessage(context.getString(R.string.feature_custom_renderer_delete_msg, name))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    CustomRenderers.remove(name);
                    Tools.resetRendererCache();
                    ListPreference renderer = requirePreference("renderer", ListPreference.class);
                    // If the removed renderer was selected, fall back to the default gl4es renderer
                    if (DropInRenderers.idFor(name).equals(renderer.getValue())) {
                        renderer.setValue("opengles2");
                        updateRendererGroups("opengles2");
                    }
                    refreshRendererList();
                    Toast.makeText(context, context.getString(R.string.feature_custom_renderer_removed, name),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void updateRendererGroups(String rendererId) {
        boolean gl4es = "opengles2".equals(rendererId);
        boolean zink = "vulkan_zink".equals(rendererId);
        boolean mobileGlues = MobileGluesSettings.isSelected(rendererId);
        requirePreference("rsGl4esCategory").setVisible(gl4es);
        requirePreference("rsZinkCategory").setVisible(zink);
        requirePreference("rsMobileGluesCategory").setVisible(mobileGlues);
        requirePreference("rsNoneCategory").setVisible(!gl4es && !zink && !mobileGlues);
    }

    private static void deleteRecursively(java.io.File file) {
        if (file == null || !file.exists()) return;
        java.io.File[] children = file.listFiles();
        if (children != null) for (java.io.File child : children) deleteRecursively(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    /** The preset whose percentage is nearest to the given render resolution. On a tie the lower, faster one wins. */
    static String closestPreset(int percent) {
        String best = PRESET_PERCENTS[PRESET_PERCENTS.length - 1];
        int bestDistance = Integer.MAX_VALUE;
        for (String candidate : PRESET_PERCENTS) {
            int distance = Math.abs(Integer.parseInt(candidate) - percent);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }
}
