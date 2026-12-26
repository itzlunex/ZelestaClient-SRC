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
    private final float floatValue;
    private final List<GeoAnimation.Data_ke> list;

    private GeoAnimation(boolean var1, float var2, List<GeoAnimation.Data_ke> var3) {
        this.flag = var1;
        this.floatValue = var2;
        this.list = var3;
    }

    public void apply(GeoModel var1, float var2) {
        float f = this.flag && this.floatValue > 0.0F ? var2 % this.floatValue : Math.min(var2, this.floatValue);
        var1.resetToBasePose();

        for (GeoAnimation.Data_ke geoanimation$data_ke : this.list) {
            GeoBone geobone = var1.bone(geoanimation$data_ke.bone);
            if (geobone != null) {
                float[] afloat = var1.basePose(geobone);
                if (geoanimation$data_ke.rotation != null) {
                    float[] afloat1 = geoanimation$data_ke.rotation.sample(f);
                    geobone.rotX = afloat[0] + (float)Math.toRadians((double)(-afloat1[0]));
                    geobone.rotY = afloat[1] + (float)Math.toRadians((double)(-afloat1[1]));
                    geobone.rotZ = afloat[2] + (float)Math.toRadians((double)afloat1[2]);
                }

                if (geoanimation$data_ke.position != null) {
                    float[] afloat2 = geoanimation$data_ke.position.sample(f);
                    geobone.offsetX = afloat[3] + afloat2[0];
                    geobone.offsetY = afloat[4] + afloat2[1];
                    geobone.offsetZ = afloat[5] + afloat2[2];
                }

                if (geoanimation$data_ke.scale != null) {
                    float[] afloat3 = geoanimation$data_ke.scale.sample(f);
                    geobone.scaleX = afloat[6] * afloat3[0];
                    geobone.scaleY = afloat[7] * afloat3[1];
                    geobone.scaleZ = afloat[8] * afloat3[2];
                }
            }
        }
    }

    public static GeoAnimation parse(String var0) {
        JsonObject jsonobject = JsonParser.parseString(var0).getAsJsonObject();
        Entry entry = (Entry)jsonobject.entrySet().iterator().next();
        JsonObject jsonobject1 = ((JsonElement)entry.getValue()).getAsJsonObject();
        boolean flagx = jsonobject1.has("loop") && jsonobject1.get("loop").getAsBoolean();
        float f = jsonobject1.has("animation_length") ? jsonobject1.get("animation_length").getAsFloat() : 1.0F;
        ArrayList arraylist = new ArrayList();
        if (jsonobject1.has("bones")) {
            for (Entry entry1 : jsonobject1.getAsJsonObject("bones").entrySet()) {
                JsonObject jsonobject2 = ((JsonElement)entry1.getValue()).getAsJsonObject();
                arraylist.add(
                    new GeoAnimation.Data_ke(
                        (String)entry1.getKey(),
                        jsonobject2.has("rotation") ? GeoAnimation.Position.parse(jsonobject2.get("rotation")) : null,
                        jsonobject2.has("position") ? GeoAnimation.Position.parse(jsonobject2.get("position")) : null,
                        jsonobject2.has("scale") ? GeoAnimation.Position.parse(jsonobject2.get("scale")) : null
                    )
                );
            }
        }

        return new GeoAnimation(flagx, f, arraylist);
    }

    private static float[] priv_abt(JsonArray var0) {
        return new float[]{var0.get(0).getAsFloat(), var0.get(1).getAsFloat(), var0.get(2).getAsFloat()};
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ke(String bone, GeoAnimation.Position rotation, GeoAnimation.Position position, GeoAnimation.Position scale) {
    }

    @Environment(EnvType.CLIENT)
    private static record Position(float[] times, float[][] values) {
        public static GeoAnimation.Position parse(JsonElement var0) {
            TreeMap treemap = new TreeMap();
            if (var0.isJsonArray()) {
                treemap.put(0.0F, GeoAnimation.priv_abt(var0.getAsJsonArray()));
            } else if (var0.isJsonObject()) {
                for (Entry entry : var0.getAsJsonObject().entrySet()) {
                    float f;
                    try {
                        f = Float.parseFloat((String)entry.getKey());
                    } catch (NumberFormatException var7) {
                        continue;
                    }

                    JsonElement jsonelement = (JsonElement)entry.getValue();
                    if (jsonelement.isJsonObject()) {
                        if (jsonelement.getAsJsonObject().has("post")) {
                            treemap.put(f, GeoAnimation.priv_abt(jsonelement.getAsJsonObject().getAsJsonArray("post")));
                        }
                    } else if (jsonelement.isJsonArray()) {
                        treemap.put(f, GeoAnimation.priv_abt(jsonelement.getAsJsonArray()));
                    }
                }
            }

            float[] afloat = new float[treemap.size()];
            float[][] afloat1 = new float[treemap.size()][];
            int i = 0;

            for (Object obj : treemap.entrySet()) {
                Entry<?, ?> entry1 = (Entry<?, ?>)obj;
                afloat[i] = (Float)entry1.getKey();
                afloat1[i] = (float[])entry1.getValue();
                i++;
            }

            return new GeoAnimation.Position(afloat, afloat1);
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
