package zelesta.hud.render.gpu;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4fc;

@Environment(EnvType.CLIENT)
public final class UniformBlock {
    public static final String NAME_KEY = "MineeParams";
    private static final Pattern PATTERN = Pattern.compile("layout\\s*\\(\\s*std140\\s*\\)\\s*uniform\\s+MineeParams\\s*\\{([^}]*)}");
    private static final Pattern PATTERN_2 = Pattern.compile(
        "^\\s*(float|int|bool|vec2|vec3|vec4|ivec2|ivec3|ivec4|mat4)\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*(?:\\[\\s*(\\d+)\\s*])?\\s*;"
    );
    private final List<UniformBlock.Extract> extract1;
    private final Map<String, UniformBlock.Extract> map = new HashMap<>();
    private final int size;

    private UniformBlock(List<UniformBlock.Extract> var1, int var2) {
        this.extract1 = var1;
        this.size = var2;

        for (UniformBlock.Extract uniformblock$extract : var1) {
            this.map.put(uniformblock$extract.name(), uniformblock$extract);
        }
    }

    public int size() {
        return this.size;
    }

    public static void put(ByteBuffer var0, UniformBlock.Extract var1, int var2, float var3) {
        int i = var1.at(var2);
        if (i >= 0) {
            if (var1.integer()) {
                var0.putInt(i, Math.round(var3));
            } else {
                var0.putFloat(i, var3);
            }
        }
    }

    public static void put(ByteBuffer var0, UniformBlock.Extract var1, int var2, int var3) {
        int i = var1.at(var2);
        if (i >= 0) {
            if (var1.integer()) {
                var0.putInt(i, var3);
            } else {
                var0.putFloat(i, (float)var3);
            }
        }
    }

    public static UniformBlock empty() {
        return new UniformBlock(List.of(), 0);
    }

    public UniformBlock.Extract field(String var1) {
        return this.map.get(var1);
    }

    public static void write(ByteBuffer var0, UniformBlock.Extract var1, float[] var2) {
        for (int i = 0; i < var2.length; i++) {
            put(var0, var1, i, var2[i]);
        }
    }

    public static void write(ByteBuffer var0, UniformBlock.Extract var1, Matrix4fc var2) {
        if (var1.type().equals("mat4")) {
            var2.get(var1.offset(), var0);
        }
    }

    public static UniformBlock parse(String var0) {
        Matcher matcher = PATTERN.matcher(priv_gbb(var0));
        if (!matcher.find()) {
            return empty();
        } else {
            ArrayList arraylist = new ArrayList();
            int i = 0;

            for (String s : matcher.group(1).split(";")) {
                if (!s.isBlank()) {
                    Matcher matcher1 = PATTERN_2.matcher(s + ";");
                    if (!matcher1.find()) {
                        throw new IllegalArgumentException("Unknown uniform block field: : '" + s.trim() + "'");
                    }

                    String s1 = matcher1.group(1);
                    boolean flag = matcher1.group(3) != null;
                    int j = flag ? Integer.parseInt(matcher1.group(3)) : 1;
                    int k = priv_fbb(s1);
                    int l = flag ? 16 : priv_pbb(s1);
                    int i1 = flag ? priv_wbb(k, 16) : k;
                    i = priv_wbb(i, l);
                    arraylist.add(new UniformBlock.Extract(matcher1.group(2), s1, j, i, i1));
                    i += flag ? i1 * j : k;
                }
            }

            return new UniformBlock(List.copyOf(arraylist), priv_wbb(i, 16));
        }
    }

    public ByteBuffer newValues() {
        return ByteBuffer.allocate(Math.max(this.size, 16)).order(ByteOrder.nativeOrder());
    }

    private static String priv_gbb(String var0) {
        return var0.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
    }

    private static int priv_fbb(String var0) {
        return switch (var0) {
            case "vec2", "ivec2" -> 8;
            case "vec3", "ivec3" -> 12;
            case "vec4", "ivec4" -> 16;
            case "mat4" -> 64;
            default -> 4;
        };
    }

    private static int priv_wbb(int var0, int var1) {
        return (var0 + var1 - 1) / var1 * var1;
    }

    private static int priv_pbb(String var0) {
        return switch (var0) {
            case "vec2", "ivec2" -> 8;
            case "vec3", "ivec3", "vec4", "ivec4", "mat4" -> 16;
            default -> 4;
        };
    }

    public List<UniformBlock.Extract> extract1() {
        return this.extract1;
    }

    @Environment(EnvType.CLIENT)
    public static record Extract(String name, String type, int count, int offset, int stride, int channels, boolean integer) {
        public Extract(String var1, String var2, int var3, int var4, int var5) {
            this(var1, var2, var3, var4, var5, priv_xbb(var2), var2.equals("int") || var2.equals("bool") || var2.startsWith("ivec"));
        }

        public int at(int var1) {
            int i = var1 / this.channels;
            return i >= this.count ? -1 : this.offset + i * this.stride + var1 % this.channels * 4;
        }

        private static int priv_xbb(String var0) {
            return switch (var0) {
                case "vec2", "ivec2" -> 2;
                case "vec3", "ivec3" -> 3;
                case "vec4", "ivec4" -> 4;
                case "mat4" -> 16;
                default -> 1;
            };
        }
    }
}
