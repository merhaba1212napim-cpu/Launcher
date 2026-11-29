package net.kdt.pojavlaunch.utils;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Exports and imports the launcher's settings as one JSON file.
 *
 * Keys that could hold credentials (tokens, passwords, email addresses) are never written, and
 * they are ignored on import too, so a backup file cannot bring them back in.
 */
public final class SettingsBackup {
    static final String FORMAT_NAME = "enhanced-launcher-settings";
    static final int FORMAT_VERSION = 1;

    private static final Pattern SENSITIVE_KEY = Pattern.compile(
            "(?i).*(token|passw|mail|secret|credential|session|cookie|auth).*");

    private SettingsBackup() {}

    /** @return true if a preference with this key must never be written to a backup */
    public static boolean isSensitive(String key) {
        return key == null || SENSITIVE_KEY.matcher(key).matches();
    }

    /** Writes every non-sensitive preference as JSON. */
    public static void export(SharedPreferences prefs, OutputStream out) throws IOException, JSONException {
        JSONObject entries = new JSONObject();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (isSensitive(key) || value == null) continue;

            JSONObject item = new JSONObject();
            if (value instanceof Boolean) {
                item.put("t", "b").put("v", value);
            } else if (value instanceof Integer) {
                item.put("t", "i").put("v", value);
            } else if (value instanceof Long) {
                item.put("t", "l").put("v", value);
            } else if (value instanceof Float) {
                item.put("t", "f").put("v", value);
            } else if (value instanceof String) {
                item.put("t", "s").put("v", value);
            } else if (value instanceof Set) {
                JSONArray array = new JSONArray();
                for (Object element : (Set<?>) value) array.put(String.valueOf(element));
                item.put("t", "set").put("v", array);
            } else {
                continue;
            }
            entries.put(key, item);
        }

        JSONObject root = new JSONObject();
        root.put("format", FORMAT_NAME);
        root.put("version", FORMAT_VERSION);
        root.put("settings", entries);
        out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    /** Applies a backup read from the stream. @return how many settings were applied */
    public static int importInto(SharedPreferences prefs, InputStream in) throws IOException, JSONException {
        JSONObject root = new JSONObject(readAll(in));
        if (!FORMAT_NAME.equals(root.optString("format"))) {
            throw new JSONException("Not a settings backup");
        }
        JSONObject entries = root.getJSONObject("settings");

        SharedPreferences.Editor editor = prefs.edit();
        int count = 0;
        Iterator<String> keys = entries.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (isSensitive(key)) continue;

            JSONObject item = entries.getJSONObject(key);
            switch (item.optString("t")) {
                case "b": editor.putBoolean(key, item.getBoolean("v")); break;
                case "i": editor.putInt(key, item.getInt("v")); break;
                case "l": editor.putLong(key, item.getLong("v")); break;
                case "f": editor.putFloat(key, (float) item.getDouble("v")); break;
                case "s": editor.putString(key, item.getString("v")); break;
                case "set": {
                    JSONArray array = item.getJSONArray("v");
                    java.util.HashSet<String> set = new java.util.HashSet<>();
                    for (int i = 0; i < array.length(); i++) set.add(array.getString(i));
                    editor.putStringSet(key, set);
                    break;
                }
                default: continue;
            }
            count++;
        }
        editor.apply();
        return count;
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) != -1) buffer.write(chunk, 0, read);
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}
