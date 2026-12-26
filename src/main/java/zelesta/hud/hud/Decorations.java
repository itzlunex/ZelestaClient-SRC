package zelesta.hud.hud;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import zelesta.hud.render.CustomPictures;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;

@Environment(EnvType.CLIENT)
public final class Decorations {
    public static final Path FOLDER = ConfigPaths.ROOT.resolve("decorations");
    private static final Path PATH = FOLDER.resolve("places.properties");
    private static final float FLOAT_VALUE = 300.0F;
    private static final float FLOAT_VALUE_2 = 10.0F;
    private static final float FLOAT_VALUE_3 = 0.3F;
    private static final float FLOAT_VALUE_4 = 0.2F;
    private static final float FLOAT_VALUE_5 = 1.5F;
    private static final float FLOAT_VALUE_6 = 3000.0F;
    private static final int INT_VALUE = 1024;
    private static final int INT_VALUE_2 = 64;
    private static final String[] TEXTS = new String[]{"*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"};
    private static final List<Decorations.Hovered> ALL = new ArrayList<>();
    private static final AtomicBoolean ATOMIC_BOOLEAN = new AtomicBoolean();
    private static final AtomicBoolean ATOMIC_BOOLEAN_2 = new AtomicBoolean();
    private static final Properties PROPERTIES = new Properties();
    private static boolean flag;
    private static int intValue;
    private static Decorations.Hovered hovered;

    private Decorations() {
    }

    public static void delete(Decorations.Hovered text) {
        if (!text.builtIn()) {
            try {
                Files.deleteIfExists(text.path);
            } catch (IOException ioException) {
                PrintStream out = System.out;
                String s = String.valueOf(ioException);
                out.println("[zelesta] decoration not deleted: " + s);
                return;
            }

            ALL.remove(text);
            if (hovered == text) {
                hovered = null;
            }

            MinecraftClient.getInstance().getTextureManager().destroyTexture(text.texture);
            save();
        }
    }

