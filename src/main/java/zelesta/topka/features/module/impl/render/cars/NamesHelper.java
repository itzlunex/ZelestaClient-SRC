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

    private static NamesHelper.Spec parseSpec(JsonObject asJsonObject) {
        Vector3f vector = readVector(asJsonObject, "lo");
        Vector3f vector2 = readVector(asJsonObject, "hi");
        JsonObject wheels = asJsonObject.getAsJsonObject("wheels");
        NamesHelper.Wheel[] wheels2 = new NamesHelper.Wheel[4];
        String[] astring = new String[]{"fl", "fr", "rl", "rr"};

        for (int i = 0; i < 4; i++) {
            JsonObject asJsonObject2 = wheels.getAsJsonObject(astring[i]);
            if (asJsonObject2 != null) {
                wheels2[i] = new NamesHelper.Wheel(
                    readVector(asJsonObject2, "c"),
                    asJsonObject2.get("r").getAsFloat(),
                    asJsonObject2.get("w").getAsFloat(),
                    asJsonObject2.has("a") ? readVector(asJsonObject2, "a").normalize() : new Vector3f(1.0F, 0.0F, 0.0F)
                );
            }
        }

        NamesHelper.Wheel wheel = wheels2[0];
        NamesHelper.Wheel wheel2 = wheels2[2];
        float deltaZ = Math.abs(wheel.center().z - wheel2.center().z);
        float deltaX = wheels2[1] == null ? 0.0F : Math.abs(wheels2[0].center().x - wheels2[1].center().x);
        NamesHelper.Screen screen = null;
        if (asJsonObject.has("screen")) {
            JsonObject screen2 = asJsonObject.getAsJsonObject("screen");
            screen = new NamesHelper.Screen(readVector(screen2, "tl"), readVector(screen2, "tr"), readVector(screen2, "bl"));
        }

        ArrayList mirrors = new ArrayList();
        if (asJsonObject.has("mirrors")) {
            for (JsonElement mirror : asJsonObject.getAsJsonArray("mirrors")) {
                JsonObject asJsonObject2 = mirror.getAsJsonObject();
                mirrors.add(
                    new NamesHelper.Mirror(
                        readVector(asJsonObject2, "c"),
                        asJsonObject2.get("w").getAsFloat(),
                        asJsonObject2.get("h").getAsFloat(),
                        asJsonObject2.get("yaw").getAsFloat(),
                        asJsonObject2.get("fov").getAsFloat(),
                        asJsonObject2.has("inner") && asJsonObject2.get("inner").getAsBoolean(),
                        asJsonObject2.has("tl") ? readVector(asJsonObject2, "tl") : null,
                        asJsonObject2.has("tl") ? readVector(asJsonObject2, "tr") : null,
                        asJsonObject2.has("tl") ? readVector(asJsonObject2, "bl") : null
                    )
                );
            }
        }

        List vectorList = readVectorList(asJsonObject, "exhaust");
        List vectorList2 = readVectorList(asJsonObject, "tails");
        ArrayList headlights = new ArrayList();
        if (asJsonObject.has("head")) {
            for (JsonElement jsonElement : asJsonObject.getAsJsonArray("head")) {
                JsonObject asJsonObject2 = jsonElement.getAsJsonObject();
                headlights.add(
                    new NamesHelper.Headlight(
                        readVector(asJsonObject2, "p"),
                        readVector(asJsonObject2, "d"),
                        asJsonObject2.has("color") ? Integer.parseInt(asJsonObject2.get("color").getAsString(), 16) : 16773856
                    )
                );
            }
        }

        ArrayList paints = new ArrayList();

        for (JsonElement paint : asJsonObject.getAsJsonArray("paints")) {
            JsonObject paint2 = paint.getAsJsonObject();
            paints.add(
                new NamesHelper.Paint(paint2.get("name").getAsString(), 0xFF000000 | Integer.parseInt(paint2.get("color").getAsString(), 16))
            );
        }

        NamesHelper.CarKind kind = NamesHelper.CarKind.valueOf(asJsonObject.get("kind").getAsString().toUpperCase(Locale.ROOT));
        return new NamesHelper.Spec(
            asJsonObject.get("id").getAsString(),
            asJsonObject.get("name").getAsString(),
            asJsonObject.get("line").getAsString(),
            kind,
            vector,
            vector2,
            wheels2,
            deltaZ,
            deltaX,
            readVector(asJsonObject, "seat"),
            readVector(asJsonObject, "eye"),
            readCrank(asJsonObject, "steer"),
            readCrank(asJsonObject, "fork"),
            readCrank(asJsonObject, "swing"),
            readCrank(asJsonObject, "crank"),
            screen,
            mirrors,
            vectorList,
            headlights,
            vectorList2,
            asJsonObject.get("engine").getAsString(),
            paints,
            asJsonObject.has("turn") ? asJsonObject.get("turn").getAsFloat() : 32.0F,
            asJsonObject.has("camera") ? asJsonObject.get("camera").getAsFloat() : 1.0F,
            asJsonObject.has("reach") ? asJsonObject.get("reach").getAsFloat() : -0.7F,
            asJsonObject.has("grip") ? readVector(asJsonObject, "grip") : null,
            asJsonObject.has("steer_vis") ? asJsonObject.get("steer_vis").getAsFloat() : 30.0F,
            asJsonObject.has("rider") ? asJsonObject.get("rider").getAsFloat() : 1.0F,
            asJsonObject.has("rim") ? asJsonObject.get("rim").getAsFloat() : 0.18F,
            asJsonObject.has("grip_l") ? readVector(asJsonObject, "grip_l") : null,
            asJsonObject.has("grip_r") ? readVector(asJsonObject, "grip_r") : null,
            asJsonObject.has("credit") ? asJsonObject.get("credit").getAsString() : ""
        );
    }

    private static void loadSpecs() {
        if (!flag) {
            flag = true;

            try (InputStream resourceAsStream = NamesHelper.class.getResourceAsStream("/assets/client/garage/vehicles.json")) {
                if (resourceAsStream == null) {
                    throw new IllegalStateException("vehicles.json is missing");
                }

                JsonObject json = (JsonObject)new Gson().fromJson(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8), JsonObject.class);

                for (JsonElement vehicle : json.getAsJsonArray("vehicles")) {
                    NamesHelper.Spec spec = parseSpec(vehicle.getAsJsonObject());
                    MAP.put(spec.name(), spec);
                }
            } catch (Exception exception) {
                CarModels.LOGGER.error("Realistic Cars could not read its catalogue", exception);
            }
        }
    }

    private static Vector3f readVector(JsonObject json, String text) {
        return toVector(json.getAsJsonArray(text));
    }

    private static Vector3f toVector(JsonArray asJsonArray) {
        return new Vector3f(asJsonArray.get(0).getAsFloat(), asJsonArray.get(1).getAsFloat(), asJsonArray.get(2).getAsFloat());
    }

    private static List<Vector3f> readVectorList(JsonObject vehicle, String text) {
        ArrayList list = new ArrayList();
        if (vehicle.has(text)) {
            for (JsonElement jsonElement : vehicle.getAsJsonArray(text)) {
                list.add(toVector(jsonElement.getAsJsonArray()));
            }
        }

        return list;
    }

    private static NamesHelper.Crank readCrank(JsonObject vehicle, String text) {
        if (!vehicle.has(text)) {
            return null;
        } else {
            JsonObject asJsonObject = vehicle.getAsJsonObject(text);
            return new NamesHelper.Crank(
                readVector(asJsonObject, "p"), readVector(asJsonObject, "a"), asJsonObject.has("ratio") ? asJsonObject.get("ratio").getAsFloat() : 1.0F
            );
        }
    }

    private NamesHelper() {
    }

    public static NamesHelper.Spec get(String style) {
        loadSpecs();
        NamesHelper.Spec spec = MAP.get(style);
        return spec != null ? spec : MAP.values().iterator().next();
    }

    public static List<String> names() {
        loadSpecs();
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
