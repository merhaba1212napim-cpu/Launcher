package net.kdt.pojavlaunch.prefs.screens;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.fragments.WorldManagerFragment;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.utils.GLInfoUtils;
import net.kdt.pojavlaunch.utils.SettingsBackup;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * "Genel ayarlar": interface, app, downloads and advanced options.
 * Replaces the old miscellaneous screen, and takes over its worlds and notification rows.
 */
public class LauncherPreferenceGeneralFragment extends LauncherPreferenceFragment {
    private static final int REQUEST_EXPORT = 4101;
    private static final int REQUEST_IMPORT = 4102;

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_general);

        requirePreference("worlds_screen").setOnPreferenceClickListener(preference -> {
            Tools.swapFragment(requireActivity(), WorldManagerFragment.class, WorldManagerFragment.TAG, null);
            return true;
        });
        setupNotificationRequestPreference();

        Preference driverPreference = requirePreference("zinkPreferSystemDriver");
        PackageManager packageManager = driverPreference.getContext().getPackageManager();
        boolean supportsTurnip = Tools.checkVulkanSupport(packageManager) && GLInfoUtils.getGlInfo().isAdreno();
        driverPreference.setVisible(supportsTurnip);

        requirePreference("backup_restore").setOnPreferenceClickListener(preference -> {
            showBackupChoice();
            return true;
        });
    }

    private void showBackupChoice() {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.feature_backup_title)
                .setMessage(R.string.feature_backup_message)
                .setPositiveButton(R.string.feature_backup_export, (dialog, which) -> startExport())
                .setNegativeButton(R.string.feature_backup_import, (dialog, which) -> startImport())
                .setNeutralButton(android.R.string.cancel, null)
                .show();
    }

    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, "enhanced-launcher-settings.json");
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*");
        startActivityForResult(intent, REQUEST_IMPORT);
    }

    @Override
    @SuppressWarnings("deprecation") // the fragment result API works on every supported Android version
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Context context = getContext();
        if (context == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == REQUEST_EXPORT) {
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IOException("No output stream");
                    SettingsBackup.export(LauncherPreferences.DEFAULT_PREF, out);
                }
                Toast.makeText(context, R.string.feature_backup_done, Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_IMPORT) {
                int count;
                try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                    if (in == null) throw new IOException("No input stream");
                    count = SettingsBackup.importInto(LauncherPreferences.DEFAULT_PREF, in);
                }
                LauncherPreferences.loadPreferences(context);
                Toast.makeText(context, getString(R.string.feature_restore_done, count), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.w("SettingsBackup", "Backup or restore failed", e);
            Toast.makeText(context, R.string.feature_backup_failed, Toast.LENGTH_LONG).show();
        }
    }
}
