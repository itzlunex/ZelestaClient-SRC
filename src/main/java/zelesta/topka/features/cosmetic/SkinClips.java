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

    public static SkinClips parse(String text) {
        JsonObject json = JsonParser.parseString(text).getAsJsonObject();
        if (!json.has("clips")) {
            return null;
        } else {
            SkinClips skinClips = new SkinClips();
            if (json.has("autoplay") && json.get("autoplay").isJsonArray()) {
                for (JsonElement jsonElement : json.getAsJsonArray("autoplay")) {
                    skinClips.set.add(jsonElement.getAsString());
                }
            }

            for (Entry entry : json.getAsJsonObject("clips").entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    SkinClips.Blink blink = SkinClips.Blink.parse((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsJsonObject());
                    if (blink != null) {
                        skinClips.addBlink(blink);
                    }
                }
            }

            return skinClips.ambient.isEmpty() && skinClips.blink == null && skinClips.map.isEmpty() ? null : skinClips;
        }
    }

    public List<SkinClips.Blink> ambient() {
        return this.ambient;
    }

    public SkinClips.Blink forState(SkinState skinState) {
        return this.map.get(skinState);
    }

    private static int matchScore(String name, String text) {
        if (name.equals(text)) {
            return 3;
        } else if (name.startsWith(text)) {
            return 2;
        } else {
            return name.contains(text) ? 1 : 0;
        }
    }

    private static boolean isNumberedIdle(String name) {
        if (name.length() >= 2 && name.charAt(0) == 'i') {
            char c0 = name.charAt(1);
            return c0 == '_' || c0 >= '0' && c0 <= '9';
        } else {
            return false;
        }
    }

    private void addBlink(SkinClips.Blink blink) {
        if (this.set.contains(blink.name)) {
            this.ambient.add(blink);
        } else {
            String name = blink.name.toLowerCase(Locale.ROOT);
            int i = matchScore(name, "blink");
            if (i > 0) {
                if (i > this.intValue) {
                    this.blink = blink;
                    this.intValue = i;
                }
            } else {
                SkinState[] skinStates = SkinState.values();

                for (int j = 0; j < TEXTS_2.length; j++) {
                    int k = 0;

                    for (int l = 0; l < TEXTS_2[j].length; l++) {
                        int i1 = matchScore(name, TEXTS_2[j][l]);
                        k = Math.max(k, i1 == 0 ? 0 : i1 * 10 - l);
                    }

                    if (k > 0) {
                        if (k > this.map2.getOrDefault(skinStates[j], 0)) {
                            this.map.put(skinStates[j], blink);
                            this.map2.put(skinStates[j], k);
                        }

                        return;
                    }
                }

                if (this.set.isEmpty() && blink.looping) {
                    for (String text : TEXTS) {
                        if (name.contains(text)) {
                            this.ambient.add(blink);
                            return;
                        }
                    }

                    if (isNumberedIdle(name)) {
                        this.ambient.add(blink);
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
        private final Map<String, float[][][]> map3;

        private Blink(String name, boolean looping, float length, Map<String, float[][][]> map) {
            this.name = name;
            this.looping = looping;
            this.length = length;
            this.map3 = map;
        }

        public void apply(GeoModel model, float var2, float[] var3, float var4) {
            for (Entry entry : this.map3.entrySet()) {
                GeoBone geoBone = model.bone((String)entry.getKey());
                if (geoBone != null) {
                    float[][][] afloat = (float[][][])entry.getValue();
                    if (afloat[0] != null) {
                        sampleKeyframes(afloat[0], var2, var3);
                        geoBone.rotX = geoBone.rotX - (float)Math.toRadians((double)var3[0]) * var4;
                        geoBone.rotY = geoBone.rotY - (float)Math.toRadians((double)var3[1]) * var4;
                        geoBone.rotZ = geoBone.rotZ + (float)Math.toRadians((double)var3[2]) * var4;
                    }

                    if (afloat[1] != null) {
                        sampleKeyframes(afloat[1], var2, var3);
                        geoBone.offsetX = geoBone.offsetX + var3[0] * var4;
                        geoBone.offsetY = geoBone.offsetY + var3[1] * var4;
                        geoBone.offsetZ = geoBone.offsetZ + var3[2] * var4;
                    }

                    if (afloat[2] != null) {
                        sampleKeyframes(afloat[2], var2, var3);
                        geoBone.scaleX = geoBone.scaleX * (1.0F + (var3[0] - 1.0F) * var4);
                        geoBone.scaleY = geoBone.scaleY * (1.0F + (var3[1] - 1.0F) * var4);
                        geoBone.scaleZ = geoBone.scaleZ * (1.0F + (var3[2] - 1.0F) * var4);
                    }
                }
            }
        }

        public float time(float var1) {
            return this.looping ? var1 % this.length : Math.min(var1, this.length);
        }

        public static SkinClips.Blink parse(String name, JsonObject json) {
            boolean looping = json.has("loop") && "loop".equals(json.get("loop").getAsString());
            float length = json.has("length") ? json.get("length").getAsFloat() : 0.0F;
            if (!(length < 0.05F) && json.has("bones") && json.get("bones").isJsonObject()) {
                HashMap map = new HashMap();

                for (Entry entry : json.getAsJsonObject("bones").entrySet()) {
                    if (((JsonElement)entry.getValue()).isJsonObject()) {
                        JsonObject json2 = ((JsonElement)entry.getValue()).getAsJsonObject();
                        float[][] keyframes = parseKeyframes(json2, "rotation");
                        float[][] keyframes2 = parseKeyframes(json2, "position");
                        float[][] keyframes3 = parseKeyframes(json2, "scale");
                        if (keyframes != null || keyframes2 != null || keyframes3 != null) {
                            map.put((String)entry.getKey(), new float[][][]{keyframes, keyframes2, keyframes3});
                        }
                    }
                }

                return map.isEmpty() ? null : new SkinClips.Blink(name, looping, length, map);
            } else {
                return null;
            }
        }

        private static float[][] parseKeyframes(JsonObject json, String text) {
            if (json.has(text) && json.get(text).isJsonArray()) {
                JsonArray asJsonArray = json.getAsJsonArray(text);
                if (asJsonArray.isEmpty()) {
                    return null;
                } else {
                    float[][] afloat = new float[asJsonArray.size()][4];

                    for (int i = 0; i < asJsonArray.size(); i++) {
                        JsonArray jsonArray = asJsonArray.get(i).getAsJsonArray();

                        for (int j = 0; j < 4; j++) {
                            afloat[i][j] = jsonArray.size() > j ? jsonArray.get(j).getAsFloat() : 0.0F;
                        }
                    }

                    return afloat;
                }
            } else {
                return null;
            }
        }

        private static void sampleKeyframes(float[][] var0, float var1, float[] var2) {
            int i = var0.length - 1;
            if (var1 <= var0[0][0]) {
                copyKeyframe(var0[0], var2);
            } else if (var1 >= var0[i][0]) {
                copyKeyframe(var0[i], var2);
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

        private static void copyKeyframe(float[] var0, float[] var1) {
            var1[0] = var0[1];
            var1[1] = var0[2];
            var1[2] = var0[3];
        }
    }
}
