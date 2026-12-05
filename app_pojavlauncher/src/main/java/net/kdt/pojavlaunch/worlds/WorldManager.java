package net.kdt.pojavlaunch.worlds;

import net.kdt.pojavlaunch.Tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * World operations: list, backup, restore, copy, rename, delete, create and level.dat edits.
 * Every operation that changes level.dat first keeps the old file as level.dat.bak.
 */
public final class WorldManager {
    private WorldManager() {}

    /** The saves folder of a game folder */
    public static File savesDir(File gameDir) {
        return new File(gameDir, "saves");
    }

    /** Where backups are stored, next to the .minecraft folder */
    public static File backupDir() {
        return new File(Tools.DIR_GAME_NEW, "worldbackups");
    }

    /** @return worlds in the saves folder, newest played first */
    public static List<WorldInfo> list(File savesDir) {
        List<WorldInfo> worlds = new ArrayList<>();
        File[] folders = savesDir.listFiles();
        if (folders != null) {
            for (File folder : folders) {
                if (!folder.isDirectory()) continue;
                WorldInfo info = WorldInfo.load(folder);
                if (info != null) worlds.add(info);
            }
        }
        Collections.sort(worlds, Comparator.comparingLong((WorldInfo w) -> w.lastPlayed).reversed());
        return worlds;
    }

