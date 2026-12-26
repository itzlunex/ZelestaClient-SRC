package zelesta.topka.other.utils.render.shader;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;

@Environment(EnvType.CLIENT)
public final class ShaderVeil {
    private static final byte[] FIELDS = "Nightix//shader-veil//2026".getBytes(StandardCharsets.UTF_8);
    private static final String CLIENT = "client";
    private static final String SHADERS_INCLUDE = "shaders/include/";
    private static final Pattern PATTERN = Pattern.compile("[^\\x00-\\x7F]");

    private ShaderVeil() {
    }

    public static String getSource(Identifier var0, ShaderType var1) {
        if (var0 != null && "client".equals(var0.getNamespace())) {
            String s = var1 == ShaderType.VERTEX ? "vsh" : "fsh";
            String s1 = var0.getPath() + "|" + s;
            String s2 = EmbeddedShaders.SOURCES.get(s1);
            if (s2 == null) {
                return null;
            } else {
                String s3 = priv_qsy(s2);
                Identifier identifier = Identifier.of(var0.getNamespace(), "shaders/" + var0.getPath() + "." + s);
                String s4 = priv_rsy(s3, identifier, new HashSet<>());
                return PATTERN.matcher(priv_dsy(s4)).replaceAll("");
            }
        } else {
            return null;
        }
    }

    private static String priv_rsy(String var0, Identifier var1, Set<String> var2) {
        StringBuilder stringbuilder = new StringBuilder(var0.length() + 256);

        for (String s : var0.split("\n", -1)) {
            String s1 = s.trim();
            if (s1.startsWith("#moj_import")) {
                Identifier identifier = priv_zsy(s1, var1);
                if (identifier != null) {
                    if (var2.add(identifier.toString())) {
                        String s2 = priv_ssy(identifier);
                        if (s2 != null) {
                            stringbuilder.append(priv_rsy(s2, identifier, var2));
                            if (stringbuilder.length() > 0 && stringbuilder.charAt(stringbuilder.length() - 1) != '\n') {
                                stringbuilder.append('\n');
                            }
                        }
                    }
                    continue;
                }
            }

            stringbuilder.append(s).append('\n');
        }

        return stringbuilder.toString();
    }

    private static String priv_ssy(Identifier var0) {
        try {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient == null) {
                return null;
            } else {
                ResourceManager resourcemanager = minecraftclient.getResourceManager();
                if (resourcemanager == null) {
                    return null;
                } else {
                    Optional optional = resourcemanager.getResource(var0);
                    if (optional.isEmpty()) {
                        return null;
                    } else {
                        String s;
                        try (InputStream inputstream = ((Resource)optional.get()).getInputStream()) {
                            s = new String(inputstream.readAllBytes(), StandardCharsets.UTF_8);
                        }

                        return s;
                    }
                }
            }
        } catch (Exception var10) {
            return null;
        }
    }

    private static Identifier priv_zsy(String var0, Identifier var1) {
        int i = var0.indexOf(60);
        int j = var0.indexOf(62);
        if (i >= 0 && j > i) {
            String s3 = var0.substring(i + 1, j).trim();
            Identifier identifier = Identifier.of(s3);
            return Identifier.of(identifier.getNamespace(), "shaders/include/" + identifier.getPath());
        } else {
            int k = var0.indexOf(34);
            int l = var0.lastIndexOf(34);
            if (k >= 0 && l > k) {
                String s = var0.substring(k + 1, l).trim();
                String s1 = var1.getPath();
                int i1 = s1.lastIndexOf(47);
                String s2 = i1 >= 0 ? s1.substring(0, i1 + 1) : "";
                return Identifier.of(var1.getNamespace(), s2 + s);
            } else {
                return null;
            }
        }
    }

    private static String priv_dsy(String var0) {
        StringBuilder stringbuilder = new StringBuilder(var0.length());
        boolean flag = false;

        for (String s : var0.split("\n", -1)) {
            if (s.trim().startsWith("#version")) {
                if (flag) {
                    continue;
                }

                flag = true;
            }

            stringbuilder.append(s).append('\n');
        }

        return stringbuilder.toString();
    }

    private static String priv_qsy(String var0) {
        byte[] abyte = Base64.getDecoder().decode(var0);
        byte[] abyte1 = new byte[abyte.length];

        for (int i = 0; i < abyte.length; i++) {
            abyte1[i] = (byte)(abyte[i] ^ FIELDS[i % FIELDS.length]);
        }

        return new String(abyte1, StandardCharsets.UTF_8);
    }
}
