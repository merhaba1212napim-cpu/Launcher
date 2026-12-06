package net.kdt.pojavlaunch.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.contracts.OpenDocumentWithExtension;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.worlds.WorldInfo;
import net.kdt.pojavlaunch.worlds.WorldManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Worlds of the current profile: list, backup, restore, create, rename, copy, delete, and
 * game mode / difficulty changes. level.dat is backed up before every change.
 */
public class WorldManagerFragment extends Fragment {
    public static final String TAG = "WorldManagerFragment";

    private RecyclerView mList;
    private TextView mEmpty;
    private WorldAdapter mAdapter;
    private File mSaves;
    private final ActivityResultLauncher<Object> mPickBackup = registerForActivityResult(
            new OpenDocumentWithExtension("zip"), this::onBackupPicked);

    public WorldManagerFragment() {
        super(R.layout.fragment_worlds);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mSaves = WorldManager.savesDir(Tools.getGameDirPath(LauncherProfiles.getCurrentProfile()));
        mList = view.findViewById(R.id.worlds_list);
        mEmpty = view.findViewById(R.id.worlds_empty);
        mAdapter = new WorldAdapter(this::showActions);
        mList.setLayoutManager(new LinearLayoutManager(requireContext()));
        mList.setAdapter(mAdapter);

        view.findViewById(R.id.worlds_new).setOnClickListener(v -> askNewWorld());
        view.findViewById(R.id.worlds_restore).setOnClickListener(v -> mPickBackup.launch("zip"));
        refresh();
    }

