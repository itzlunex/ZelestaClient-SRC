package zelesta.topka.features.module.impl.render.cars;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class NamesHelper {
    private static final Map<String, NamesHelper.Spec> MAP = new LinkedHashMap<>();
    private static boolean flag;

    private static NamesHelper.Spec priv_vlc(JsonObject var0) {
        Vector3f vector3f = priv_flc(var0, "lo");
        Vector3f vector3f1 = priv_flc(var0, "hi");
        JsonObject jsonobject = var0.getAsJsonObject("wheels");
        NamesHelper.Wheel[] anameshelper$wheel = new NamesHelper.Wheel[4];
        String[] astring = new String[]{"fl", "fr", "rl", "rr"};

        for (int i = 0; i < 4; i++) {
            JsonObject jsonobject1 = jsonobject.getAsJsonObject(astring[i]);
            if (jsonobject1 != null) {
                anameshelper$wheel[i] = new NamesHelper.Wheel(
                    priv_flc(jsonobject1, "c"),
                    jsonobject1.get("r").getAsFloat(),
                    jsonobject1.get("w").getAsFloat(),
                    jsonobject1.has("a") ? priv_flc(jsonobject1, "a").normalize() : new Vector3f(1.0F, 0.0F, 0.0F)
                );
            }
        }

        NamesHelper.Wheel nameshelper$wheel = anameshelper$wheel[0];
        NamesHelper.Wheel nameshelper$wheel1 = anameshelper$wheel[2];
        float f = Math.abs(nameshelper$wheel.center().z - nameshelper$wheel1.center().z);
        float f1 = anameshelper$wheel[1] == null ? 0.0F : Math.abs(anameshelper$wheel[0].center().x - anameshelper$wheel[1].center().x);
        NamesHelper.Screen nameshelper$screen = null;
        if (var0.has("screen")) {
            JsonObject jsonobject2 = var0.getAsJsonObject("screen");
            nameshelper$screen = new NamesHelper.Screen(priv_flc(jsonobject2, "tl"), priv_flc(jsonobject2, "tr"), priv_flc(jsonobject2, "bl"));
        }

        ArrayList arraylist = new ArrayList();
        if (var0.has("mirrors")) {
            for (JsonElement jsonelement : var0.getAsJsonArray("mirrors")) {
                JsonObject jsonobject3 = jsonelement.getAsJsonObject();
                arraylist.add(
                    new NamesHelper.Mirror(
                        priv_flc(jsonobject3, "c"),
                        jsonobject3.get("w").getAsFloat(),
                        jsonobject3.get("h").getAsFloat(),
                        jsonobject3.get("yaw").getAsFloat(),
                        jsonobject3.get("fov").getAsFloat(),
                        jsonobject3.has("inner") && jsonobject3.get("inner").getAsBoolean(),
                        jsonobject3.has("tl") ? priv_flc(jsonobject3, "tl") : null,
                        jsonobject3.has("tl") ? priv_flc(jsonobject3, "tr") : null,
                        jsonobject3.has("tl") ? priv_flc(jsonobject3, "bl") : null
                    )
                );
            }
        }

        List list = priv_glc(var0, "exhaust");
        List list1 = priv_glc(var0, "tails");
        ArrayList arraylist1 = new ArrayList();
        if (var0.has("head")) {
            for (JsonElement jsonelement1 : var0.getAsJsonArray("head")) {
                JsonObject jsonobject4 = jsonelement1.getAsJsonObject();
                arraylist1.add(
                    new NamesHelper.Headlight(
                        priv_flc(jsonobject4, "p"),
                        priv_flc(jsonobject4, "d"),
                        jsonobject4.has("color") ? Integer.parseInt(jsonobject4.get("color").getAsString(), 16) : 16773856
                    )
                );
            }
        }

        ArrayList arraylist2 = new ArrayList();

        for (JsonElement jsonelement2 : var0.getAsJsonArray("paints")) {
            JsonObject jsonobject5 = jsonelement2.getAsJsonObject();
            arraylist2.add(
                new NamesHelper.Paint(jsonobject5.get("name").getAsString(), 0xFF000000 | Integer.parseInt(jsonobject5.get("color").getAsString(), 16))
            );
        }

        NamesHelper.CarKind nameshelper$carkind = NamesHelper.CarKind.valueOf(var0.get("kind").getAsString().toUpperCase(Locale.ROOT));
        return new NamesHelper.Spec(
            var0.get("id").getAsString(),
            var0.get("name").getAsString(),
            var0.get("line").getAsString(),
            nameshelper$carkind,
            vector3f,
            vector3f1,
            anameshelper$wheel,
            f,
            f1,
            priv_flc(var0, "seat"),
            priv_flc(var0, "eye"),
            priv_olc(var0, "steer"),
            priv_olc(var0, "fork"),
            priv_olc(var0, "swing"),
            priv_olc(var0, "crank"),
            nameshelper$screen,
            arraylist,
            list,
            arraylist1,
            list1,
            var0.get("engine").getAsString(),
            arraylist2,
            var0.has("turn") ? var0.get("turn").getAsFloat() : 32.0F,
            var0.has("camera") ? var0.get("camera").getAsFloat() : 1.0F,
            var0.has("reach") ? var0.get("reach").getAsFloat() : -0.7F,
            var0.has("grip") ? priv_flc(var0, "grip") : null,
            var0.has("steer_vis") ? var0.get("steer_vis").getAsFloat() : 30.0F,
            var0.has("rider") ? var0.get("rider").getAsFloat() : 1.0F,
            var0.has("rim") ? var0.get("rim").getAsFloat() : 0.18F,
            var0.has("grip_l") ? priv_flc(var0, "grip_l") : null,
            var0.has("grip_r") ? priv_flc(var0, "grip_r") : null,
            var0.has("credit") ? var0.get("credit").getAsString() : ""
        );
    }

    private static void priv_ulc() {
        if (!flag) {
            flag = true;

            try (InputStream inputstream = NamesHelper.class.getResourceAsStream("/assets/client/garage/vehicles.json")) {
                if (inputstream == null) {
                    throw new IllegalStateException("vehicles.json is missing");
                }

                JsonObject jsonobject = (JsonObject)new Gson().fromJson(new InputStreamReader(inputstream, StandardCharsets.UTF_8), JsonObject.class);

                for (JsonElement jsonelement : jsonobject.getAsJsonArray("vehicles")) {
                    NamesHelper.Spec nameshelper$spec = priv_vlc(jsonelement.getAsJsonObject());
                    MAP.put(nameshelper$spec.name(), nameshelper$spec);
                }
            } catch (Exception var7) {
                CarModels.LOGGER.error("Realistic Cars could not read its catalogue", var7);
            }
        }
    }

    private static Vector3f priv_flc(JsonObject var0, String var1) {
        return priv_plc(var0.getAsJsonArray(var1));
    }

    private static Vector3f priv_plc(JsonArray var0) {
        return new Vector3f(var0.get(0).getAsFloat(), var0.get(1).getAsFloat(), var0.get(2).getAsFloat());
    }

    private static List<Vector3f> priv_glc(JsonObject var0, String var1) {
        ArrayList arraylist = new ArrayList();
        if (var0.has(var1)) {
            for (JsonElement jsonelement : var0.getAsJsonArray(var1)) {
                arraylist.add(priv_plc(jsonelement.getAsJsonArray()));
            }
        }

        return arraylist;
    }

    private static NamesHelper.Crank priv_olc(JsonObject var0, String var1) {
        if (!var0.has(var1)) {
            return null;
        } else {
            JsonObject jsonobject = var0.getAsJsonObject(var1);
            return new NamesHelper.Crank(
                priv_flc(jsonobject, "p"), priv_flc(jsonobject, "a"), jsonobject.has("ratio") ? jsonobject.get("ratio").getAsFloat() : 1.0F
            );
        }
    }

    private NamesHelper() {
    }

    public static NamesHelper.Spec get(String var0) {
        priv_ulc();
        NamesHelper.Spec nameshelper$spec = MAP.get(var0);
        return nameshelper$spec != null ? nameshelper$spec : MAP.values().iterator().next();
    }

    public static List<String> names() {
        priv_ulc();
        return List.copyOf(MAP.keySet());
    }

    @Environment(EnvType.CLIENT)
    public static enum CarKind {
        CAR,
        MOTORBIKE,
        BICYCLE,
        QUAD;
    }

    @Environment(EnvType.CLIENT)
    public static record Crank(Vector3f pivot, Vector3f axis, float ratio) {
    }

    @Environment(EnvType.CLIENT)
    public static record Headlight(Vector3f position, Vector3f direction, int color) {
    }

    @Environment(EnvType.CLIENT)
    public static record Mirror(Vector3f center, float width, float height, float yaw, float fov, boolean inner, Vector3f tl, Vector3f tr, Vector3f bl) {
    }

    @Environment(EnvType.CLIENT)
    public static record Paint(String name, int color) {
    }

    @Environment(EnvType.CLIENT)
    public static record Screen(Vector3f topLeft, Vector3f topRight, Vector3f bottomLeft) {
        public Vector3f right() {
            return new Vector3f(this.topRight).sub(this.topLeft).normalize();
        }

        public Vector3f normal() {
            return this.down().cross(this.right(), new Vector3f()).normalize();
        }

        public float width() {
            return new Vector3f(this.topRight).sub(this.topLeft).length();
        }

        public Vector3f down() {
            return new Vector3f(this.bottomLeft).sub(this.topLeft).normalize();
        }

        public float height() {
            return new Vector3f(this.bottomLeft).sub(this.topLeft).length();
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Spec(
        String id,
        String name,
        String line,
        NamesHelper.CarKind kind,
        Vector3f lo,
        Vector3f hi,
        NamesHelper.Wheel[] wheels,
        float wheelbase,
        float track,
        Vector3f seat,
        Vector3f eye,
        NamesHelper.Crank steer,
        NamesHelper.Crank fork,
        NamesHelper.Crank swing,
        NamesHelper.Crank crank,
        NamesHelper.Screen screen,
        List<NamesHelper.Mirror> mirrors,
        List<Vector3f> exhausts,
        List<NamesHelper.Headlight> headlights,
        List<Vector3f> tails,
        String engine,
        List<NamesHelper.Paint> paints,
        float turnAngle,
        float cameraScale,
        float reach,
        Vector3f grip,
        float steerVisual,
        float riderScale,
        float rimRadius,
        Vector3f gripLeft,
        Vector3f gripRight,
        String credit
    ) {
        public float halfLength() {
            return Math.max(Math.abs(this.lo.z), Math.abs(this.hi.z));
        }

        public boolean x5() {
            return "x5".equals(this.id);
        }

        public float height() {
            return this.hi.y;
        }

        public boolean car() {
            return this.kind == NamesHelper.CarKind.CAR;
        }

        public boolean hasEngine() {
            return this.kind != NamesHelper.CarKind.BICYCLE;
        }

        public boolean bike() {
            return this.kind == NamesHelper.CarKind.MOTORBIKE || this.kind == NamesHelper.CarKind.BICYCLE;
        }

        public float halfWidth() {
            return Math.max(Math.abs(this.lo.x), Math.abs(this.hi.x));
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Wheel(Vector3f center, float radius, float halfWidth, Vector3f axle) {
    }
}
