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

    public static void delete(Decorations.Hovered var0) {
        if (!var0.builtIn()) {
            try {
                Files.deleteIfExists(var0.path);
            } catch (IOException var4) {
                PrintStream printstream = System.out;
                String s = String.valueOf(var4);
                printstream.println("[zelesta] decoration not deleted: " + s);
                return;
            }

            ALL.remove(var0);
            if (hovered == var0) {
                hovered = null;
            }

            MinecraftClient.getInstance().getTextureManager().destroyTexture(var0.texture);
            save();
        }
    }

    public static void save() {
        if (flag) {
            PROPERTIES.clear();

            for (Decorations.Hovered decorations$hovered : ALL) {
                String s = decorations$hovered.text;
                PROPERTIES.setProperty(s + ".on", Boolean.toString(decorations$hovered.flag));
                String s1 = decorations$hovered.text;
                PROPERTIES.setProperty(s1 + ".size", Float.toString(decorations$hovered.floatValue));
                String s2 = decorations$hovered.text;
                PROPERTIES.setProperty(s2 + ".x", Float.toString(decorations$hovered.floatValue2));
                String s3 = decorations$hovered.text;
                PROPERTIES.setProperty(s3 + ".y", Float.toString(decorations$hovered.floatValue3));
            }

            try {
                Files.createDirectories(FOLDER);
                Path path = FOLDER.resolve("places.properties.tmp");

                try (OutputStream outputstream = Files.newOutputStream(path)) {
                    PROPERTIES.store(outputstream, "Zelesta decorations");
                }

                Files.move(path, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException var8) {
                PrintStream printstream = System.out;
                String s4 = String.valueOf(var8);
                printstream.println("[zelesta] decoration places not saved: " + s4);
            }
        }
    }

    public static Decorations.Hovered at(float var0, float var1, float var2, float var3) {
        List list = all();

        for (int i = list.size() - 1; i >= 0; i--) {
            Decorations.Hovered decorations$hovered = (Decorations.Hovered)list.get(i);
            if (decorations$hovered.flag) {
                float[] afloat = priv_loa(decorations$hovered, var0, var1);
                if (var2 >= afloat[0] && var2 <= afloat[0] + afloat[2] && var3 >= afloat[1] && var3 <= afloat[1] + afloat[3]) {
                    return decorations$hovered;
                }
            }
        }

        return null;
    }

    public static void resize(Decorations.Hovered var0, double var1) {
        float[] afloat = priv_loa(var0, 0.0F, 0.0F);
        var0.floatValue = Math.clamp((float)((double)var0.floatValue * Math.pow(1.1, var1)), 0.2F, 1.5F);
        float[] afloat1 = priv_loa(var0, 0.0F, 0.0F);
        var0.floatValue2 = Math.clamp(var0.floatValue2 + (afloat1[2] - afloat[2]) / 2.0F, -3000.0F, 10.0F);
        var0.floatValue3 = Math.clamp(var0.floatValue3 + (afloat1[3] - afloat[3]) / 2.0F, -3000.0F, 10.0F);
    }

    public static List<Decorations.Hovered> all() {
        priv_ioa();
        return ALL;
    }

    public static void move(Decorations.Hovered var0, float var1, float var2, float var3, float var4) {
        float[] afloat = priv_loa(var0, var3, var4);
        float f = Math.max(-3000.0F, 10.0F + afloat[2] * 0.5F - var3);
        float f1 = Math.max(-3000.0F, 10.0F + afloat[3] * 0.5F - var4);
        float f2 = Math.min(10.0F + afloat[2] * 0.5F, 10.0F);
        float f3 = Math.min(10.0F + afloat[3] * 0.5F, 10.0F);
        var0.floatValue2 = Math.clamp(var0.floatValue2 + var1, f, Math.max(f, f2));
        var0.floatValue3 = Math.clamp(var0.floatValue3 + var2, f1, Math.max(f1, f3));
    }

    public static void rescan() {
        if (ATOMIC_BOOLEAN_2.compareAndSet(false, true)) {
            HashSet hashset = new HashSet();

            for (Decorations.Hovered decorations$hovered : ALL) {
                if (!decorations$hovered.builtIn()) {
                    hashset.add(decorations$hovered.text);
                }
            }

            Thread.ofPlatform().daemon().name("zelesta-decor-scan").start(() -> {
                ArrayList<Path> arraylist = new ArrayList<>();
                ArrayList<Decorations.Data_cs> arraylist1 = new ArrayList<>();

                try {
                    Files.createDirectories(FOLDER);

                    try (DirectoryStream<Path> directorystream = Files.newDirectoryStream(FOLDER, "*.{png,jpg,jpeg,gif,bmp,PNG,JPG,JPEG,GIF,BMP}")) {
                        for (Path path : directorystream) {
                            if (arraylist.size() >= 64) {
                                break;
                            }

                            if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                                arraylist.add(path);
                            }
                        }
                    }

                    arraylist.sort(null);

                    for (Path path1 : arraylist) {
                        if (!hashset.contains(path1.getFileName().toString())) {
                            try {
                                arraylist1.add(new Decorations.Data_cs(path1, priv_woa(CustomPictures.read(path1))));
                            } catch (OutOfMemoryError | IOException | RuntimeException var17) {
                                PrintStream printstream = System.out;
                                String s3 = String.valueOf(path1.getFileName());
                                String s1 = var17.getMessage();
                                printstream.println("[zelesta] decoration skipped " + s3 + ": " + s1);
                            }
                        }
                    }
                } catch (IOException var19) {
                    PrintStream printstream1 = System.out;
                    String s2 = String.valueOf(var19);
                    printstream1.println("[zelesta] decoration folder unreadable: " + s2);
                } finally {
                    MinecraftClient.getInstance().execute(() -> {
                        HashSet hashset1 = new HashSet();

                        for (Path path2 : arraylist) {
                            hashset1.add(path2.getFileName().toString());
                        }

                        ALL.removeIf(var1xx -> {
                            if (!var1xx.builtIn() && !hashset1.contains(var1xx.text)) {
                                MinecraftClient.getInstance().getTextureManager().destroyTexture(var1xx.texture);
                                return true;
                            } else {
                                return false;
                            }
                        });

                        for (Decorations.Data_cs decorations$data_cs : arraylist1) {
                            priv_ooa(decorations$data_cs.file(), decorations$data_cs.image(), false);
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
        for (Decorations.Hovered decorations$hovered : all()) {
            decorations$hovered.floatValue2 = 0.0F;
            decorations$hovered.floatValue3 = 0.0F;
            decorations$hovered.floatValue = 0.3F;
        }

        save();
    }

    public static void render(float var0, float var1, float var2, Decorations.Hovered var3) {
        if (!(var2 <= 0.01F)) {
            for (Decorations.Hovered decorations$hovered : all()) {
                if (decorations$hovered.flag) {
                    float[] afloat = priv_loa(decorations$hovered, var0, var1);
                    float f = (1.0F - var2) * (afloat[2] + 10.0F);
                    Draw.texture(
                        decorations$hovered.texture, afloat[0] - f, afloat[1], afloat[2], afloat[3], ColorUtil.replAlpha(ColorUtil.getColor(255), var2)
                    );
                    if (decorations$hovered == var3) {
                        Draw.outline(
                            afloat[0] - 3.0F,
                            afloat[1] - 3.0F,
                            afloat[2] + 6.0F,
                            afloat[3] + 6.0F,
                            1.0F,
                            ColorUtil.replAlpha(ColorUtil.getColor(255), 0.35F * var2),
                            8.0F
                        );
                        Draw.rect(
                            afloat[0] + afloat[2] - 4.0F,
                            afloat[1] + afloat[3] - 4.0F,
                            8.0F,
                            8.0F,
                            ColorUtil.replAlpha(ColorUtil.getColor(255), 0.9F * var2),
                            4.0F
                        );
                    }
                }
            }
        }
    }

    private static void priv_goa(Consumer<String> var0, String var1) {
        System.out.println("[zelesta] decoration upload: " + var1);
        MinecraftClient.getInstance().execute(() -> var0.accept(var1));
    }

    private static String priv_foa() {
        MemoryStack memorystack = MemoryStack.stackPush();

        String s1;
        try {
            PointerBuffer pointerbuffer = memorystack.mallocPointer(TEXTS.length);

            for (String s : TEXTS) {
                pointerbuffer.put(memorystack.UTF8(s));
            }

            pointerbuffer.flip();
            s1 = TinyFileDialogs.tinyfd_openFileDialog("Choose a decoration picture", null, pointerbuffer, "Pictures", false);
        } catch (Throwable var8) {
            if (memorystack != null) {
                try {
                    memorystack.close();
                } catch (Throwable var7) {
                    var8.addSuppressed(var7);
                }
            }

            throw var8;
        }

        if (memorystack != null) {
            memorystack.close();
        }

        return s1;
    }

    private static Path priv_poa(BufferedImage var0, String var1) throws IOException {
        Files.createDirectories(FOLDER);
        String s = var1.contains(".") ? var1.substring(0, var1.lastIndexOf(46)) : var1;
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

        Path path2 = FOLDER;
        String s1 = String.valueOf(path.getFileName());
        Path path1 = path2.resolve(s1 + ".tmp");
        if (!ImageIO.write(var0, "png", path1.toFile())) {
            throw new IOException("The picture could not be saved.");
        } else {
            Files.move(path1, path, StandardCopyOption.ATOMIC_MOVE);
            return path;
        }
    }

    private static Decorations.Hovered priv_ooa(Path var0, BufferedImage var1, boolean var2) {
        String s = var0.getFileName().toString();

        for (Decorations.Hovered decorations$hovered : ALL) {
            if (decorations$hovered.text.equals(s)) {
                return decorations$hovered;
            }
        }

        int i = ++intValue;
        Identifier identifier = Identifier.of("client", "dynamic/decor_" + i);
        int j = intValue;
        GuiIcons.register(identifier, "zelesta_decor_" + j, var1, false);
        String s1 = s.contains(".") ? s.substring(0, s.lastIndexOf(46)) : s;
        Decorations.Hovered decorations$hovered1 = new Decorations.Hovered(s, s1, identifier, (float)var1.getWidth() / (float)var1.getHeight(), var0);
        priv_uoa(decorations$hovered1);
        if (var2) {
            decorations$hovered1.flag = true;
        }

        ALL.add(decorations$hovered1);
        return decorations$hovered1;
    }

    private static float priv_voa(String var0, float var1) {
        try {
            return Float.parseFloat(PROPERTIES.getProperty(var0, Float.toString(var1)));
        } catch (NumberFormatException var3) {
            return var1;
        }
    }

    private static BufferedImage priv_woa(BufferedImage var0) {
        int i = var0.getWidth();
        int j = var0.getHeight();
        float f = Math.min(1.0F, 1024.0F / (float)Math.max(i, j));
        int k = Math.max(1, Math.round((float)i * f));
        int l = Math.max(1, Math.round((float)j * f));
        BufferedImage bufferedimage = new BufferedImage(k, l, 2);
        Graphics2D graphics2d = bufferedimage.createGraphics();
        graphics2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2d.drawImage(var0, 0, 0, k, l, null);
        graphics2d.dispose();
        return bufferedimage;
    }

    private static float[] priv_loa(Decorations.Hovered var0, float var1, float var2) {
        float f = 300.0F * var0.floatValue;
        float f1 = f * var0.aspect;
        return new float[]{var1 - f1 - 10.0F + var0.floatValue2, var2 - f - 10.0F + var0.floatValue3, f1, f};
    }

    private static void priv_uoa(Decorations.Hovered var0) {
        String s = var0.text;
        var0.flag = Boolean.parseBoolean(PROPERTIES.getProperty(s + ".on", "false"));
        String s1 = var0.text;
        var0.floatValue = Math.clamp(priv_voa(s1 + ".size", 0.3F), 0.2F, 1.5F);
        String s2 = var0.text;
        var0.floatValue2 = Math.clamp(priv_voa(s2 + ".x", 0.0F), -3000.0F, 10.0F);
        String s3 = var0.text;
        var0.floatValue3 = Math.clamp(priv_voa(s3 + ".y", 0.0F), -3000.0F, 10.0F);
    }

    private static void priv_ioa() {
        if (!flag) {
            flag = true;
            ALL.add(new Decorations.Hovered("nerd", "Nerd", Identifier.of("client", "textures/menu/decor/nerd.png"), 1.0F, null));
            ALL.add(new Decorations.Hovered("horse", "Horse", Identifier.of("client", "textures/menu/decor/horse.png"), 0.91276866F, null));
            ALL.add(new Decorations.Hovered("cat", "Cat", Identifier.of("client", "textures/menu/decor/cat.png"), 0.9756098F, null));
            if (Files.isRegularFile(PATH)) {
                try (InputStream inputstream = Files.newInputStream(PATH)) {
                    PROPERTIES.load(inputstream);
                } catch (IOException | IllegalArgumentException var5) {
                    PrintStream printstream = System.out;
                    String s = String.valueOf(var5);
                    printstream.println("[zelesta] decoration places unreadable: " + s);
                }
            }

            for (Decorations.Hovered decorations$hovered : ALL) {
                priv_uoa(decorations$hovered);
            }

            rescan();
        }
    }

    public static void hover(Decorations.Hovered var0) {
        hovered = var0;
    }

    public static void toggle(Decorations.Hovered var0) {
        var0.flag = !var0.flag;
        save();
    }

    public static int shown() {
        int i = 0;

        for (Decorations.Hovered decorations$hovered : all()) {
            if (decorations$hovered.flag) {
                i++;
            }
        }

        return i;
    }

    public static Decorations.Hovered hovered() {
        return hovered;
    }

    public static void upload(Consumer<String> var0) {
        if (ATOMIC_BOOLEAN.compareAndSet(false, true)) {
            Thread.ofPlatform().daemon().name("zelesta-decor-pick").start(() -> {
                try {
                    String s = priv_foa();
                    if (s == null || s.isBlank()) {
                        return;
                    }

                    BufferedImage bufferedimage = priv_woa(CustomPictures.read(Path.of(s)));
                    Path path = priv_poa(bufferedimage, Path.of(s).getFileName().toString());
                    MinecraftClient.getInstance().execute(() -> {
                        priv_ooa(path, bufferedimage, true);
                        save();
                    });
                } catch (IOException var8) {
                    priv_goa(var0, var8.getMessage());
                    return;
                } catch (RuntimeException | OutOfMemoryError var9) {
                    priv_goa(var0, "This file could not be read as a picture.");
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
        } catch (IOException var3) {
            PrintStream printstream = System.out;
            String s = String.valueOf(var3);
            printstream.println("[zelesta] decoration folder not created: " + s);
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
        private boolean flag;
        private float floatValue = 0.3F;
        private float floatValue2;
        private float floatValue3;

        private Hovered(String var1, String var2, Identifier var3, float var4, Path var5) {
            this.text = var1;
            this.name = var2;
            this.texture = var3;
            this.aspect = var4;
            this.path = var5;
        }

        public String name() {
            return this.name;
        }

        public boolean on() {
            return this.flag;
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
