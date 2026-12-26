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

    public boolean remove(String var1) {
        boolean flag = this.set.remove(var1.toLowerCase());
        if (flag) {
            this.priv_iob();
        }

        return flag;
    }

    public boolean add(String var1) {
        boolean flag = this.set.add(var1.toLowerCase());
        if (flag) {
            this.priv_iob();
        }

        return flag;
    }

    public void init() {
        this.priv_uob();
        Client.eventHandler().subscribe(this);
    }

    public boolean isFriend(String var1) {
        return this.set.contains(var1.toLowerCase());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_uob();
    }

    public Set<String> getFriends() {
        return Collections.unmodifiableSet(this.set);
    }

    private void priv_uob() {
        if (Files.exists(PATH)) {
            try (InputStreamReader inputstreamreader = new InputStreamReader(new FileInputStream(PATH.toFile()), StandardCharsets.UTF_8)) {
                JsonArray jsonarray = JsonParser.parseReader(inputstreamreader).getAsJsonArray();
                this.set.clear();
                jsonarray.forEach(var1x -> this.set.add(var1x.getAsString().toLowerCase()));
            } catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    private void priv_iob() {
        JsonArray jsonarray = new JsonArray();
        this.set.forEach(jsonarray::add);

        try {
            Files.createDirectories(PATH.getParent());

            try (OutputStreamWriter outputstreamwriter = new OutputStreamWriter(new FileOutputStream(PATH.toFile()), StandardCharsets.UTF_8)) {
                GSON.toJson(jsonarray, outputstreamwriter);
            }
        } catch (IOException var7) {
            var7.printStackTrace();
        }
    }
}
