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

    private UniformBlock(List<UniformBlock.Extract> extract1, int size) {
        this.extract1 = extract1;
        this.size = size;

        for (UniformBlock.Extract extract : extract1) {
            this.map.put(extract.name(), extract);
        }
    }

    public int size() {
        return this.size;
    }

    public static void put(ByteBuffer newValues, UniformBlock.Extract extract, int var2, float var3) {
        int i = extract.at(var2);
        if (i >= 0) {
            if (extract.integer()) {
                newValues.putInt(i, Math.round(var3));
            } else {
                newValues.putFloat(i, var3);
            }
        }
    }

    public static void put(ByteBuffer newValues, UniformBlock.Extract extract, int var2, int stopCount) {
        int i = extract.at(var2);
        if (i >= 0) {
            if (extract.integer()) {
                newValues.putInt(i, stopCount);
            } else {
                newValues.putFloat(i, (float)stopCount);
            }
        }
    }

    public static UniformBlock empty() {
        return new UniformBlock(List.of(), 0);
    }

    public UniformBlock.Extract field(String name) {
        return this.map.get(name);
    }

    public static void write(ByteBuffer newValues, UniformBlock.Extract extract, float[] lab) {
        for (int i = 0; i < lab.length; i++) {
            put(newValues, extract, i, lab[i]);
        }
    }

    public static void write(ByteBuffer newValues, UniformBlock.Extract extract, Matrix4fc matrix4fc) {
        if (extract.type().equals("mat4")) {
            matrix4fc.get(extract.offset(), newValues);
        }
    }

    public static UniformBlock parse(String shader) {
        Matcher matcher = PATTERN.matcher(stripComments(shader));
        if (!matcher.find()) {
            return empty();
        } else {
            ArrayList list = new ArrayList();
            int i = 0;

            for (String s : matcher.group(1).split(";")) {
                if (!s.isBlank()) {
                    Matcher matcher2 = PATTERN_2.matcher(s + ";");
                    if (!matcher2.find()) {
                        throw new IllegalArgumentException("Unknown uniform block field: : '" + s.trim() + "'");
                    }

                    String s1 = matcher2.group(1);
                    boolean flag = matcher2.group(3) != null;
                    int j = flag ? Integer.parseInt(matcher2.group(3)) : 1;
                    int k = sizeOf(s1);
                    int l = flag ? 16 : alignmentOf(s1);
                    int i1 = flag ? alignUp(k, 16) : k;
                    i = alignUp(i, l);
                    list.add(new UniformBlock.Extract(matcher2.group(2), s1, j, i, i1));
                    i += flag ? i1 * j : k;
                }
            }

            return new UniformBlock(List.copyOf(list), alignUp(i, 16));
        }
    }

    public ByteBuffer newValues() {
        return ByteBuffer.allocate(Math.max(this.size, 16)).order(ByteOrder.nativeOrder());
    }

    private static String stripComments(String shader) {
        return shader.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
    }

    private static int sizeOf(String text) {
        return switch (text) {
            case "vec2", "ivec2" -> 8;
            case "vec3", "ivec3" -> 12;
            case "vec4", "ivec4" -> 16;
            case "mat4" -> 64;
            default -> 4;
        };
    }

    private static int alignUp(int var0, int var1) {
        return (var0 + var1 - 1) / var1 * var1;
    }

    private static int alignmentOf(String text) {
        return switch (text) {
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
            this(var1, var2, var3, var4, var5, componentCount(var2), var2.equals("int") || var2.equals("bool") || var2.startsWith("ivec"));
        }

        public int at(int var1) {
            int i = var1 / this.channels;
            return i >= this.count ? -1 : this.offset + i * this.stride + var1 % this.channels * 4;
        }

        private static int componentCount(String text) {
            return switch (text) {
                case "vec2", "ivec2" -> 2;
                case "vec3", "ivec3" -> 3;
                case "vec4", "ivec4" -> 4;
                case "mat4" -> 16;
                default -> 1;
            };
        }
    }
}