    public static void save() {
        if (flag) {
            PROPERTIES.clear();

            for (Decorations.Hovered hovered : ALL) {
                String text = hovered.text;
                PROPERTIES.setProperty(text + ".on", Boolean.toString(hovered.on));
                String text2 = hovered.text;
                PROPERTIES.setProperty(text2 + ".size", Float.toString(hovered.floatValue));
                String text3 = hovered.text;
                PROPERTIES.setProperty(text3 + ".x", Float.toString(hovered.floatValue2));
                String text4 = hovered.text;
                PROPERTIES.setProperty(text4 + ".y", Float.toString(hovered.floatValue3));
            }

            try {
                Files.createDirectories(FOLDER);
                Path path = FOLDER.resolve("places.properties.tmp");

                try (OutputStream outputStream = Files.newOutputStream(path)) {
                    PROPERTIES.store(outputStream, "Zelesta decorations");
                }

                Files.move(path, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ioException) {
                PrintStream out = System.out;
                String s4 = String.valueOf(ioException);
                out.println("[zelesta] decoration places not saved: " + s4);
            }
        }
    }

    public static Decorations.Hovered at(float halfFramebufferWidth, float halfFramebufferHeight, float lastMouseX, float lastMouseY) {
        List all = all();

        for (int i = all.size() - 1; i >= 0; i--) {
            Decorations.Hovered hovered = (Decorations.Hovered)all.get(i);
            if (hovered.on) {
                float[] afloat = decorationBounds(hovered, halfFramebufferWidth, halfFramebufferHeight);
                if (lastMouseX >= afloat[0] && lastMouseX <= afloat[0] + afloat[2] && lastMouseY >= afloat[1] && lastMouseY <= afloat[1] + afloat[3]) {
                    return hovered;
                }
            }
        }

        return null;
    }

    public static void resize(Decorations.Hovered hovered, double var1) {
        float[] afloat = decorationBounds(hovered, 0.0F, 0.0F);
        hovered.floatValue = Math.clamp((float)((double)hovered.floatValue * Math.pow(1.1, var1)), 0.2F, 1.5F);
        float[] afloat1 = decorationBounds(hovered, 0.0F, 0.0F);
        hovered.floatValue2 = Math.clamp(hovered.floatValue2 + (afloat1[2] - afloat[2]) / 2.0F, -3000.0F, 10.0F);
        hovered.floatValue3 = Math.clamp(hovered.floatValue3 + (afloat1[3] - afloat[3]) / 2.0F, -3000.0F, 10.0F);
    }

    public static List<Decorations.Hovered> all() {
        loadDecorations();
        return ALL;
    }

    public static void move(Decorations.Hovered hovered, float deltaLastMouseX, float deltaLastMouseY, float halfFramebufferWidth, float halfFramebufferHeight) {
        float[] afloat = decorationBounds(hovered, halfFramebufferWidth, halfFramebufferHeight);
        float f = Math.max(-3000.0F, 10.0F + afloat[2] * 0.5F - halfFramebufferWidth);
        float f1 = Math.max(-3000.0F, 10.0F + afloat[3] * 0.5F - halfFramebufferHeight);
        float f2 = Math.min(10.0F + afloat[2] * 0.5F, 10.0F);
        float f3 = Math.min(10.0F + afloat[3] * 0.5F, 10.0F);
        hovered.floatValue2 = Math.clamp(hovered.floatValue2 + deltaLastMouseX, f, Math.max(f, f2));
        hovered.floatValue3 = Math.clamp(hovered.floatValue3 + deltaLastMouseY, f1, Math.max(f1, f3));
    }

    public static void rescan() {
        if (ATOMIC_BOOLEAN_2.compareAndSet(false, true)) {
            HashSet set = new HashSet();

            for (Decorations.Hovered hovered : ALL) {
                if (!hovered.builtIn()) {
                    set.add(hovered.text);
                }
            }

            Thread.ofPlatform().daemon().name("zelesta-decor-scan").start(() -> {
                ArrayList<Path> list = new ArrayList<>();
                ArrayList<Decorations.Data_cs> list2 = new ArrayList<>();

                try {
                    Files.createDirectories(FOLDER);

                    try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(FOLDER, "*.{png,jpg,jpeg,gif,bmp,PNG,JPG,JPEG,GIF,BMP}")) {
                        for (Path path : directoryStream) {
                            if (list.size() >= 64) {
                                break;
                            }

                            if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                                list.add(path);
                            }
                        }
                    }

                    list.sort(null);

                    for (Path file : list) {
                        if (!set.contains(file.getFileName().toString())) {
                            try {
                                list2.add(new Decorations.Data_cs(file, downscale(CustomPictures.read(file))));
                            } catch (OutOfMemoryError | IOException | RuntimeException throwable) {
                                PrintStream out = System.out;
                                String s3 = String.valueOf(file.getFileName());
                                String message = throwable.getMessage();
                                out.println("[zelesta] decoration skipped " + s3 + ": " + message);
                            }
                        }
                    }
                } catch (IOException ioException) {
                    PrintStream out = System.out;
                    String s2 = String.valueOf(ioException);
                    out.println("[zelesta] decoration folder unreadable: " + s2);
                } finally {
                    MinecraftClient.getInstance().execute(() -> {
                        HashSet set2 = new HashSet();

                        for (Path path : list) {
                            set2.add(path.getFileName().toString());
                        }

                        ALL.removeIf(hovered -> {
                            if (!hovered.builtIn() && !set2.contains(hovered.text)) {
                                MinecraftClient.getInstance().getTextureManager().destroyTexture(hovered.texture);
                                return true;
                            } else {
                                return false;
                            }
                        });

                        for (Decorations.Data_cs data : list2) {
                            registerDecoration(data.file(), data.image(), false);
                        }

                        ATOMIC_BOOLEAN_2.set(false);
                    });
                }
            });
        }
    }

    public static boolean busy() {
        return ATOMIC_BOOLEAN.get();
    }

    public static void resetPlaces() {
        for (Decorations.Hovered hovered : all()) {
            hovered.floatValue2 = 0.0F;
            hovered.floatValue3 = 0.0F;
            hovered.floatValue = 0.3F;
        }

        save();
    }

    public static void render(float halfFramebufferWidth, float halfFramebufferHeight, float alpha, Decorations.Hovered hovered) {
        if (!(alpha <= 0.01F)) {
            for (Decorations.Hovered hovered2 : all()) {
                if (hovered2.on) {
                    float[] afloat = decorationBounds(hovered2, halfFramebufferWidth, halfFramebufferHeight);
                    float f = (1.0F - alpha) * (afloat[2] + 10.0F);
                    Draw.texture(
                        hovered2.texture, afloat[0] - f, afloat[1], afloat[2], afloat[3], ColorUtil.replAlpha(ColorUtil.getColor(255), alpha)
                    );
                    if (hovered2 == hovered) {
                        Draw.outline(
                            afloat[0] - 3.0F,
                            afloat[1] - 3.0F,
                            afloat[2] + 6.0F,
                            afloat[3] + 6.0F,
                            1.0F,
                            ColorUtil.replAlpha(ColorUtil.getColor(255), 0.35F * alpha),
                            8.0F
                        );
                        Draw.rect(
                            afloat[0] + afloat[2] - 4.0F,
                            afloat[1] + afloat[3] - 4.0F,
                            8.0F,
                            8.0F,
                            ColorUtil.replAlpha(ColorUtil.getColor(255), 0.9F * alpha),
                            4.0F
                        );
                    }
                }
            }
        }
    }

    private static void reportFailure(Consumer<String> consumer, String message) {
        System.out.println("[zelesta] decoration upload: " + message);
        MinecraftClient.getInstance().execute(() -> consumer.accept(message));
    }

    private static String chooseImageFile() {
        MemoryStack memoryStack = MemoryStack.stackPush();

        String s1;
        try {
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(TEXTS.length);

            for (String text : TEXTS) {
                pointerBuffer.put(memoryStack.UTF8(text));
            }

            pointerBuffer.flip();
            s1 = TinyFileDialogs.tinyfd_openFileDialog("Choose a decoration picture", null, pointerBuffer, "Pictures", false);
        } catch (Throwable throwable) {
            if (memoryStack != null) {
                try {
                    memoryStack.close();
                } catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
            }

            throw throwable;
        }

        if (memoryStack != null) {
            memoryStack.close();
        }

        return s1;
    }

    private static Path saveDecorationImage(BufferedImage discordAvatar, String fileName) throws IOException {
        Files.createDirectories(FOLDER);
        String s = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(46)) : fileName;
        s = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "_").replaceAll("^_+|_+$", "");
        if (s.isEmpty()) {
            s = "picture";
        }

        if (s.length() > 40) {
            s = s.substring(0, 40);
        }

        Path path = FOLDER.resolve(s + ".png");

        for (int i = 2; Files.exists(path); i++) {
            path = FOLDER.resolve(s + "_" + i + ".png");
        }

        Path folder = FOLDER;
        String s1 = String.valueOf(path.getFileName());
        Path path2 = folder.resolve(s1 + ".tmp");
        if (!ImageIO.write(discordAvatar, "png", path2.toFile())) {
            throw new IOException("The picture could not be saved.");
        } else {
            Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE);
            return path;
        }
    }

    private static Decorations.Hovered registerDecoration(Path path, BufferedImage discordAvatar, boolean var2) {
        String fileName = path.getFileName().toString();

        for (Decorations.Hovered hovered : ALL) {
            if (hovered.text.equals(fileName)) {
                return hovered;
            }
        }

        int i = ++intValue;
        Identifier texture = Identifier.of("client", "dynamic/decor_" + i);
        int j = intValue;
        GuiIcons.register(texture, "zelesta_decor_" + j, discordAvatar, false);
        String name = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(46)) : fileName;
        Decorations.Hovered hovered = new Decorations.Hovered(fileName, name, texture, (float)discordAvatar.getWidth() / (float)discordAvatar.getHeight(), path);
        loadProperties(hovered);
        if (var2) {
            hovered.on = true;
        }

        ALL.add(hovered);
        return hovered;
    }

    private static float floatProperty(String text, float var1) {
        try {
            return Float.parseFloat(PROPERTIES.getProperty(text, Float.toString(var1)));
        } catch (NumberFormatException numberFormatException) {
            return var1;
        }
    }

    private static BufferedImage downscale(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        float f = Math.min(1.0F, 1024.0F / (float)Math.max(width, height));
        int k = Math.max(1, Math.round((float)width * f));
        int l = Math.max(1, Math.round((float)height * f));
        BufferedImage image2 = new BufferedImage(k, l, 2);
        Graphics2D graphics = image2.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(image, 0, 0, k, l, null);
        graphics.dispose();
        return image2;
    }

    private static float[] decorationBounds(Decorations.Hovered hovered, float halfFramebufferWidth, float halfFramebufferHeight) {
        float f = 300.0F * hovered.floatValue;
        float f1 = f * hovered.aspect;
        return new float[]{halfFramebufferWidth - f1 - 10.0F + hovered.floatValue2, halfFramebufferHeight - f - 10.0F + hovered.floatValue3, f1, f};
    }

    private static void loadProperties(Decorations.Hovered hovered) {
        String text = hovered.text;
        hovered.on = Boolean.parseBoolean(PROPERTIES.getProperty(text + ".on", "false"));
        String text2 = hovered.text;
        hovered.floatValue = Math.clamp(floatProperty(text2 + ".size", 0.3F), 0.2F, 1.5F);
        String text3 = hovered.text;
        hovered.floatValue2 = Math.clamp(floatProperty(text3 + ".x", 0.0F), -3000.0F, 10.0F);
        String text4 = hovered.text;
        hovered.floatValue3 = Math.clamp(floatProperty(text4 + ".y", 0.0F), -3000.0F, 10.0F);
    }

    private static void loadDecorations() {
        if (!flag) {
            flag = true;
            ALL.add(new Decorations.Hovered("nerd", "Nerd", Identifier.of("client", "textures/menu/decor/nerd.png"), 1.0F, null));
            ALL.add(new Decorations.Hovered("horse", "Horse", Identifier.of("client", "textures/menu/decor/horse.png"), 0.91276866F, null));
            ALL.add(new Decorations.Hovered("cat", "Cat", Identifier.of("client", "textures/menu/decor/cat.png"), 0.9756098F, null));
            if (Files.isRegularFile(PATH)) {
                try (InputStream input = Files.newInputStream(PATH)) {
                    PROPERTIES.load(input);
                } catch (IOException | IllegalArgumentException exception) {
                    PrintStream out = System.out;
                    String s = String.valueOf(exception);
                    out.println("[zelesta] decoration places unreadable: " + s);
                }
            }

            for (Decorations.Hovered hovered : ALL) {
                loadProperties(hovered);
            }

            rescan();
        }
    }

    public static void hover(Decorations.Hovered hovered2) {
        hovered = hovered2;
    }

    public static void toggle(Decorations.Hovered text) {
        text.on = !text.on;
        save();
    }

    public static int shown() {
        int i = 0;

        for (Decorations.Hovered hovered : all()) {
            if (hovered.on) {
                i++;
            }
        }

        return i;
    }

    public static Decorations.Hovered hovered() {
        return hovered;
    }

    public static void upload(Consumer<String> consumer) {
        if (ATOMIC_BOOLEAN.compareAndSet(false, true)) {
            Thread.ofPlatform().daemon().name("zelesta-decor-pick").start(() -> {
                try {
                    String imageFile = chooseImageFile();
                    if (imageFile == null || imageFile.isBlank()) {
                        return;
                    }

                    BufferedImage saved = downscale(CustomPictures.read(Path.of(imageFile)));
                    Path path = saveDecorationImage(saved, Path.of(imageFile).getFileName().toString());
                    MinecraftClient.getInstance().execute(() -> {
                        registerDecoration(path, saved, true);
                        save();
                    });
                } catch (IOException ioException) {
                    reportFailure(consumer, ioException.getMessage());
                    return;
                } catch (RuntimeException | OutOfMemoryError throwable) {
                    reportFailure(consumer, "This file could not be read as a picture.");
                    return;
                } finally {
                    ATOMIC_BOOLEAN.set(false);
                }
            });
        }
    }

    public static void openFolder() {
        try {
            Files.createDirectories(FOLDER);
        } catch (IOException ioException) {
            PrintStream out = System.out;
            String s = String.valueOf(ioException);
            out.println("[zelesta] decoration folder not created: " + s);
            return;
        }

        Util.getOperatingSystem().open(FOLDER.toFile());
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cs(Path file, BufferedImage image) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Hovered {
        private final String text;
        private final String name;
        private final Identifier texture;
        private final float aspect;
        private final Path path;
        private boolean on;
        private float floatValue = 0.3F;
        private float floatValue2;
        private float floatValue3;

        private Hovered(String text, String name, Identifier texture, float aspect, Path path) {
            this.text = text;
            this.name = name;
            this.texture = texture;
            this.aspect = aspect;
            this.path = path;
        }

        public String name() {
            return this.name;
        }

        public boolean on() {
            return this.on;
        }

        public Identifier texture() {
            return this.texture;
        }

        public boolean builtIn() {
            return this.path == null;
        }

        public float aspect() {
            return this.aspect;
        }
    }
}
