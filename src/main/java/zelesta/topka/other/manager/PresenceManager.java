package zelesta.topka.other.manager;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import zelesta.topka.features.module.impl.render.NameTag;

@Environment(EnvType.CLIENT)
public final class PresenceManager {
    private static final URI URI = java.net.URI.create("https://zelesta.win/api/v1/launcher/presence");
    private static final int INT_VALUE = 128;
    private static final long LONG_VALUE = Duration.ofSeconds(6L).toNanos();
    private static final long LONG_VALUE_2 = Duration.ofSeconds(12L).toNanos();
    private static final long LONG_VALUE_3 = Duration.ofSeconds(28L).toNanos();
    private static PresenceManager presenceManager;
    private final String text;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).build();
    private ClientWorld world;
    private boolean flag;
    private UUID uuid;
    private Set<UUID> now = Set.of();
    private long longValue;
    private long lastTime;
    private long longValue3;
    private long viewVersion2;
    private long lastTime2;
    private PresenceManager.Data_dv dataDv;

    private PresenceManager(String text) {
        this.text = text;
        this.lastTime2 = System.nanoTime();
    }

    public static void register() {
        String text = System.getenv("ZLS_PRESENCE_SESSION");
        if (text != null && !text.isBlank()) {
            presenceManager = new PresenceManager(text);
            ClientTickEvents.END_CLIENT_TICK.register(presenceManager::update);
        }
    }

    private CompletableFuture<Set<UUID>> queryOnline(MinecraftClient client) {
        JsonArray nearby = new JsonArray();
        if (this.flag && client.getNetworkHandler() != null) {
            this.world
                .getPlayers()
                .stream()
                .filter(player -> player != client.player && client.getNetworkHandler().getPlayerListEntry(player.getUuid()) != null)
                .sorted(Comparator.comparingDouble(player -> player.squaredDistanceTo(client.player)))
                .limit(128L)
                .forEach(player -> nearby.add(player.getUuid().toString()));
        }

        JsonObject json = new JsonObject();
        json.addProperty("sequence", ++this.longValue3);
        if (this.uuid == null) {
            json.add("publish", JsonNull.INSTANCE);
        } else {
            json.addProperty("publish", this.uuid.toString());
        }

        json.add("nearby", nearby);
        Builder builder = HttpRequest.newBuilder(URI).timeout(Duration.ofSeconds(4L)).header("Content-Type", "application/json");
        String text = this.text;
        HttpRequest request = builder.header("Authorization", "Bearer " + text).POST(BodyPublishers.ofString(json.toString())).build();
        return this.httpClient.sendAsync(request, BodyHandlers.ofString()).thenApply(PresenceManager::parseResponse).exceptionally(throwable -> null);
    }

    private void update(MinecraftClient client) {
        NameTag nameTag = NameTag.get();
        boolean flagx = client.world != null && client.player != null && nameTag.isEnabled() && nameTag.zelestaBadges.getValue();
        UUID uuid = flagx && !nameTag.anonymous.getValue() ? client.player.getUuid() : null;
        long lastTime = System.nanoTime();
        if (this.world != client.world || this.flag != flagx) {
            this.world = client.world;
            this.flag = flagx;
            this.now = Set.of();
            this.viewVersion2++;
            this.lastTime = lastTime;
        }

        if (!Objects.equals(this.uuid, uuid)) {
            this.uuid = uuid;
            this.lastTime = lastTime;
        }

        if (this.dataDv != null) {
            if (!this.dataDv.response().isDone()) {
                return;
            }

            Set now = this.dataDv.response().getNow(null);
            if (now != null) {
                if (!this.dataDv.published()) {
                    this.lastTime2 = lastTime;
                }

                if (this.dataDv.viewVersion() == this.viewVersion2) {
                    this.now = now;
                    this.longValue = lastTime + LONG_VALUE_2;
                }
            }

            this.dataDv = null;
        }

        if ((this.flag || lastTime - this.lastTime2 < 0L) && lastTime - this.lastTime >= 0L) {
            this.lastTime = lastTime + LONG_VALUE;
            this.dataDv = new PresenceManager.Data_dv(this.viewVersion2, this.uuid != null, this.queryOnline(client));
            if (this.uuid != null) {
                this.lastTime2 = lastTime + LONG_VALUE_3;
            }
        }
    }

    public static boolean isOnline(UUID uuid) {
        return presenceManager != null && System.nanoTime() - presenceManager.longValue < 0L && presenceManager.now.contains(uuid);
    }

    private static Set<UUID> parseResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            return null;
        } else {
            try {
                JsonArray online = JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("online");
                if (online != null && online.size() <= 128) {
                    HashSet set = new HashSet();
                    online.forEach(jsonElement -> set.add(UUID.fromString(jsonElement.getAsString())));
                    return set;
                } else {
                    return null;
                }
            } catch (IllegalArgumentException | UnsupportedOperationException | JsonParseException | IllegalStateException runtimeException) {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dv(long viewVersion, boolean published, CompletableFuture<Set<UUID>> response) {
    }
}
