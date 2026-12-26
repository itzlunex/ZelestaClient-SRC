package zelesta.topka.other.account;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Account(boolean microsoft, String name, UUID uuid, String refreshToken, String accessToken, long accessExpiresAt, String skinUrl, boolean slim) {
    public String id() {
        return this.uuid.toString().replace("-", "");
    }

    public boolean accessValid() {
        return this.microsoft && !this.accessToken.isBlank() && System.currentTimeMillis() < this.accessExpiresAt - 60000L;
    }

    public static UUID offlineUuid(String var0) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0).getBytes(StandardCharsets.UTF_8));
    }

    public static Account offline(String var0) {
        return new Account(false, var0, offlineUuid(var0), "", "", 0L, "", false);
    }

    public boolean sameAs(Account var1) {
        return var1 != null && this.microsoft == var1.microsoft && this.uuid.equals(var1.uuid);
    }
}
