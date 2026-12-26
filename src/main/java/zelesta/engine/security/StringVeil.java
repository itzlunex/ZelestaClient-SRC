package zelesta.engine.security;

import java.nio.charset.StandardCharsets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class StringVeil {
    private StringVeil() {
    }

    public static int foldSeed(int var0) {
        return var0;
    }

    public static String decrypt(byte[] var0, int var1) {
        byte[] abyte = new byte[var0.length];
        int i = var1;

        for (int j = 0; j < var0.length; j++) {
            i = i * 1664525 + 1013904223;
            byte b0 = (byte)((var0[j] & 255) >>> 3 | var0[j] << 5 & 0xFF);
            abyte[j] = (byte)(b0 ^ i & 0xFF);
        }

        return new String(abyte, StandardCharsets.UTF_8);
    }

    public static byte[] encrypt(String text, int var1) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        byte[] abyte1 = new byte[bytes.length];
        int i = var1;

        for (int j = 0; j < bytes.length; j++) {
            i = i * 1664525 + 1013904223;
            byte b0 = (byte)(bytes[j] ^ i & 0xFF);
            abyte1[j] = (byte)(b0 << 3 & 0xFF | (b0 & 255) >>> 5);
        }

        return abyte1;
    }
}
