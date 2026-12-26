package zelesta.topka.other.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.jna.platform.win32.Crypt32Util;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class AccountStorage {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/Accounts");
    private static final Object FIELD = new Object();

    private AccountStorage() {
    }

    public static AccountStorage.Load load() {
        synchronized (FIELD) {
            Path path = ConfigPaths.ACCOUNTS;
            ArrayList arraylist = new ArrayList();
            String s = "";

            try {
                if (Files.exists(path)) {
                    String s1 = new String(Crypt32Util.cryptUnprotectData(Files.readAllBytes(path)), StandardCharsets.UTF_8);
                    JsonObject jsonobject = JsonParser.parseString(s1).getAsJsonObject();
                    s = priv_vns(jsonobject, "selected");
                    if (jsonobject.has("accounts") && jsonobject.get("accounts").isJsonArray()) {
                        for (JsonElement jsonelement : jsonobject.getAsJsonArray("accounts")) {
                            Account account = priv_ins(jsonelement.getAsJsonObject());
                            if (account != null) {
                                arraylist.add(account);
                            }
                        }
                    }
                }
            } catch (IOException | RuntimeException var10) {
                LOGGER.warn("Accounts file unreadable: {}", var10.getClass().getSimpleName());
            }

            return new AccountStorage.Load(arraylist, s);
        }
    }

    public static void save(List<Account> var0, Account var1) {
        synchronized (FIELD) {
            JsonObject jsonobject = new JsonObject();
            jsonobject.addProperty("selected", var1 == null ? "" : var1.id());
            JsonArray jsonarray = new JsonArray();

            for (Account account : var0) {
                jsonarray.add(priv_uns(account));
            }

            jsonobject.add("accounts", jsonarray);
            Path path = ConfigPaths.ACCOUNTS;

            try {
                Files.createDirectories(path.getParent());
                String s = String.valueOf(path.getFileName());
                Path path1 = path.resolveSibling(s + ".tmp");
                Files.write(path1, Crypt32Util.cryptProtectData(jsonobject.toString().getBytes(StandardCharsets.UTF_8)));
                Files.move(path1, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException | RuntimeException var9) {
                LOGGER.error("Unable to save accounts", var9);
            }
        }
    }

    private static JsonObject priv_uns(Account var0) {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("type", var0.microsoft() ? "MICROSOFT" : "OFFLINE");
        jsonobject.addProperty("name", var0.name());
        jsonobject.addProperty("uuid", var0.id());
        jsonobject.addProperty("refreshToken", var0.refreshToken());
        jsonobject.addProperty("accessToken", var0.accessToken());
        jsonobject.addProperty("accessExpiresAt", var0.accessExpiresAt());
        jsonobject.addProperty("skinUrl", var0.skinUrl());
        jsonobject.addProperty("slim", var0.slim());
        return jsonobject;
    }

    private static String priv_vns(JsonObject var0, String var1) {
        return var0.has(var1) && var0.get(var1).isJsonPrimitive() ? var0.get(var1).getAsString() : "";
    }

    private static Account priv_ins(JsonObject var0) {
        String s = priv_vns(var0, "name");
        String s1 = priv_vns(var0, "uuid").replace("-", "");
        if (!s.isBlank() && s1.length() == 32) {
            UUID uuid = new UUID(Long.parseUnsignedLong(s1.substring(0, 16), 16), Long.parseUnsignedLong(s1.substring(16), 16));
            boolean flag = "MICROSOFT".equals(priv_vns(var0, "type"));
            long i = var0.has("accessExpiresAt") ? var0.get("accessExpiresAt").getAsLong() : 0L;
            boolean flag1 = var0.has("slim") && var0.get("slim").getAsBoolean();
            return new Account(flag, s, uuid, priv_vns(var0, "refreshToken"), priv_vns(var0, "accessToken"), i, priv_vns(var0, "skinUrl"), flag1);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Load(List<Account> accounts, String selected) {
    }
}
