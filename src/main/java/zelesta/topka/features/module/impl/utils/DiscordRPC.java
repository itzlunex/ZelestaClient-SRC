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
    private static final long LONG_VALUE = 5000L;
    private static final long LONG_VALUE_2 = 20000L;
    private static final long LONG_VALUE_3 = System.currentTimeMillis() / 1000L;
    private static final boolean LAUNCHER_ALLOWS = !"0".equals(System.getenv("ZLS_DISCORD_RPC"));
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private final Thread thread;
    private final BooleanSetting showServer = new BooleanSetting(this, "Show server", false);
    private DiscordIpc discordIpc;
    private String text;
    private String text2;
    private String text3;
    private long longValue;

    public DiscordRPC() {
        this.thread = Thread.ofPlatform().daemon().name("Zelesta Discord RPC").start(this::priv_dmr);
    }

    public static DiscordRPC get() {
        return Modules.get(DiscordRPC.class);
    }

    public static boolean launcherAllows() {
        return LAUNCHER_ALLOWS;
    }

    private static JsonObject priv_vmr(String var0, String var1) {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("label", var0);
        jsonobject.addProperty("url", var1);
        return jsonobject;
    }

    private void priv_smr(JsonObject var1) {
        try {
            String s = priv_xmr(var1);
            if (s == null || s.equals(this.text3)) {
                return;
            }

            HttpResponse httpresponse = HTTP_CLIENT.send(
                HttpRequest.newBuilder(URI.create(s)).timeout(Duration.ofSeconds(10L)).build(), BodyHandlers.ofByteArray()
            );
            if (httpresponse.statusCode() != 200) {
                int i = httpresponse.statusCode();
                throw new IOException("avatar download returned HTTP " + i);
            }

            BufferedImage bufferedimage = ImageIO.read(new ByteArrayInputStream((byte[])httpresponse.body()));
            if (bufferedimage == null) {
                throw new IOException("avatar is not a readable image");
            }

            mc.execute(() -> ProfileUtil.get().setDiscordAvatar(bufferedimage));
            this.text3 = s;
        } catch (IOException var5) {
            this.priv_zmr(var5.getMessage());
        } catch (InterruptedException var6) {
            Thread.currentThread().interrupt();
        }
    }

    private JsonObject priv_imr() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("start", LONG_VALUE_3);
        JsonObject jsonobject1 = new JsonObject();
        jsonobject1.addProperty("large_image", "https://zelesta.win/brand/logo-chrome.png");
        jsonobject1.addProperty("large_text", "Zelesta Client");
        JsonArray jsonarray = new JsonArray();
        jsonarray.add(priv_vmr("Discord", "https://discord.gg/SBhNesHcrM"));
        jsonarray.add(priv_vmr("Website", "https://zelesta.win"));
        JsonObject jsonobject2 = new JsonObject();
        jsonobject2.addProperty("type", 0);
        jsonobject2.addProperty("details", this.priv_umr());
        String s = SharedConstants.getGameVersion().name();
        jsonobject2.addProperty("state", "Minecraft " + s);
        jsonobject2.add("timestamps", jsonobject);
        jsonobject2.add("assets", jsonobject1);
        jsonobject2.add("buttons", jsonarray);
        return jsonobject2;
    }

    private void priv_dmr() {
        for (; !Thread.currentThread().isInterrupted(); LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(5000L))) {
            if (this.isEnabled() && LAUNCHER_ALLOWS) {
                this.priv_qmr();
            } else {
                this.priv_emr();
                if (LAUNCHER_ALLOWS && !Panic.isPanicActive() && this.text3 == null) {
                    this.priv_rmr();
                }
            }
        }

        this.priv_emr();
    }

    private static String priv_xmr(JsonObject var0) throws IOException {
        if (var0 == null) {
            return null;
        } else {
            JsonElement jsonelement = var0.get("id");
            if (jsonelement != null && jsonelement.isJsonPrimitive() && jsonelement.getAsJsonPrimitive().isString()) {
                String s = jsonelement.getAsString();
                if (!s.matches("[1-9][0-9]{0,19}")) {
                    throw new IOException("Invalid Discord user id");
                } else {
                    long i;
                    try {
                        i = Long.parseUnsignedLong(s);
                    } catch (NumberFormatException var8) {
                        throw new IOException("Discord user id exceeds unsigned 64-bit range", var8);
                    }

                    JsonElement jsonelement1 = var0.get("avatar");
                    if (jsonelement1 != null && !jsonelement1.isJsonNull()) {
                        if (jsonelement1.isJsonPrimitive()
                            && jsonelement1.getAsJsonPrimitive().isString()
                            && jsonelement1.getAsString().matches("(?:a_)?[0-9a-f]{32}")) {
                            String s1 = jsonelement1.getAsString();
                            return "https://cdn.discordapp.com/avatars/" + s + "/" + s1 + ".png?size=256";
                        } else {
                            throw new IOException("Invalid Discord avatar hash");
                        }
                    } else {
                        long j = (i >>> 22) % 6L;
                        return "https://cdn.discordapp.com/embed/avatars/" + j + ".png";
                    }
                }
            } else {
                throw new IOException("Invalid Discord user id");
            }
        }
    }

    private String priv_umr() {
        if (mc.world == null) {
            return "In the main menu";
        } else if (mc.isInSingleplayer()) {
            return "Playing singleplayer";
        } else {
            ServerInfo serverinfo = mc.getCurrentServerEntry();
            if (this.showServer.getValue() && serverinfo != null) {
                String s = serverinfo.address;
                return "Playing on " + s;
            } else {
                return "Playing multiplayer";
            }
        }
    }

    private void priv_qmr() {
        long i = System.currentTimeMillis();
        if (this.discordIpc != null || i >= this.longValue) {
            try {
                if (this.discordIpc == null) {
                    this.discordIpc = DiscordIpc.open("1571320796738097294");
                }

                JsonObject jsonobject = this.priv_imr();
                String s = jsonobject.toString();
                if (!s.equals(this.text)) {
                    this.discordIpc.setActivity(jsonobject);
                    this.text = s;
                }

                this.text2 = null;
            } catch (IOException var5) {
                this.priv_zmr(var5.getMessage());
                this.longValue = i + 20000L;
                this.priv_emr();
                return;
            }

            this.priv_smr(this.discordIpc.user());
        }
    }

    private void priv_rmr() {
        long i = System.currentTimeMillis();
        if (i >= this.longValue) {
            JsonObject jsonobject;
            try (DiscordIpc discordipc = DiscordIpc.open("1571320796738097294")) {
                jsonobject = discordipc.user();
            } catch (IOException var9) {
                this.longValue = i + 20000L;
                return;
            }

            this.priv_smr(jsonobject);
            if (this.text3 == null) {
                this.longValue = i + 20000L;
            }
        }
    }

    private void priv_zmr(String var1) {
        if (!String.valueOf(var1).equals(this.text2)) {
            System.err.println("[zelesta] Discord RPC: " + var1);
        }

        this.text2 = String.valueOf(var1);
    }

    private void priv_emr() {
        if (this.discordIpc != null) {
            try {
                this.discordIpc.close();
            } catch (IOException var4) {
                PrintStream printstream = System.err;
                String s = var4.getMessage();
                printstream.println("[zelesta] Discord RPC close failed: " + s);
            }

            this.discordIpc = null;
            this.text = null;
        }
    }
}
