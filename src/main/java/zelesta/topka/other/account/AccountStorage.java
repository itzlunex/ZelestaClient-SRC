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
            Path accounts = ConfigPaths.ACCOUNTS;
            ArrayList accounts2 = new ArrayList();
            String selected = "";

            try {
                if (Files.exists(accounts)) {
                    String s1 = new String(Crypt32Util.cryptUnprotectData(Files.readAllBytes(accounts)), StandardCharsets.UTF_8);
                    JsonObject account = JsonParser.parseString(s1).getAsJsonObject();
                    selected = stringOrEmpty(account, "selected");
                    if (account.has("accounts") && account.get("accounts").isJsonArray()) {
                        for (JsonElement account2 : account.getAsJsonArray("accounts")) {
                            Account account3 = fromJson(account2.getAsJsonObject());
                            if (account3 != null) {
                                accounts2.add(account3);
                            }
                        }
                    }
                }
            } catch (IOException | RuntimeException exception) {
                LOGGER.warn("Accounts file unreadable: {}", exception.getClass().getSimpleName());
            }

            return new AccountStorage.Load(accounts2, selected);
        }
    }

    public static void save(List<Account> list, Account account) {
        synchronized (FIELD) {
            JsonObject json = new JsonObject();
            json.addProperty("selected", account == null ? "" : account.id());
            JsonArray accounts = new JsonArray();

            for (Account account2 : list) {
                accounts.add(toJson(account2));
            }

            json.add("accounts", accounts);
            Path accounts2 = ConfigPaths.ACCOUNTS;

            try {
                Files.createDirectories(accounts2.getParent());
                String s = String.valueOf(accounts2.getFileName());
                Path sibling = accounts2.resolveSibling(s + ".tmp");
                Files.write(sibling, Crypt32Util.cryptProtectData(json.toString().getBytes(StandardCharsets.UTF_8)));
                Files.move(sibling, accounts2, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException | RuntimeException exception) {
                LOGGER.error("Unable to save accounts", exception);
            }
        }
    }

    private static JsonObject toJson(Account account) {
        JsonObject json = new JsonObject();
        json.addProperty("type", account.microsoft() ? "MICROSOFT" : "OFFLINE");
        json.addProperty("name", account.name());
        json.addProperty("uuid", account.id());
        json.addProperty("refreshToken", account.refreshToken());
        json.addProperty("accessToken", account.accessToken());
        json.addProperty("accessExpiresAt", account.accessExpiresAt());
        json.addProperty("skinUrl", account.skinUrl());
        json.addProperty("slim", account.slim());
        return json;
    }

    private static String stringOrEmpty(JsonObject account, String text) {
        return account.has(text) && account.get(text).isJsonPrimitive() ? account.get(text).getAsString() : "";
    }

    private static Account fromJson(JsonObject account) {
        String name = stringOrEmpty(account, "name");
        String s1 = stringOrEmpty(account, "uuid").replace("-", "");
        if (!name.isBlank() && s1.length() == 32) {
            UUID uuid = new UUID(Long.parseUnsignedLong(s1.substring(0, 16), 16), Long.parseUnsignedLong(s1.substring(16), 16));
            boolean microsoft = "MICROSOFT".equals(stringOrEmpty(account, "type"));
            long accessExpiresAt = account.has("accessExpiresAt") ? account.get("accessExpiresAt").getAsLong() : 0L;
            boolean slim = account.has("slim") && account.get("slim").getAsBoolean();
            return new Account(microsoft, name, uuid, stringOrEmpty(account, "refreshToken"), stringOrEmpty(account, "accessToken"), accessExpiresAt, stringOrEmpty(account, "skinUrl"), slim);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Load(List<Account> accounts, String selected) {
    }
}
