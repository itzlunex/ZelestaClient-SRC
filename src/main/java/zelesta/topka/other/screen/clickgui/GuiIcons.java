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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/gui/clickgui/icons.png");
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
    private static volatile BufferedImage bufferedImage;
    private static volatile GuiIcons.IconCell[] iconCells;
    private static volatile boolean flag = false;
    private static volatile boolean ready = false;
    private static volatile boolean flag2 = false;

    public static GuiIcons.IconCell iconCell(int var0) {
        GuiIcons.IconCell[] aguiicons$iconcell = iconCells;
        return aguiicons$iconcell == null ? GuiIcons.IconCell.priv_tqq(var0, 0.5F, 0.5F) : aguiicons$iconcell[var0];
    }

    private GuiIcons() {
    }

    public static void register(Identifier var0, String var1, BufferedImage var2, boolean var3) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var3) {
            minecraftclient.getTextureManager().destroyTexture(var0);
        }

        ArrayList arraylist = new ArrayList();
        BufferedImage bufferedimage = var2;
        arraylist.add(priv_zqr(var2));

        while (bufferedimage.getWidth() >= 16 && bufferedimage.getHeight() >= 16) {
            bufferedimage = downscaleHalve(bufferedimage, true);
            arraylist.add(priv_zqr(bufferedimage));
        }

        minecraftclient.getTextureManager().registerTexture(var0, new GuiIcons.Inner_qt(() -> var1, arraylist));
    }

    public static Identifier icons() {
        if (!ready && !flag2) {
            loadAsync();
        }

        return flag ? ICONS : IDENTIFIER;
    }

    public static void loadAsync() {
        if (!flag2 && !ready) {
            flag2 = true;
            new Thread(() -> {
                try {
                    BufferedImage bufferedimage = priv_yqq();
                    if (bufferedimage == null) {
                        flag2 = false;
                        return;
                    }

                    bufferedimage = priv_aaqq(bufferedimage);
                    BufferedImage bufferedimage1 = priv_bbqq(bufferedimage, 1024);
                    List list = priv_jqr(bufferedimage1);
                    bufferedImage = bufferedimage;
                    BufferedImage bufferedimage2 = priv_hqr("/assets/client/textures/gui/clickgui/icons.png");
                    if (bufferedimage2 != null) {
                        iconCells = priv_kqr(bufferedimage2);
                    }

                    List list1 = bufferedimage2 == null ? null : priv_dqr(bufferedimage2, 5);
                    MinecraftClient.getInstance().execute(() -> {
                        try {
                            GuiIcons.Inner_qt guiicons$inner_qt = new GuiIcons.Inner_qt(() -> ROUNDED_LOGO.toString(), list);
                            MinecraftClient.getInstance().getTextureManager().registerTexture(ROUNDED_LOGO, guiicons$inner_qt);
                            ready = true;
                            if (list1 != null) {
                                MinecraftClient.getInstance().getTextureManager().registerTexture(ICONS, new GuiIcons.Inner_qt(() -> ICONS.toString(), list1));
                                flag = true;
                            }
                        } catch (Throwable var6x) {
                            var6x.printStackTrace();
                        } finally {
                            flag2 = false;
                        }
                    });
                } catch (Throwable var5) {
                    var5.printStackTrace();
                    flag2 = false;
                }
            }, "ZelestaLogo-Loader").start();
        }
    }

    private static Identifier priv_nqq(GuiIcons.Inner_sc var0, int var1) {
        Identifier identifier = getLogo();
        BufferedImage bufferedimage = bufferedImage;
        return ready && bufferedimage != null && var1 < bufferedimage.getWidth()
            ? var0.priv_dqq(var1, identifier, () -> priv_rqr(priv_bqr(bufferedimage, var1, var1), 0.12F))
            : identifier;
    }

    public static Identifier hudLogo(int var0) {
        return priv_nqq(CLIENT, var0);
    }

    private static BufferedImage priv_yqq() {
        String[] astring = new String[]{"/assets/client/textures/gui/clickgui/zelesta_logo.png", "/assets/zelesta/textures/zelesta_logo.png"};

        for (String s : astring) {
            try (InputStream inputstream = GuiIcons.class.getResourceAsStream(s)) {
                if (inputstream != null) {
                    BufferedImage bufferedimage = ImageIO.read(inputstream);
                    if (bufferedimage != null) {
                        return bufferedimage;
                    }
                }
            } catch (Throwable var10) {
            }
        }

        return null;
    }

    private static NativeImage priv_zqr(BufferedImage var0) {
        int i = var0.getWidth();
        int j = var0.getHeight();
        NativeImage nativeimage = new NativeImage(Format.RGBA, i, j, false);
        int[] aint = new int[i];

        for (int k = 0; k < j; k++) {
            var0.getRGB(0, k, i, 1, aint, 0, i);

            for (int l = 0; l < i; l++) {
                nativeimage.setColorArgb(l, k, aint[l]);
            }
        }

        return nativeimage;
    }

    private static BufferedImage priv_aqr(BufferedImage var0, int var1, int var2) {
        BufferedImage bufferedimage = var0;
        int i = var0.getWidth();

        int j;
        for (j = var0.getHeight(); i / 2 >= var1 && j / 2 >= var2 && i > 1 && j > 1; bufferedimage = priv_cqr(bufferedimage, i, j)) {
            i = Math.max(1, i / 2);
            j = Math.max(1, j / 2);
        }

        if (i != var1 || j != var2) {
            bufferedimage = priv_cqr(bufferedimage, var1, var2);
        }

        return bufferedimage;
    }

    private static List<NativeImage> priv_jqr(BufferedImage var0) {
        ArrayList arraylist = new ArrayList();
        int i = var0.getWidth();

        for (int j = 0; i >= 16; j++) {
            BufferedImage bufferedimage;
            if (j == 0) {
                bufferedimage = var0;
            } else {
                bufferedimage = priv_aqr(var0, i, i);
                bufferedimage = i >= 128 ? priv_qqr(bufferedimage) : priv_rqr(bufferedimage, 0.12F);
            }

            arraylist.add(priv_zqr(bufferedimage));
            i /= 2;
        }

        return arraylist;
    }

    private static List<NativeImage> priv_dqr(BufferedImage var0, int var1) {
        ArrayList arraylist = new ArrayList();

        for (int i = 0; i < var1; i++) {
            BufferedImage bufferedimage = i == 0 ? var0 : priv_bqr(var0, var0.getWidth() >> i, var0.getHeight() >> i);
            arraylist.add(priv_zqr(bufferedimage));
        }

        return arraylist;
    }

    private static BufferedImage priv_cqr(BufferedImage var0, int var1, int var2) {
        BufferedImage bufferedimage = new BufferedImage(var1, var2, 2);
        Graphics2D graphics2d = bufferedimage.createGraphics();
        graphics2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        graphics2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        graphics2d.drawImage(var0, 0, 0, var1, var2, null);
        graphics2d.dispose();
        return bufferedimage;
    }

    private static BufferedImage priv_qqr(BufferedImage var0) {
        return priv_rqr(var0, 0.03F);
    }

    private static int priv_tqr(float var0) {
        return Math.clamp((long)Math.round((float)Math.pow((double)var0, 0.45454545454545453) * 255.0F), 0, 255);
    }

    private static BufferedImage priv_bbqq(BufferedImage var0, int var1) {
        return var0.getWidth() == var1 && var0.getHeight() == var1 ? var0 : priv_aqr(var0, var1, var1);
    }

    private static BufferedImage priv_rqr(BufferedImage var0, float var1) {
        float[] afloat = new float[]{0.0F, -var1, 0.0F, -var1, 1.0F + 4.0F * var1, -var1, 0.0F, -var1, 0.0F};
        ConvolveOp convolveop = new ConvolveOp(new Kernel(3, 3, afloat), 1, null);
        return convolveop.filter(var0, null);
    }

    private static BufferedImage priv_hqr(String var0) throws IOException {
        BufferedImage bufferedimage;
        try (InputStream inputstream = GuiIcons.class.getResourceAsStream(var0)) {
            bufferedimage = inputstream == null ? null : ImageIO.read(inputstream);
        }

        return bufferedimage;
    }

    private static GuiIcons.IconCell[] priv_kqr(BufferedImage var0) {
        int i = var0.getWidth() / 8;
        int j = var0.getHeight() / 28;
        int[] aint = new int[i * j];
        GuiIcons.IconCell[] aguiicons$iconcell = new GuiIcons.IconCell[224];

        for (int k = 0; k < aguiicons$iconcell.length; k++) {
            var0.getRGB(k % 8 * i, k / 8 * j, i, j, aint, 0, i);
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

            float f = l == 0L ? 0.5F : ((float)i1 / (float)l + 0.5F) / (float)i;
            float f1 = l == 0L ? 0.5F : ((float)j1 / (float)l + 0.5F) / (float)j;
            aguiicons$iconcell[k] = GuiIcons.IconCell.priv_tqq(k, f, f1);
        }

        return aguiicons$iconcell;
    }

    private static BufferedImage priv_bqr(BufferedImage var0, int var1, int var2) {
        int i = var0.getWidth();
        int j = var0.getHeight();
        int[] aint = var0.getRGB(0, 0, i, j, null, 0, i);
        float[] afloat = new float[256];

        for (int k = 0; k < 256; k++) {
            afloat[k] = (float)Math.pow((double)k / 255.0, 2.2);
        }

        float f13 = (float)i / (float)var1;
        float f = (float)j / (float)var2;
        BufferedImage bufferedimage = new BufferedImage(var1, var2, 2);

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

                for (int j1 = (int)f1; j1 < Math.min(j, (int)Math.ceil((double)f2)); j1++) {
                    float f10 = Math.min(f2, (float)(j1 + 1)) - Math.max(f1, (float)j1);

                    for (int k1 = (int)f3; k1 < Math.min(i, (int)Math.ceil((double)f4)); k1++) {
                        float f11 = f10 * (Math.min(f4, (float)(k1 + 1)) - Math.max(f3, (float)k1));
                        int l1 = aint[j1 * i + k1];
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
                    j2 |= priv_tqr(f6 / f5) << 16 | priv_tqr(f7 / f5) << 8 | priv_tqr(f8 / f5);
                }

                bufferedimage.setRGB(i1, l, j2);
            }
        }

        return bufferedimage;
    }

    private static BufferedImage priv_aaqq(BufferedImage var0) {
        int i = var0.getWidth();
        int j = var0.getHeight();
        if (i == j) {
            return var0;
        } else {
            int k = Math.min(i, j);
            return var0.getSubimage((i - k) / 2, (j - k) / 2, k, k);
        }
    }

    public static BufferedImage downscaleHalve(BufferedImage var0, boolean var1) {
        int i = Math.max(1, var0.getWidth() / 2);
        int j = Math.max(1, var0.getHeight() / 2);
        BufferedImage bufferedimage = priv_cqr(var0, i, j);
        return var1 && i >= 64 ? priv_qqr(bufferedimage) : bufferedimage;
    }

    public static Identifier nametagLogo(int var0) {
        return priv_nqq(CLIENT_2, var0);
    }

    public static boolean isReady() {
        return ready;
    }

    public static Identifier brandLogo(int var0) {
        return priv_nqq(CLIENT_3, var0);
    }

    public static Identifier getLogo() {
        if (!ready && !flag2) {
            loadAsync();
        }

        return ready ? ROUNDED_LOGO : ClickGuiWindow.ZELESTA_LOGO;
    }

    public static Identifier crumbLogo(int var0) {
        return priv_nqq(CLIENT_4, var0);
    }

    @Environment(EnvType.CLIENT)
    public static record IconCell(float u0, float v0, float u1, float v1, float centerX, float centerY) {
        public float top(float var1, float var2) {
            return var1 - this.centerY * var2;
        }

        public float left(float var1, float var2) {
            return var1 - this.centerX * var2;
        }

        private static GuiIcons.IconCell priv_tqq(int var0, float var1, float var2) {
            int i = var0 % 8;
            int j = var0 / 8;
            return new GuiIcons.IconCell((float)i / 8.0F, (float)j / 28.0F, (float)(i + 1) / 8.0F, (float)(j + 1) / 28.0F, var1, var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_qt extends AbstractTexture {
        private final List<NativeImage> list;

        public Inner_qt(Supplier<String> var1, List<NativeImage> var2) {
            this.list = var2;
            NativeImage nativeimage = var2.get(0);
            int i = nativeimage.getWidth();
            int j = nativeimage.getHeight();
            int k = var2.size();
            GpuDevice gpudevice = RenderSystem.getDevice();
            this.glTexture = gpudevice.createTexture(var1, 5, TextureFormat.RGBA8, i, j, 1, k);
            this.glTextureView = gpudevice.createTextureView(this.glTexture, 0, k);
            this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR, true);
            this.upload();
        }

        public void close() {
            if (this.list != null) {
                for (NativeImage nativeimage : this.list) {
                    try {
                        nativeimage.close();
                    } catch (Throwable var4) {
                    }
                }

                this.list.clear();
            }

            super.close();
        }

        public void upload() {
            if (this.glTexture != null && this.list != null && !this.list.isEmpty()) {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

                for (int i = 0; i < this.list.size(); i++) {
                    NativeImage nativeimage = this.list.get(i);
                    commandencoder.writeToTexture(this.glTexture, nativeimage, i, 0, 0, 0, nativeimage.getWidth(), nativeimage.getHeight(), 0, 0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sc {
        private final Identifier identifier;
        private int intValue = -1;
        private int intValue2 = -1;

        private Inner_sc(Identifier var1) {
            this.identifier = var1;
        }

        private Identifier priv_dqq(int var1, Identifier var2, Supplier<BufferedImage> var3) {
            if (var1 == this.intValue) {
                return this.identifier;
            } else {
                if (var1 > 0 && var1 != this.intValue2) {
                    this.intValue2 = var1;
                    MinecraftClient minecraftclient = MinecraftClient.getInstance();
                    CompletableFuture.<NativeImage>supplyAsync(() -> GuiIcons.priv_zqr(var3.get()))
                        .thenAcceptAsync(
                            var3x -> {
                                if (this.intValue2 != var1) {
                                    var3x.close();
                                } else {
                                    minecraftclient.getTextureManager()
                                        .registerTexture(
                                            this.identifier, new GuiIcons.Inner_qt(this.identifier::toString, new ArrayList<>(List.of((NativeImage)var3x)))
                                        );
                                    this.intValue = var1;
                                }
                            },
                            minecraftclient
                        )
                        .exceptionally(var0 -> {
                            var0.printStackTrace();
                            return null;
                        });
                }

                return this.intValue > 0 ? this.identifier : var2;
            }
        }
    }
}