    /** Zips the whole world folder into the backup folder. @return the zip file */
    public static File backup(WorldInfo world) throws IOException {
        File dir = backupDir();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Yedek klasörü oluşturulamadı");
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date());
        File zip = new File(dir, world.folder.getName() + "-" + stamp + ".zip");
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zip))) {
            zipFolder(world.folder, world.folder, out);
        }
        return zip;
    }

    /** Extracts a backup zip as a new world. The name is made unique if it is taken. */
    public static WorldInfo restore(File zip, File savesDir, String wantedName) throws IOException {
        File target = new File(savesDir, uniqueName(savesDir, wantedName));
        if (!target.mkdirs()) throw new IOException("Dünya klasörü oluşturulamadı");
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(zip))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                File out = new File(target, entry.getName());
                // Refuse entries that would be written outside the world folder
                if (!out.getCanonicalPath().startsWith(target.getCanonicalPath() + File.separator)) {
                    throw new IOException("Zip içinde geçersiz yol: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    if (!out.isDirectory() && !out.mkdirs()) throw new IOException("Klasör oluşturulamadı");
                } else {
                    File parent = out.getParentFile();
                    if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("Klasör oluşturulamadı");
                    }
                    try (OutputStream fileOut = new FileOutputStream(out)) {
                        copyStream(in, fileOut);
                    }
                }
            }
        }
        WorldInfo info = WorldInfo.load(target);
        if (info == null) {
            deleteRecursively(target);
            throw new IOException("Zip içinde level.dat bulunamadı, bu bir dünya yedeği değil");
        }
        return info;
    }

    /** Copies a world under a new name */
    public static WorldInfo copy(WorldInfo world, String newName) throws IOException {
        File target = new File(world.folder.getParentFile(), uniqueName(world.folder.getParentFile(), newName));
        copyRecursively(world.folder, target);
        return WorldInfo.load(target);
    }

    /** Renames the folder and the level name shown in the game */
    public static WorldInfo rename(WorldInfo world, String newName) throws IOException {
        keepBackupOfLevelDat(world);
        File target = new File(world.folder.getParentFile(), uniqueName(world.folder.getParentFile(), newName));
        if (!world.folder.renameTo(target)) throw new IOException("Dünya yeniden adlandırılamadı");
        WorldInfo renamed = WorldInfo.load(target);
        if (renamed == null) throw new IOException("level.dat okunamadı");
        Map<String, Object> edits = new LinkedHashMap<>();
        edits.put("LevelName", newName);
        updateLevelDat(renamed, edits);
        return renamed;
    }

    public static void delete(WorldInfo world) throws IOException {
        deleteRecursively(world.folder);
    }

    /** Creates a new world with a level.dat. The game generates the terrain on first start. */
    public static WorldInfo create(File savesDir, String name, Long seed, int gameType, int difficulty,
                                   String versionName) throws IOException {
        File target = new File(savesDir, uniqueName(savesDir, name));
        if (!target.mkdirs()) throw new IOException("Dünya klasörü oluşturulamadı");
        long worldSeed = seed != null ? seed : new java.util.Random().nextLong();

        Map<String, Object> dimensions = new LinkedHashMap<>();
        Map<String, Object> genSettings = new LinkedHashMap<>();
        genSettings.put("seed", worldSeed);
        genSettings.put("generate_features", (byte) 1);
        genSettings.put("bonus_chest", (byte) 0);
        genSettings.put("dimensions", dimensions);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("LevelName", name);
        data.put("GameType", gameType);
        data.put("Difficulty", (byte) difficulty);
        data.put("hardcore", (byte) 0);
        data.put("allowCommands", (byte) 1);
        data.put("RandomSeed", worldSeed);
        data.put("WorldGenSettings", genSettings);
        data.put("LastPlayed", System.currentTimeMillis());
        if (versionName != null) {
            Map<String, Object> version = new LinkedHashMap<>();
            version.put("Name", versionName);
            version.put("Snapshot", (byte) 0);
            data.put("Version", version);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("Data", data);

        File levelDat = new File(target, "level.dat");
        try (OutputStream out = new FileOutputStream(levelDat)) {
            Nbt.write(out, root);
        }
        WorldInfo info = WorldInfo.load(target);
        if (info == null) throw new IOException("level.dat yazılamadı");
        return info;
    }

    /**
     * Changes values inside level.dat's Data compound. The old file is kept as level.dat.bak first.
     * Values must already have the NBT types the game expects (Integer, Byte, Long, String).
     */
    public static void updateLevelDat(WorldInfo world, Map<String, Object> edits) throws IOException {
        keepBackupOfLevelDat(world);
        Map<String, Object> root;
        try (InputStream in = new FileInputStream(world.levelDat)) {
            root = Nbt.read(in);
        }
        @SuppressWarnings("unchecked") Map<String, Object> data = (Map<String, Object>) root.get("Data");
        if (data == null) throw new IOException("level.dat içinde Data yok");
        data.putAll(edits);

        File temp = new File(world.folder, "level.dat.tmp");
        try (OutputStream out = new FileOutputStream(temp)) {
            Nbt.write(out, root);
        }
        Files.move(temp.toPath(), world.levelDat.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void keepBackupOfLevelDat(WorldInfo world) throws IOException {
        if (!world.levelDat.isFile()) return;
        Files.copy(world.levelDat.toPath(), new File(world.folder, "level.dat.bak").toPath(),
                StandardCopyOption.REPLACE_EXISTING);
    }

    /** "name", "name (2)", "name (3)"... the first free folder name */
    public static String uniqueName(File parent, String wanted) {
        String base = wanted == null || wanted.trim().isEmpty() ? "Dünya" : wanted.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        if (!new File(parent, base).exists()) return base;
        int n = 2;
        while (new File(parent, base + " (" + n + ")").exists()) n++;
        return base + " (" + n + ")";
    }

    private static void zipFolder(File root, File current, ZipOutputStream out) throws IOException {
        File[] children = current.listFiles();
        if (children == null) return;
        for (File child : children) {
            String name = root.toPath().relativize(child.toPath()).toString().replace(File.separatorChar, '/');
            if (child.isDirectory()) {
                zipFolder(root, child, out);
            } else {
                // level.dat.bak and temporary files are not part of the world
                if (child.getName().equals("level.dat.bak") || child.getName().equals("level.dat.tmp")) continue;
                out.putNextEntry(new ZipEntry(name));
                try (InputStream in = new FileInputStream(child)) {
                    copyStream(in, out);
                }
                out.closeEntry();
            }
        }
    }

    private static void copyRecursively(File from, File to) throws IOException {
        if (from.isDirectory()) {
            if (!to.isDirectory() && !to.mkdirs()) throw new IOException("Klasör oluşturulamadı");
            File[] children = from.listFiles();
            if (children != null) for (File child : children) copyRecursively(child, new File(to, child.getName()));
        } else {
            Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static void deleteRecursively(File file) throws IOException {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        if (!file.delete() && file.exists()) throw new IOException("Silinemedi: " + file.getName());
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[65536];
        int read;
        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
    }
}
