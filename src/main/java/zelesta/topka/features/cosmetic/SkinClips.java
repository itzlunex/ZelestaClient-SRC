package zelesta.topka.features.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;

@Environment(EnvType.CLIENT)
public final class SkinClips {
    private static final String[] TEXTS = new String[]{"idle", "drone"};
    private static final String[][] TEXTS_2 = new String[][]{
        {"crouch", "sneak"},
        {"glid", "elytra"},
        {"swim"},
        {"falling", "jumpdown", "jumpingdown", "fallling"},
        {"jumpup", "jumpingup"},
        {"sprint", "running"},
        {"walkback", "walkingback"},
        {"walk", "walking"}
    };
    private final Set<String> set = new HashSet<>();
    private final List<SkinClips.Blink> ambient = new ArrayList<>();
    private final Map<SkinState, SkinClips.Blink> map = new EnumMap<>(SkinState.class);
    private final Map<SkinState, Integer> map2 = new EnumMap<>(SkinState.class);
    private SkinClips.Blink blink;
    private int intValue;

    private SkinClips() {
    }

    public static SkinClips parse(String var0) {
        JsonObject jsonobject = JsonParser.parseString(var0).getAsJsonObject();
        if (!jsonobject.has("clips")) {
            return null;
        } else {
            SkinClips skinclips = new SkinClips();
            if (jsonobject.has("autoplay") && jsonobject.get("autoplay").isJsonArray()) {
                for (JsonElement jsonelement : jsonobject.getAsJsonArray("autoplay")) {
                    skinclips.set.add(jsonelement.getAsString());
                }
            }

            for (Entry entry : jsonobject.getAsJsonObject("clips").entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    SkinClips.Blink skinclips$blink = SkinClips.Blink.parse((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsJsonObject());
                    if (skinclips$blink != null) {
                        skinclips.priv_jby(skinclips$blink);
                    }
                }
            }

            return skinclips.ambient.isEmpty() && skinclips.blink == null && skinclips.map.isEmpty() ? null : skinclips;
        }
    }

    public List<SkinClips.Blink> ambient() {
        return this.ambient;
    }

    public SkinClips.Blink forState(SkinState var1) {
        return this.map.get(var1);
    }

    private static int priv_hby(String var0, String var1) {
        if (var0.equals(var1)) {
            return 3;
        } else if (var0.startsWith(var1)) {
            return 2;
        } else {
            return var0.contains(var1) ? 1 : 0;
        }
    }

    private static boolean priv_kby(String var0) {
        if (var0.length() >= 2 && var0.charAt(0) == 'i') {
            char c0 = var0.charAt(1);
            return c0 == '_' || c0 >= '0' && c0 <= '9';
        } else {
            return false;
        }
    }

    private void priv_jby(SkinClips.Blink var1) {
        if (this.set.contains(var1.name)) {
            this.ambient.add(var1);
        } else {
            String s = var1.name.toLowerCase(Locale.ROOT);
            int i = priv_hby(s, "blink");
            if (i > 0) {
                if (i > this.intValue) {
                    this.blink = var1;
                    this.intValue = i;
                }
            } else {
                SkinState[] askinstate = SkinState.values();

                for (int j = 0; j < TEXTS_2.length; j++) {
                    int k = 0;

                    for (int l = 0; l < TEXTS_2[j].length; l++) {
                        int i1 = priv_hby(s, TEXTS_2[j][l]);
                        k = Math.max(k, i1 == 0 ? 0 : i1 * 10 - l);
                    }

                    if (k > 0) {
                        if (k > this.map2.getOrDefault(askinstate[j], 0)) {
                            this.map.put(askinstate[j], var1);
                            this.map2.put(askinstate[j], k);
                        }

                        return;
                    }
                }

                if (this.set.isEmpty() && var1.looping) {
                    for (String s1 : TEXTS) {
                        if (s.contains(s1)) {
                            this.ambient.add(var1);
                            return;
                        }
                    }

                    if (priv_kby(s)) {
                        this.ambient.add(var1);
                    }
                }
            }
        }
    }

    public SkinClips.Blink blink() {
        return this.blink;
    }

    @Environment(EnvType.CLIENT)
    public static final class Blink {
        public final String name;
        public final boolean looping;
        public final float length;
        private final Map<String, float[][][]> map;

        private Blink(String var1, boolean var2, float var3, Map<String, float[][][]> var4) {
            this.name = var1;
            this.looping = var2;
            this.length = var3;
            this.map = var4;
        }

