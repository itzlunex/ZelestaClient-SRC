package zelesta.topka.other.utils.render.shader;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
    private static final String CLIENT = "client";
    private static final String SHADERS_INCLUDE = "shaders/include/";
    private static final Pattern PATTERN = Pattern.compile("[^\\x00-\\x7F]");

    private ShaderVeil() {
    }

    public static String getSource(Identifier id, ShaderType shaderType) {
        if (id != null && "client".equals(id.getNamespace())) {
            String s = shaderType == ShaderType.VERTEX ? "vsh" : "fsh";
            String path = id.getPath() + "." + s;
            if (!EmbeddedShaders.PATHS.contains(path)) {
                return null;
            } else {
                String bundledShader = readBundledShader(path);
                if (bundledShader == null) {
                    return null;
                }

                Identifier includePath = Identifier.of(id.getNamespace(), "shaders/" + id.getPath() + "." + s);
                String includes = resolveIncludes(bundledShader, includePath, new HashSet<>());
                return PATTERN.matcher(stripVersion(includes)).replaceAll("");
            }
        } else {
            return null;
        }
    }

    private static String resolveIncludes(String resource, Identifier includePath, Set<String> set) {
        StringBuilder builder = new StringBuilder(resource.length() + 256);

        for (String s : resource.split("\n", -1)) {
            String s1 = s.trim();
            if (s1.startsWith("#moj_import")) {
                Identifier includePath2 = parseIncludePath(s1, includePath);
                if (includePath2 != null) {
                    if (set.add(includePath2.toString())) {
                        String resource2 = readResource(includePath2);
                        if (resource2 != null) {
                            builder.append(resolveIncludes(resource2, includePath2, set));
                            if (builder.length() > 0 && builder.charAt(builder.length() - 1) != '\n') {
                                builder.append('\n');
                            }
                        }
                    }
                    continue;
                }
            }

            builder.append(s).append('\n');
        }

        return builder.toString();
    }

    private static String readResource(Identifier includePath) {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return null;
            } else {
                ResourceManager resourceManager = client.getResourceManager();
                if (resourceManager == null) {
                    return null;
                } else {
                    Optional resource = resourceManager.getResource(includePath);
                    if (resource.isEmpty()) {
                        return null;
                    } else {
                        String s;
                        try (InputStream inputStream = ((Resource)resource.get()).getInputStream()) {
                            s = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                        }

                        return s;
                    }
                }
            }
        } catch (Exception exception) {
            return null;
        }
    }

    private static Identifier parseIncludePath(String text, Identifier includePath) {
        int index = text.indexOf(60);
        int index2 = text.indexOf(62);
        if (index >= 0 && index2 > index) {
            String s3 = text.substring(index + 1, index2).trim();
            Identifier id = Identifier.of(s3);
            return Identifier.of(id.getNamespace(), "shaders/include/" + id.getPath());
        } else {
            int index3 = text.indexOf(34);
            int index4 = text.lastIndexOf(34);
            if (index3 >= 0 && index4 > index3) {
                String s = text.substring(index3 + 1, index4).trim();
                String path = includePath.getPath();
                int index5 = path.lastIndexOf(47);
                String s2 = index5 >= 0 ? path.substring(0, index5 + 1) : "";
                return Identifier.of(includePath.getNamespace(), s2 + s);
            } else {
                return null;
            }
        }
    }

    private static String stripVersion(String includes) {
        StringBuilder builder = new StringBuilder(includes.length());
        boolean flag = false;

        for (String s : includes.split("\n", -1)) {
            if (s.trim().startsWith("#version")) {
                if (flag) {
                    continue;
                }

                flag = true;
            }

            builder.append(s).append('\n');
        }

        return builder.toString();
    }

    private static String readBundledShader(String path) {
        try (InputStream resourceAsStream = ShaderVeil.class.getResourceAsStream("/assets/client/shaders/" + path)) {
            return resourceAsStream == null ? null : new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            return null;
        }
    }
}
