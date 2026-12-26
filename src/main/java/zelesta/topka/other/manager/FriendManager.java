package zelesta.topka.other.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@Environment(EnvType.CLIENT)
public class FriendManager {
    private static final Path PATH = ConfigPaths.ROOT.resolve("friends.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Set<String> set = new HashSet<>();

    public boolean remove(String nameForScoreboard) {
        boolean flag = this.set.remove(nameForScoreboard.toLowerCase());
        if (flag) {
            this.save();
        }

        return flag;
    }

    public boolean add(String nameForScoreboard) {
        boolean flag = this.set.add(nameForScoreboard.toLowerCase());
        if (flag) {
            this.save();
        }

        return flag;
    }

    public void init() {
        this.load();
        Client.eventHandler().subscribe(this);
    }

    public boolean isFriend(String nameForScoreboard) {
        return this.set.contains(nameForScoreboard.toLowerCase());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.load();
    }

    public Set<String> getFriends() {
        return Collections.unmodifiableSet(this.set);
    }

    private void load() {
        if (Files.exists(PATH)) {
            try (InputStreamReader inputStreamReader = new InputStreamReader(new FileInputStream(PATH.toFile()), StandardCharsets.UTF_8)) {
                JsonArray reader = JsonParser.parseReader(inputStreamReader).getAsJsonArray();
                this.set.clear();
                reader.forEach(jsonElement -> this.set.add(jsonElement.getAsString().toLowerCase()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    private void save() {
        JsonArray jsonArray = new JsonArray();
        this.set.forEach(jsonArray::add);

        try {
            Files.createDirectories(PATH.getParent());

            try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(PATH.toFile()), StandardCharsets.UTF_8)) {
                GSON.toJson(jsonArray, outputStreamWriter);
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }
}