        public void apply(GeoModel var1, float var2, float[] var3, float var4) {
            for (Entry entry : this.map.entrySet()) {
                GeoBone geobone = var1.bone((String)entry.getKey());
                if (geobone != null) {
                    float[][][] afloat = (float[][][])entry.getValue();
                    if (afloat[0] != null) {
                        priv_lbx(afloat[0], var2, var3);
                        geobone.rotX = geobone.rotX - (float)Math.toRadians((double)var3[0]) * var4;
                        geobone.rotY = geobone.rotY - (float)Math.toRadians((double)var3[1]) * var4;
                        geobone.rotZ = geobone.rotZ + (float)Math.toRadians((double)var3[2]) * var4;
                    }

                    if (afloat[1] != null) {
                        priv_lbx(afloat[1], var2, var3);
                        geobone.offsetX = geobone.offsetX + var3[0] * var4;
                        geobone.offsetY = geobone.offsetY + var3[1] * var4;
                        geobone.offsetZ = geobone.offsetZ + var3[2] * var4;
                    }

                    if (afloat[2] != null) {
                        priv_lbx(afloat[2], var2, var3);
                        geobone.scaleX = geobone.scaleX * (1.0F + (var3[0] - 1.0F) * var4);
                        geobone.scaleY = geobone.scaleY * (1.0F + (var3[1] - 1.0F) * var4);
                        geobone.scaleZ = geobone.scaleZ * (1.0F + (var3[2] - 1.0F) * var4);
                    }
                }
            }
        }

        public float time(float var1) {
            return this.looping ? var1 % this.length : Math.min(var1, this.length);
        }

        public static SkinClips.Blink parse(String var0, JsonObject var1) {
            boolean flag = var1.has("loop") && "loop".equals(var1.get("loop").getAsString());
            float f = var1.has("length") ? var1.get("length").getAsFloat() : 0.0F;
            if (!(f < 0.05F) && var1.has("bones") && var1.get("bones").isJsonObject()) {
                HashMap hashmap = new HashMap();

                for (Entry entry : var1.getAsJsonObject("bones").entrySet()) {
                    if (((JsonElement)entry.getValue()).isJsonObject()) {
                        JsonObject jsonobject = ((JsonElement)entry.getValue()).getAsJsonObject();
                        float[][] afloat = priv_wbx(jsonobject, "rotation");
                        float[][] afloat1 = priv_wbx(jsonobject, "position");
                        float[][] afloat2 = priv_wbx(jsonobject, "scale");
                        if (afloat != null || afloat1 != null || afloat2 != null) {
                            hashmap.put((String)entry.getKey(), new float[][][]{afloat, afloat1, afloat2});
                        }
                    }
                }

                return hashmap.isEmpty() ? null : new SkinClips.Blink(var0, flag, f, hashmap);
            } else {
                return null;
            }
        }

        private static float[][] priv_wbx(JsonObject var0, String var1) {
            if (var0.has(var1) && var0.get(var1).isJsonArray()) {
                JsonArray jsonarray = var0.getAsJsonArray(var1);
                if (jsonarray.isEmpty()) {
                    return null;
                } else {
                    float[][] afloat = new float[jsonarray.size()][4];

                    for (int i = 0; i < jsonarray.size(); i++) {
                        JsonArray jsonarray1 = jsonarray.get(i).getAsJsonArray();

                        for (int j = 0; j < 4; j++) {
                            afloat[i][j] = jsonarray1.size() > j ? jsonarray1.get(j).getAsFloat() : 0.0F;
                        }
                    }

                    return afloat;
                }
            } else {
                return null;
            }
        }

        private static void priv_lbx(float[][] var0, float var1, float[] var2) {
            int i = var0.length - 1;
            if (var1 <= var0[0][0]) {
                priv_mbx(var0[0], var2);
            } else if (var1 >= var0[i][0]) {
                priv_mbx(var0[i], var2);
            } else {
                int j = 0;

                while (j < i && var0[j + 1][0] < var1) {
                    j++;
                }

                float[] afloat = var0[j];
                float[] afloat1 = var0[j + 1];
                float f = afloat1[0] - afloat[0];
                float f1 = f <= 0.0F ? 0.0F : (var1 - afloat[0]) / f;
                var2[0] = afloat[1] + (afloat1[1] - afloat[1]) * f1;
                var2[1] = afloat[2] + (afloat1[2] - afloat[2]) * f1;
                var2[2] = afloat[3] + (afloat1[3] - afloat[3]) * f1;
            }
        }

        private static void priv_mbx(float[] var0, float[] var1) {
            var1[0] = var0[1];
            var1[1] = var0[2];
            var1[2] = var0[3];
        }
    }
}
