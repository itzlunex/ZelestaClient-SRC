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
    private ClientWorld clientWorld;
    private boolean flag;
    private UUID uuid;
    private Set<UUID> set = Set.of();
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private long longValue5;
    private PresenceManager.Data_dv dataDv;

    private PresenceManager(String var1) {
        this.text = var1;
        this.longValue5 = System.nanoTime();
    }

    public static void register() {
        String s = System.getenv("ZLS_PRESENCE_SESSION");
        if (s != null && !s.isBlank()) {
            presenceManager = new PresenceManager(s);
            ClientTickEvents.END_CLIENT_TICK.register(presenceManager::priv_joj);
        }
    }

    private CompletableFuture<Set<UUID>> priv_hoj(MinecraftClient var1) {
        JsonArray jsonarray = new JsonArray();
        if (this.flag && var1.getNetworkHandler() != null) {
            this.clientWorld
                .getPlayers()
                .stream()
                .filter(var1xx -> var1xx != var1.player && var1.getNetworkHandler().getPlayerListEntry(var1xx.getUuid()) != null)
                .sorted(Comparator.comparingDouble(var1xx -> var1xx.squaredDistanceTo(var1.player)))
                .limit(128L)
                .forEach(var1x -> jsonarray.add(var1x.getUuid().toString()));
        }

        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("sequence", ++this.longValue3);
        if (this.uuid == null) {
            jsonobject.add("publish", JsonNull.INSTANCE);
        } else {
            jsonobject.addProperty("publish", this.uuid.toString());
        }

        jsonobject.add("nearby", jsonarray);
        Builder builder = HttpRequest.newBuilder(URI).timeout(Duration.ofSeconds(4L)).header("Content-Type", "application/json");
        String s = this.text;
        HttpRequest httprequest = builder.header("Authorization", "Bearer " + s).POST(BodyPublishers.ofString(jsonobject.toString())).build();
        return this.httpClient.sendAsync(httprequest, BodyHandlers.ofString()).thenApply(PresenceManager::priv_koj).exceptionally(var0 -> null);
    }

    private void priv_joj(MinecraftClient var1) {
        NameTag nametag = NameTag.get();
        boolean flagx = var1.world != null && var1.player != null && nametag.isEnabled() && nametag.zelestaBadges.getValue();
        UUID uuidx = flagx && !nametag.anonymous.getValue() ? var1.player.getUuid() : null;
        long i = System.nanoTime();
        if (this.clientWorld != var1.world || this.flag != flagx) {
            this.clientWorld = var1.world;
            this.flag = flagx;
            this.set = Set.of();
            this.longValue4++;
            this.longValue2 = i;
        }

        if (!Objects.equals(this.uuid, uuidx)) {
            this.uuid = uuidx;
            this.longValue2 = i;
        }

        if (this.dataDv != null) {
            if (!this.dataDv.response().isDone()) {
                return;
            }

            Set setx = this.dataDv.response().getNow(null);
            if (setx != null) {
                if (!this.dataDv.published()) {
                    this.longValue5 = i;
                }

                if (this.dataDv.viewVersion() == this.longValue4) {
                    this.set = setx;
                    this.longValue = i + LONG_VALUE_2;
                }
            }

            this.dataDv = null;
        }

        if ((this.flag || i - this.longValue5 < 0L) && i - this.longValue2 >= 0L) {
            this.longValue2 = i + LONG_VALUE;
            this.dataDv = new PresenceManager.Data_dv(this.longValue4, this.uuid != null, this.priv_hoj(var1));
            if (this.uuid != null) {
                this.longValue5 = i + LONG_VALUE_3;
            }
        }
    }

    public static boolean isOnline(UUID var0) {
        return presenceManager != null && System.nanoTime() - presenceManager.longValue < 0L && presenceManager.set.contains(var0);
    }

    private static Set<UUID> priv_koj(HttpResponse<String> var0) {
        if (var0.statusCode() != 200) {
            return null;
        } else {
            try {
                JsonArray jsonarray = JsonParser.parseString(var0.body()).getAsJsonObject().getAsJsonArray("online");
                if (jsonarray != null && jsonarray.size() <= 128) {
                    HashSet hashset = new HashSet();
                    jsonarray.forEach(var1x -> hashset.add(UUID.fromString(var1x.getAsString())));
                    return hashset;
                } else {
                    return null;
                }
            } catch (IllegalArgumentException | UnsupportedOperationException | JsonParseException | IllegalStateException var3) {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dv(long viewVersion, boolean published, CompletableFuture<Set<UUID>> response) {
    }
}
