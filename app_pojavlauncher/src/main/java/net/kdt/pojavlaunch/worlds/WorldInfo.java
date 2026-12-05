package net.kdt.pojavlaunch.worlds;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** What the world manager shows about a world, read from its level.dat */
public class WorldInfo {
    public final File folder;
    public final File levelDat;
    public String levelName;
    public int gameType;      // 0 survival, 1 creative, 2 adventure, 3 spectator
    public int difficulty;    // 0 peaceful .. 3 hard
    public boolean hardcore;
    public boolean allowCommands;
    public long seed;
    public long lastPlayed;   // milliseconds since epoch
    public boolean readable = true;

    private WorldInfo(File folder) {
        this.folder = folder;
        this.levelDat = new File(folder, "level.dat");
        this.levelName = folder.getName();
    }

    /** @return the world, or null when the folder has no level.dat */
    public static WorldInfo load(File folder) {
        File levelDat = new File(folder, "level.dat");
        if (!levelDat.isFile()) return null;
        WorldInfo info = new WorldInfo(folder);
        try (InputStream in = new FileInputStream(levelDat)) {
            Map<String, Object> root = Nbt.read(in);
            Map<String, Object> data = compound(root, "Data");
            info.levelName = string(data, "LevelName", folder.getName());
            info.gameType = integer(data, "GameType", 0);
            info.difficulty = integer(data, "Difficulty", 2);
            info.hardcore = bool(data, "hardcore");
            info.allowCommands = bool(data, "allowCommands");
            info.lastPlayed = longValue(data, "LastPlayed", 0L) ;
            info.seed = seedOf(data);
        } catch (IOException | RuntimeException e) {
            info.readable = false; // level.dat exists but could not be read
        }
        return info;
    }

    /** New worlds store the seed in WorldGenSettings, older ones in RandomSeed */
    private static long seedOf(Map<String, Object> data) {
        Object gen = data.get("WorldGenSettings");
        if (gen instanceof Map) return longValue((Map<String, Object>) gen, "seed", 0L);
        return longValue(data, "RandomSeed", 0L);
    }

    static Map<String, Object> compound(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof Map)) throw new IllegalArgumentException("missing " + key);
        @SuppressWarnings("unchecked") Map<String, Object> result = (Map<String, Object>) value;
        return result;
    }

    static String string(Map<String, Object> map, String key, String fallback) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : fallback;
    }

    static int integer(Map<String, Object> map, String key, int fallback) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    static long longValue(Map<String, Object> map, String key, long fallback) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).longValue() : fallback;
    }

    static boolean bool(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof Number && ((Number) value).intValue() != 0;
    }
}