    private void refresh() {
        PojavApplication.sExecutorService.execute(() -> {
            List<WorldInfo> worlds = WorldManager.list(mSaves);
            runOnUi(() -> {
                mAdapter.setItems(worlds);
                mEmpty.setText(R.string.worlds_empty);
                mEmpty.setVisibility(worlds.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    // ---- actions on one world ----

    private void showActions(WorldInfo world) {
        Context context = getContext();
        if (context == null) return;
        String[] items = {
                getString(R.string.world_action_backup),
                getString(R.string.world_action_rename),
                getString(R.string.world_action_copy),
                getString(R.string.world_action_seed),
                getString(R.string.world_action_edit),
                getString(R.string.world_action_delete)};
        new AlertDialog.Builder(context)
                .setTitle(world.levelName)
                .setItems(items, (dialog, which) -> {
                    switch (which) {
                        case 0: backup(world); break;
                        case 1: askText(R.string.world_action_rename, world.levelName, name -> rename(world, name)); break;
                        case 2: copy(world); break;
                        case 3: showSeed(world); break;
                        case 4: askGameMode(world); break;
                        case 5: confirmDelete(world); break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void backup(WorldInfo world) {
        runInBackground(() -> {
            File zip = WorldManager.backup(world);
            showToast(R.string.world_backup_done, zip.getName());
        });
    }

    private void rename(WorldInfo world, String name) {
        runInBackground(() -> {
            WorldManager.rename(world, name);
            refresh();
        });
    }

    private void copy(WorldInfo world) {
        runInBackground(() -> {
            WorldManager.copy(world, world.levelName + " copy");
            refresh();
        });
    }

    private void showSeed(WorldInfo world) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_action_seed)
                .setMessage(String.valueOf(world.seed))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void askGameMode(WorldInfo world) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_pick_mode)
                .setSingleChoiceItems(R.array.world_game_modes, Math.max(0, Math.min(3, world.gameType)), null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int mode = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
                    askDifficulty(world, Math.max(0, mode));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void askDifficulty(WorldInfo world, int gameMode) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_pick_difficulty)
                .setSingleChoiceItems(R.array.world_difficulties, Math.max(0, Math.min(3, world.difficulty)), null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int difficulty = Math.max(0, ((AlertDialog) dialog).getListView().getCheckedItemPosition());
                    runInBackground(() -> {
                        Map<String, Object> edits = new LinkedHashMap<>();
                        edits.put("GameType", gameMode);
                        edits.put("Difficulty", (byte) difficulty);
                        WorldManager.updateLevelDat(world, edits);
                        showToast(R.string.world_edit_done, world.levelName);
                        refresh();
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmDelete(WorldInfo world) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_delete_title)
                .setMessage(getString(R.string.world_delete_msg, world.levelName))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> runInBackground(() -> {
                    WorldManager.delete(world);
                    refresh();
                }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // ---- creating and restoring ----

    private void askNewWorld() {
        Context context = getContext();
        if (context == null) return;
        List<String> versions = installedVersions();
        int padding = (int) (16 * getResources().getDisplayMetrics().density);

        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(padding, padding / 2, padding, padding / 2);

        EditText name = new EditText(context);
        name.setHint(R.string.world_name_hint);
        name.setText(R.string.world_default_name);
        EditText seed = new EditText(context);
        seed.setHint(R.string.world_seed_hint);
        seed.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);

        String current = LauncherProfiles.getCurrentProfile().lastVersionId;
        Spinner version = spinner(context, versions.isEmpty()
                ? new String[]{getString(R.string.world_no_version)} : versions.toArray(new String[0]),
                Math.max(0, versions.indexOf(current)));
        Spinner mode = spinner(context, getResources().getStringArray(R.array.world_game_modes), 0);
        Spinner difficulty = spinner(context, getResources().getStringArray(R.array.world_difficulties), 2);

        form.addView(name);
        form.addView(seed);
        form.addView(label(context, R.string.world_pick_version));
        form.addView(version);
        form.addView(label(context, R.string.world_pick_mode));
        form.addView(mode);
        form.addView(label(context, R.string.world_pick_difficulty));
        form.addView(difficulty);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(form);

        new AlertDialog.Builder(context)
                .setTitle(R.string.world_new)
                .setView(scroll)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    if (versions.isEmpty()) {
                        showToast(R.string.world_no_version);
                        return;
                    }
                    String worldName = name.getText().toString();
                    Long worldSeed = parseSeed(seed.getText().toString().trim());
                    String chosenVersion = versions.get(Math.max(0, version.getSelectedItemPosition()));
                    int gameMode = Math.max(0, mode.getSelectedItemPosition());
                    int chosenDifficulty = Math.max(0, difficulty.getSelectedItemPosition());
                    runInBackground(() -> {
                        WorldManager.create(mSaves, worldName, worldSeed, gameMode, chosenDifficulty, chosenVersion);
                        showToast(R.string.world_created, worldName);
                        refresh();
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private Spinner spinner(Context context, String[] items, int selected) {
        Spinner spinner = new Spinner(context);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(Math.max(0, Math.min(selected, items.length - 1)));
        return spinner;
    }

    private TextView label(Context context, int textRes) {
        TextView view = new TextView(context);
        view.setText(textRes);
        view.setTextSize(13);
        view.setPadding(0, (int) (12 * getResources().getDisplayMetrics().density), 0, 0);
        return view;
    }

    /** Lets the user pick one of the installed versions. The selected profile's version is preselected. */
    private void askCreateVersion(String worldName, Long worldSeed) {
        Context context = getContext();
        if (context == null) return;
        List<String> versions = installedVersions();
        if (versions.isEmpty()) {
            showToast(R.string.world_no_version);
            return;
        }
        String current = LauncherProfiles.getCurrentProfile().lastVersionId;
        int checked = Math.max(0, versions.indexOf(current));
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_pick_version)
                .setSingleChoiceItems(versions.toArray(new String[0]), checked, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int pos = Math.max(0, ((AlertDialog) dialog).getListView().getCheckedItemPosition());
                    askCreateMode(worldName, worldSeed, versions.get(pos));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Version folders in .minecraft/versions that contain their own json file */
    private static List<String> installedVersions() {
        List<String> versions = new ArrayList<>();
        File[] dirs = new File(Tools.DIR_HOME_VERSION).listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                if (dir.isDirectory() && new File(dir, dir.getName() + ".json").isFile()) versions.add(dir.getName());
            }
        }
        Collections.sort(versions);
        return versions;
    }

    private void askCreateMode(String worldName, Long worldSeed, String version) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_pick_mode)
                .setSingleChoiceItems(R.array.world_game_modes, 0, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int mode = Math.max(0, ((AlertDialog) dialog).getListView().getCheckedItemPosition());
                    askCreateDifficulty(worldName, worldSeed, version, mode);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void askCreateDifficulty(String worldName, Long worldSeed, String version, int gameMode) {
        Context context = getContext();
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(R.string.world_pick_difficulty)
                .setSingleChoiceItems(R.array.world_difficulties, 2, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int difficulty = Math.max(0, ((AlertDialog) dialog).getListView().getCheckedItemPosition());
                    runInBackground(() -> {
                        WorldManager.create(mSaves, worldName, worldSeed, gameMode, difficulty, version);
                        showToast(R.string.world_created, worldName);
                        refresh();
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Empty means a random seed (null). Numbers are used as they are, other text is hashed like the game does. */
    private static Long parseSeed(String text) {
        if (text.isEmpty()) return null;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return (long) text.hashCode();
        }
    }

    private void onBackupPicked(Uri uri) {
        Context context = getContext();
        if (uri == null || context == null) return;
        runInBackground(() -> {
            File temp = new File(context.getCacheDir(), "restore-world.zip");
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(temp)) {
                if (in == null) throw new IOException("Dosya açılamadı");
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            }
            try {
                WorldInfo restored = WorldManager.restore(temp, mSaves, "Restored world");
                showToast(R.string.world_restored, restored.levelName);
            } finally {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
            refresh();
        });
    }

    // ---- helpers ----

    private interface TextCallback {
        void onText(String text);
    }

    /** Called when a world row is tapped. Declared here, not inside the adapter, because an
     *  inner class cannot declare a nested interface in Java 8. */
    private interface Listener {
        void onClick(WorldInfo world);
    }

    private void askText(int titleRes, String initial, TextCallback callback) {
        Context context = getContext();
        if (context == null) return;
        EditText input = new EditText(context);
        input.setText(initial);
        new AlertDialog.Builder(context)
                .setTitle(titleRes)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> callback.onText(input.getText().toString()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Runs a file operation off the UI thread and reports failures as a toast */
    private interface Operation {
        void run() throws IOException;
    }

    private void runInBackground(Operation operation) {
        PojavApplication.sExecutorService.execute(() -> {
            try {
                operation.run();
            } catch (IOException | RuntimeException e) {
                showToast(R.string.world_error, e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            }
        });
    }

    private void showToast(int resId, Object... args) {
        Context context = getContext();
        if (context == null) return;
        runOnUi(() -> Toast.makeText(context, context.getString(resId, args), Toast.LENGTH_SHORT).show());
    }

    private void runOnUi(Runnable action) {
        android.app.Activity activity = getActivity();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (isAdded()) action.run();
        });
    }

    /** One row per world: name, game mode, difficulty, last played, seed */
    private class WorldAdapter extends RecyclerView.Adapter<WorldAdapter.Holder> {
        private final Listener mListener;
        private final List<WorldInfo> mItems = new ArrayList<>();

        WorldAdapter(Listener listener) {
            mListener = listener;
        }

        void setItems(List<WorldInfo> items) {
            mItems.clear();
            mItems.addAll(items);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_world, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            WorldInfo world = mItems.get(position);
            holder.name.setText(world.levelName);
            if (!world.readable) {
                holder.info.setText(R.string.world_unreadable);
            } else {
                String played = world.lastPlayed > 0
                        ? DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(world.lastPlayed))
                        : getString(R.string.world_never_played);
                holder.info.setText(getString(R.string.world_info,
                        getResources().getStringArray(R.array.world_game_modes)[Math.max(0, Math.min(3, world.gameType))],
                        getResources().getStringArray(R.array.world_difficulties)[Math.max(0, Math.min(3, world.difficulty))],
                        played, String.valueOf(world.seed)));
            }
            holder.itemView.setAlpha(0f);
            holder.itemView.setTranslationY(24f);
            holder.itemView.animate().alpha(1f).translationY(0f).setDuration(200)
                    .setStartDelay(Math.min(position, 8) * 35L).start();
            holder.itemView.setOnClickListener(v -> mListener.onClick(world));
        }

        @Override
        public int getItemCount() {
            return mItems.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView name;
            final TextView info;

            Holder(@NonNull View view) {
                super(view);
                name = view.findViewById(R.id.world_name);
                info = view.findViewById(R.id.world_info);
            }
        }
    }
}
