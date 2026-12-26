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
    private static final Identifier MENU_SF_MEDIUM = Identifier.of("zelesta", "font/menu_sf_medium");
    private static ImageTexture imageTexture;

    private MenuText() {
    }

    private static float pixelScale(float var0, Matrix3x2fc matrix) {
        float scaleFactor = (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
        float f1 = (matrix.m21() + var0 * matrix.m11()) * scaleFactor;
        return ((float)Math.round(f1) / scaleFactor - matrix.m21()) / matrix.m11();
    }

    private static int median(int var0, int var1, int var2) {
        return Math.max(Math.min(var0, var1), Math.min(Math.max(var0, var1), var2));
    }

    private static ImageTexture fontTexture(FontAtlas font) {
        if (imageTexture == null) {
            NativeImage image = font.getTextureObject().getImage();
            NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), false);

            for (int i = 0; i < image.getHeight(); i++) {
                for (int j = 0; j < image.getWidth(); j++) {
                    int colorArgb = image.getColorArgb(j, i);
                    int l = median(colorArgb >> 16 & 0xFF, colorArgb >> 8 & 0xFF, colorArgb & 0xFF);
                    nativeImage.setColorArgb(j, i, 0xFF000000 | l << 16 | l << 8 | l);
                }
            }

            imageTexture = new ImageTexture("menu sf medium", nativeImage).filter(true, false);
            MinecraftClient.getInstance().getTextureManager().registerTexture(MENU_SF_MEDIUM, imageTexture);
        }

        return imageTexture;
    }

    public static boolean draw(GuiRenderState state, TextGuiElementRenderState textGuiElementRenderState) {
        OrderedText orderedText = textGuiElementRenderState.orderedText;
        int color = textGuiElementRenderState.color;
        if (!orderedText.accept((var0x, style, var2x) -> StyleSpriteSource.DEFAULT.equals(style.getFont()))) {
            return false;
        } else {
            FontAtlas font = Client.get().render2D().getFontRenderer().getFont(FontRegistry.sf_medium.getName());
            if (font == null) {
                return false;
            } else {
                font.ensureLoaded();
                if (font.getGlyphCount() != 0 && font.getTextureObject() != null) {
                    boolean[] aboolean = new boolean[]{false};
                    boolean[] aboolean1 = new boolean[]{false};
                    orderedText.accept((var3x, style, var5x) -> {
                        if (font.hasGlyph(var5x)) {
                            aboolean[0] = true;
                        } else if (!Character.isWhitespace(var5x)) {
                            aboolean1[0] = true;
                        }

                        return true;
                    });
                    if (!aboolean[0]) {
                        return false;
                    } else if (color >>> 24 == 0) {
                        return !aboolean1[0];
                    } else {
                        float f = 10.0F / font.getFontSize();
                        float f1 = pixelScale((float)textGuiElementRenderState.y + 4.0F - font.getLineHeight() * f / 2.0F, textGuiElementRenderState.matrix);
                        KawaseBlur text = HudPipelines.text();
                        Matrix4f matrix = GuiPrimitives.pose(textGuiElementRenderState.matrix);
                        BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(text);
                        float[] afloat = new float[]{(float)textGuiElementRenderState.x};
                        orderedText.accept((var8x, style, var10x) -> {
                            if (!font.hasGlyph(var10x)) {
                                afloat[0] += (float)textGuiElementRenderState.textRenderer.getWidth(Character.toString(var10x));
                                return true;
                            } else {
                                Glyph glyph = font.getGlyph(var10x);
                                TextColor color2 = style.getColor();
                                int j = color2 == null ? color : color & 0xFF000000 | color2.getRgb();
                                if (glyph.width > 0.0F) {
                                    float f2 = afloat[0] + glyph.xOffset * f;
                                    float f3 = f1 + glyph.yOffset * f;
                                    float f4 = f2 + glyph.width * f;
                                    float f5 = f3 + glyph.height * f;
                                    bufferBuilder.vertex(matrix, f2, f3, 0.0F).texture(glyph.u0, glyph.v0).color(j);
                                    bufferBuilder.vertex(matrix, f2, f5, 0.0F).texture(glyph.u0, glyph.v1).color(j);
                                    bufferBuilder.vertex(matrix, f4, f5, 0.0F).texture(glyph.u1, glyph.v1).color(j);
                                    bufferBuilder.vertex(matrix, f4, f3, 0.0F).texture(glyph.u1, glyph.v0).color(j);
                                }

                                afloat[0] += glyph.xAdvance * f;
                                return true;
                            }
                        });
                        text.safeGetUniform("DistPerTexel").setter(0.75F / font.getDistanceRange());
                        text.setSampler("Sampler0", fontTexture(font));
                        GuiPrimitives.add(state, textGuiElementRenderState.clipBounds, text, BlendMode.NORMAL, bufferBuilder, null);
                        return !aboolean1[0];
                    }
                } else {
                    return false;
                }
            }
        }
    }
}
