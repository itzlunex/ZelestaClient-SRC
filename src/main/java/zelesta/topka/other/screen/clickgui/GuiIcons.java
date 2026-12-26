package zelesta.topka.other.screen.clickgui;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage.Format;

@Environment(EnvType.CLIENT)
public final class GuiIcons {
    public static final Identifier ROUNDED_LOGO = Identifier.of("client", "textures/gui/clickgui/dynamic_zelesta_logo.png");
    public static final Identifier ICONS = Identifier.of("client", "textures/gui/clickgui/dynamic_icons.png");
    private static final Identifier ICONS_2 = Identifier.of("client", "textures/gui/clickgui/icons.png");
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 28;
    private static final int INT_VALUE_3 = 5;
    private static final float FLOAT_VALUE = 0.12F;
    private static final double DOUBLE_VALUE = 2.2;
    private static final GuiIcons.Inner_sc CLIENT = new GuiIcons.Inner_sc(
        Identifier.of("client", "textures/gui/clickgui/dynamic_zelesta_hud_logo_exact.png")
    );
    private static final GuiIcons.Inner_sc CLIENT_2 = new GuiIcons.Inner_sc(
        Identifier.of("client", "textures/gui/clickgui/dynamic_zelesta_nametag_logo_exact.png")
    );
    private static final GuiIcons.Inner_sc CLIENT_3 = new GuiIcons.Inner_sc(
        Identifier.of("client", "textures/gui/clickgui/dynamic_zelesta_brand_logo_exact.png")
    );
    private static final GuiIcons.Inner_sc CLIENT_4 = new GuiIcons.Inner_sc(
        Identifier.of("client", "textures/gui/clickgui/dynamic_zelesta_crumb_logo_exact.png")
    );
    private static volatile BufferedImage logo;
    private static volatile GuiIcons.IconCell[] iconCells;
    private static volatile boolean flag = false;
    private static volatile boolean ready = false;
    private static volatile boolean flag2 = false;

    public static GuiIcons.IconCell iconCell(int var0) {
        GuiIcons.IconCell[] iconCells2 = iconCells;
        return iconCells2 == null ? GuiIcons.IconCell.cellAt(var0, 0.5F, 0.5F) : iconCells2[var0];
    }

    private GuiIcons() {
    }

    public static void register(Identifier id, String text, BufferedImage saved, boolean discordAvatar) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (discordAvatar) {
            client.getTextureManager().destroyTexture(id);
        }

        ArrayList mipChain = new ArrayList();
        BufferedImage discordAvatar2 = saved;
        mipChain.add(toNativeImage(saved));

        while (discordAvatar2.getWidth() >= 16 && discordAvatar2.getHeight() >= 16) {
            discordAvatar2 = downscaleHalve(discordAvatar2, true);
            mipChain.add(toNativeImage(discordAvatar2));
        }

