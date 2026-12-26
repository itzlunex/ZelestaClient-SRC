package zelesta.topka.features.cosmetic;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class CosmeticResources {
    public static final Logger LOGGER = LoggerFactory.getLogger("client/Cosmetics");
    public static final String NAMESPACE = "zelesta";

    private CosmeticResources() {
    }

    public static Identifier id(String var0) {
        return Identifier.of("zelesta", var0);
    }

    public static String read(String var0) {
        String s = "/assets/zelesta/" + var0;

        try {
            String s1;
            try (InputStream inputstream = CosmeticResources.class.getResourceAsStream(s)) {
                if (inputstream == null) {
                    LOGGER.warn("Missing resource {}", s);
                    return "{}";
                }

                byte[] abyte = inputstream.readAllBytes();
                if (abyte.length > 16777216) {
                    LOGGER.warn("Resource {} exceeds size limit: {} bytes", s, abyte.length);
                    return "{}";
                }

                if (abyte.length >= 4 && abyte[0] == 90 && abyte[1] == 71 && abyte[2] == 69 && abyte[3] == 79) {
                    byte[] abyte1 = new byte[abyte.length - 4];

                    for (int i = 0; i < abyte1.length; i++) {
                        abyte1[i] = (byte)(abyte[i + 4] ^ 92 ^ i * 37 & 0xFF);
                    }

                    return new String(abyte1, StandardCharsets.UTF_8);
                }

                s1 = new String(abyte, StandardCharsets.UTF_8);
            }

            return s1;
        } catch (Exception var9) {
            LOGGER.warn("Failed to read cosmetic resource {}: {}", s, var9.getMessage());
            return "{}";
        }
    }

    public static boolean exists(String var0) {
        return CosmeticResources.class.getResource("/assets/zelesta/" + var0) != null;
    }
}
