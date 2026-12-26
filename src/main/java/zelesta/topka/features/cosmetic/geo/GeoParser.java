package zelesta.topka.features.cosmetic.geo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class GeoParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("zelesta/GeoParser");
    private static final String[] TEXTS = new String[]{"north", "south", "west", "east", "up", "down"};
    private static final float[][] FLOAT_VALUES = new float[][]{
        {0.0F, 0.0F, -1.0F}, {0.0F, 0.0F, 1.0F}, {-1.0F, 0.0F, 0.0F}, {1.0F, 0.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, -1.0F, 0.0F}
    };

    private GeoParser() {
    }

    public static GeoModel parse(String var0) {
        if (var0 != null && !var0.trim().isEmpty() && !var0.trim().equals("{}")) {
            try {
                JsonElement jsonelement = JsonParser.parseString(var0);
                return !jsonelement.isJsonObject() ? new GeoModel() : parse(jsonelement.getAsJsonObject());
            } catch (Exception var2) {
                LOGGER.warn("Failed to parse geo model json: {}", var2.getMessage());
                return new GeoModel();
            }
        } else {
            return new GeoModel();
        }
    }

    public static GeoModel parse(JsonObject var0) {
        try {
            if (var0 != null && var0.has("minecraft:geometry")) {
                JsonElement jsonelement = var0.get("minecraft:geometry");
                if (jsonelement.isJsonArray() && !jsonelement.getAsJsonArray().isEmpty()) {
                    JsonElement jsonelement1 = jsonelement.getAsJsonArray().get(0);
                    if (!jsonelement1.isJsonObject()) {
                        return new GeoModel();
                    } else {
                        JsonObject jsonobject = jsonelement1.getAsJsonObject();
                        JsonObject jsonobject1 = jsonobject.has("description") && jsonobject.get("description").isJsonObject()
                            ? jsonobject.getAsJsonObject("description")
                            : null;
                        int i = 64;
                        int j = 64;
                        if (jsonobject1 != null) {
                            if (jsonobject1.has("texture_width") && jsonobject1.get("texture_width").isJsonPrimitive()) {
                                try {
                                    i = jsonobject1.get("texture_width").getAsInt();
                                } catch (Exception var18) {
                                }
                            }

                            if (jsonobject1.has("texture_height") && jsonobject1.get("texture_height").isJsonPrimitive()) {
                                try {
                                    j = jsonobject1.get("texture_height").getAsInt();
                                } catch (Exception var17) {
                                }
                            }
                        }

                        if (i <= 0 || i > 8192) {
                            i = 64;
                        }

                        if (j <= 0 || j > 8192) {
                            j = 64;
                        }

                        GeoModel geomodel = new GeoModel();
                        if (jsonobject.has("bones") && jsonobject.get("bones").isJsonArray()) {
                            JsonArray jsonarray = jsonobject.getAsJsonArray("bones");
                            List list = priv_qbt(jsonarray);
                            HashMap hashmap = new HashMap();
                            ArrayList arraylist = new ArrayList(jsonarray.size());

                            for (JsonElement jsonelement2 : jsonarray) {
                                if (jsonelement2.isJsonObject()) {
                                    GeoBone geobone = priv_zbt(jsonelement2.getAsJsonObject(), i, j, list);
                                    if (geobone != null && geobone.name != null) {
                                        hashmap.put(geobone.name, geobone);
                                        arraylist.add(geobone);
                                    }
                                }
                            }

                            for (int k = 0; k < jsonarray.size(); k++) {
                                JsonElement jsonelement3 = jsonarray.get(k);
                                if (jsonelement3.isJsonObject()) {
                                    JsonObject jsonobject2 = jsonelement3.getAsJsonObject();
                                    if (jsonobject2.has("name") && jsonobject2.get("name").isJsonPrimitive()) {
                                        GeoBone geobone1 = (GeoBone)hashmap.get(jsonobject2.get("name").getAsString());
                                        if (geobone1 != null) {
                                            GeoBone geobone2 = jsonobject2.has("parent")
                                                    && !jsonobject2.get("parent").isJsonNull()
                                                    && jsonobject2.get("parent").isJsonPrimitive()
                                                ? (GeoBone)hashmap.get(jsonobject2.get("parent").getAsString())
                                                : null;
                                            if (geobone2 != null && geobone2 != geobone1) {
                                                geobone2.children.add(geobone1);
                                                geobone1.parent = geobone2;
                                            } else {
                                                geomodel.roots.add(geobone1);
                                            }
                                        }
                                    }
                                }
                            }

                            Set set = Collections.newSetFromMap(new IdentityHashMap());

                            for (GeoBone geobone3 : geomodel.roots) {
                                priv_dbt(geomodel, geobone3, set);
                            }

                            QuadSplitter.separate(geomodel);
                            geomodel.captureBasePose();
                            return geomodel;
                        } else {
                            return geomodel;
                        }
                    }
                } else {
                    return new GeoModel();
                }
            } else {
                return new GeoModel();
            }
        } catch (Exception var19) {
            LOGGER.warn("Error building GeoModel from json: {}", var19.getMessage());
            return new GeoModel();
        }
    }

    private static float[] priv_ebt(String var0, float[] var1) {
        float f = var1[0];
        float f1 = var1[1];
        float f2 = var1[2];
        float f3 = var1[3];
        float f4 = var1[4];
        float f5 = var1[5];

        return switch (var0) {
            case "north" -> new float[]{f, f4, f2, f3, f4, f2, f3, f1, f2, f, f1, f2};
            case "south" -> new float[]{f3, f4, f5, f, f4, f5, f, f1, f5, f3, f1, f5};
            case "east" -> new float[]{f3, f4, f2, f3, f4, f5, f3, f1, f5, f3, f1, f2};
            case "west" -> new float[]{f, f4, f5, f, f4, f2, f, f1, f2, f, f1, f5};
            case "up" -> new float[]{f, f4, f2, f3, f4, f2, f3, f4, f5, f, f4, f5};
            default -> new float[]{f, f1, f5, f3, f1, f5, f3, f1, f2, f, f1, f2};
        };
    }

    private static GeoCube priv_sbt(JsonObject var0, int var1, int var2, List<float[]> var3) {
        float[] afloat = priv_ubt(var0, "origin", new float[]{0.0F, 0.0F, 0.0F});
        float[] afloat1 = priv_ubt(var0, "size", new float[]{1.0F, 1.0F, 1.0F});
        float[] afloat2 = priv_ubt(var0, "pivot", (float[])afloat.clone());
        float[] afloat3 = priv_ubt(var0, "rotation", new float[]{0.0F, 0.0F, 0.0F});
        float f = var0.has("inflate") ? var0.get("inflate").getAsFloat() : 0.0F;
        boolean flag = var0.has("mirror") && var0.get("mirror").getAsBoolean();
        float f1 = afloat1[0] + f * 2.0F;
        float f2 = afloat1[1] + f * 2.0F;
        float f3 = afloat1[2] + f * 2.0F;
        float[] afloat4 = new float[]{
            -(afloat[0] - f + f1) / 16.0F,
            (afloat[1] - f) / 16.0F,
            (afloat[2] - f) / 16.0F,
            -(afloat[0] - f) / 16.0F,
            (afloat[1] - f + f2) / 16.0F,
            (afloat[2] - f + f3) / 16.0F
        };
        JsonObject jsonobject = null;
        float f4 = 0.0F;
        float f5 = 0.0F;
        if (var0.has("uv")) {
            JsonElement jsonelement = var0.get("uv");
            if (jsonelement.isJsonArray()) {
                f4 = jsonelement.getAsJsonArray().get(0).getAsFloat();
                f5 = jsonelement.getAsJsonArray().get(1).getAsFloat();
            } else if (jsonelement.isJsonObject()) {
                jsonobject = jsonelement.getAsJsonObject();
            }
        }

        boolean flag1 = f3 == 0.0F && jsonobject == null && priv_rbt(var3, priv_ibt("south", f4, f5, f1, f2, f3));
        ArrayList<GeoQuad> arraylist = new ArrayList<>(6);

        for (int i = 0; i < TEXTS.length; i++) {
            GeoQuad geoquad = priv_xbt(TEXTS[i], afloat4, FLOAT_VALUES[i], jsonobject, f4, f5, f1, f2, f3, var1, var2, flag, i == 1 && flag1);
            if (geoquad != null) {
                arraylist.add(geoquad);
            }
        }

        return new GeoCube(
            afloat1,
            new float[]{-afloat2[0], afloat2[1], afloat2[2]},
            new float[]{(float)Math.toRadians((double)(-afloat3[0])), (float)Math.toRadians((double)(-afloat3[1])), (float)Math.toRadians((double)afloat3[2])},
            arraylist.toArray(new GeoQuad[0])
        );
    }

    private static float[] priv_ibt(String var0, float var1, float var2, float var3, float var4, float var5) {
        return switch (var0) {
            case "north" -> new float[]{var1 + var5, var2 + var5, var1 + var5 + var3, var2 + var5 + var4};
            case "south" -> new float[]{var1 + 2.0F * var5 + var3, var2 + var5, var1 + 2.0F * var5 + 2.0F * var3, var2 + var5 + var4};
            case "east" -> new float[]{var1 + var5 + var3, var2 + var5, var1 + 2.0F * var5 + var3, var2 + var5 + var4};
            case "west" -> new float[]{var1, var2 + var5, var1 + var5, var2 + var5 + var4};
            case "up" -> new float[]{var1 + var5, var2, var1 + var5 + var3, var2 + var5};
            default -> new float[]{var1 + var5 + var3, var2, var1 + var5 + 2.0F * var3, var2 + var5};
        };
    }

    private static boolean priv_rbt(List<float[]> var0, float[] var1) {
        for (float[] afloat : var0) {
            if (var1[0] < afloat[2] && afloat[0] < var1[2] && var1[1] < afloat[3] && afloat[1] < var1[3]) {
                return true;
            }
        }

        return false;
    }

    private static GeoBone priv_zbt(JsonObject var0, int var1, int var2, List<float[]> var3) {
        float[] afloat = priv_ubt(var0, "pivot", new float[]{0.0F, 0.0F, 0.0F});
        GeoBone geobone = new GeoBone(var0.get("name").getAsString(), -afloat[0], afloat[1], afloat[2]);
        if (var0.has("rotation")) {
            JsonArray jsonarray = var0.getAsJsonArray("rotation");
            geobone.rotX = (float)Math.toRadians((double)(-jsonarray.get(0).getAsFloat()));
            geobone.rotY = (float)Math.toRadians((double)(-jsonarray.get(1).getAsFloat()));
            geobone.rotZ = (float)Math.toRadians((double)jsonarray.get(2).getAsFloat());
        }

        if (var0.has("cubes")) {
            for (JsonElement jsonelement : var0.getAsJsonArray("cubes")) {
                geobone.cubes.add(priv_sbt(jsonelement.getAsJsonObject(), var1, var2, var3));
            }
        }

        return geobone;
    }

    private static List<float[]> priv_qbt(JsonArray var0) {
        ArrayList arraylist = new ArrayList();

        for (JsonElement jsonelement : var0) {
            JsonObject jsonobject = jsonelement.getAsJsonObject();
            if (jsonobject.has("cubes")) {
                for (JsonElement jsonelement1 : jsonobject.getAsJsonArray("cubes")) {
                    JsonObject jsonobject1 = jsonelement1.getAsJsonObject();
                    if (jsonobject1.has("uv") && jsonobject1.get("uv").isJsonArray()) {
                        JsonArray jsonarray = jsonobject1.getAsJsonArray("uv");
                        float[] afloat = priv_ubt(jsonobject1, "size", new float[]{1.0F, 1.0F, 1.0F});
                        float f = jsonobject1.has("inflate") ? jsonobject1.get("inflate").getAsFloat() : 0.0F;
                        arraylist.add(
                            priv_ibt(
                                "north",
                                jsonarray.get(0).getAsFloat(),
                                jsonarray.get(1).getAsFloat(),
                                afloat[0] + f * 2.0F,
                                afloat[1] + f * 2.0F,
                                afloat[2] + f * 2.0F
                            )
                        );
                    }
                }
            }
        }

        return arraylist;
    }

    private static GeoQuad priv_xbt(
        String var0,
        float[] var1,
        float[] var2,
        JsonObject var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        int var9,
        int var10,
        boolean var11,
        boolean var12
    ) {
        int i = 0;
        float f;
        float f1;
        float f2;
        float f3;
        if (var3 != null) {
            if (!var3.has(var0)) {
                return null;
            }

            JsonObject jsonobject = var3.getAsJsonObject(var0);
            if (jsonobject.has("uv_rotation")) {
                int j = 0;

                try {
                    j = jsonobject.get("uv_rotation").getAsInt();
                } catch (Exception var24) {
                }

                if (j >= 0 && j < 360 && j % 90 == 0) {
                    i = j / 90;
                }
            }

            if (!jsonobject.has("uv") || !jsonobject.get("uv").isJsonArray() || jsonobject.getAsJsonArray("uv").size() < 2) {
                return null;
            }

            if (!jsonobject.has("uv_size") || !jsonobject.get("uv_size").isJsonArray() || jsonobject.getAsJsonArray("uv_size").size() < 2) {
                return null;
            }

            JsonArray jsonarray1 = jsonobject.getAsJsonArray("uv");
            JsonArray jsonarray = jsonobject.getAsJsonArray("uv_size");
            float f4 = jsonarray1.get(0).getAsFloat();
            float f5 = jsonarray1.get(1).getAsFloat();
            f = f4 / (float)var9;
            f1 = f5 / (float)var10;
            f2 = (f4 + jsonarray.get(0).getAsFloat()) / (float)var9;
            f3 = (f5 + jsonarray.get(1).getAsFloat()) / (float)var10;
        } else {
            String s = var0;
            boolean flag = var11;
            if (var12) {
                s = "north";
                flag = !var11;
            } else if (var11 && var0.equals("east")) {
                s = "west";
            } else if (var11 && var0.equals("west")) {
                s = "east";
            }

            float[] afloat2 = priv_ibt(s, var4, var5, var6, var7, var8);
            f = afloat2[flag ? 2 : 0] / (float)var9;
            f1 = afloat2[1] / (float)var10;
            f2 = afloat2[flag ? 0 : 2] / (float)var9;
            f3 = afloat2[3] / (float)var10;
        }

        float[] afloat = priv_ebt(var0, var1);
        float[] afloat1 = new float[]{f, f2, f2, f};
        float[] afloat3 = new float[]{f1, f1, f3, f3};
        if (i != 0) {
            float[] afloat4 = new float[4];
            float[] afloat5 = new float[4];

            for (int k = 0; k < 4; k++) {
                afloat4[k] = afloat1[(k + i) % 4];
                afloat5[k] = afloat3[(k + i) % 4];
            }

            afloat1 = afloat4;
            afloat3 = afloat5;
        }

        return new GeoQuad(afloat, afloat1, afloat3, var2[0], var2[1], var2[2]);
    }

    private static void priv_dbt(GeoModel var0, GeoBone var1, Set<GeoBone> var2) {
        if (var1 != null && var2.add(var1)) {
            var0.add(var1);

            for (GeoBone geobone : var1.children) {
                priv_dbt(var0, geobone, var2);
            }
        }
    }

    private static float[] priv_ubt(JsonObject var0, String var1, float[] var2) {
        if (var0 != null && var0.has(var1) && var0.get(var1).isJsonArray()) {
            JsonArray jsonarray = var0.getAsJsonArray(var1);
            if (jsonarray.size() < var2.length) {
                return var2;
            } else {
                float[] afloat = new float[var2.length];

                for (int i = 0; i < var2.length; i++) {
                    try {
                        float f = jsonarray.get(i).getAsFloat();
                        if (Float.isNaN(f) || Float.isInfinite(f)) {
                            f = var2[i];
                        }

                        afloat[i] = f;
                    } catch (Exception var7) {
                        afloat[i] = var2[i];
                    }
                }

                return afloat;
            }
        } else {
            return var2;
        }
    }
}
