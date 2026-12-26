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

    public static GeoModel parse(String text) {
        if (text != null && !text.trim().isEmpty() && !text.trim().equals("{}")) {
            try {
                JsonElement jsonElement = JsonParser.parseString(text);
                return !jsonElement.isJsonObject() ? new GeoModel() : parse(jsonElement.getAsJsonObject());
            } catch (Exception exception) {
                LOGGER.warn("Failed to parse geo model json: {}", exception.getMessage());
                return new GeoModel();
            }
        } else {
            return new GeoModel();
        }
    }

    public static GeoModel parse(JsonObject json) {
        try {
            if (json != null && json.has("minecraft:geometry")) {
                JsonElement jsonElement = json.get("minecraft:geometry");
                if (jsonElement.isJsonArray() && !jsonElement.getAsJsonArray().isEmpty()) {
                    JsonElement jsonElement2 = jsonElement.getAsJsonArray().get(0);
                    if (!jsonElement2.isJsonObject()) {
                        return new GeoModel();
                    } else {
                        JsonObject json2 = jsonElement2.getAsJsonObject();
                        JsonObject description = json2.has("description") && json2.get("description").isJsonObject()
                            ? json2.getAsJsonObject("description")
                            : null;
                        int textureWidth = 64;
                        int textureHeight = 64;
                        if (description != null) {
                            if (description.has("texture_width") && description.get("texture_width").isJsonPrimitive()) {
                                try {
                                    textureWidth = description.get("texture_width").getAsInt();
                                } catch (Exception exception) {
                                }
                            }

                            if (description.has("texture_height") && description.get("texture_height").isJsonPrimitive()) {
                                try {
                                    textureHeight = description.get("texture_height").getAsInt();
                                } catch (Exception exception) {
                                }
                            }
                        }

                        if (textureWidth <= 0 || textureWidth > 8192) {
                            textureWidth = 64;
                        }

                        if (textureHeight <= 0 || textureHeight > 8192) {
                            textureHeight = 64;
                        }

                        GeoModel geoModel = new GeoModel();
                        if (json2.has("bones") && json2.get("bones").isJsonArray()) {
                            JsonArray bones = json2.getAsJsonArray("bones");
                            List list = collectOverlaps(bones);
                            HashMap map = new HashMap();
                            ArrayList list2 = new ArrayList(bones.size());

                            for (JsonElement bone : bones) {
                                if (bone.isJsonObject()) {
                                    GeoBone bone2 = parseBone(bone.getAsJsonObject(), textureWidth, textureHeight, list);
                                    if (bone2 != null && bone2.name != null) {
                                        map.put(bone2.name, bone2);
                                        list2.add(bone2);
                                    }
                                }
                            }

                            for (int k = 0; k < bones.size(); k++) {
                                JsonElement jsonElement3 = bones.get(k);
                                if (jsonElement3.isJsonObject()) {
                                    JsonObject json3 = jsonElement3.getAsJsonObject();
                                    if (json3.has("name") && json3.get("name").isJsonPrimitive()) {
                                        GeoBone geoBone = (GeoBone)map.get(json3.get("name").getAsString());
                                        if (geoBone != null) {
                                            GeoBone parent = json3.has("parent")
                                                    && !json3.get("parent").isJsonNull()
                                                    && json3.get("parent").isJsonPrimitive()
                                                ? (GeoBone)map.get(json3.get("parent").getAsString())
                                                : null;
                                            if (parent != null && parent != geoBone) {
                                                parent.children.add(geoBone);
                                                geoBone.parent = parent;
                                            } else {
                                                geoModel.roots.add(geoBone);
                                            }
                                        }
                                    }
                                }
                            }

                            Set set = Collections.newSetFromMap(new IdentityHashMap());

                            for (GeoBone root : geoModel.roots) {
                                addBoneRecursive(geoModel, root, set);
                            }

                            QuadSplitter.separate(geoModel);
                            geoModel.captureBasePose();
                            return geoModel;
                        } else {
                            return geoModel;
                        }
                    }
                } else {
                    return new GeoModel();
                }
            } else {
                return new GeoModel();
            }
        } catch (Exception exception) {
            LOGGER.warn("Error building GeoModel from json: {}", exception.getMessage());
            return new GeoModel();
        }
    }

    private static float[] adjustUv(String text, float[] var1) {
        float f = var1[0];
        float f1 = var1[1];
        float f2 = var1[2];
        float f3 = var1[3];
        float f4 = var1[4];
        float f5 = var1[5];

        return switch (text) {
            case "north" -> new float[]{f, f4, f2, f3, f4, f2, f3, f1, f2, f, f1, f2};
            case "south" -> new float[]{f3, f4, f5, f, f4, f5, f, f1, f5, f3, f1, f5};
            case "east" -> new float[]{f3, f4, f2, f3, f4, f5, f3, f1, f5, f3, f1, f2};
            case "west" -> new float[]{f, f4, f5, f, f4, f2, f, f1, f2, f, f1, f5};
            case "up" -> new float[]{f, f4, f2, f3, f4, f2, f3, f4, f5, f, f4, f5};
            default -> new float[]{f, f1, f5, f3, f1, f5, f3, f1, f2, f, f1, f2};
        };
    }

    private static GeoCube parseCube(JsonObject cube, int textureWidth, int textureHeight, List<float[]> list) {
        float[] afloat = floatArrayOr(cube, "origin", new float[]{0.0F, 0.0F, 0.0F});
        float[] afloat1 = floatArrayOr(cube, "size", new float[]{1.0F, 1.0F, 1.0F});
        float[] afloat2 = floatArrayOr(cube, "pivot", (float[])afloat.clone());
        float[] afloat3 = floatArrayOr(cube, "rotation", new float[]{0.0F, 0.0F, 0.0F});
        float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0.0F;
        boolean flag = cube.has("mirror") && cube.get("mirror").getAsBoolean();
        float f1 = afloat1[0] + inflate * 2.0F;
        float f2 = afloat1[1] + inflate * 2.0F;
        float f3 = afloat1[2] + inflate * 2.0F;
        float[] afloat4 = new float[]{
            -(afloat[0] - inflate + f1) / 16.0F,
            (afloat[1] - inflate) / 16.0F,
            (afloat[2] - inflate) / 16.0F,
            -(afloat[0] - inflate) / 16.0F,
            (afloat[1] - inflate + f2) / 16.0F,
            (afloat[2] - inflate + f3) / 16.0F
        };
        JsonObject uv = null;
        float f4 = 0.0F;
        float f5 = 0.0F;
        if (cube.has("uv")) {
            JsonElement uv2 = cube.get("uv");
            if (uv2.isJsonArray()) {
                f4 = uv2.getAsJsonArray().get(0).getAsFloat();
                f5 = uv2.getAsJsonArray().get(1).getAsFloat();
            } else if (uv2.isJsonObject()) {
                uv = uv2.getAsJsonObject();
            }
        }

        boolean flag1 = f3 == 0.0F && uv == null && overlapsAny(list, boxFaceUv("south", f4, f5, f1, f2, f3));
        ArrayList<GeoQuad> list2 = new ArrayList<>(6);

        for (int i = 0; i < TEXTS.length; i++) {
            GeoQuad quad = createQuad(TEXTS[i], afloat4, FLOAT_VALUES[i], uv, f4, f5, f1, f2, f3, textureWidth, textureHeight, flag, i == 1 && flag1);
            if (quad != null) {
                list2.add(quad);
            }
        }

        return new GeoCube(
            afloat1,
            new float[]{-afloat2[0], afloat2[1], afloat2[2]},
            new float[]{(float)Math.toRadians((double)(-afloat3[0])), (float)Math.toRadians((double)(-afloat3[1])), (float)Math.toRadians((double)afloat3[2])},
            list2.toArray(new GeoQuad[0])
        );
    }

    private static float[] boxFaceUv(String text, float var1, float var2, float var3, float var4, float var5) {
        return switch (text) {
            case "north" -> new float[]{var1 + var5, var2 + var5, var1 + var5 + var3, var2 + var5 + var4};
            case "south" -> new float[]{var1 + 2.0F * var5 + var3, var2 + var5, var1 + 2.0F * var5 + 2.0F * var3, var2 + var5 + var4};
            case "east" -> new float[]{var1 + var5 + var3, var2 + var5, var1 + 2.0F * var5 + var3, var2 + var5 + var4};
            case "west" -> new float[]{var1, var2 + var5, var1 + var5, var2 + var5 + var4};
            case "up" -> new float[]{var1 + var5, var2, var1 + var5 + var3, var2 + var5};
            default -> new float[]{var1 + var5 + var3, var2, var1 + var5 + 2.0F * var3, var2 + var5};
        };
    }

    private static boolean overlapsAny(List<float[]> list, float[] var1) {
        for (float[] afloat : list) {
            if (var1[0] < afloat[2] && afloat[0] < var1[2] && var1[1] < afloat[3] && afloat[1] < var1[3]) {
                return true;
            }
        }

        return false;
    }

    private static GeoBone parseBone(JsonObject cube, int textureWidth, int textureHeight, List<float[]> list) {
        float[] afloat = floatArrayOr(cube, "pivot", new float[]{0.0F, 0.0F, 0.0F});
        GeoBone geoBone = new GeoBone(cube.get("name").getAsString(), -afloat[0], afloat[1], afloat[2]);
        if (cube.has("rotation")) {
            JsonArray rotation = cube.getAsJsonArray("rotation");
            geoBone.rotX = (float)Math.toRadians((double)(-rotation.get(0).getAsFloat()));
            geoBone.rotY = (float)Math.toRadians((double)(-rotation.get(1).getAsFloat()));
            geoBone.rotZ = (float)Math.toRadians((double)rotation.get(2).getAsFloat());
        }

        if (cube.has("cubes")) {
            for (JsonElement cube2 : cube.getAsJsonArray("cubes")) {
                geoBone.cubes.add(parseCube(cube2.getAsJsonObject(), textureWidth, textureHeight, list));
            }
        }

        return geoBone;
    }

    private static List<float[]> collectOverlaps(JsonArray bones) {
        ArrayList list = new ArrayList();

        for (JsonElement bone : bones) {
            JsonObject bone2 = bone.getAsJsonObject();
            if (bone2.has("cubes")) {
                for (JsonElement cube : bone2.getAsJsonArray("cubes")) {
                    JsonObject cube2 = cube.getAsJsonObject();
                    if (cube2.has("uv") && cube2.get("uv").isJsonArray()) {
                        JsonArray uv = cube2.getAsJsonArray("uv");
                        float[] afloat = floatArrayOr(cube2, "size", new float[]{1.0F, 1.0F, 1.0F});
                        float inflate = cube2.has("inflate") ? cube2.get("inflate").getAsFloat() : 0.0F;
                        list.add(
                            boxFaceUv(
                                "north",
                                uv.get(0).getAsFloat(),
                                uv.get(1).getAsFloat(),
                                afloat[0] + inflate * 2.0F,
                                afloat[1] + inflate * 2.0F,
                                afloat[2] + inflate * 2.0F
                            )
                        );
                    }
                }
            }
        }

        return list;
    }

    private static GeoQuad createQuad(
        String text,
        float[] var1,
        float[] var2,
        JsonObject uv,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        int textureWidth,
        int textureHeight,
        boolean var11,
        boolean var12
    ) {
        int i = 0;
        float f;
        float f1;
        float f2;
        float f3;
        if (uv != null) {
            if (!uv.has(text)) {
                return null;
            }

            JsonObject asJsonObject = uv.getAsJsonObject(text);
            if (asJsonObject.has("uv_rotation")) {
                int uvRotation = 0;

                try {
                    uvRotation = asJsonObject.get("uv_rotation").getAsInt();
                } catch (Exception exception) {
                }

                if (uvRotation >= 0 && uvRotation < 360 && uvRotation % 90 == 0) {
                    i = uvRotation / 90;
                }
            }

            if (!asJsonObject.has("uv") || !asJsonObject.get("uv").isJsonArray() || asJsonObject.getAsJsonArray("uv").size() < 2) {
                return null;
            }

            if (!asJsonObject.has("uv_size") || !asJsonObject.get("uv_size").isJsonArray() || asJsonObject.getAsJsonArray("uv_size").size() < 2) {
                return null;
            }

            JsonArray uv2 = asJsonObject.getAsJsonArray("uv");
            JsonArray uvSize = asJsonObject.getAsJsonArray("uv_size");
            float f4 = uv2.get(0).getAsFloat();
            float f5 = uv2.get(1).getAsFloat();
            f = f4 / (float)textureWidth;
            f1 = f5 / (float)textureHeight;
            f2 = (f4 + uvSize.get(0).getAsFloat()) / (float)textureWidth;
            f3 = (f5 + uvSize.get(1).getAsFloat()) / (float)textureHeight;
        } else {
            String text2 = text;
            boolean flag = var11;
            if (var12) {
                text2 = "north";
                flag = !var11;
            } else if (var11 && text.equals("east")) {
                text2 = "west";
            } else if (var11 && text.equals("west")) {
                text2 = "east";
            }

            float[] afloat2 = boxFaceUv(text2, var4, var5, var6, var7, var8);
            f = afloat2[flag ? 2 : 0] / (float)textureWidth;
            f1 = afloat2[1] / (float)textureHeight;
            f2 = afloat2[flag ? 0 : 2] / (float)textureWidth;
            f3 = afloat2[3] / (float)textureHeight;
        }

        float[] positions = adjustUv(text, var1);
        float[] u = new float[]{f, f2, f2, f};
        float[] v = new float[]{f1, f1, f3, f3};
        if (i != 0) {
            float[] u2 = new float[4];
            float[] v2 = new float[4];

            for (int k = 0; k < 4; k++) {
                u2[k] = u[(k + i) % 4];
                v2[k] = v[(k + i) % 4];
            }

            u = u2;
            v = v2;
        }

        return new GeoQuad(positions, u, v, var2[0], var2[1], var2[2]);
    }

    private static void addBoneRecursive(GeoModel geoModel, GeoBone root, Set<GeoBone> set) {
        if (root != null && set.add(root)) {
            geoModel.add(root);

            for (GeoBone root2 : root.children) {
                addBoneRecursive(geoModel, root2, set);
            }
        }
    }

    private static float[] floatArrayOr(JsonObject cube, String text, float[] var2) {
        if (cube != null && cube.has(text) && cube.get(text).isJsonArray()) {
            JsonArray asJsonArray = cube.getAsJsonArray(text);
            if (asJsonArray.size() < var2.length) {
                return var2;
            } else {
                float[] afloat = new float[var2.length];

                for (int i = 0; i < var2.length; i++) {
                    try {
                        float f = asJsonArray.get(i).getAsFloat();
                        if (Float.isNaN(f) || Float.isInfinite(f)) {
                            f = var2[i];
                        }

                        afloat[i] = f;
                    } catch (Exception exception) {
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
