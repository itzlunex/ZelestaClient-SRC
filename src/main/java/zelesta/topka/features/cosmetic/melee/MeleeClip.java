package zelesta.topka.features.cosmetic.melee;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MeleeClip {
    public static final int BONE_STRIDE = 9;
    public final String name;
    public final float length;
    private final MeleeClip.Data_fv[] dataFvs;
    private final float[] floatValues;
    private final String[] texts;

    private MeleeClip(String name, float var2, MeleeClip.Data_fv[] dataFvs, float[] var4, String[] texts) {
        this.name = name;
        this.length = var2;
        this.dataFvs = dataFvs;
        this.floatValues = var4;
        this.texts = texts;
    }

    public void evaluate(float progress, float[] var2) {
        for (MeleeClip.Data_fv dataFv : this.dataFvs) {
            dataFv.sample(progress, var2);
        }
    }

    public float soundTime(int var1) {
        return this.floatValues[var1];
    }

    public String soundName(int var1) {
        return this.texts[var1];
    }

    public int soundCount() {
        return this.floatValues.length;
    }

    private static MeleeClip parseClip(String name, JsonObject json, Map<String, Integer> map) {
        ArrayList<MeleeClip.Data_fv> list = new ArrayList<>();
        float f = 0.0F;
        JsonObject bones = json.getAsJsonObject("bones");
        if (bones != null) {
            for (Entry entry : bones.entrySet()) {
                Integer target = map.get(entry.getKey());
                if (target != null && ((JsonElement)entry.getValue()).isJsonObject()) {
                    JsonObject json2 = ((JsonElement)entry.getValue()).getAsJsonObject();
                    MeleeClip.Position rotation = MeleeClip.Position.parse(json2.get("rotation"), 0.0F);
                    MeleeClip.Position position = MeleeClip.Position.parse(json2.get("position"), 0.0F);
                    MeleeClip.Position scale = MeleeClip.Position.parse(json2.get("scale"), 1.0F);
                    if (rotation != null || position != null || scale != null) {
                        for (MeleeClip.Position position2 : new MeleeClip.Position[]{rotation, position, scale}) {
                            if (position2 != null) {
                                f = Math.max(f, position2.lastTime());
                            }
                        }

                        list.add(new MeleeClip.Data_fv(target, rotation, position, scale));
                    }
                }
            }
        }

        if (list.isEmpty()) {
            return null;
        } else {
            float f1 = json.has("animation_length") ? json.get("animation_length").getAsFloat() : f;
            TreeMap<Float, String> soundEffects = parseSoundEffects(json);
            float[] afloat = new float[soundEffects.size()];
            int i = 0;

            for (Float f2 : soundEffects.keySet()) {
                afloat[i++] = f2;
            }

            return new MeleeClip(name, Math.max(f1, 0.0F), list.toArray(new MeleeClip.Data_fv[0]), afloat, soundEffects.values().toArray(new String[0]));
        }
    }

    public static Map<String, MeleeClip> parseAll(String text, Map<String, Integer> map) {
        JsonObject animations = JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("animations");
        if (animations == null) {
            return Map.of();
        } else {
            HashMap map2 = new HashMap();

            for (Entry entry : animations.entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    MeleeClip clip = parseClip((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsJsonObject(), map);
                    if (clip != null) {
                        map2.put((String)entry.getKey(), clip);
                    }
                }
            }

            return Map.copyOf(map2);
        }
    }

    private static TreeMap<Float, String> parseSoundEffects(JsonObject json) {
        TreeMap treeMap = new TreeMap();
        JsonObject soundEffects = json.getAsJsonObject("sound_effects");
        if (soundEffects == null) {
            return treeMap;
        } else {
            for (Entry entry : soundEffects.entrySet()) {
                JsonElement jsonElement = (JsonElement)entry.getValue();
                String s = jsonElement.isJsonObject() ? jsonElement.getAsJsonObject().get("effect").getAsString() : jsonElement.getAsString();
                if (s != null && !s.isEmpty()) {
                    treeMap.put(Float.parseFloat((String)entry.getKey()), s);
                }
            }

            return treeMap;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fv(int target, MeleeClip.Position rotation, MeleeClip.Position position, MeleeClip.Position scale) {
        public void sample(float progress, float[] var2) {
            int i = this.target * 9;
            if (this.rotation != null) {
                this.rotation.sample(progress, var2, i);
            }

            if (this.position != null) {
                this.position.sample(progress, var2, i + 3);
            }

            if (this.scale != null) {
                this.scale.sample(progress, var2, i + 6);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Position(float[] times, float[] pre, float[] post, boolean[] smooth) {
        public static MeleeClip.Position parse(JsonElement jsonElement, float var1) {
            if (jsonElement != null && !jsonElement.isJsonNull()) {
                if (!jsonElement.isJsonObject()) {
                    float[] vector = parseVector(jsonElement, var1);
                    return new MeleeClip.Position(new float[]{0.0F}, vector, (float[])vector.clone(), new boolean[1]);
                } else {
                    TreeMap treeMap = new TreeMap();

                    for (Entry entry : jsonElement.getAsJsonObject().entrySet()) {
                        try {
                            treeMap.put(Float.parseFloat((String)entry.getKey()), (JsonElement)entry.getValue());
                        } catch (NumberFormatException numberFormatException) {
                            return null;
                        }
                    }

                    if (treeMap.isEmpty()) {
                        return null;
                    } else {
                        int j = treeMap.size();
                        float[] times = new float[j];
                        float[] pre = new float[j * 3];
                        float[] post = new float[j * 3];
                        boolean[] smooth = new boolean[j];
                        int i = 0;

                        for (Object obj : treeMap.entrySet()) {
                            Entry<?, ?> obj2 = (Entry<?, ?>)obj;
                            times[i] = (Float)obj2.getKey();
                            JsonElement obj3 = (JsonElement)obj2.getValue();
                            float[] vector;
                            float[] vector2;
                            if (obj3.isJsonObject()) {
                                JsonObject obj4 = obj3.getAsJsonObject();
                                smooth[i] = obj4.has("lerp_mode") && "catmullrom".equals(obj4.get("lerp_mode").getAsString());
                                vector2 = parseVector(obj4.has("post") ? obj4.get("post") : obj4.get("pre"), var1);
                                vector = obj4.has("pre") ? parseVector(obj4.get("pre"), var1) : vector2;
                            } else {
                                vector = parseVector(obj3, var1);
                                vector2 = vector;
                            }

                            System.arraycopy(vector, 0, pre, i * 3, 3);
                            System.arraycopy(vector2, 0, post, i * 3, 3);
                            i++;
                        }

                        return new MeleeClip.Position(times, pre, post, smooth);
                    }
                }
            } else {
                return null;
            }
        }

        private static float catmullRom(float var0, float var1, float var2, float var3, float var4) {
            float f = var4 * var4;
            return 0.5F
                * (
                    2.0F * var1
                        + (-var0 + var2) * var4
                        + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * f
                        + (-var0 + 3.0F * var1 - 3.0F * var2 + var3) * f * var4
                );
        }

        private static float[] parseVector(JsonElement pre, float var1) {
            float[] afloat = new float[]{var1, var1, var1};
            if (pre == null || pre.isJsonNull()) {
                return afloat;
            } else if (pre.isJsonPrimitive()) {
                float pre2 = pre.getAsFloat();
                return new float[]{pre2, pre2, pre2};
            } else if (!pre.isJsonArray()) {
                return afloat;
            } else {
                JsonArray pre2 = pre.getAsJsonArray();

                for (int i = 0; i < 3 && i < pre2.size(); i++) {
                    JsonElement jsonElement = pre2.get(i);
                    afloat[i] = jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber() ? jsonElement.getAsFloat() : var1;
                }

                return afloat;
            }
        }

        public void sample(float progress, float[] var2, int var3) {
            int i = this.times.length - 1;
            if (progress <= this.times[0]) {
                System.arraycopy(this.pre, 0, var2, var3, 3);
            } else if (progress >= this.times[i]) {
                System.arraycopy(this.post, i * 3, var2, var3, 3);
            } else {
                int j = 0;

                while (j < i && this.times[j + 1] <= progress) {
                    j++;
                }

                float deltaTime = this.times[j + 1] - this.times[j];
                float f1 = deltaTime <= 0.0F ? 0.0F : (progress - this.times[j]) / deltaTime;
                if (this.smooth[j]) {
                    int k = Math.max(j - 1, 0);
                    int l = Math.min(j + 2, i);

                    for (int i1 = 0; i1 < 3; i1++) {
                        var2[var3 + i1] = catmullRom(this.post[k * 3 + i1], this.post[j * 3 + i1], this.pre[(j + 1) * 3 + i1], this.pre[l * 3 + i1], f1);
                    }
                } else {
                    for (int j1 = 0; j1 < 3; j1++) {
                        float f2 = this.post[j * 3 + j1];
                        var2[var3 + j1] = f2 + (this.pre[(j + 1) * 3 + j1] - f2) * f1;
                    }
                }
            }
        }

        public float lastTime() {
            return this.times[this.times.length - 1];
        }
    }
}
