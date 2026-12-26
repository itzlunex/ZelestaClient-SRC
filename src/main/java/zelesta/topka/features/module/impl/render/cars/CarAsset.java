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

    private static CarAsset.Material priv_bky(JsonObject var0) {
        String s = var0.get("alpha").getAsString();
        return new CarAsset.Material(
            var0.get("name").getAsString(),
            var0.get("cls").getAsInt(),
            priv_tky(var0.getAsJsonArray("base")),
            var0.get("metal").getAsFloat(),
            var0.get("rough").getAsFloat(),
            var0.get("coat").getAsFloat(),
            priv_tky(var0.getAsJsonArray("emissive")),
            var0.get("emissive_gain").getAsFloat(),
            s.equals("BLEND") ? 2 : (s.equals("MASK") ? 1 : 0),
            var0.get("cutoff").getAsFloat(),
            var0.get("normal_scale").getAsFloat(),
            var0.get("tint").getAsFloat(),
            var0.get("tex_base").getAsInt(),
            var0.get("tex_mr").getAsInt(),
            var0.get("tex_normal").getAsInt(),
            var0.get("tex_emissive").getAsInt()
        );
    }

    private static int[] priv_jky(int[] var0, int var1, int var2, boolean var3) {
        int i = Math.max(1, var1 >> 1);
        int j = Math.max(1, var2 >> 1);
        int[] aint = new int[i * j];

        for (int k = 0; k < j; k++) {
            int l = Math.min(var2 - 1, k * 2);
            int i1 = Math.min(var2 - 1, k * 2 + 1);

            for (int j1 = 0; j1 < i; j1++) {
                int k1 = Math.min(var1 - 1, j1 * 2);
                int l1 = Math.min(var1 - 1, j1 * 2 + 1);
                int i2 = var0[l * var1 + k1];
                int j2 = var0[l * var1 + l1];
                int k2 = var0[i1 * var1 + k1];
                int l2 = var0[i1 * var1 + l1];
                int i3 = (i2 >>> 24) + (j2 >>> 24) + (k2 >>> 24) + (l2 >>> 24) + 2 >> 2;
                int j3 = (i2 >> 16 & 0xFF) + (j2 >> 16 & 0xFF) + (k2 >> 16 & 0xFF) + (l2 >> 16 & 0xFF) + 2 >> 2;
                int k3 = (i2 >> 8 & 0xFF) + (j2 >> 8 & 0xFF) + (k2 >> 8 & 0xFF) + (l2 >> 8 & 0xFF) + 2 >> 2;
                int l3 = (i2 & 0xFF) + (j2 & 0xFF) + (k2 & 0xFF) + (l2 & 0xFF) + 2 >> 2;
                if (var3) {
                    float f = (float)j3 / 127.5F - 1.0F;
                    float f1 = (float)k3 / 127.5F - 1.0F;
                    float f2 = (float)l3 / 127.5F - 1.0F;
                    float f3 = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
                    if (f3 > 1.0E-4F) {
                        j3 = Math.clamp((long)Math.round((f / f3 + 1.0F) * 127.5F), 0, 255);
                        k3 = Math.clamp((long)Math.round((f1 / f3 + 1.0F) * 127.5F), 0, 255);
                        l3 = Math.clamp((long)Math.round((f2 / f3 + 1.0F) * 127.5F), 0, 255);
                    }
                }

                aint[k * i + j1] = i3 << 24 | j3 << 16 | k3 << 8 | l3;
            }
        }

        return aint;
    }

    private static CarAsset.Image priv_cky(byte[] var0, String var1) throws IOException {
        BufferedImage bufferedimage = ImageIO.read(new ByteArrayInputStream(var0));
        if (bufferedimage == null) {
            throw new IOException("undecodable texture");
        } else {
            int i = bufferedimage.getWidth();
            int j = bufferedimage.getHeight();
            int[] aint = bufferedimage.getRGB(0, 0, i, j, null, 0, i);
            int k = 32 - Integer.numberOfLeadingZeros(Math.min(i, j));
            ByteBuffer[] abytebuffer = new ByteBuffer[k];
            boolean flag = var1.equals("normal");
            int l = i;
            int i1 = j;

            for (int j1 = 0; j1 < k; j1++) {
                ByteBuffer bytebuffer = MemoryUtil.memAlloc(l * i1 * 4);

                for (int k1 : aint) {
                    bytebuffer.put((byte)(k1 >> 16)).put((byte)(k1 >> 8)).put((byte)k1).put((byte)(k1 >>> 24));
                }

                bytebuffer.flip();
                abytebuffer[j1] = bytebuffer;
                if (j1 + 1 < k) {
                    aint = priv_jky(aint, l, i1, flag);
                    l = Math.max(1, l >> 1);
                    i1 = Math.max(1, i1 >> 1);
                }
            }

            return new CarAsset.Image(i, j, var1, abytebuffer);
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

        for (CarAsset.Image carasset$image : this.images) {
            if (carasset$image.levels != null) {
                for (ByteBuffer bytebuffer : carasset$image.levels) {
                    MemoryUtil.memFree(bytebuffer);
                }

                carasset$image.levels = null;
            }
        }
    }

    private static float[] priv_tky(JsonArray var0) {
        float[] afloat = new float[var0.size()];

        for (int i = 0; i < afloat.length; i++) {
            afloat[i] = var0.get(i).getAsFloat();
        }

        return afloat;
    }

    private static CarAsset priv_aky(String var0) throws IOException, DataFormatException {
        byte[] abyte;
        try (InputStream inputstream = CarAsset.class.getResourceAsStream("/assets/client/garage/" + var0 + ".pgv")) {
            if (inputstream == null) {
                throw new IOException("missing " + var0);
            }

            abyte = inputstream.readAllBytes();
        }

        ByteBuffer bytebuffer1 = ByteBuffer.wrap(abyte).order(ByteOrder.LITTLE_ENDIAN);
        byte[] abyte1 = new byte[4];
        bytebuffer1.get(abyte1);
        if (abyte1[0] == 80 && abyte1[1] == 71 && abyte1[2] == 86 && abyte1[3] == 49) {
            byte[] abyte2 = new byte[bytebuffer1.getInt()];
            bytebuffer1.get(abyte2);
            JsonObject jsonobject = (JsonObject)new Gson().fromJson(new String(abyte2, StandardCharsets.UTF_8), JsonObject.class);
            int i = bytebuffer1.getInt();
            int j = bytebuffer1.getInt();
            byte[] abyte3 = new byte[j];
            bytebuffer1.get(abyte3);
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
                float[] afloat = priv_tky(jsonobject.getAsJsonArray("lo"));
                float[] afloat1 = priv_tky(jsonobject.getAsJsonArray("hi"));
                int l = jsonobject.get("verts").getAsInt();
                int i1 = jsonobject.get("indices").getAsInt();
                ArrayList arraylist = new ArrayList();

                for (JsonElement jsonelement : jsonobject.getAsJsonArray("materials")) {
                    arraylist.add(priv_bky(jsonelement.getAsJsonObject()));
                }

                ArrayList arraylist1 = new ArrayList();
                float[][] afloat3 = new float[jsonobject.getAsJsonArray("draws").size()][];
                int j1 = 0;

                for (JsonElement jsonelement1 : jsonobject.getAsJsonArray("draws")) {
                    JsonObject jsonobject1 = jsonelement1.getAsJsonObject();
                    arraylist1.add(
                        new CarAsset.Draw(
                            jsonobject1.get("mat").getAsInt(),
                            jsonobject1.get("part").getAsInt(),
                            jsonobject1.get("base").getAsInt(),
                            jsonobject1.get("verts").getAsInt(),
                            jsonobject1.get("first").getAsInt(),
                            jsonobject1.get("count").getAsInt()
                        )
                    );
                    afloat3[j1++] = priv_tky(jsonobject1.getAsJsonArray("uv"));
                }

                ByteBuffer bytebuffer2 = ByteBuffer.wrap(abyte4).order(ByteOrder.LITTLE_ENDIAN);
                short[][] ashort = new short[7][l];

                for (int l2 = 0; l2 < 7; l2++) {
                    short short1 = 0;

                    for (int k1 = 0; k1 < l; k1++) {
                        short1 += bytebuffer2.getShort();
                        ashort[l2][k1] = short1;
                    }
                }

                byte[] abyte5 = new byte[l];
                byte[] abyte6 = new byte[l];
                byte[] abyte7 = new byte[l];
                bytebuffer2.get(abyte5);
                bytebuffer2.get(abyte6);
                bytebuffer2.get(abyte7);
                ByteBuffer bytebuffer = MemoryUtil.memAlloc(l * 28).order(ByteOrder.nativeOrder());
                float f = (afloat1[0] - afloat[0]) / 65535.0F;
                float f1 = (afloat1[1] - afloat[1]) / 65535.0F;
                float f2 = (afloat1[2] - afloat[2]) / 65535.0F;

                for (int l1 = 0; l1 < arraylist1.size(); l1++) {
                    CarAsset.Draw carasset$draw = (CarAsset.Draw)arraylist1.get(l1);
                    float[] afloat2 = afloat3[l1];
                    float f3 = afloat2[2] / 65535.0F;
                    float f4 = afloat2[3] / 65535.0F;

                    for (int i2 = carasset$draw.baseVertex; i2 < carasset$draw.baseVertex + carasset$draw.vertexCount; i2++) {
                        bytebuffer.putFloat(afloat[0] + (float)(ashort[0][i2] & '\uffff') * f);
                        bytebuffer.putFloat(afloat[1] + (float)(ashort[1][i2] & '\uffff') * f1);
                        bytebuffer.putFloat(afloat[2] + (float)(ashort[2][i2] & '\uffff') * f2);
                        bytebuffer.putFloat(afloat2[0] + (float)(ashort[3][i2] & '\uffff') * f3);
                        bytebuffer.putFloat(afloat2[1] + (float)(ashort[4][i2] & '\uffff') * f4);
                        int j2 = ashort[5][i2] & '\uffff';
                        int k2 = ashort[6][i2] & '\uffff';
                        bytebuffer.put((byte)(j2 >>> 8)).put((byte)j2).put((byte)(k2 >>> 8)).put((byte)k2);
                        bytebuffer.put(abyte5[i2]).put(abyte6[i2]).put(abyte7[i2]).put((byte)0);
                    }
                }

                bytebuffer.flip();
                ByteBuffer bytebuffer3 = MemoryUtil.memAlloc(i1 * 4).order(ByteOrder.nativeOrder());
                int i3 = 0;

                for (int j3 = 0; j3 < i1; j3++) {
                    i3 += bytebuffer2.getInt();
                    bytebuffer3.putInt(i3);
                }

                bytebuffer3.flip();
                ArrayList arraylist2 = new ArrayList();

                for (JsonElement jsonelement2 : jsonobject.getAsJsonArray("textures")) {
                    JsonObject jsonobject3 = jsonelement2.getAsJsonObject();
                    byte[] abyte8 = new byte[jsonobject3.get("size").getAsInt()];
                    bytebuffer1.get(abyte8);
                    arraylist2.add(priv_cky(abyte8, jsonobject3.get("kind").getAsString()));
                }

                JsonObject jsonobject2 = jsonobject.getAsJsonObject("meta").getAsJsonObject("ground");
                return new CarAsset(
                    var0,
                    afloat,
                    afloat1,
                    arraylist,
                    arraylist1,
                    arraylist2,
                    bytebuffer,
                    bytebuffer3,
                    l,
                    i1,
                    jsonobject2.get("tex").getAsInt(),
                    priv_tky(jsonobject2.getAsJsonArray("lo")),
                    priv_tky(jsonobject2.getAsJsonArray("hi"))
                );
            }
        } else {
            throw new IOException("not a vehicle file");
        }
    }

    private CarAsset(
        String var1,
        float[] var2,
        float[] var3,
        List<CarAsset.Material> var4,
        List<CarAsset.Draw> var5,
        List<CarAsset.Image> var6,
        ByteBuffer var7,
        ByteBuffer var8,
        int var9,
        int var10,
        int var11,
        float[] var12,
        float[] var13
    ) {
        this.id = var1;
        this.lo = var2;
        this.hi = var3;
        this.materials = var4;
        this.draws = var5;
        this.images = var6;
        this.vertices = var7;
        this.indices = var8;
        this.vertexCount = var9;
        this.indexCount = var10;
        this.groundTexture = var11;
        this.groundLo = var12;
        this.groundHi = var13;
    }

    public static CompletableFuture<CarAsset> load(String var0) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return priv_aky(var0);
            } catch (Exception var2) {
                throw new IllegalStateException("Could not load vehicle " + var0, var2);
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

        public Image(int var1, int var2, String var3, ByteBuffer[] var4) {
            this.width = var1;
            this.height = var2;
            this.kind = var3;
            this.levels = var4;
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
