package net.kdt.pojavlaunch.fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.api.CommonApi;
import net.kdt.pojavlaunch.modloaders.modpacks.models.Constants;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModDetail;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModItem;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchFilters;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchResult;
import net.kdt.pojavlaunch.utils.DownloadUtils;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Mod browser: a built-in web view for CurseForge, Modrinth and 9Minecraft, plus a mod list
 * that searches CurseForge and Modrinth. Mods land in the mods folder of the current profile.
 */
public class BrowserFragment extends Fragment {
    public static final String TAG = "BrowserFragment";

    // Sites in the shortcut row. The host decides the source label shown above the page.
    private static final String[] SITE_NAMES = {"CurseForge", "Modrinth", "9Minecraft"};
    private static final String[] SITE_HOSTS = {"curseforge.com", "modrinth.com", "9minecraft.net"};
    private static final String[] SITE_URLS = {
            "https://www.curseforge.com/minecraft/mc-mods",
            "https://modrinth.com/mods",
            "https://www.9minecraft.net/"};
    private static final int[] SITE_BUTTONS = {R.id.site_curseforge, R.id.site_modrinth, R.id.site_9minecraft};
    private static final int[] FILTER_BUTTONS = {R.id.filter_all, R.id.filter_modrinth, R.id.filter_curseforge};
    private static final int[] FILTER_SOURCES = {-1, Constants.SOURCE_MODRINTH, Constants.SOURCE_CURSEFORGE};

    private WebView mWeb;
    private View mWebPanel;
    private View mModsPanel;
    private EditText mUrlBar;
    private EditText mSearchBox;
    private TextView mSourceLabel;
    private TextView mEmptyText;
    private ProgressBar mProgress;
    private RecyclerView mList;
    private ModAdapter mAdapter;
    private final List<ModItem> mAllResults = new ArrayList<>();
    private int mSourceFilter = -1; // -1 = all, otherwise Constants.SOURCE_*
    private OnBackPressedCallback mBackCallback;

