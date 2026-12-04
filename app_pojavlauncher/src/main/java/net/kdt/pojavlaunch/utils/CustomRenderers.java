package net.kdt.pojavlaunch.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import net.kdt.pojavlaunch.Tools;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Renderer libraries the user adds from a file. They are copied into the app's private folder
 * (Tools.DIR_DATA/renderers), so they can be loaded without any APK rebuild. Built-in drop-in
 * renderers (see DropInRenderers) are still read from the APK's native folder.
 */
public final class CustomRenderers {
    private static final long MAX_SIZE = 64L * 1024 * 1024;
    private static final int ET_DYN = 3;          // shared object
    private static final int EM_AARCH64 = 183;    // arm64

    private CustomRenderers() {}

    public static File dir() {
        return new File(Tools.DIR_DATA, "renderers");
    }

    /** @return names of the renderers added from files, sorted */
    public static List<String> installedNames() {
        List<String> names = new ArrayList<>();
        File[] files = dir().listFiles();
        if (files != null) {
            for (File file : files) {
                String name = DropInRenderers.nameFor(file.getName());
                if (name != null) names.add(name);
            }
        }
        Collections.sort(names);
        return names;
    }

    /**
     * @return the library path for a renderer id: the added file when it exists, otherwise the
     * built-in library in the APK. Null if the id is not a drop-in renderer id.
     */
    public static String libraryPathFor(String rendererId) {
        String file = DropInRenderers.libraryFileForId(rendererId);
        if (file == null) return null;
        File added = new File(dir(), file);
        if (added.isFile()) return added.getAbsolutePath();
        return new File(Tools.NATIVE_LIB_DIR, file).getAbsolutePath();
    }

    /**
     * Copies a picked file into the renderer folder after checking that it is an arm64 shared
     * library exporting EGL and GL entry points.
     * @return the renderer name the file was added as
     * @throws IOException with a message that can be shown to the user
     */
    public static String importFrom(Context context, Uri uri) throws IOException {
        String name = sanitizeName(displayNameOf(context, uri));
        if (new File(Tools.NATIVE_LIB_DIR, DropInRenderers.libraryFileFor(name)).exists()) {
            throw new IOException("\"" + name + "\" adı yerleşik bir renderer ile aynı, dosya adını değiştirip tekrar dene");
        }
        File dir = dir();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Renderer klasörü oluşturulamadı");

        File temp = new File(dir, "import.tmp");
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Dosya açılamadı");
            try (OutputStream out = new FileOutputStream(temp)) {
                copyCapped(in, out);
            }
            validate(temp);
            File target = new File(dir, DropInRenderers.libraryFileFor(name));
            if (target.exists() && !target.delete()) throw new IOException("Eski renderer dosyası silinemedi");
            if (!temp.renameTo(target)) throw new IOException("Renderer dosyası taşınamadı");
            return name;
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
            throw e;
        }
    }

    /** @return true if the renderer file was removed (or was already gone) */
    public static boolean remove(String name) {
        File file = new File(dir(), DropInRenderers.libraryFileFor(name));
        return !file.exists() || file.delete();
    }

    /** Checks the ELF header and the symbols the renderer must provide. Throws with the reason. */
    static void validate(File file) throws IOException {
        byte[] data = readAll(file);
        if (data.length < 64) throw new IOException("Dosya çok küçük, geçerli bir kütüphane değil");
        if (data[0] != 0x7F || data[1] != 'E' || data[2] != 'L' || data[3] != 'F') {
            throw new IOException("Dosya bir ELF kütüphanesi değil (.so)");
        }
        if (data[4] != 2 || data[5] != 1) throw new IOException("Kütüphane 64-bit little-endian değil");
        if (u16(data, 16) != ET_DYN) throw new IOException("Dosya paylaşımlı kütüphane (shared object) değil");
        if (u16(data, 18) != EM_AARCH64) throw new IOException("Kütüphane arm64 için derlenmemiş");
        if (!contains(data, "eglGetProcAddress")) throw new IOException("Kütüphanede EGL girişi (eglGetProcAddress) yok");
        if (!contains(data, "glDrawArrays")) throw new IOException("Kütüphanede GL girişi (glDrawArrays) yok");
    }

    private static int u16(byte[] data, int offset) {
        return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8);
    }

    private static byte[] readAll(File file) throws IOException {
        try (InputStream in = new java.io.FileInputStream(file)) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream((int) Math.min(file.length(), MAX_SIZE));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    private static boolean contains(byte[] haystack, String text) {
        byte[] needle = text.getBytes(StandardCharsets.US_ASCII);
        outer:
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) continue outer;
            }
            return true;
        }
        return false;
    }

    private static void copyCapped(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[65536];
        long total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > MAX_SIZE) throw new IOException("Dosya çok büyük (en fazla 64 MB)");
            out.write(buf, 0, n);
        }
    }

    private static String displayNameOf(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (RuntimeException ignored) {
            // Some providers refuse the query, the default name is used then
        }
        return null;
    }

    /** "libmyrenderer.so" -> "myrenderer", invalid characters become '_', at most 32 characters. */
    static String sanitizeName(String displayName) {
        String name = displayName == null ? "custom" : displayName;
        if (name.endsWith(".so")) name = name.substring(0, name.length() - 3);
        if (name.startsWith("libr_")) name = name.substring(5);
        else if (name.startsWith("lib")) name = name.substring(3);
        name = name.replaceAll("[^A-Za-z0-9_-]", "_");
        if (name.length() > 32) name = name.substring(0, 32);
        return name.isEmpty() ? "custom" : name;
    }
}
