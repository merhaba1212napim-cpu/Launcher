package net.kdt.pojavlaunch.worlds;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Minimal reader and writer for gzipped NBT, the format of level.dat.
 * Values map to Java types: Byte, Short, Integer, Long, Float, Double, byte[], String,
 * List&lt;Object&gt;, Map&lt;String,Object&gt; (compound), int[], long[].
 */
public final class Nbt {
    private static final int END = 0, BYTE = 1, SHORT = 2, INT = 3, LONG = 4, FLOAT = 5, DOUBLE = 6,
            BYTE_ARRAY = 7, STRING = 8, LIST = 9, COMPOUND = 10, INT_ARRAY = 11, LONG_ARRAY = 12;

    private Nbt() {}

    /** Reads a gzipped NBT file and returns its root compound */
    public static Map<String, Object> read(InputStream gzipped) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(gzipped)));
        int type = in.readUnsignedByte();
        if (type != COMPOUND) throw new IOException("NBT kökü compound değil");
        in.readUTF(); // root name, usually empty
        return readCompound(in);
    }

    /** Writes a root compound as a gzipped NBT stream */
    public static void write(OutputStream out, Map<String, Object> root) throws IOException {
        DataOutputStream data = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(out)));
        data.writeByte(COMPOUND);
        data.writeUTF("");
        writeCompound(data, root);
        data.flush();
        data.close();
    }

    private static Map<String, Object> readCompound(DataInputStream in) throws IOException {
        Map<String, Object> map = new LinkedHashMap<>();
        while (true) {
            int type = in.readUnsignedByte();
            if (type == END) return map;
            String name = in.readUTF();
            map.put(name, readValue(in, type));
        }
    }

    private static Object readValue(DataInputStream in, int type) throws IOException {
        switch (type) {
            case BYTE: return in.readByte();
            case SHORT: return in.readShort();
            case INT: return in.readInt();
            case LONG: return in.readLong();
            case FLOAT: return in.readFloat();
            case DOUBLE: return in.readDouble();
            case BYTE_ARRAY: {
                byte[] bytes = new byte[in.readInt()];
                in.readFully(bytes);
                return bytes;
            }
            case STRING: return in.readUTF();
            case LIST: {
                int elementType = in.readUnsignedByte();
                int count = in.readInt();
                List<Object> list = new ArrayList<>(Math.max(count, 0));
                for (int i = 0; i < count; i++) list.add(readValue(in, elementType));
                return list;
            }
            case COMPOUND: return readCompound(in);
            case INT_ARRAY: {
                int[] ints = new int[in.readInt()];
                for (int i = 0; i < ints.length; i++) ints[i] = in.readInt();
                return ints;
            }
            case LONG_ARRAY: {
                long[] longs = new long[in.readInt()];
                for (int i = 0; i < longs.length; i++) longs[i] = in.readLong();
                return longs;
            }
            default: throw new IOException("Bilinmeyen NBT etiketi: " + type);
        }
    }

    private static void writeCompound(DataOutputStream out, Map<String, Object> map) throws IOException {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            int type = typeOf(entry.getValue());
            out.writeByte(type);
            out.writeUTF(entry.getKey());
            writeValue(out, type, entry.getValue());
        }
        out.writeByte(END);
    }

    private static void writeValue(DataOutputStream out, int type, Object value) throws IOException {
        switch (type) {
            case BYTE: out.writeByte((Byte) value); break;
            case SHORT: out.writeShort((Short) value); break;
            case INT: out.writeInt((Integer) value); break;
            case LONG: out.writeLong((Long) value); break;
            case FLOAT: out.writeFloat((Float) value); break;
            case DOUBLE: out.writeDouble((Double) value); break;
            case BYTE_ARRAY: {
                byte[] bytes = (byte[]) value;
                out.writeInt(bytes.length);
                out.write(bytes);
                break;
            }
            case STRING: out.writeUTF((String) value); break;
            case LIST: {
                @SuppressWarnings("unchecked") List<Object> list = (List<Object>) value;
                int elementType = list.isEmpty() ? END : typeOf(list.get(0));
                out.writeByte(elementType);
                out.writeInt(list.size());
                for (Object item : list) writeValue(out, elementType, item);
                break;
            }
            case COMPOUND: {
                @SuppressWarnings("unchecked") Map<String, Object> map = (Map<String, Object>) value;
                writeCompound(out, map);
                break;
            }
            case INT_ARRAY: {
                int[] ints = (int[]) value;
                out.writeInt(ints.length);
                for (int i : ints) out.writeInt(i);
                break;
            }
            case LONG_ARRAY: {
                long[] longs = (long[]) value;
                out.writeInt(longs.length);
                for (long l : longs) out.writeLong(l);
                break;
            }
            default: throw new IOException("Yazılamayan NBT tipi: " + type);
        }
    }

    private static int typeOf(Object value) throws IOException {
        if (value instanceof Byte) return BYTE;
        if (value instanceof Short) return SHORT;
        if (value instanceof Integer) return INT;
        if (value instanceof Long) return LONG;
        if (value instanceof Float) return FLOAT;
        if (value instanceof Double) return DOUBLE;
        if (value instanceof byte[]) return BYTE_ARRAY;
        if (value instanceof String) return STRING;
        if (value instanceof List) return LIST;
        if (value instanceof Map) return COMPOUND;
        if (value instanceof int[]) return INT_ARRAY;
        if (value instanceof long[]) return LONG_ARRAY;
        throw new IOException("Desteklenmeyen NBT değeri: " + value);
    }
}
