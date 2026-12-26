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

    public static boolean remove(String text) {
        boolean flag = MAP.remove(text.toLowerCase()) != null;
        if (flag) {
            save();
        }

        return flag;
    }

    public static int size() {
        return MAP.size();
    }

    public static boolean put(String name, Vec3d pos, int clientColor1, String address, String registryKey) {
        String name2 = name.toLowerCase();
        boolean flag = MAP.containsKey(name2);
        MAP.put(name2, new Unnamed_Abg.All(name, pos, clientColor1, address == null ? "" : address, registryKey == null ? "" : registryKey));
        save();
        return flag;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (InputStreamReader inputStreamReader = new InputStreamReader(Files.newInputStream(PATH), StandardCharsets.UTF_8)) {
                for (JsonElement jsonElement : JsonParser.parseReader(inputStreamReader).getAsJsonArray()) {
                    JsonObject json = jsonElement.getAsJsonObject();
                    if (json.has("name") && json.has("x")) {
                        Vec3d pos = new Vec3d(json.get("x").getAsDouble(), json.get("y").getAsDouble(), json.get("z").getAsDouble());
                        int color = json.has("color") ? json.get("color").getAsInt() : -8630785;
                        String server = json.has("server") ? json.get("server").getAsString() : "";
                        String dim = json.has("dim") ? json.get("dim").getAsString() : "";
                        MAP.put(json.get("name").getAsString().toLowerCase(), new Unnamed_Abg.All(json.get("name").getAsString(), pos, color, server, dim));
                    }
                }
            } catch (Exception exception) {
                exception.printStackTrace();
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
        JsonArray jsonArray = new JsonArray();

        for (Unnamed_Abg.All all : MAP.values()) {
            JsonObject json = new JsonObject();
            json.addProperty("name", all.name());
            json.addProperty("x", all.pos().x);
            json.addProperty("y", all.pos().y);
            json.addProperty("z", all.pos().z);
            json.addProperty("color", all.color());
            json.addProperty("server", all.server());
            json.addProperty("dim", all.dim());
            jsonArray.add(json);
        }

        try {
            Files.createDirectories(PATH.getParent());

            try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter(Files.newOutputStream(PATH), StandardCharsets.UTF_8)) {
                GSON.toJson(jsonArray, outputStreamWriter);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static List<String> names() {
        ArrayList list = new ArrayList();

        for (Unnamed_Abg.All all : MAP.values()) {
            list.add(all.name());
        }

        return list;
    }

    public static List<Unnamed_Abg.All> all() {
        return List.copyOf(MAP.values());
    }

    public static boolean setColor(String text, int color) {
        String s = text.toLowerCase();
        Unnamed_Abg.All all = MAP.get(s);
        if (all == null) {
            return false;
        } else {
            MAP.put(s, new Unnamed_Abg.All(all.name(), all.pos(), color, all.server(), all.dim()));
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
