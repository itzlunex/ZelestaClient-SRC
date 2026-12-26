package zelesta.topka.unsorted;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class Unnamed_Abg {
    private static final Path PATH = ConfigPaths.ROOT.resolve("waypoints.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Unnamed_Abg.All> MAP = new ConcurrentHashMap<>();

    private Unnamed_Abg() {
    }

    public static boolean remove(String var0) {
        boolean flag = MAP.remove(var0.toLowerCase()) != null;
        if (flag) {
            save();
        }

        return flag;
    }

    public static int size() {
        return MAP.size();
    }

    public static boolean put(String var0, Vec3d var1, int var2, String var3, String var4) {
        String s = var0.toLowerCase();
        boolean flag = MAP.containsKey(s);
        MAP.put(s, new Unnamed_Abg.All(var0, var1, var2, var3 == null ? "" : var3, var4 == null ? "" : var4));
        save();
        return flag;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (InputStreamReader inputstreamreader = new InputStreamReader(Files.newInputStream(PATH), StandardCharsets.UTF_8)) {
                for (JsonElement jsonelement : JsonParser.parseReader(inputstreamreader).getAsJsonArray()) {
                    JsonObject jsonobject = jsonelement.getAsJsonObject();
                    if (jsonobject.has("name") && jsonobject.has("x")) {
                        Vec3d vec3d = new Vec3d(jsonobject.get("x").getAsDouble(), jsonobject.get("y").getAsDouble(), jsonobject.get("z").getAsDouble());
                        int i = jsonobject.has("color") ? jsonobject.get("color").getAsInt() : -8630785;
                        String s = jsonobject.has("server") ? jsonobject.get("server").getAsString() : "";
                        String s1 = jsonobject.has("dim") ? jsonobject.get("dim").getAsString() : "";
                        MAP.put(jsonobject.get("name").getAsString().toLowerCase(), new Unnamed_Abg.All(jsonobject.get("name").getAsString(), vec3d, i, s, s1));
                    }
                }
            } catch (Exception var10) {
                var10.printStackTrace();
            }
        }
    }

    public static void clear() {
        MAP.clear();
        save();
    }

    public static boolean isEmpty() {
        return MAP.isEmpty();
    }

    public static synchronized void save() {
        JsonArray jsonarray = new JsonArray();

        for (Unnamed_Abg.All unnamed_abg$all : MAP.values()) {
            JsonObject jsonobject = new JsonObject();
            jsonobject.addProperty("name", unnamed_abg$all.name());
            jsonobject.addProperty("x", unnamed_abg$all.pos().x);
            jsonobject.addProperty("y", unnamed_abg$all.pos().y);
            jsonobject.addProperty("z", unnamed_abg$all.pos().z);
            jsonobject.addProperty("color", unnamed_abg$all.color());
            jsonobject.addProperty("server", unnamed_abg$all.server());
            jsonobject.addProperty("dim", unnamed_abg$all.dim());
            jsonarray.add(jsonobject);
        }

        try {
            Files.createDirectories(PATH.getParent());

            try (OutputStreamWriter outputstreamwriter = new OutputStreamWriter(Files.newOutputStream(PATH), StandardCharsets.UTF_8)) {
                GSON.toJson(jsonarray, outputstreamwriter);
            }
        } catch (Exception var6) {
            var6.printStackTrace();
        }
    }

    public static List<String> names() {
        ArrayList arraylist = new ArrayList();

        for (Unnamed_Abg.All unnamed_abg$all : MAP.values()) {
            arraylist.add(unnamed_abg$all.name());
        }

        return arraylist;
    }

    public static List<Unnamed_Abg.All> all() {
        return List.copyOf(MAP.values());
    }

    public static boolean setColor(String var0, int var1) {
        String s = var0.toLowerCase();
        Unnamed_Abg.All unnamed_abg$all = MAP.get(s);
        if (unnamed_abg$all == null) {
            return false;
        } else {
            MAP.put(s, new Unnamed_Abg.All(unnamed_abg$all.name(), unnamed_abg$all.pos(), var1, unnamed_abg$all.server(), unnamed_abg$all.dim()));
            save();
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record All(String name, Vec3d pos, int color, String server, String dim) {
        public All(String var1, Vec3d var2, int var3) {
            this(var1, var2, var3, "", "");
        }
    }
}