    public BrowserFragment() {
        super(R.layout.fragment_browser);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mWebPanel = view.findViewById(R.id.browser_web_panel);
        mModsPanel = view.findViewById(R.id.browser_mods_panel);
        mWeb = view.findViewById(R.id.browser_web);
        mUrlBar = view.findViewById(R.id.browser_url);
        mSearchBox = view.findViewById(R.id.browser_search);
        mSourceLabel = view.findViewById(R.id.browser_source);
        mEmptyText = view.findViewById(R.id.browser_empty);
        mProgress = view.findViewById(R.id.browser_progress);
        mList = view.findViewById(R.id.browser_mods_list);

        setupWebView();
        setupModsList();

        view.findViewById(R.id.browser_back).setOnClickListener(v -> goBackInPage());
        view.findViewById(R.id.browser_forward).setOnClickListener(v -> {
            if (mWeb.canGoForward()) mWeb.goForward();
        });
        view.findViewById(R.id.browser_go).setOnClickListener(v -> loadFromUrlBar());
        mUrlBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadFromUrlBar();
                return true;
            }
            return false;
        });

        for (int i = 0; i < SITE_BUTTONS.length; i++) {
            final int index = i;
            view.findViewById(SITE_BUTTONS[i]).setOnClickListener(v -> {
                showWebPanel();
                mWeb.loadUrl(SITE_URLS[index]);
            });
        }

        view.findViewById(R.id.browser_tab_web).setOnClickListener(v -> showWebPanel());
        view.findViewById(R.id.browser_tab_mods).setOnClickListener(v -> showModsPanel());

        view.findViewById(R.id.browser_search_button).setOnClickListener(v -> runSearch());
        mSearchBox.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch();
                return true;
            }
            return false;
        });

        for (int i = 0; i < FILTER_BUTTONS.length; i++) {
            final int source = FILTER_SOURCES[i];
            view.findViewById(FILTER_BUTTONS[i]).setOnClickListener(v -> {
                mSourceFilter = source;
                applyFilter();
            });
        }

        // System back goes to the previous page first, then leaves the screen
        mBackCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (mWeb != null && mWeb.canGoBack()) {
                    mWeb.goBack();
                } else {
                    setEnabled(false);
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), mBackCallback);

        showWebPanel();
        mWeb.loadUrl(SITE_URLS[1]);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = mWeb.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        mWeb.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                mUrlBar.setText(url);
                updateSource(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                mUrlBar.setText(url);
                updateSource(url);
            }
        });
        mWeb.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                mProgress.setProgress(newProgress);
                mProgress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });
        // Links to .jar files are downloaded into the mods folder instead of opening the browser
        mWeb.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) ->
                downloadFromWeb(url, contentDisposition, mimeType));
    }

    private void setupModsList() {
        mAdapter = new ModAdapter(this::downloadMod);
        mList.setLayoutManager(new LinearLayoutManager(requireContext()));
        mList.setAdapter(mAdapter);
    }

    private void showWebPanel() {
        switchPanel(mWebPanel, mModsPanel);
    }

    private void showModsPanel() {
        switchPanel(mModsPanel, mWebPanel);
    }

    /** Cross-fades from one panel to the other */
    private void switchPanel(View show, View hide) {
        hide.animate().cancel();
        hide.setVisibility(View.GONE);
        show.animate().cancel();
        show.setAlpha(0f);
        show.setVisibility(View.VISIBLE);
        show.animate().alpha(1f).setDuration(200).start();
    }

    private void loadFromUrlBar() {
        String text = mUrlBar.getText().toString().trim();
        if (text.isEmpty()) return;
        if (!text.contains("://")) text = "https://" + text;
        hideKeyboard();
        showWebPanel();
        mWeb.loadUrl(text);
    }

    private void goBackInPage() {
        if (mWeb.canGoBack()) mWeb.goBack();
    }

    private void updateSource(String url) {
        mSourceLabel.setText(getString(R.string.browser_source, siteNameFor(url)));
        mSourceLabel.setAlpha(0.2f);
        mSourceLabel.animate().alpha(1f).setDuration(250).start();
    }

    /** @return the site name for a URL (CurseForge, Modrinth, 9Minecraft), or the host name */
    static String siteNameFor(String url) {
        if (url != null) {
            for (int i = 0; i < SITE_HOSTS.length; i++) {
                if (url.contains(SITE_HOSTS[i])) return SITE_NAMES[i];
            }
        }
        String host = url == null ? null : Uri.parse(url).getHost();
        return host != null ? host : "Web";
    }

    private void runSearch() {
        hideKeyboard();
        Context context = getContext();
        if (context == null) return;
        String query = mSearchBox.getText().toString().trim();
        mEmptyText.setText(R.string.browser_searching);
        mEmptyText.setVisibility(View.VISIBLE);
        String apiKey = context.getString(R.string.curseforge_api_key);
        PojavApplication.sExecutorService.execute(() -> {
            List<ModItem> found = new ArrayList<>();
            boolean failed = false;
            try {
                SearchFilters filters = new SearchFilters();
                filters.isModpack = false;
                filters.name = query;
                SearchResult result = new CommonApi(apiKey).searchMod(filters);
                if (result != null && result.results != null) found.addAll(Arrays.asList(result.results));
            } catch (Exception e) {
                failed = true;
            }
            boolean searchFailed = failed;
            runOnUi(() -> {
                mAllResults.clear();
                mAllResults.addAll(found);
                applyFilter();
                if (searchFailed) {
                    mEmptyText.setText(R.string.browser_search_failed);
                    mEmptyText.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private void applyFilter() {
        List<ModItem> shown = new ArrayList<>();
        for (ModItem item : mAllResults) {
            if (mSourceFilter == -1 || item.apiSource == mSourceFilter) shown.add(item);
        }
        mAdapter.setItems(shown);
        mEmptyText.setText(R.string.browser_empty);
        mEmptyText.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void downloadMod(ModItem item) {
        Context context = getContext();
        if (context == null) return;
        String apiKey = context.getString(R.string.curseforge_api_key);
        Toast.makeText(context, getString(R.string.browser_download_started, item.title), Toast.LENGTH_SHORT).show();
        PojavApplication.sExecutorService.execute(() -> {
            try {
                ModDetail detail = new CommonApi(apiKey).getModDetails(item);
                if (detail == null || detail.versionUrls == null || detail.versionUrls.length == 0
                        || detail.versionUrls[0] == null) {
                    showToast(R.string.browser_no_file);
                    return;
                }
                String url = detail.versionUrls[0];
                String name = fileNameFromUrl(url);
                downloadFileSafely(url, modFile(name));
                showToast(R.string.browser_download_done, name, sourceName(item.apiSource));
            } catch (Exception e) {
                showToast(R.string.browser_download_failed, errorText(e));
            }
        });
    }

    private void downloadFromWeb(String url, String contentDisposition, String mimeType) {
        Context context = getContext();
        if (context == null) return;
        String name = URLUtil.guessFileName(url, contentDisposition, mimeType);
        if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) {
            Toast.makeText(context, R.string.browser_not_mod, Toast.LENGTH_LONG).show();
            return;
        }
        String source = siteNameFor(url);
        Toast.makeText(context, getString(R.string.browser_download_started, name), Toast.LENGTH_SHORT).show();
        PojavApplication.sExecutorService.execute(() -> {
            try {
                downloadFileSafely(url, modFile(name));
                showToast(R.string.browser_download_done, name, source);
            } catch (Exception e) {
                showToast(R.string.browser_download_failed, errorText(e));
            }
        });
    }

    /** The mods folder of the current profile, created if missing, with the file inside it */
    private static File modFile(String name) throws IOException {
        File dir = new File(Tools.getGameDirPath(LauncherProfiles.getCurrentProfile()), "mods");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("mods klasörü oluşturulamadı");
        return new File(dir, name);
    }

    /**
     * Downloads into a .part file first. The mod gets its final name only when the whole file
     * arrived and it is a zip (jar) archive, so a failed download never leaves a broken mod
     * behind, which would make the game crash on start.
     */
    static void downloadFileSafely(String url, File target) throws IOException {
        File part = new File(target.getParentFile(), target.getName() + ".part");
        try {
            DownloadUtils.downloadFile(url, part);
            if (!isZipArchive(part)) throw new IOException("Dosya bir mod (.jar) değil");
            if (target.exists() && !target.delete()) throw new IOException("Eski dosya silinemedi");
            if (!part.renameTo(target)) throw new IOException("Dosya taşınamadı");
        } finally {
            if (part.exists()) {
                //noinspection ResultOfMethodCallIgnored
                part.delete();
            }
        }
    }

    /** A jar is a zip archive, so it starts with the "PK\3\4" signature */
    private static boolean isZipArchive(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            byte[] magic = new byte[4];
            return in.read(magic) == 4 && magic[0] == 'P' && magic[1] == 'K'
                    && magic[2] == 3 && magic[3] == 4;
        }
    }

    static String fileNameFromUrl(String url) {
        String name = Uri.parse(url).getLastPathSegment();
        if (name == null || name.isEmpty()) name = "mod.jar";
        return name.contains(".") ? name : name + ".jar";
    }

    /** The exception message, or the exception name when there is no message */
    static String errorText(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    static String sourceName(int apiSource) {
        return apiSource == Constants.SOURCE_CURSEFORGE ? "CurseForge" : "Modrinth";
    }

    /** Shows a toast from any thread, with optional format arguments for the string */
    private void showToast(int resId, Object... args) {
        Context context = getContext();
        if (context == null) return;
        runOnUi(() -> Toast.makeText(context, context.getString(resId, args), Toast.LENGTH_LONG).show());
    }

    private void runOnUi(Runnable action) {
        android.app.Activity activity = getActivity();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (isAdded()) action.run();
        });
    }

    private void hideKeyboard() {
        Context context = getContext();
        View view = getView();
        if (context == null || view == null) return;
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mWeb != null) mWeb.onResume();
        if (mBackCallback != null) mBackCallback.setEnabled(true);
    }

    @Override
    public void onPause() {
        if (mWeb != null) mWeb.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (mWeb != null) {
            mWeb.stopLoading();
            ViewParent parent = mWeb.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(mWeb);
            mWeb.destroy();
            mWeb = null;
        }
        super.onDestroyView();
    }

    /** Mod rows. Each row slides and fades in, staggered by its position. */
    private static class ModAdapter extends RecyclerView.Adapter<ModAdapter.Holder> {
        interface Listener {
            void onDownload(ModItem item);
        }

        private final Listener mListener;
        private final List<ModItem> mItems = new ArrayList<>();
        private int mDataVersion; // changes with every new result list

        ModAdapter(Listener listener) {
            mListener = listener;
        }

        void setItems(List<ModItem> items) {
            mItems.clear();
            mItems.addAll(items);
            mDataVersion++;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_browser_mod, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            ModItem item = mItems.get(position);
            holder.title.setText(item.title);
            holder.description.setText(item.description);
            holder.source.setText(sourceName(item.apiSource));
            holder.download.setOnClickListener(v -> mListener.onDownload(item));

            // Only rows that are new in this data set animate; recycled rows stay still
            Object animatedFor = holder.itemView.getTag();
            if (animatedFor == null || (int) animatedFor != mDataVersion) {
                holder.itemView.setTag(mDataVersion);
                holder.itemView.animate().cancel();
                holder.itemView.setAlpha(0f);
                holder.itemView.setTranslationY(32f);
                holder.itemView.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(220)
                        .setStartDelay(Math.min(position, 8) * 40L)
                        .start();
            }
        }

        @Override
        public int getItemCount() {
            return mItems.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView title;
            final TextView description;
            final TextView source;
            final View download;

            Holder(@NonNull View view) {
                super(view);
                title = view.findViewById(R.id.mod_title);
                description = view.findViewById(R.id.mod_desc);
                source = view.findViewById(R.id.mod_source);
                download = view.findViewById(R.id.mod_download);
            }
        }
    }
}