        client.getTextureManager().registerTexture(id, new GuiIcons.Inner_qt(() -> text, mipChain));
    }

    public static Identifier icons() {
        if (!ready && !flag2) {
            loadAsync();
        }

        return flag ? ICONS : ICONS_2;
    }

    public static void loadAsync() {
        if (!flag2 && !ready) {
            flag2 = true;
            new Thread(() -> {
                try {
                    BufferedImage logo2 = loadLogo();
                    if (logo2 == null) {
                        flag2 = false;
                        return;
                    }

                    logo2 = cropSquare(logo2);
                    BufferedImage saved = fitSize(logo2, 1024);
                    List mipChain = createMipChain(saved);
                    logo = logo2;
                    BufferedImage image = readImage("/assets/client/textures/gui/clickgui/icons.png");
                    if (image != null) {
                        iconCells = measureCells(image);
                    }

                    List mipChain2 = image == null ? null : atlasMipChain(image, 5);
                    MinecraftClient.getInstance().execute(() -> {
                        try {
                            GuiIcons.Inner_qt inner = new GuiIcons.Inner_qt(() -> ROUNDED_LOGO.toString(), mipChain);
                            MinecraftClient.getInstance().getTextureManager().registerTexture(ROUNDED_LOGO, inner);
                            ready = true;
                            if (mipChain2 != null) {
                                MinecraftClient.getInstance().getTextureManager().registerTexture(ICONS, new GuiIcons.Inner_qt(() -> ICONS.toString(), mipChain2));
                                flag = true;
                            }
                        } catch (Throwable throwable) {
                            throwable.printStackTrace();
                        } finally {
                            flag2 = false;
                        }
                    });
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                    flag2 = false;
                }
            }, "ZelestaLogo-Loader").start();
        }
    }

    private static Identifier textureFor(GuiIcons.Inner_sc inner, int var1) {
        Identifier logo2 = getLogo();
        BufferedImage logo3 = logo;
        return ready && logo3 != null && var1 < logo3.getWidth()
            ? inner.textureAtSize(var1, logo2, () -> sharpen(scaleAtlas(logo3, var1, var1), 0.12F))
            : logo2;
    }

    public static Identifier hudLogo(int var0) {
        return textureFor(CLIENT, var0);
    }

    private static BufferedImage loadLogo() {
        String[] astring = new String[]{"/assets/client/textures/gui/clickgui/zelesta_logo.png", "/assets/zelesta/textures/zelesta_logo.png"};

        for (String s : astring) {
            try (InputStream resourceAsStream = GuiIcons.class.getResourceAsStream(s)) {
                if (resourceAsStream != null) {
                    BufferedImage image = ImageIO.read(resourceAsStream);
                    if (image != null) {
                        return image;
                    }
                }
            } catch (Throwable throwable) {
            }
        }

        return null;
    }

    private static NativeImage toNativeImage(BufferedImage discordAvatar) {
        int width = discordAvatar.getWidth();
        int height = discordAvatar.getHeight();
        NativeImage nativeImage = new NativeImage(Format.RGBA, width, height, false);
        int[] aint = new int[width];

        for (int k = 0; k < height; k++) {
            discordAvatar.getRGB(0, k, width, 1, aint, 0, width);

            for (int l = 0; l < width; l++) {
                nativeImage.setColorArgb(l, k, aint[l]);
            }
        }

        return nativeImage;
    }

    private static BufferedImage downscale(BufferedImage logo, int width, int width2) {
        BufferedImage logo2 = logo;
        int width3 = logo.getWidth();

        int height;
        for (height = logo.getHeight(); width3 / 2 >= width && height / 2 >= width2 && width3 > 1 && height > 1; logo2 = resize(logo2, width3, height)) {
            width3 = Math.max(1, width3 / 2);
            height = Math.max(1, height / 2);
        }

        if (width3 != width || height != width2) {
            logo2 = resize(logo2, width, width2);
        }

        return logo2;
    }

    private static List<NativeImage> createMipChain(BufferedImage discordAvatar) {
        ArrayList list = new ArrayList();
        int width = discordAvatar.getWidth();

        for (int j = 0; width >= 16; j++) {
            BufferedImage saved;
            if (j == 0) {
                saved = discordAvatar;
            } else {
                saved = downscale(discordAvatar, width, width);
                saved = width >= 128 ? sharpen(saved) : sharpen(saved, 0.12F);
            }

            list.add(toNativeImage(saved));
            width /= 2;
        }

        return list;
    }

    private static List<NativeImage> atlasMipChain(BufferedImage logo, int var1) {
        ArrayList list = new ArrayList();

        for (int i = 0; i < var1; i++) {
            BufferedImage saved = i == 0 ? logo : scaleAtlas(logo, logo.getWidth() >> i, logo.getHeight() >> i);
            list.add(toNativeImage(saved));
        }

        return list;
    }

    private static BufferedImage resize(BufferedImage logo, int width, int var2) {
        BufferedImage image = new BufferedImage(width, var2, 2);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        graphics.drawImage(logo, 0, 0, width, var2, null);
        graphics.dispose();
        return image;
    }

    private static BufferedImage sharpen(BufferedImage discordAvatar) {
        return sharpen(discordAvatar, 0.03F);
    }

    private static int linearToSrgb(float var0) {
        return Math.clamp((long)Math.round((float)Math.pow((double)var0, 0.45454545454545453) * 255.0F), 0, 255);
    }

    private static BufferedImage fitSize(BufferedImage logo, int width) {
        return logo.getWidth() == width && logo.getHeight() == width ? logo : downscale(logo, width, width);
    }

    private static BufferedImage sharpen(BufferedImage discordAvatar, float var1) {
        float[] afloat = new float[]{0.0F, -var1, 0.0F, -var1, 1.0F + 4.0F * var1, -var1, 0.0F, -var1, 0.0F};
        ConvolveOp convolveOp = new ConvolveOp(new Kernel(3, 3, afloat), 1, null);
        return convolveOp.filter(discordAvatar, null);
    }

    private static BufferedImage readImage(String text) throws IOException {
        BufferedImage image;
        try (InputStream resourceAsStream = GuiIcons.class.getResourceAsStream(text)) {
            image = resourceAsStream == null ? null : ImageIO.read(resourceAsStream);
        }

        return image;
    }

    private static GuiIcons.IconCell[] measureCells(BufferedImage image) {
        int i = image.getWidth() / 8;
        int j = image.getHeight() / 28;
        int[] aint = new int[i * j];
        GuiIcons.IconCell[] iconCells = new GuiIcons.IconCell[224];

        for (int k = 0; k < iconCells.length; k++) {
            image.getRGB(k % 8 * i, k / 8 * j, i, j, aint, 0, i);
            long l = 0L;
            long i1 = 0L;
            long j1 = 0L;

            for (int k1 = 0; k1 < j; k1++) {
                for (int l1 = 0; l1 < i; l1++) {
                    int i2 = aint[k1 * i + l1] >>> 24;
                    l += (long)i2;
                    i1 += (long)l1 * (long)i2;
                    j1 += (long)k1 * (long)i2;
                }
            }

            float centerX = l == 0L ? 0.5F : ((float)i1 / (float)l + 0.5F) / (float)i;
            float centerY = l == 0L ? 0.5F : ((float)j1 / (float)l + 0.5F) / (float)j;
            iconCells[k] = GuiIcons.IconCell.cellAt(k, centerX, centerY);
        }

        return iconCells;
    }

    private static BufferedImage scaleAtlas(BufferedImage logo, int var1, int var2) {
        int width = logo.getWidth();
        int height = logo.getHeight();
        int[] rgb = logo.getRGB(0, 0, width, height, null, 0, width);
        float[] afloat = new float[256];

        for (int k = 0; k < 256; k++) {
            afloat[k] = (float)Math.pow((double)k / 255.0, 2.2);
        }

        float f13 = (float)width / (float)var1;
        float f = (float)height / (float)var2;
        BufferedImage image = new BufferedImage(var1, var2, 2);

        for (int l = 0; l < var2; l++) {
            float f1 = (float)l * f;
            float f2 = f1 + f;

            for (int i1 = 0; i1 < var1; i1++) {
                float f3 = (float)i1 * f13;
                float f4 = f3 + f13;
                float f5 = 0.0F;
                float f6 = 0.0F;
                float f7 = 0.0F;
                float f8 = 0.0F;
                float f9 = 0.0F;

                for (int j1 = (int)f1; j1 < Math.min(height, (int)Math.ceil((double)f2)); j1++) {
                    float f10 = Math.min(f2, (float)(j1 + 1)) - Math.max(f1, (float)j1);

                    for (int k1 = (int)f3; k1 < Math.min(width, (int)Math.ceil((double)f4)); k1++) {
                        float f11 = f10 * (Math.min(f4, (float)(k1 + 1)) - Math.max(f3, (float)k1));
                        int l1 = rgb[j1 * width + k1];
                        float f12 = (float)(l1 >>> 24) / 255.0F * f11;
                        f5 += f12;
                        f6 += afloat[l1 >> 16 & 0xFF] * f12;
                        f7 += afloat[l1 >> 8 & 0xFF] * f12;
                        f8 += afloat[l1 & 0xFF] * f12;
                        f9 += f11;
                    }
                }

                int i2 = Math.round(f5 / f9 * 255.0F);
                int j2 = i2 << 24;
                if (f5 > 0.0F) {
                    j2 |= linearToSrgb(f6 / f5) << 16 | linearToSrgb(f7 / f5) << 8 | linearToSrgb(f8 / f5);
                }

                image.setRGB(i1, l, j2);
            }
        }

        return image;
    }

    private static BufferedImage cropSquare(BufferedImage logo) {
        int width = logo.getWidth();
        int height = logo.getHeight();
        if (width == height) {
            return logo;
        } else {
            int k = Math.min(width, height);
            return logo.getSubimage((width - k) / 2, (height - k) / 2, k, k);
        }
    }

    public static BufferedImage downscaleHalve(BufferedImage logo, boolean var1) {
        int halfWidth = Math.max(1, logo.getWidth() / 2);
        int halfHeight = Math.max(1, logo.getHeight() / 2);
        BufferedImage discordAvatar = resize(logo, halfWidth, halfHeight);
        return var1 && halfWidth >= 64 ? sharpen(discordAvatar) : discordAvatar;
    }

    public static Identifier nametagLogo(int var0) {
        return textureFor(CLIENT_2, var0);
    }

    public static boolean isReady() {
        return ready;
    }

    public static Identifier brandLogo(int var0) {
        return textureFor(CLIENT_3, var0);
    }

    public static Identifier getLogo() {
        if (!ready && !flag2) {
            loadAsync();
        }

        return ready ? ROUNDED_LOGO : ClickGuiWindow.ZELESTA_LOGO;
    }

    public static Identifier crumbLogo(int var0) {
        return textureFor(CLIENT_4, var0);
    }

    @Environment(EnvType.CLIENT)
    public static record IconCell(float u0, float v0, float u1, float v1, float centerX, float centerY) {
        public float top(float centerY, float size) {
            return centerY - this.centerY * size;
        }

        public float left(float centerX, float size) {
            return centerX - this.centerX * size;
        }

        private static GuiIcons.IconCell cellAt(int var0, float centerX, float centerY) {
            int i = var0 % 8;
            int j = var0 / 8;
            return new GuiIcons.IconCell((float)i / 8.0F, (float)j / 28.0F, (float)(i + 1) / 8.0F, (float)(j + 1) / 28.0F, centerX, centerY);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_qt extends AbstractTexture {
        private final List<NativeImage> mipChain;

        public Inner_qt(Supplier<String> supplier, List<NativeImage> mipChain) {
            this.mipChain = mipChain;
            NativeImage nativeImage = mipChain.get(0);
            int width = nativeImage.getWidth();
            int height = nativeImage.getHeight();
            int mipChainSize = mipChain.size();
            GpuDevice device = RenderSystem.getDevice();
            this.glTexture = device.createTexture(supplier, 5, TextureFormat.RGBA8, width, height, 1, mipChainSize);
            this.glTextureView = device.createTextureView(this.glTexture, 0, mipChainSize);
            this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR, true);
            this.upload();
        }

        public void close() {
            if (this.mipChain != null) {
                for (NativeImage nativeImage : this.mipChain) {
                    try {
                        nativeImage.close();
                    } catch (Throwable throwable) {
                    }
                }

                this.mipChain.clear();
            }

            super.close();
        }

        public void upload() {
            if (this.glTexture != null && this.mipChain != null && !this.mipChain.isEmpty()) {
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                for (int i = 0; i < this.mipChain.size(); i++) {
                    NativeImage nativeImage = this.mipChain.get(i);
                    commandEncoder.writeToTexture(this.glTexture, nativeImage, i, 0, 0, 0, nativeImage.getWidth(), nativeImage.getHeight(), 0, 0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sc {
        private final Identifier identifier;
        private int intValue = -1;
        private int intValue2 = -1;

        private Inner_sc(Identifier id) {
            this.identifier = id;
        }

        private Identifier textureAtSize(int var1, Identifier logo, Supplier<BufferedImage> supplier) {
            if (var1 == this.intValue) {
                return this.identifier;
            } else {
                if (var1 > 0 && var1 != this.intValue2) {
                    this.intValue2 = var1;
                    MinecraftClient client = MinecraftClient.getInstance();
                    CompletableFuture.<NativeImage>supplyAsync(() -> GuiIcons.toNativeImage(supplier.get()))
                        .thenAcceptAsync(
                            nativeImage -> {
                                if (this.intValue2 != var1) {
                                    nativeImage.close();
                                } else {
                                    client.getTextureManager()
                                        .registerTexture(
                                            this.identifier, new GuiIcons.Inner_qt(this.identifier::toString, new ArrayList<>(List.of((NativeImage)nativeImage)))
                                        );
                                    this.intValue = var1;
                                }
                            },
                            client
                        )
                        .exceptionally(throwable -> {
                            throwable.printStackTrace();
                            return null;
                        });
                }

                return this.intValue > 0 ? this.identifier : logo;
            }
        }
    }
}
