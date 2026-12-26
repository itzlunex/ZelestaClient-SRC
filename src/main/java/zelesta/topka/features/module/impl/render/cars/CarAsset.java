package zelesta.topka.features.module.impl.render.cars;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class CarAsset {
    public static final int BODY = 0;
    public static final int WHEEL_FL = 1;
    public static final int WHEEL_FR = 2;
    public static final int WHEEL_RL = 3;
    public static final int WHEEL_RR = 4;
    public static final int HUB_FL = 5;
    public static final int HUB_FR = 6;
    public static final int HUB_RL = 7;
    public static final int HUB_RR = 8;
    public static final int STEER = 9;
    public static final int FORK = 10;
    public static final int SWING = 11;
    public static final int CRANK = 12;
    public static final int PEDAL_L = 13;
    public static final int PEDAL_R = 14;
    public static final int TRAINER = 15;
    public static final int NEEDLE_0 = 16;
    public static final int PARTS = 24;
    public static final int GENERIC = 0;
    public static final int PAINT = 1;
    public static final int GLASS = 2;
    public static final int LENS = 3;
    public static final int CHROME = 4;
    public static final int RUBBER = 5;
    public static final int CARBON = 6;
    public static final int LEATHER = 7;
    public static final int EMISSIVE = 8;
    public static final int DISPLAY = 9;
    public static final int OPAQUE = 0;
    public static final int MASK = 1;
    public static final int BLEND = 2;
    public static final int STRIDE = 28;
    public final String id;
    public final float[] lo;
    public final float[] hi;
    public final int groundTexture;
    public final float[] groundLo;
    public final float[] groundHi;
    public final List<CarAsset.Material> materials;
    public final List<CarAsset.Draw> draws;
    public final List<CarAsset.Image> images;
    public ByteBuffer vertices;
    public ByteBuffer indices;
    public final int vertexCount;
    public final int indexCount;

    private static CarAsset.Material parseMaterial(JsonObject material) {
        String alpha = material.get("alpha").getAsString();
        return new CarAsset.Material(
            material.get("name").getAsString(),
            material.get("cls").getAsInt(),
            toFloatArray(material.getAsJsonArray("base")),
            material.get("metal").getAsFloat(),
            material.get("rough").getAsFloat(),
            material.get("coat").getAsFloat(),
            toFloatArray(material.getAsJsonArray("emissive")),
            material.get("emissive_gain").getAsFloat(),
            alpha.equals("BLEND") ? 2 : (alpha.equals("MASK") ? 1 : 0),
            material.get("cutoff").getAsFloat(),
            material.get("normal_scale").getAsFloat(),
            material.get("tint").getAsFloat(),
            material.get("tex_base").getAsInt(),
            material.get("tex_mr").getAsInt(),
            material.get("tex_normal").getAsInt(),
            material.get("tex_emissive").getAsInt()
        );
    }

    private static int[] downsample(int[] rgb, int width, int height, boolean var3) {
        int i = Math.max(1, width >> 1);
        int j = Math.max(1, height >> 1);
        int[] aint = new int[i * j];

        for (int k = 0; k < j; k++) {
            int l = Math.min(height - 1, k * 2);
            int i1 = Math.min(height - 1, k * 2 + 1);

            for (int j1 = 0; j1 < i; j1++) {
                int k1 = Math.min(width - 1, j1 * 2);
                int l1 = Math.min(width - 1, j1 * 2 + 1);
                int i2 = rgb[l * width + k1];
                int j2 = rgb[l * width + l1];
                int k2 = rgb[i1 * width + k1];
                int l2 = rgb[i1 * width + l1];
                int i3 = (i2 >>> 24) + (j2 >>> 24) + (k2 >>> 24) + (l2 >>> 24) + 2 >> 2;
                int clamped = (i2 >> 16 & 0xFF) + (j2 >> 16 & 0xFF) + (k2 >> 16 & 0xFF) + (l2 >> 16 & 0xFF) + 2 >> 2;
                int clamped2 = (i2 >> 8 & 0xFF) + (j2 >> 8 & 0xFF) + (k2 >> 8 & 0xFF) + (l2 >> 8 & 0xFF) + 2 >> 2;
                int clamped3 = (i2 & 0xFF) + (j2 & 0xFF) + (k2 & 0xFF) + (l2 & 0xFF) + 2 >> 2;
                if (var3) {
                    float f = (float)clamped / 127.5F - 1.0F;
                    float f1 = (float)clamped2 / 127.5F - 1.0F;
                    float f2 = (float)clamped3 / 127.5F - 1.0F;
                    float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
                    if (length > 1.0E-4F) {
                        clamped = Math.clamp((long)Math.round((f / length + 1.0F) * 127.5F), 0, 255);
                        clamped2 = Math.clamp((long)Math.round((f1 / length + 1.0F) * 127.5F), 0, 255);
                        clamped3 = Math.clamp((long)Math.round((f2 / length + 1.0F) * 127.5F), 0, 255);
                    }
                }

                aint[k * i + j1] = i3 << 24 | clamped << 16 | clamped2 << 8 | clamped3;
            }
        }

        return aint;
    }

    private static CarAsset.Image decodeImage(byte[] var0, String kind) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(var0));
        if (image == null) {
            throw new IOException("undecodable texture");
        } else {
            int width = image.getWidth();
            int height = image.getHeight();
            int[] rgb = image.getRGB(0, 0, width, height, null, 0, width);
            int k = 32 - Integer.numberOfLeadingZeros(Math.min(width, height));
            ByteBuffer[] levels = new ByteBuffer[k];
            boolean flag = kind.equals("normal");
            int width2 = width;
            int height2 = height;

            for (int j1 = 0; j1 < k; j1++) {
                ByteBuffer buffer = MemoryUtil.memAlloc(width2 * height2 * 4);

                for (int k1 : rgb) {
                    buffer.put((byte)(k1 >> 16)).put((byte)(k1 >> 8)).put((byte)k1).put((byte)(k1 >>> 24));
                }

                buffer.flip();
                levels[j1] = buffer;
                if (j1 + 1 < k) {
                    rgb = downsample(rgb, width2, height2, flag);
                    width2 = Math.max(1, width2 >> 1);
                    height2 = Math.max(1, height2 >> 1);
                }
            }

            return new CarAsset.Image(width, height, kind, levels);
        }
    }

    public void releaseCpu() {
        if (this.vertices != null) {
            MemoryUtil.memFree(this.vertices);
        }

        if (this.indices != null) {
            MemoryUtil.memFree(this.indices);
        }

        this.vertices = null;
        this.indices = null;

        for (CarAsset.Image image : this.images) {
            if (image.levels != null) {
                for (ByteBuffer level : image.levels) {
                    MemoryUtil.memFree(level);
                }

                image.levels = null;
            }
        }
    }

    private static float[] toFloatArray(JsonArray jsonArray) {
        float[] afloat = new float[jsonArray.size()];

        for (int i = 0; i < afloat.length; i++) {
            afloat[i] = jsonArray.get(i).getAsFloat();
        }

        return afloat;
    }

    private static CarAsset loadAsset(String id) throws IOException, DataFormatException {
        byte[] allBytes;
        try (InputStream resourceAsStream = CarAsset.class.getResourceAsStream("/assets/client/garage/" + id + ".pgv")) {
            if (resourceAsStream == null) {
                throw new IOException("missing " + id);
            }

            allBytes = resourceAsStream.readAllBytes();
        }

        ByteBuffer buffer = ByteBuffer.wrap(allBytes).order(ByteOrder.LITTLE_ENDIAN);
        byte[] abyte1 = new byte[4];
        buffer.get(abyte1);
        if (abyte1[0] == 80 && abyte1[1] == 71 && abyte1[2] == 86 && abyte1[3] == 49) {
            byte[] abyte2 = new byte[buffer.getInt()];
            buffer.get(abyte2);
            JsonObject json = (JsonObject)new Gson().fromJson(new String(abyte2, StandardCharsets.UTF_8), JsonObject.class);
            int i = buffer.getInt();
            int j = buffer.getInt();
            byte[] abyte3 = new byte[j];
            buffer.get(abyte3);
            byte[] abyte4 = new byte[i];
            Inflater inflater = new Inflater();
            inflater.setInput(abyte3);
            int k = 0;

            while (k < i && !inflater.finished()) {
                k += inflater.inflate(abyte4, k, i - k);
            }

            inflater.end();
            if (k != i) {
                throw new IOException("short mesh data");
            } else {
                float[] lo = toFloatArray(json.getAsJsonArray("lo"));
                float[] hi = toFloatArray(json.getAsJsonArray("hi"));
                int verts = json.get("verts").getAsInt();
                int indices = json.get("indices").getAsInt();
                ArrayList materials = new ArrayList();

                for (JsonElement material : json.getAsJsonArray("materials")) {
                    materials.add(parseMaterial(material.getAsJsonObject()));
                }

                ArrayList draws = new ArrayList();
                float[][] afloat3 = new float[json.getAsJsonArray("draws").size()][];
                int j1 = 0;

                for (JsonElement draw : json.getAsJsonArray("draws")) {
                    JsonObject draw2 = draw.getAsJsonObject();
                    draws.add(
                        new CarAsset.Draw(
                            draw2.get("mat").getAsInt(),
                            draw2.get("part").getAsInt(),
                            draw2.get("base").getAsInt(),
                            draw2.get("verts").getAsInt(),
                            draw2.get("first").getAsInt(),
                            draw2.get("count").getAsInt()
                        )
                    );
                    afloat3[j1++] = toFloatArray(draw2.getAsJsonArray("uv"));
                }

                ByteBuffer buffer2 = ByteBuffer.wrap(abyte4).order(ByteOrder.LITTLE_ENDIAN);
                short[][] ashort = new short[7][verts];

                for (int l2 = 0; l2 < 7; l2++) {
                    short short1 = 0;

                    for (int k1 = 0; k1 < verts; k1++) {
                        short1 += buffer2.getShort();
                        ashort[l2][k1] = short1;
                    }
                }

                byte[] abyte5 = new byte[verts];
                byte[] abyte6 = new byte[verts];
                byte[] abyte7 = new byte[verts];
                buffer2.get(abyte5);
                buffer2.get(abyte6);
                buffer2.get(abyte7);
                ByteBuffer vertices = MemoryUtil.memAlloc(verts * 28).order(ByteOrder.nativeOrder());
                float f = (hi[0] - lo[0]) / 65535.0F;
                float f1 = (hi[1] - lo[1]) / 65535.0F;
                float f2 = (hi[2] - lo[2]) / 65535.0F;

                for (int l1 = 0; l1 < draws.size(); l1++) {
                    CarAsset.Draw draw = (CarAsset.Draw)draws.get(l1);
                    float[] afloat2 = afloat3[l1];
                    float f3 = afloat2[2] / 65535.0F;
                    float f4 = afloat2[3] / 65535.0F;

                    for (int baseVertex = draw.baseVertex; baseVertex < draw.baseVertex + draw.vertexCount; baseVertex++) {
                        vertices.putFloat(lo[0] + (float)(ashort[0][baseVertex] & '\uffff') * f);
                        vertices.putFloat(lo[1] + (float)(ashort[1][baseVertex] & '\uffff') * f1);
                        vertices.putFloat(lo[2] + (float)(ashort[2][baseVertex] & '\uffff') * f2);
                        vertices.putFloat(afloat2[0] + (float)(ashort[3][baseVertex] & '\uffff') * f3);
                        vertices.putFloat(afloat2[1] + (float)(ashort[4][baseVertex] & '\uffff') * f4);
                        int j2 = ashort[5][baseVertex] & '\uffff';
                        int k2 = ashort[6][baseVertex] & '\uffff';
                        vertices.put((byte)(j2 >>> 8)).put((byte)j2).put((byte)(k2 >>> 8)).put((byte)k2);
                        vertices.put(abyte5[baseVertex]).put(abyte6[baseVertex]).put(abyte7[baseVertex]).put((byte)0);
                    }
                }

                vertices.flip();
                ByteBuffer indices2 = MemoryUtil.memAlloc(indices * 4).order(ByteOrder.nativeOrder());
                int i3 = 0;

                for (int j3 = 0; j3 < indices; j3++) {
                    i3 += buffer2.getInt();
                    indices2.putInt(i3);
                }

                indices2.flip();
                ArrayList images = new ArrayList();

                for (JsonElement texture : json.getAsJsonArray("textures")) {
                    JsonObject texture2 = texture.getAsJsonObject();
                    byte[] abyte8 = new byte[texture2.get("size").getAsInt()];
                    buffer.get(abyte8);
                    images.add(decodeImage(abyte8, texture2.get("kind").getAsString()));
                }

                JsonObject ground = json.getAsJsonObject("meta").getAsJsonObject("ground");
                return new CarAsset(
                    id,
                    lo,
                    hi,
                    materials,
                    draws,
                    images,
                    vertices,
                    indices2,
                    verts,
                    indices,
                    ground.get("tex").getAsInt(),
                    toFloatArray(ground.getAsJsonArray("lo")),
                    toFloatArray(ground.getAsJsonArray("hi"))
                );
            }
        } else {
            throw new IOException("not a vehicle file");
        }
    }

    private CarAsset(
        String id,
        float[] lo,
        float[] hi,
        List<CarAsset.Material> materials,
        List<CarAsset.Draw> draws,
        List<CarAsset.Image> images,
        ByteBuffer vertices,
        ByteBuffer indices,
        int vertexCount,
        int indexCount,
        int groundTexture,
        float[] groundLo,
        float[] groundHi
    ) {
        this.id = id;
        this.lo = lo;
        this.hi = hi;
        this.materials = materials;
        this.draws = draws;
        this.images = images;
        this.vertices = vertices;
        this.indices = indices;
        this.vertexCount = vertexCount;
        this.indexCount = indexCount;
        this.groundTexture = groundTexture;
        this.groundLo = groundLo;
        this.groundHi = groundHi;
    }

    public static CompletableFuture<CarAsset> load(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadAsset(id);
            } catch (Exception exception) {
                throw new IllegalStateException("Could not load vehicle " + id, exception);
            }
        });
    }

    @Environment(EnvType.CLIENT)
    public static record Draw(int material, int part, int baseVertex, int vertexCount, int firstIndex, int indexCount) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Image {
        public final int width;
        public final int height;
        public final String kind;
        public ByteBuffer[] levels;

        public Image(int width, int height, String kind, ByteBuffer[] levels) {
            this.width = width;
            this.height = height;
            this.kind = kind;
            this.levels = levels;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Material(
        String name,
        int cls,
        float[] base,
        float metal,
        float rough,
        float coat,
        float[] emissive,
        float gain,
        int alpha,
        float cutoff,
        float normalScale,
        float tint,
        int texBase,
        int texMr,
        int texNormal,
        int texEmissive
    ) {
    }
}
