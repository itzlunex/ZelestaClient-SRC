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

    private MeleeClip(String var1, float var2, MeleeClip.Data_fv[] var3, float[] var4, String[] var5) {
        this.name = var1;
        this.length = var2;
        this.dataFvs = var3;
        this.floatValues = var4;
        this.texts = var5;
    }

    public void evaluate(float var1, float[] var2) {
        for (MeleeClip.Data_fv meleeclip$data_fv : this.dataFvs) {
            meleeclip$data_fv.sample(var1, var2);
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

    private static MeleeClip priv_vbq(String var0, JsonObject var1, Map<String, Integer> var2) {
        ArrayList<MeleeClip.Data_fv> arraylist = new ArrayList<>();
        float f = 0.0F;
        JsonObject jsonobject = var1.getAsJsonObject("bones");
        if (jsonobject != null) {
            for (Entry entry : jsonobject.entrySet()) {
                Integer integer = var2.get(entry.getKey());
                if (integer != null && ((JsonElement)entry.getValue()).isJsonObject()) {
                    JsonObject jsonobject1 = ((JsonElement)entry.getValue()).getAsJsonObject();
                    MeleeClip.Position meleeclip$position = MeleeClip.Position.parse(jsonobject1.get("rotation"), 0.0F);
                    MeleeClip.Position meleeclip$position1 = MeleeClip.Position.parse(jsonobject1.get("position"), 0.0F);
                    MeleeClip.Position meleeclip$position2 = MeleeClip.Position.parse(jsonobject1.get("scale"), 1.0F);
                    if (meleeclip$position != null || meleeclip$position1 != null || meleeclip$position2 != null) {
                        for (MeleeClip.Position meleeclip$position3 : new MeleeClip.Position[]{meleeclip$position, meleeclip$position1, meleeclip$position2}) {
                            if (meleeclip$position3 != null) {
                                f = Math.max(f, meleeclip$position3.lastTime());
                            }
                        }

                        arraylist.add(new MeleeClip.Data_fv(integer, meleeclip$position, meleeclip$position1, meleeclip$position2));
                    }
                }
            }
        }

        if (arraylist.isEmpty()) {
            return null;
        } else {
            float f1 = var1.has("animation_length") ? var1.get("animation_length").getAsFloat() : f;
            TreeMap<Float, String> treemap = priv_obq(var1);
            float[] afloat = new float[treemap.size()];
            int i = 0;

            for (Float f2 : treemap.keySet()) {
                afloat[i++] = f2;
            }

            return new MeleeClip(var0, Math.max(f1, 0.0F), arraylist.toArray(new MeleeClip.Data_fv[0]), afloat, treemap.values().toArray(new String[0]));
        }
    }

    public static Map<String, MeleeClip> parseAll(String var0, Map<String, Integer> var1) {
        JsonObject jsonobject = JsonParser.parseString(var0).getAsJsonObject().getAsJsonObject("animations");
        if (jsonobject == null) {
            return Map.of();
        } else {
            HashMap hashmap = new HashMap();

            for (Entry entry : jsonobject.entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    MeleeClip meleeclip = priv_vbq((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsJsonObject(), var1);
                    if (meleeclip != null) {
                        hashmap.put((String)entry.getKey(), meleeclip);
                    }
                }
            }

            return Map.copyOf(hashmap);
        }
    }

    private static TreeMap<Float, String> priv_obq(JsonObject var0) {
        TreeMap treemap = new TreeMap();
        JsonObject jsonobject = var0.getAsJsonObject("sound_effects");
        if (jsonobject == null) {
            return treemap;
        } else {
            for (Entry entry : jsonobject.entrySet()) {
                JsonElement jsonelement = (JsonElement)entry.getValue();
                String s = jsonelement.isJsonObject() ? jsonelement.getAsJsonObject().get("effect").getAsString() : jsonelement.getAsString();
                if (s != null && !s.isEmpty()) {
                    treemap.put(Float.parseFloat((String)entry.getKey()), s);
                }
            }

            return treemap;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fv(int target, MeleeClip.Position rotation, MeleeClip.Position position, MeleeClip.Position scale) {
        public void sample(float var1, float[] var2) {
            int i = this.target * 9;
            if (this.rotation != null) {
                this.rotation.sample(var1, var2, i);
            }

            if (this.position != null) {
                this.position.sample(var1, var2, i + 3);
            }

            if (this.scale != null) {
                this.scale.sample(var1, var2, i + 6);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Position(float[] times, float[] pre, float[] post, boolean[] smooth) {
        public static MeleeClip.Position parse(JsonElement var0, float var1) {
            if (var0 != null && !var0.isJsonNull()) {
                if (!var0.isJsonObject()) {
                    float[] afloat4 = priv_dbq(var0, var1);
                    return new MeleeClip.Position(new float[]{0.0F}, afloat4, (float[])afloat4.clone(), new boolean[1]);
                } else {
                    TreeMap treemap = new TreeMap();

                    for (Entry entry : var0.getAsJsonObject().entrySet()) {
                        try {
                            treemap.put(Float.parseFloat((String)entry.getKey()), (JsonElement)entry.getValue());
                        } catch (NumberFormatException var15) {
                            return null;
                        }
                    }

                    if (treemap.isEmpty()) {
                        return null;
                    } else {
                        int j = treemap.size();
                        float[] afloat5 = new float[j];
                        float[] afloat = new float[j * 3];
                        float[] afloat1 = new float[j * 3];
                        boolean[] aboolean = new boolean[j];
                        int i = 0;

                        for (Object obj : treemap.entrySet()) {
                            Entry<?, ?> entry1 = (Entry<?, ?>)obj;
                            afloat5[i] = (Float)entry1.getKey();
                            JsonElement jsonelement = (JsonElement)entry1.getValue();
                            float[] afloat2;
                            float[] afloat3;
                            if (jsonelement.isJsonObject()) {
                                JsonObject jsonobject = jsonelement.getAsJsonObject();
                                aboolean[i] = jsonobject.has("lerp_mode") && "catmullrom".equals(jsonobject.get("lerp_mode").getAsString());
                                afloat3 = priv_dbq(jsonobject.has("post") ? jsonobject.get("post") : jsonobject.get("pre"), var1);
                                afloat2 = jsonobject.has("pre") ? priv_dbq(jsonobject.get("pre"), var1) : afloat3;
                            } else {
                                afloat2 = priv_dbq(jsonelement, var1);
                                afloat3 = afloat2;
                            }

                            System.arraycopy(afloat2, 0, afloat, i * 3, 3);
                            System.arraycopy(afloat3, 0, afloat1, i * 3, 3);
                            i++;
                        }

                        return new MeleeClip.Position(afloat5, afloat, afloat1, aboolean);
                    }
                }
            } else {
                return null;
            }
        }

        private static float priv_qbq(float var0, float var1, float var2, float var3, float var4) {
            float f = var4 * var4;
            return 0.5F
                * (
                    2.0F * var1
                        + (-var0 + var2) * var4
                        + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * f
                        + (-var0 + 3.0F * var1 - 3.0F * var2 + var3) * f * var4
                );
        }

        private static float[] priv_dbq(JsonElement var0, float var1) {
            float[] afloat = new float[]{var1, var1, var1};
            if (var0 == null || var0.isJsonNull()) {
                return afloat;
            } else if (var0.isJsonPrimitive()) {
                float f = var0.getAsFloat();
                return new float[]{f, f, f};
            } else if (!var0.isJsonArray()) {
                return afloat;
            } else {
                JsonArray jsonarray = var0.getAsJsonArray();

                for (int i = 0; i < 3 && i < jsonarray.size(); i++) {
                    JsonElement jsonelement = jsonarray.get(i);
                    afloat[i] = jsonelement.isJsonPrimitive() && jsonelement.getAsJsonPrimitive().isNumber() ? jsonelement.getAsFloat() : var1;
                }

                return afloat;
            }
        }

        public void sample(float var1, float[] var2, int var3) {
            int i = this.times.length - 1;
            if (var1 <= this.times[0]) {
                System.arraycopy(this.pre, 0, var2, var3, 3);
            } else if (var1 >= this.times[i]) {
                System.arraycopy(this.post, i * 3, var2, var3, 3);
            } else {
                int j = 0;

                while (j < i && this.times[j + 1] <= var1) {
                    j++;
                }

                float f = this.times[j + 1] - this.times[j];
                float f1 = f <= 0.0F ? 0.0F : (var1 - this.times[j]) / f;
                if (this.smooth[j]) {
                    int k = Math.max(j - 1, 0);
                    int l = Math.min(j + 2, i);

                    for (int i1 = 0; i1 < 3; i1++) {
                        var2[var3 + i1] = priv_qbq(this.post[k * 3 + i1], this.post[j * 3 + i1], this.pre[(j + 1) * 3 + i1], this.pre[l * 3 + i1], f1);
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
