package zelesta.topka.features.module.impl.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.network.ServerInfo;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.utils.other.DiscordIpc;
import zelesta.topka.other.utils.other.ProfileUtil;

@ModuleInfo(
    name = "Discord RPC",
    desc = "Discord Rich Presence",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class DiscordRPC extends Module {
    private static final long LONG_VALUE_68 = 5000L;
    private static final long LONG_VALUE_69 = 20000L;
    private static final long START = System.currentTimeMillis() / 1000L;
    private static final boolean LAUNCHER_ALLOWS = !"0".equals(System.getenv("ZLS_DISCORD_RPC"));
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private final Thread thread;
    private final BooleanSetting showServer = new BooleanSetting(this, "Show server", false);
    private DiscordIpc discordIpc;
    private String text;
    private String text3;
    private String text4;
    private long longValue40;

    public DiscordRPC() {
        this.thread = Thread.ofPlatform().daemon().name("Zelesta Discord RPC").start(this::runLoop);
    }

    public static DiscordRPC get() {
        return Modules.get(DiscordRPC.class);
    }

    public static boolean launcherAllows() {
        return LAUNCHER_ALLOWS;
    }

    private static JsonObject createButton(String label, String url) {
        JsonObject json = new JsonObject();
        json.addProperty("label", label);
        json.addProperty("url", url);
        return json;
    }

    private void updateAvatar(JsonObject user) {
        try {
            String s = avatarUrl(user);
            if (s == null || s.equals(this.text4)) {
                return;
            }

            HttpResponse response = HTTP_CLIENT.send(
                HttpRequest.newBuilder(URI.create(s)).timeout(Duration.ofSeconds(10L)).build(), BodyHandlers.ofByteArray()
            );
            if (response.statusCode() != 200) {
                int i = response.statusCode();
                throw new IOException("avatar download returned HTTP " + i);
            }

            BufferedImage discordAvatar = ImageIO.read(new ByteArrayInputStream((byte[])response.body()));
            if (discordAvatar == null) {
                throw new IOException("avatar is not a readable image");
            }

            mc.execute(() -> ProfileUtil.get().setDiscordAvatar(discordAvatar));
            this.text4 = s;
        } catch (IOException ioException) {
            this.logError(ioException.getMessage());
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private JsonObject createActivity() {
        JsonObject timestamps = new JsonObject();
        timestamps.addProperty("start", START);
        JsonObject assets = new JsonObject();
        assets.addProperty("large_image", "https://zelesta.win/brand/logo-chrome.png");
        assets.addProperty("large_text", "Zelesta Client");
        JsonArray buttons = new JsonArray();
        buttons.add(createButton("Discord", "https://discord.gg/SBhNesHcrM"));
        buttons.add(createButton("Website", "https://zelesta.win"));
        JsonObject json = new JsonObject();
        json.addProperty("type", 0);
        json.addProperty("details", this.statusText());
        String s = SharedConstants.getGameVersion().name();
        json.addProperty("state", "Minecraft " + s);
        json.add("timestamps", timestamps);
        json.add("assets", assets);
        json.add("buttons", buttons);
        return json;
    }

    private void runLoop() {
        for (; !Thread.currentThread().isInterrupted(); LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(5000L))) {
            if (this.isEnabled() && LAUNCHER_ALLOWS) {
                this.updatePresence();
            } else {
                this.closeConnection();
                if (LAUNCHER_ALLOWS && !Panic.isPanicActive() && this.text4 == null) {
                    this.refreshUser();
                }
            }
        }

        this.closeConnection();
    }

    private static String avatarUrl(JsonObject user) throws IOException {
        if (user == null) {
            return null;
        } else {
            JsonElement id = user.get("id");
            if (id != null && id.isJsonPrimitive() && id.getAsJsonPrimitive().isString()) {
                String id2 = id.getAsString();
                if (!id2.matches("[1-9][0-9]{0,19}")) {
                    throw new IOException("Invalid Discord user id");
                } else {
                    long unsignedLong;
                    try {
                        unsignedLong = Long.parseUnsignedLong(id2);
                    } catch (NumberFormatException numberFormatException) {
                        throw new IOException("Discord user id exceeds unsigned 64-bit range", numberFormatException);
                    }

                    JsonElement avatar = user.get("avatar");
                    if (avatar != null && !avatar.isJsonNull()) {
                        if (avatar.isJsonPrimitive()
                            && avatar.getAsJsonPrimitive().isString()
                            && avatar.getAsString().matches("(?:a_)?[0-9a-f]{32}")) {
                            String avatar2 = avatar.getAsString();
                            return "https://cdn.discordapp.com/avatars/" + id2 + "/" + avatar2 + ".png?size=256";
                        } else {
                            throw new IOException("Invalid Discord avatar hash");
                        }
                    } else {
                        long j = (unsignedLong >>> 22) % 6L;
                        return "https://cdn.discordapp.com/embed/avatars/" + j + ".png";
                    }
                }
            } else {
                throw new IOException("Invalid Discord user id");
            }
        }
    }

    private String statusText() {
        if (mc.world == null) {
            return "In the main menu";
        } else if (mc.isInSingleplayer()) {
            return "Playing singleplayer";
        } else {
            ServerInfo currentServerEntry = mc.getCurrentServerEntry();
            if (this.showServer.getValue() && currentServerEntry != null) {
                String address = currentServerEntry.address;
                return "Playing on " + address;
            } else {
                return "Playing multiplayer";
            }
        }
    }

    private void updatePresence() {
        long now = System.currentTimeMillis();
        if (this.discordIpc != null || now >= this.longValue40) {
            try {
                if (this.discordIpc == null) {
                    this.discordIpc = DiscordIpc.open("1571320796738097294");
                }

                JsonObject activity = this.createActivity();
                String activity2 = activity.toString();
                if (!activity2.equals(this.text)) {
                    this.discordIpc.setActivity(activity);
                    this.text = activity2;
                }

                this.text3 = null;
            } catch (IOException ioException) {
                this.logError(ioException.getMessage());
                this.longValue40 = now + 20000L;
                this.closeConnection();
                return;
            }

            this.updateAvatar(this.discordIpc.user());
        }
    }

    private void refreshUser() {
        long now = System.currentTimeMillis();
        if (now >= this.longValue40) {
            JsonObject user;
            try (DiscordIpc discordIpc = DiscordIpc.open("1571320796738097294")) {
                user = discordIpc.user();
            } catch (IOException ioException) {
                this.longValue40 = now + 20000L;
                return;
            }

            this.updateAvatar(user);
            if (this.text4 == null) {
                this.longValue40 = now + 20000L;
            }
        }
    }

    private void logError(String message) {
        if (!String.valueOf(message).equals(this.text3)) {
            System.err.println("[zelesta] Discord RPC: " + message);
        }

        this.text3 = String.valueOf(message);
    }

    private void closeConnection() {
        if (this.discordIpc != null) {
            try {
                this.discordIpc.close();
            } catch (IOException ioException) {
                PrintStream err = System.err;
                String message = ioException.getMessage();
                err.println("[zelesta] Discord RPC close failed: " + message);
            }

            this.discordIpc = null;
            this.text = null;
        }
    }
}
