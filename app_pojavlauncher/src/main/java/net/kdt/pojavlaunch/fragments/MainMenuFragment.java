package net.kdt.pojavlaunch.fragments;

import static net.kdt.pojavlaunch.Tools.openPath;
import static net.kdt.pojavlaunch.Tools.shareLog;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.UiAnim;
import com.kdt.mcgui.mcVersionSpinner;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;

/**
 * Main screen: Play in the center with the version card under it,
 * Worlds at the bottom left, utility icons and Exit at the bottom right.
 */
public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";
    private static final String GITHUB_URL = "https://github.com/merhaba1212napim-cpu/Launcher";

    private mcVersionSpinner mVersionSpinner;

    public MainMenuFragment(){
        super();
    }

    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, android.view.ViewGroup container, Bundle savedInstanceState) {
        // Old UI or new UI, picked from the legacyUi preference
        boolean classic = net.kdt.pojavlaunch.utils.ThemeManager.isClassic();
        View root = inflater.inflate(classic ? R.layout.fragment_launcher_classic : R.layout.fragment_launcher, container, false);
        if (classic) com.kdt.mcgui.ClassicControls.addMainScreen((androidx.constraintlayout.widget.ConstraintLayout) root);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mPlayButton = view.findViewById(R.id.play_button);
        // Primary action: light green, white text, larger than the rest
        if (!net.kdt.pojavlaunch.utils.ThemeManager.isClassic()) {
            // New UI primary action: light green, white text, larger than the rest
            mPlayButton.setBackgroundResource(R.drawable.modern_button_accent);
            mPlayButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_accent));
            mPlayButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        }
        View mLegacyButton = view.findViewById(R.id.legacy_ui_button);
        if (mLegacyButton != null) mLegacyButton.setOnClickListener(v -> toggleLegacyUi());
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);

        View mEditProfileButton = view.findViewById(R.id.edit_profile_button);
        View mWorldsButton = view.findViewById(R.id.worlds_button);
        View mExitButton = view.findViewById(R.id.exit_button);
        View mInstallJarButton = view.findViewById(R.id.install_jar_button);
        View mShareLogsButton = view.findViewById(R.id.share_logs_button);
        View mOpenDirectoryButton = view.findViewById(R.id.open_files_button);
        View mGithubButton = view.findViewById(R.id.github_button);

        if (mPlayButton != null) mPlayButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));
        if (mEditProfileButton != null) mEditProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));
        if (mWorldsButton != null) mWorldsButton.setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), WorldManagerFragment.class, WorldManagerFragment.TAG, null));
        if (mExitButton != null) mExitButton.setOnClickListener(v -> requireActivity().finish());

        if (mInstallJarButton != null) mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
        if (mInstallJarButton != null) mInstallJarButton.setOnLongClickListener(v -> {
            runInstallerWithConfirmation(true);
            return true;
        });
        if (mShareLogsButton != null) mShareLogsButton.setOnClickListener(v -> shareLog(requireContext()));
        if (mOpenDirectoryButton != null) mOpenDirectoryButton.setOnClickListener(v -> {
            Tools.switchDemo(Tools.isDemoProfile(v.getContext())); // avoid switching accounts being able to access
            if(Tools.isDemoProfile(v.getContext())){
                Toast.makeText(v.getContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
                return;
            }
            openPath(v.getContext(), getCurrentProfileDirectory(), false);
        });
        if (mGithubButton != null) {
            if (mGithubButton != null) mGithubButton.setOnClickListener(v ->
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL))));
        }

        // Entrance: Play pops in first, then the version card, Worlds and the utility row slide in
        UiAnim.popIn(mPlayButton, 0);
        View versionCard = view.findViewById(R.id.version_card);
        View bottomRightBar = view.findViewById(R.id.bottom_right_bar);
        if (versionCard != null) UiAnim.slideUpIn(versionCard, 120);
        if (mWorldsButton != null) UiAnim.slideUpIn(mWorldsButton, 220);
        if (bottomRightBar != null) UiAnim.slideUpIn(bottomRightBar, 280);

        // Press feedback on every button
        for (View v : new View[]{mPlayButton, mEditProfileButton, mWorldsButton, mExitButton,
                mInstallJarButton, mShareLogsButton, mOpenDirectoryButton, mGithubButton}) {
            if (v != null) UiAnim.pressable(v);
        }
    }

    /** Switches between the old and the new UI, then rebuilds the activity so the change shows. */
    private void toggleLegacyUi() {
        boolean next = !net.kdt.pojavlaunch.utils.ThemeManager.isClassic();
        LauncherPreferences.DEFAULT_PREF.edit().putBoolean(net.kdt.pojavlaunch.utils.ThemeManager.PREF_LEGACY, next).apply();
        LauncherPreferences.loadPreferences(requireContext());
        requireActivity().recreate();
    }

    private File getCurrentProfileDirectory() {
        String currentProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        if(!Tools.isValidString(currentProfile)) return new File(Tools.DIR_GAME_NEW);
        LauncherProfiles.load();
        MinecraftProfile profileObject = LauncherProfiles.mainProfileJson.profiles.get(currentProfile);
        if(profileObject == null) return new File(Tools.DIR_GAME_NEW);
        return Tools.getGameDirPath(profileObject);
    }

    @Override
    public void onResume() {
        super.onResume();
        mVersionSpinner.reloadProfiles();
    }

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        // avoid using custom installers to install a version
        if(Tools.isDemoProfile(requireContext())){
            Toast.makeText(requireContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
            return;
        }

        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }
}
