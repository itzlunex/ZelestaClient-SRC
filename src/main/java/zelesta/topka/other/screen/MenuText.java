package zelesta.topka.other.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.TextColor;
import net.minecraft.text.OrderedText;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import zelesta.engine.Client;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.hud.render.gpu.HudPipelines;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.ImageTexture;
import zelesta.topka.other.utils.render.KawaseBlur;
import zelesta.topka.other.utils.render.font.FontAtlas;
import zelesta.topka.other.utils.render.font.FontRegistry;
import zelesta.topka.other.utils.render.font.Glyph;

@Environment(EnvType.CLIENT)
public final class MenuText {
    private static final float FLOAT_VALUE = 10.0F;
    private static final float FLOAT_VALUE_2 = 4.0F;
    private static final float FLOAT_VALUE_3 = 0.75F;
    private static final Identifier IDENTIFIER = Identifier.of("zelesta", "font/menu_sf_medium");
    private static ImageTexture imageTexture;

    private MenuText() {
    }

    private static float priv_ipo(float var0, Matrix3x2fc var1) {
        float f = (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
        float f1 = (var1.m21() + var0 * var1.m11()) * f;
        return ((float)Math.round(f1) / f - var1.m21()) / var1.m11();
    }

    private static int priv_upo(int var0, int var1, int var2) {
        return Math.max(Math.min(var0, var1), Math.min(Math.max(var0, var1), var2));
    }

    private static ImageTexture priv_epo(FontAtlas var0) {
        if (imageTexture == null) {
            NativeImage nativeimage = var0.getTextureObject().getImage();
            NativeImage nativeimage1 = new NativeImage(nativeimage.getWidth(), nativeimage.getHeight(), false);

            for (int i = 0; i < nativeimage.getHeight(); i++) {
                for (int j = 0; j < nativeimage.getWidth(); j++) {
                    int k = nativeimage.getColorArgb(j, i);
                    int l = priv_upo(k >> 16 & 0xFF, k >> 8 & 0xFF, k & 0xFF);
                    nativeimage1.setColorArgb(j, i, 0xFF000000 | l << 16 | l << 8 | l);
                }
            }

            imageTexture = new ImageTexture("menu sf medium", nativeimage1).filter(true, false);
            MinecraftClient.getInstance().getTextureManager().registerTexture(IDENTIFIER, imageTexture);
        }

        return imageTexture;
    }

    public static boolean draw(GuiRenderState var0, TextGuiElementRenderState var1) {
        OrderedText orderedtext = var1.orderedText;
        int i = var1.color;
        if (!orderedtext.accept((var0x, var1x, var2x) -> StyleSpriteSource.DEFAULT.equals(var1x.getFont()))) {
            return false;
        } else {
            FontAtlas fontatlas = Client.get().render2D().getFontRenderer().getFont(FontRegistry.sf_medium.getName());
            if (fontatlas == null) {
                return false;
            } else {
                fontatlas.ensureLoaded();
                if (fontatlas.getGlyphCount() != 0 && fontatlas.getTextureObject() != null) {
                    boolean[] aboolean = new boolean[]{false};
                    boolean[] aboolean1 = new boolean[]{false};
                    orderedtext.accept((var3x, var4x, var5x) -> {
                        if (fontatlas.hasGlyph(var5x)) {
                            aboolean[0] = true;
                        } else if (!Character.isWhitespace(var5x)) {
                            aboolean1[0] = true;
                        }

                        return true;
                    });
                    if (!aboolean[0]) {
                        return false;
                    } else if (i >>> 24 == 0) {
                        return !aboolean1[0];
                    } else {
                        float f = 10.0F / fontatlas.getFontSize();
                        float f1 = priv_ipo((float)var1.y + 4.0F - fontatlas.getLineHeight() * f / 2.0F, var1.matrix);
                        KawaseBlur kawaseblur = HudPipelines.text();
                        Matrix4f matrix4f = GuiPrimitives.pose(var1.matrix);
                        BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
                        float[] afloat = new float[]{(float)var1.x};
                        orderedtext.accept((var8x, var9x, var10x) -> {
                            if (!fontatlas.hasGlyph(var10x)) {
                                afloat[0] += (float)var1.textRenderer.getWidth(Character.toString(var10x));
                                return true;
                            } else {
                                Glyph glyph = fontatlas.getGlyph(var10x);
                                TextColor textcolor = var9x.getColor();
                                int j = textcolor == null ? i : i & 0xFF000000 | textcolor.getRgb();
                                if (glyph.width > 0.0F) {
                                    float f2 = afloat[0] + glyph.xOffset * f;
                                    float f3 = f1 + glyph.yOffset * f;
                                    float f4 = f2 + glyph.width * f;
                                    float f5 = f3 + glyph.height * f;
                                    bufferbuilder.vertex(matrix4f, f2, f3, 0.0F).texture(glyph.u0, glyph.v0).color(j);
                                    bufferbuilder.vertex(matrix4f, f2, f5, 0.0F).texture(glyph.u0, glyph.v1).color(j);
                                    bufferbuilder.vertex(matrix4f, f4, f5, 0.0F).texture(glyph.u1, glyph.v1).color(j);
                                    bufferbuilder.vertex(matrix4f, f4, f3, 0.0F).texture(glyph.u1, glyph.v0).color(j);
                                }

                                afloat[0] += glyph.xAdvance * f;
                                return true;
                            }
                        });
                        kawaseblur.safeGetUniform("DistPerTexel").setter(0.75F / fontatlas.getDistanceRange());
                        kawaseblur.setSampler("Sampler0", priv_epo(fontatlas));
                        GuiPrimitives.add(var0, var1.clipBounds, kawaseblur, BlendMode.NORMAL, bufferbuilder, null);
                        return !aboolean1[0];
                    }
                } else {
                    return false;
                }
            }
        }
    }
}
