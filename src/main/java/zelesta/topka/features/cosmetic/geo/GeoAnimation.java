package zelesta.topka.features.cosmetic.geo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GeoAnimation {
    private final boolean flag;
    private final float animationLength;
    private final List<GeoAnimation.Data_ke> list;

    private GeoAnimation(boolean var1, float animationLength, List<GeoAnimation.Data_ke> list) {
        this.flag = var1;
        this.animationLength = animationLength;
        this.list = list;
    }

    public void apply(GeoModel model, float var2) {
        float f = this.flag && this.animationLength > 0.0F ? var2 % this.animationLength : Math.min(var2, this.animationLength);
        model.resetToBasePose();

        for (GeoAnimation.Data_ke data : this.list) {
            GeoBone root = model.bone(data.bone);
            if (root != null) {
                float[] afloat = model.basePose(root);
                if (data.rotation != null) {
                    float[] afloat1 = data.rotation.sample(f);
                    root.rotX = afloat[0] + (float)Math.toRadians((double)(-afloat1[0]));
                    root.rotY = afloat[1] + (float)Math.toRadians((double)(-afloat1[1]));
                    root.rotZ = afloat[2] + (float)Math.toRadians((double)afloat1[2]);
                }

                if (data.position != null) {
                    float[] afloat2 = data.position.sample(f);
                    root.offsetX = afloat[3] + afloat2[0];
                    root.offsetY = afloat[4] + afloat2[1];
                    root.offsetZ = afloat[5] + afloat2[2];
                }

                if (data.scale != null) {
                    float[] afloat3 = data.scale.sample(f);
                    root.scaleX = afloat[6] * afloat3[0];
                    root.scaleY = afloat[7] * afloat3[1];
                    root.scaleZ = afloat[8] * afloat3[2];
                }
            }
        }
    }

    public static GeoAnimation parse(String text) {
        JsonObject json = JsonParser.parseString(text).getAsJsonObject();
        Entry entry = (Entry)json.entrySet().iterator().next();
        JsonObject json2 = ((JsonElement)entry.getValue()).getAsJsonObject();
        boolean flagx = json2.has("loop") && json2.get("loop").getAsBoolean();
        float animationLength = json2.has("animation_length") ? json2.get("animation_length").getAsFloat() : 1.0F;
        ArrayList list = new ArrayList();
        if (json2.has("bones")) {
            for (Entry entry2 : json2.getAsJsonObject("bones").entrySet()) {
                JsonObject json3 = ((JsonElement)entry2.getValue()).getAsJsonObject();
                list.add(
                    new GeoAnimation.Data_ke(
                        (String)entry2.getKey(),
                        json3.has("rotation") ? GeoAnimation.Position.parse(json3.get("rotation")) : null,
                        json3.has("position") ? GeoAnimation.Position.parse(json3.get("position")) : null,
                        json3.has("scale") ? GeoAnimation.Position.parse(json3.get("scale")) : null
                    )
                );
            }
        }

        return new GeoAnimation(flagx, animationLength, list);
    }

    private static float[] toFloatArray(JsonArray post) {
        return new float[]{post.get(0).getAsFloat(), post.get(1).getAsFloat(), post.get(2).getAsFloat()};
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ke(String bone, GeoAnimation.Position rotation, GeoAnimation.Position position, GeoAnimation.Position scale) {
    }

    @Environment(EnvType.CLIENT)
    private static record Position(float[] times, float[][] values) {
        public static GeoAnimation.Position parse(JsonElement jsonElement) {
            TreeMap treeMap = new TreeMap();
            if (jsonElement.isJsonArray()) {
                treeMap.put(0.0F, GeoAnimation.toFloatArray(jsonElement.getAsJsonArray()));
            } else if (jsonElement.isJsonObject()) {
                for (Entry entry : jsonElement.getAsJsonObject().entrySet()) {
                    float f;
                    try {
                        f = Float.parseFloat((String)entry.getKey());
                    } catch (NumberFormatException numberFormatException) {
                        continue;
                    }

                    JsonElement jsonElement2 = (JsonElement)entry.getValue();
                    if (jsonElement2.isJsonObject()) {
                        if (jsonElement2.getAsJsonObject().has("post")) {
                            treeMap.put(f, GeoAnimation.toFloatArray(jsonElement2.getAsJsonObject().getAsJsonArray("post")));
                        }
                    } else if (jsonElement2.isJsonArray()) {
                        treeMap.put(f, GeoAnimation.toFloatArray(jsonElement2.getAsJsonArray()));
                    }
                }
            }

            float[] times = new float[treeMap.size()];
            float[][] afloat1 = new float[treeMap.size()][];
            int i = 0;

            for (Object obj : treeMap.entrySet()) {
                Entry<?, ?> obj2 = (Entry<?, ?>)obj;
                times[i] = (Float)obj2.getKey();
                afloat1[i] = (float[])obj2.getValue();
                i++;
            }

            return new GeoAnimation.Position(times, afloat1);
        }

        public float[] sample(float var1) {
            if (this.times.length == 0) {
                return new float[3];
            } else {
                int i = 0;

                while (i < this.times.length && this.times[i] < var1) {
                    i++;
                }

                if (i < this.times.length && this.times[i] == var1) {
                    return this.values[i];
                } else if (i == 0) {
                    return this.values[0];
                } else if (i == this.times.length) {
                    return this.values[this.times.length - 1];
                } else {
                    float[] afloat = this.values[i - 1];
                    float[] afloat1 = this.values[i];
                    float f = (var1 - this.times[i - 1]) / (this.times[i] - this.times[i - 1]);
                    return new float[]{
                        afloat[0] + f * (afloat1[0] - afloat[0]), afloat[1] + f * (afloat1[1] - afloat[1]), afloat[2] + f * (afloat1[2] - afloat[2])
                    };
                }
            }
        }
    }
}
