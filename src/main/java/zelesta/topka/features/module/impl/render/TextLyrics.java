package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.MutableText;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.text.StyleSpriteSource.Font;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.fog.FogRenderer.FogType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.hud.media.MediaTracker;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Text Lyrics",
    category = Category.RENDER,
    desc = "3D synced lyrics"
)
@Environment(EnvType.CLIENT)
public class TextLyrics extends Module {
    private static final Logger LOGGER_4 = LoggerFactory.getLogger("client/TextLyrics");
    private static final StyleSpriteSource ZELESTA = new Font(Identifier.of("zelesta", "lyrics_onest"));
    private static final StyleSpriteSource ZELESTA_2 = new Font(Identifier.of("zelesta", "lyrics_unbounded"));
    private static final long LONG_VALUE_53 = 4000L;
    private static final String LOCAL = "local";
    private static final int INT_VALUE_177 = 15728880;
    private static final float FLOAT_VALUE_131 = 10.0F;
    private static final float FLOAT_VALUE_132 = 0.025F;
    private static final float FLOAT_VALUE_133 = 0.06F;
    private static final long LONG_VALUE_54 = 300000000L;
    private static final long LONG_VALUE_55 = 350L;
    private static final long LONG_VALUE_56 = 250L;
    private static final float FLOAT_VALUE_134 = 360.0F;
    private static final double DOUBLE_VALUE_123 = 0.28;
    private static final int INT_VALUE_178 = 10;
    private static final float FLOAT_VALUE_135 = 0.5F;
    private static final float FLOAT_VALUE_136 = 1.1F;
    private static final int INT_VALUE_179 = 3;
    private static final float FLOAT_VALUE_137 = 0.6F;
    private static final float[][] FLOAT_VALUES_12 = new float[][]{{0.28F, 0.36F}, {0.72F, 0.32F}, {0.38F, 0.64F}, {0.64F, 0.58F}, {0.24F, 0.52F}, {0.56F, 0.42F}};
    private static final TextLyrics.Transform TRANSFORM = new TextLyrics.Transform(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
    public final ModeSetting display = new ModeSetting(this, "Display", "Scattered", "Full verse", "Word by word");
    public final ModeSetting fontMode = new ModeSetting(this, "Font", "Onest", "Unbounded", "Vanilla");
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Solid", "Gradient", "Rainbow");
    public final ColorSetting color = new ColorSetting(this, "Color", -1).setVisible(() -> this.colorMode.is("Solid") || this.colorMode.is("Gradient"));
    public final ColorSetting color2 = new ColorSetting(this, "Color 2", -1276673)
        .setVisible(() -> this.colorMode.is("Gradient") || this.display.is("Scattered"));
    public final BooleanSetting gradientFlow = new BooleanSetting(this, "Gradient flow", false).setVisible(() -> this.colorMode.is("Gradient"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow Speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ModeSetting entrance = new ModeSetting(this, "Entrance", "Fade", "Slide", "Pop", "Zoom", "Flip", "None");
    public final ModeSetting exit = new ModeSetting(this, "Exit", "Fade", "Float", "Shrink", "Disintegrate", "None");
    public final ModeSetting wordAnimation = new ModeSetting(this, "Word animation", "Pop", "Fade", "Slide", "Wave", "None")
        .setVisible(() -> !this.display.is("Full verse"));
    public final NumberSetting entranceMs = new NumberSetting(this, "Entrance ms", 700.0F, 100.0F, 1400.0F, 50.0F);
    public final NumberSetting exitMs = new NumberSetting(this, "Exit ms", 300.0F, 100.0F, 1400.0F, 50.0F);
    public final NumberSetting wordMs = new NumberSetting(this, "Word ms", 160.0F, 50.0F, 500.0F, 10.0F).setVisible(() -> !this.display.is("Full verse"));
    public final NumberSetting strength = new NumberSetting(this, "Strength", 100.0F, 0.0F, 200.0F, 5.0F);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", false);
    public final NumberSetting glowPower = new NumberSetting(this, "Glow power", 35.0F, 0.0F, 100.0F, 5.0F).setVisible(() -> this.glow.getValue());
    public final BooleanSetting shadow = new BooleanSetting(this, "Shadow", false);
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", false);
    public final ColorSetting outlineColor = new ColorSetting(this, "Outline Color", -15135702).setVisible(() -> this.outline.getValue());
    public final NumberSetting distance = new NumberSetting(this, "Distance", 6.0F, 2.0F, 40.0F, 0.5F);
    public final NumberSetting height = new NumberSetting(this, "Height", 0.6F, -2.0F, 4.0F, 0.1F);
    public final NumberSetting size = new NumberSetting(this, "Text size", 100.0F, 50.0F, 200.0F, 5.0F);
    public final NumberSetting opacity = new NumberSetting(this, "Text opacity", 100.0F, 10.0F, 100.0F, 5.0F);
    public final NumberSetting wrap = new NumberSetting(this, "Wrap width", 280.0F, 80.0F, 600.0F, 10.0F);
    public final BooleanSetting follow = new BooleanSetting(this, "Follow camera", false);
    public final NumberSetting smoothing = new NumberSetting(this, "Follow smoothing", 90.0F, 0.0F, 500.0F, 10.0F).setVisible(() -> this.follow.getValue());
    public final BooleanSetting facePlayer = new BooleanSetting(this, "Face player", true);
    public final BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", false);
    public final NumberSetting historyCount = new NumberSetting(this, "History lines", 0.0F, 0.0F, 3.0F, 1.0F).setVisible(() -> !this.display.is("Scattered"));
    public final NumberSetting historyTime = new NumberSetting(this, "History time", 3.0F, 0.5F, 8.0F, 0.5F)
        .setVisible(() -> !this.display.is("Scattered") && this.historyCount.getValue() > 0.0F);
    public final NumberSetting historyAlpha = new NumberSetting(this, "History alpha", 45.0F, 10.0F, 100.0F, 5.0F)
        .setVisible(() -> !this.display.is("Scattered") && this.historyCount.getValue() > 0.0F);
    public final NumberSetting scatterWords = new NumberSetting(this, "Scatter words", 2.0F, 1.0F, 4.0F, 1.0F).setVisible(() -> this.display.is("Scattered"));
    public final NumberSetting scatterSpread = new NumberSetting(this, "Scatter spread", 100.0F, 20.0F, 250.0F, 5.0F)
        .setVisible(() -> this.display.is("Scattered"));
    public final NumberSetting scatterTilt = new NumberSetting(this, "Scatter tilt", 18.0F, 0.0F, 45.0F, 1.0F).setVisible(() -> this.display.is("Scattered"));
    public final BooleanSetting emphasis = new BooleanSetting(this, "Emphasis", true).setVisible(() -> this.display.is("Scattered"));
    public final NumberSetting syncOffset = new NumberSetting(this, "Sync offset ms", 0.0F, -1500.0F, 1500.0F, 10.0F);
    private final BufferAllocator bufferAllocator43 = new BufferAllocator(262144);
    private final Deque<TextLyrics.Verse> deque2 = new ArrayDeque<>();
    private final List<TextLyrics.Verse> list43 = new ArrayList<>();
    private final ArrayDeque<TextLyrics.Data_iz> arrayDeque6 = new ArrayDeque<>();
    private final Random random11 = new Random();
    private final Vector3f vector3f8 = new Vector3f();
    private final Vector3f vector3f9 = new Vector3f();
    private final Vector3f vector3f10 = new Vector3f();
    private TextLyrics.Verse verse2;
    private TextLyrics.Verse verse3;
    private MediaTracker.Line line;
    private MediaTracker.Line line2;
    private String text = "";
    private long lastTime55;
    private long longValue33;
    private long retired2;
    private float exitMs2;
    private int intValue120 = -1;
    private float floatValue49 = 1.0F;
    private float floatValue50 = 1.0F;
    private long lastTime56;
    private List<MediaTracker.Line> rawLrcString;

    private Text styledText(String text) {
        MutableText text2 = Text.literal(text);
        String fontMode = this.fontMode.getValue();

        return switch (fontMode) {
            case "Onest" -> text2.styled(style -> style.withFont(ZELESTA));
            case "Unbounded" -> text2.styled(style -> style.withFont(ZELESTA_2));
            default -> text2;
        };
    }

    public static TextLyrics get() {
        return Modules.get(TextLyrics.class);
    }

    private static MediaTracker.Line activeLine(List<MediaTracker.Line> list, long var1) {
        return MediaTracker.activeLine(list, var1);
    }

    private List<TextLyrics.Data_ie> updateVerses(MediaTracker.Line line, long var2, long retired, double var6, Vec3d cameraPos) {
        if (this.verse2 != null || this.verse3 != null || !this.deque2.isEmpty()) {
            this.verse2 = null;
            this.verse3 = null;
            this.deque2.clear();
            this.line = null;
        }

        float exitMs = Math.max(100.0F, this.exitMs.getValue());
        if (line == null) {
            if (this.retired2 == 0L) {
                this.retired2 = retired;
            }

            if (retired - this.retired2 >= 300000000L) {
                this.arrayDeque6.clear();
                this.line2 = null;
                this.retireAll(retired);
            }
        } else {
            this.retired2 = 0L;
            if (this.line2 == null || !isSameLine(this.line2, line)) {
                this.line2 = line;
                this.arrayDeque6.clear();
                this.arrayDeque6.addAll(this.splitIntoParts(line));
            }

            while (!this.arrayDeque6.isEmpty() && this.arrayDeque6.peekFirst().spawnMs() <= var2) {
                this.addPart(this.arrayDeque6.pollFirst(), line, retired, cameraPos);
            }
        }

        for (TextLyrics.Verse verse : this.list43) {
            if (verse.retired == 0L && line != null && var2 > verse.lineEndMs + 350L) {
                verse.retired = retired;
            }

            if (this.retired2 == 0L) {
                updateVisibleWord(verse, var2);
            }
        }

        this.list43.removeIf(verse -> verse.retired != 0L && (float)(retired - verse.retired) / 1000000.0F >= exitMs);
        float alpha = this.retired2 == 0L ? 1.0F : 1.0F - easeOutCubic((float)(retired - this.retired2) / 3.0E8F);
        ArrayList list = new ArrayList(this.list43.size());

        for (TextLyrics.Verse verse : this.list43) {
            this.layoutVerse(verse);
            float scale = 1.0F + 0.35F * (1.0F - easeOutCubic((float)((var6 - (double)verse.born / 1.0E9) / 0.28)));
            TextLyrics.Transform transform = verse.retired == 0L
                ? new TextLyrics.Transform(1.0F, scale, 0.0F, 0.0F, 0.0F, 0.0F)
                : this.exitTransform((float)(retired - verse.retired) / 1000000.0F, exitMs);
            list.add(
                new TextLyrics.Data_ie(verse, transform, alpha, (float)Math.sin(var6 / 0.9 + (double)verse.bobPhase) * 0.06F)
            );
        }

        return list;
    }

    private static boolean isSameLine(MediaTracker.Line line, MediaTracker.Line line2) {
        return line.startMs() == line2.startMs() && line.text().equals(line2.text());
    }

    private void updateCameraAxes(Camera camera, Matrix4f matrix) {
        float f = camera.getYaw() * (float) (Math.PI / 180.0);
        float f1 = camera.getPitch() * (float) (Math.PI / 180.0);
        this.vector3f8
            .set(
                -MathHelper.sin((double)f) * MathHelper.cos((double)f1),
                -MathHelper.sin((double)f1),
                MathHelper.cos((double)f) * MathHelper.cos((double)f1)
            );
        this.vector3f9.set(-MathHelper.cos((double)f), 0.0F, -MathHelper.sin((double)f));
        this.vector3f9.cross(this.vector3f8, this.vector3f10);
        this.floatValue49 = Math.max(0.001F, Math.abs(matrix.m00()));
        this.floatValue50 = Math.max(0.001F, Math.abs(matrix.m11()));
    }

    private TextLyrics.Transform entranceTransform(float var1, float entranceBudget) {
        float entranceMs = this.entranceMs.getValue();
        float f1 = Math.min(1.0F, Math.max(1.0F, entranceBudget) / entranceMs);
        return this.animate(settingKey(this.entrance), MathHelper.clamp(var1 / Math.max(1.0F, entranceMs * f1), 0.0F, 1.0F));
    }

    private TextLyrics.Verse createVerse(MediaTracker.Line line, long born, Vec3d cameraPos) {
        TextLyrics.Verse verse = new TextLyrics.Verse(line.text().trim(), line.startMs(), line.endMs(), wordTimings(line), born);
        verse.estimatedOnsets = estimateWordTimings(line, verse.text.isEmpty() ? new String[0] : verse.text.split("\\s+"));
        this.layoutVerse(verse);
        Vec3d position = this.findPosition(verse, cameraPos);
        verse.position.set(position.x, position.y, position.z);
        this.faceCamera(verse, cameraPos);
        float distance = this.distance.getValue();
        float f1 = (float)(position.distanceTo(cameraPos) / Math.max(0.001, (double)distance));
        verse.baseScale = Math.min(
                0.025F, Math.min(1.2F * distance / (this.floatValue49 * verse.width), 0.42F * distance / (this.floatValue50 * verse.height))
            )
            * Math.min(1.0F, f1);
        verse.entranceBudget = Math.max(40.0F, (float)(MediaTracker.displayEndMs(line) - line.startMs()) * 0.45F);
        return verse;
    }

    private void layoutVerse(TextLyrics.Verse verse) {
        String layoutKey = this.fontMode.getValue() + ":" + this.wrap.getValue();
        if (!layoutKey.equals(verse.layoutKey)) {
            verse.layoutKey = layoutKey;
            verse.glyphs.clear();
            String[] astring = verse.text.isEmpty() ? new String[0] : verse.text.split("\\s+");
            float f = this.textWidth(" ");
            float wrap = this.wrap.getValue();
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            float[] afloat = new float[astring.length];
            float f2 = 0.0F;

            for (int i = 0; i < astring.length; i++) {
                afloat[i] = this.textWidth(astring[i]);
                if (list.isEmpty() || f2 > 0.0F && f2 + f + afloat[i] > wrap) {
                    if (!list.isEmpty()) {
                        list2.add(f2);
                    }

                    list.add(new ArrayList());
                    f2 = 0.0F;
                }

                f2 += (f2 > 0.0F ? f : 0.0F) + afloat[i];
                ((List)list.getLast()).add(i);
            }

            if (!list.isEmpty()) {
                list2.add(f2);
            }

            verse.wordStart = new float[astring.length];
            verse.wordEnd = new float[astring.length];
            verse.width = 1.0F;
            verse.height = (float)Math.max(1, list.size()) * 10.0F;
            int j1 = 0;

            for (int j = 0; j < list.size(); j++) {
                float x = -(Float)list2.get(j) * 0.5F;
                float y = (float)j * 10.0F - verse.height * 0.5F;
                verse.width = Math.max(verse.width, (Float)list2.get(j));

                for (int word : (List<Integer>)list.get(j)) {
                    verse.wordStart[word] = x;
                    String s1 = astring[word];
                    int l = 0;

                    while (l < s1.length()) {
                        int i1 = s1.codePointAt(l);
                        String text = new String(Character.toChars(i1));
                        float advance = this.textWidth(text);
                        verse.glyphs.add(new TextLyrics.Glyph(text, x, y, advance, word, j1++));
                        x += advance;
                        l += Character.charCount(i1);
                    }

                    verse.wordEnd[word] = x;
                    x += f;
                }
            }
        }
    }

    private Vec3d findPosition(TextLyrics.Verse verse, Vec3d cameraPos) {
        float distance = this.distance.getValue();
        float f1 = distance / this.floatValue50 * 0.55F;
        float height = MathHelper.clamp(this.height.getValue(), -f1, f1);
        Vector3f vector3f = new Vector3f(this.vector3f8).mul(distance).add(this.vector3f10.x * height, this.vector3f10.y * height, this.vector3f10.z * height);
        float f3 = 1.0F;
        if (!this.throughWalls.getValue()) {
            float f4 = 0.025F * this.size.getValue() / 100.0F;
            float f5 = (verse.width * 0.5F + 2.0F) * f4;
            float f6 = (verse.height * 0.5F + 2.0F) * f4;

            for (int i = 0; i < 5; i++) {
                Vector3f vector3f2 = new Vector3f(vector3f);
                if (i < 4) {
                    float f7 = i % 2 == 0 ? -f5 : f5;
                    float f8 = i < 2 ? -f6 : f6;
                    vector3f2.add(
                        this.vector3f9.x * f7 + this.vector3f10.x * f8,
                        this.vector3f9.y * f7 + this.vector3f10.y * f8,
                        this.vector3f9.z * f7 + this.vector3f10.z * f8
                    );
                }

                Vec3d vec = cameraPos.add((double)vector3f2.x, (double)vector3f2.y, (double)vector3f2.z);
                BlockHitResult hit = mc.world
                    .raycast(new RaycastContext(cameraPos, vec, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                if (hit.getType() != Type.MISS) {
                    f3 = Math.min(f3, (float)(cameraPos.distanceTo(hit.getPos()) / cameraPos.distanceTo(vec)) * 0.8F);
                }
            }
        }

        vector3f.mul(Math.max(0.02F, f3));
        return cameraPos.add((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    private void faceCamera(TextLyrics.Verse verse, Vec3d cameraPos) {
        if (this.facePlayer.getValue() || !verse.faced) {
            double deltaX = cameraPos.x - verse.position.x;
            double deltaY = cameraPos.y - verse.position.y;
            double deltaZ = cameraPos.z - verse.position.z;
            if (deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ > 1.0E-10) {
                verse.rotation.rotationY((float)Math.atan2(deltaX, deltaZ)).rotateX((float)(-Math.atan2(deltaY, Math.hypot(deltaX, deltaZ))));
                verse.rotation.mul(verse.tilt);
                verse.faced = true;
            }
        }
    }

    private void renderVerse(Matrix4f matrix, TextLyrics.Data_ie data, Vec3d cameraPos, int var4, double var5, Immediate consumers) {
        if ((var4 != 0 || this.glow.getValue()) && (var4 != 1 || this.shadow.getValue()) && (var4 != 2 || this.outline.getValue())) {
            TextLyrics.Verse verse = data.verse();
            TextLyrics.Transform transform = data.transform();
            float f = data.alpha() * transform.alpha() * this.opacity.getValue() / 100.0F;
            if (!(f < 0.02F)) {
                float f1 = verse.baseScale * this.size.getValue() / 100.0F;
                Matrix4f matrix2 = new Matrix4f(matrix)
                    .translate(
                        (float)(verse.position.x - cameraPos.x),
                        (float)(verse.position.y - cameraPos.y + (double)data.lift()),
                        (float)(verse.position.z - cameraPos.z)
                    )
                    .rotate(verse.rotation)
                    .scale(f1, -f1, f1)
                    .translate(0.0F, transform.y(), 0.0F)
                    .rotateX(transform.flip())
                    .rotateZ(transform.roll())
                    .scale(transform.scale());
                TextLyrics.Transform transform2 = this.wordTransform(verse.wordProgress);

                for (TextLyrics.Glyph glyph : verse.glyphs) {
                    if (glyph.word() <= verse.visibleWord) {
                        Matrix4f matrix3 = this.glyphMatrix(matrix2, glyph, verse, transform2, transform.shatter());
                        float f2 = f
                            * (glyph.word() > verse.settledWord ? transform2.alpha() : 1.0F)
                            * disintegrateAlpha(glyph, verse, transform.shatter());
                        if (!(f2 < 0.004F)) {
                            Text text = this.styledText(glyph.text());
                            switch (var4) {
                                case 0:
                                    float f3 = this.glowPower.getValue() / 100.0F;
                                    float f4 = f3 > 0.0F ? f2 * (0.11F + 0.21F * f3) : 0.0F;

                                    for (int i1 = 1; i1 <= 3; i1++) {
                                        int k = multiplyAlpha(this.glyphColor(verse, glyph, var5), f4 / (float)i1);

                                        for (int l = 0; l < 8; l++) {
                                            double d1 = ((double)l + (double)i1 * 0.5) * Math.PI / 4.0;
                                            this.drawText(
                                                text,
                                                glyph.x() + (float)Math.cos(d1) * 1.1F * (float)i1,
                                                glyph.y() + (float)Math.sin(d1) * 1.1F * (float)i1,
                                                k,
                                                matrix3,
                                                consumers
                                            );
                                        }
                                    }
                                    break;
                                case 1:
                                    this.drawText(
                                        text, glyph.x() + 1.0F, glyph.y() + 1.0F, multiplyAlpha(-16777216, f2 * 0.45F), matrix3, consumers
                                    );
                                    break;
                                case 2:
                                    int i = multiplyAlpha(this.outlineColor.getValue(), f2);

                                    for (int j = 0; j < 8; j++) {
                                        double d0 = (double)j * Math.PI / 4.0;
                                        this.drawText(
                                            text,
                                            glyph.x() + (float)Math.cos(d0) * 0.6F,
                                            glyph.y() + (float)Math.sin(d0) * 0.6F,
                                            i,
                                            matrix3,
                                            consumers
                                        );
                                    }
                                    break;
                                default:
                                    this.drawText(
                                        text,
                                        glyph.x(),
                                        glyph.y(),
                                        multiplyAlpha(this.glyphColor(verse, glyph, var5), f2),
                                        matrix3,
                                        consumers
                                    );
                            }
                        }
                    }
                }
            }
        }
    }

    private void resetState() {
        this.verse2 = null;
        this.verse3 = null;
        this.deque2.clear();
        this.list43.clear();
        this.arrayDeque6.clear();
        this.line = null;
        this.line2 = null;
        this.text = "";
        this.lastTime55 = 0L;
        this.longValue33 = 0L;
        this.retired2 = 0L;
        this.exitMs2 = 0.0F;
    }

    private TextLyrics.Data_lp loadLyrics() {
        MediaTracker.Track none = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        boolean flag = none != null && none.present();
        List lines = flag ? MediaTracker.lyrics(none) : null;
        String s = flag ? none.artist() + "|" + none.message() : "local";
        boolean playing = flag && none.isPlaying();
        if (lines == null || lines.isEmpty()) {
            lines = this.customLyrics();
            s = "local";
            playing = true;
        }

        if (lines != null && !lines.isEmpty()) {
            long sessionPositionMs = MediaTracker.getSessionPositionMs();
            if (sessionPositionMs < 0L) {
                sessionPositionMs = System.currentTimeMillis() % 180000L;
            }

            return new TextLyrics.Data_lp(lines, s, sessionPositionMs, playing);
        } else {
            return null;
        }
    }

    private TextLyrics.Transform exitTransform(float var1, float exitMs) {
        float exitMs2 = this.exitMs.getValue();
        float f1 = Math.min(1.0F, Math.max(1.0F, exitMs) / exitMs2);
        float clamped = MathHelper.clamp(var1 / Math.max(1.0F, exitMs2 * f1), 0.0F, 1.0F);
        float f3 = easeOutCubic(clamped);
        float strengthFactor = this.strengthFactor();
        String s = settingKey(this.exit);

        return switch (s) {
            case "none" -> new TextLyrics.Transform(clamped >= 1.0F ? 0.0F : 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            case "float" -> new TextLyrics.Transform(1.0F - f3, 1.0F, -12.0F * f3 * strengthFactor, 0.0F, 0.0F, 0.0F);
            case "shrink" -> new TextLyrics.Transform(1.0F - f3, Math.max(0.1F, 1.0F - 0.6F * f3 * strengthFactor), 0.0F, 0.0F, 0.0F, 0.0F);
            case "disintegrate" -> new TextLyrics.Transform(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, clamped);
            default -> new TextLyrics.Transform(1.0F - f3, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        };
    }

    private List<TextLyrics.Data_iz> splitIntoParts(MediaTracker.Line line) {
        String[] astring = line.text().trim().split("\\s+");
        long[] along = wordTimings(line);
        long[] along1 = estimateWordTimings(line, astring);
        int scatterWords = Math.max(1, this.scatterWords.getValue().intValue());
        ArrayList list = new ArrayList();

        for (int j = 0; j < astring.length; j += scatterWords) {
            int k = Math.min(astring.length, j + scatterWords);
            long[] reveal = new long[k - j];
            int emphasisWord = -1;
            int length = 3;

            for (int j1 = j; j1 < k; j1++) {
                reveal[j1 - j] = along != null ? along[j1] : along1[j1];
                if (this.emphasis.getValue() && astring[j1].length() > length) {
                    length = astring[j1].length();
                    emphasisWord = j1 - j;
                }
            }

            list.add(new TextLyrics.Data_iz(String.join(" ", Arrays.copyOfRange(astring, j, k)), reveal, emphasisWord, reveal[0] - 250L));
        }

        return list;
    }

    private void addPart(TextLyrics.Data_iz data, MediaTracker.Line line, long retired, Vec3d cameraPos) {
        TextLyrics.Verse verse = new TextLyrics.Verse(data.text(), data.reveal()[0], line.endMs(), null, retired);
        verse.revealMs = data.reveal();
        verse.lineEndMs = MediaTracker.displayEndMs(line);
        verse.emphasisWord = data.emphasisWord();
        verse.bobPhase = this.random11.nextFloat() * (float) (Math.PI * 2);
        verse.visibleWord = -1;
        verse.settledWord = -1;
        this.layoutVerse(verse);
        float clamped = MathHelper.clamp(this.scatterSpread.getValue() / 100.0F * 0.7F, 0.0F, 1.75F);
        int i = this.random11.nextInt(FLOAT_VALUES_12.length);
        if (i == this.intValue120) {
            i = (i + 1 + this.random11.nextInt(FLOAT_VALUES_12.length - 1)) % FLOAT_VALUES_12.length;
        }

        this.intValue120 = i;
        float f1 = 0.5F + (FLOAT_VALUES_12[i][0] - 0.5F) * clamped + (this.random11.nextFloat() * 2.0F - 1.0F) * 0.04F;
        float f2 = 0.5F + (FLOAT_VALUES_12[i][1] - 0.5F) * clamped + (this.random11.nextFloat() * 2.0F - 1.0F) * 0.04F;
        float f3 = (f1 * 2.0F - 1.0F) / this.floatValue49;
        float f4 = (1.0F - f2 * 2.0F) / this.floatValue50;
        Vector3f vector3f = new Vector3f(this.vector3f8)
            .add(this.vector3f9.x * f3 + this.vector3f10.x * f4, this.vector3f9.y * f3 + this.vector3f10.y * f4, this.vector3f9.z * f3 + this.vector3f10.z * f4)
            .normalize();
        float f5 = Math.max(1.8F, this.distance.getValue() + (this.random11.nextFloat() * 2.0F - 1.0F) * 0.8F);
        if (!this.throughWalls.getValue()) {
            Vec3d vec = cameraPos.add(
                (double)vector3f.x * ((double)f5 + 0.6), (double)vector3f.y * ((double)f5 + 0.6), (double)vector3f.z * ((double)f5 + 0.6)
            );
            BlockHitResult hit = mc.world.raycast(new RaycastContext(cameraPos, vec, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
            if (hit.getType() != Type.MISS) {
                f5 = (float)Math.max(1.8, cameraPos.distanceTo(hit.getPos()) - 0.6);
            }
        }

        verse.position
            .set(cameraPos.x + (double)(vector3f.x * f5), cameraPos.y + (double)(vector3f.y * f5), cameraPos.z + (double)(vector3f.z * f5));
        float scatterTilt = (float)Math.toRadians((double)this.scatterTilt.getValue().floatValue());
        verse.tilt
            .rotationY((this.random11.nextFloat() * 2.0F - 1.0F) * scatterTilt)
            .rotateX((this.random11.nextFloat() * 2.0F - 1.0F) * scatterTilt * 0.43F)
            .rotateZ((this.random11.nextFloat() * 2.0F - 1.0F) * scatterTilt * 0.25F);
        this.faceCamera(verse, cameraPos);
        verse.baseScale = 0.06F;
        Vector3d vector3d = new Vector3d(
            cameraPos.x + (double)(this.vector3f8.x * f5),
            cameraPos.y + (double)(this.vector3f8.y * f5),
            cameraPos.z + (double)(this.vector3f8.z * f5)
        );

        for (int j = 0; j < 8 && !this.isVisible(verse, cameraPos); j++) {
            if (j < 5) {
                verse.position.lerp(vector3d, 0.3);
                this.faceCamera(verse, cameraPos);
            } else {
                verse.baseScale *= 0.82F;
            }
        }

        int l = 0;

        for (int k = this.list43.size() - 1; k >= 0; k--) {
            TextLyrics.Verse verse2 = this.list43.get(k);
            if (verse2.retired == 0L) {
                if (++l >= 2) {
                    verse2.retired = retired;
                }
            }
        }

        this.list43.add(verse);

        while (this.list43.size() > 10) {
            this.list43.removeFirst();
        }
    }

    private static int multiplyAlpha(int outlineColor, float var1) {
        int i = Math.round((float)(outlineColor >>> 24 & 0xFF) * MathHelper.clamp(var1, 0.0F, 1.0F));
        return i << 24 | outlineColor & 16777215;
    }

    private static void updateVisibleWord(TextLyrics.Verse verse, long var1) {
        int visibleWord = -1;

        for (int visibleWord2 = 0; visibleWord2 < verse.revealMs.length; visibleWord2++) {
            if (var1 + 250L >= verse.revealMs[visibleWord2]) {
                visibleWord = visibleWord2;
            }
        }

        if (visibleWord < 0) {
            verse.visibleWord = -1;
            verse.settledWord = -1;
            verse.wordProgress = 0.0F;
        } else {
            float clamped = MathHelper.clamp((float)(var1 + 250L - verse.revealMs[visibleWord]) / 360.0F, 0.0F, 1.0F);
            verse.visibleWord = visibleWord;
            verse.settledWord = clamped >= 1.0F ? visibleWord : visibleWord - 1;
            verse.wordProgress = clamped;
        }
    }

    private static long[] wordTimings(MediaTracker.Line line) {
        if (!line.hasWordTimings()) {
            return null;
        } else {
            String[] astring = line.text().trim().split("\\s+");
            return astring.length == line.wordStartMs().length ? line.wordStartMs() : null;
        }
    }

    private boolean isVisible(TextLyrics.Verse verse, Vec3d cameraPos) {
        float f = verse.baseScale * this.size.getValue() / 100.0F;
        float f1 = verse.width * 0.5F * f;
        float f2 = verse.height * 0.5F * f;
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 4; i++) {
            vector3f.set(i % 2 == 0 ? -f1 : f1, i < 2 ? -f2 : f2, 0.0F).rotate(verse.rotation);
            float f3 = (float)(verse.position.x - cameraPos.x) + vector3f.x;
            float f4 = (float)(verse.position.y - cameraPos.y) + vector3f.y;
            float f5 = (float)(verse.position.z - cameraPos.z) + vector3f.z;
            float f6 = f3 * this.vector3f8.x + f4 * this.vector3f8.y + f5 * this.vector3f8.z;
            if (f6 < 0.05F) {
                return false;
            }

            float f7 = (f3 * this.vector3f9.x + f4 * this.vector3f9.y + f5 * this.vector3f9.z) * this.floatValue49 / f6;
            float f8 = (f3 * this.vector3f10.x + f4 * this.vector3f10.y + f5 * this.vector3f10.z) * this.floatValue50 / f6;
            if (Math.abs(f7) > 0.84F || Math.abs(f8) > 0.8F) {
                return false;
            }
        }

        return true;
    }

    private void updateEmphasis(TextLyrics.Verse verse, long var2) {
        int wordStartLength = verse.wordStart.length;
        if (wordStartLength != 0 && var2 >= verse.startMs) {
            double wordMs = Math.max(1.0, (double)this.wordMs.getValue().floatValue());
            int visibleWord;
            double d1;
            double d2;
            if (verse.wordTimes != null && verse.wordTimes.length == wordStartLength) {
                if (var2 < verse.wordTimes[0]) {
                    verse.visibleWord = -1;
                    verse.settledWord = -1;
                    return;
                }

                visibleWord = 0;

                while (visibleWord + 1 < wordStartLength && var2 >= verse.wordTimes[visibleWord + 1]) {
                    visibleWord++;
                }

                d1 = (double)(var2 - verse.wordTimes[visibleWord]);
                d2 = visibleWord + 1 < wordStartLength ? (double)(verse.wordTimes[visibleWord + 1] - verse.wordTimes[visibleWord]) : Double.MAX_VALUE;
            } else {
                long[] estimatedOnsets = verse.estimatedOnsets;
                visibleWord = 0;

                while (visibleWord + 1 < wordStartLength && var2 >= estimatedOnsets[visibleWord + 1]) {
                    visibleWord++;
                }

                d1 = (double)(var2 - estimatedOnsets[visibleWord]);
                d2 = visibleWord + 1 < wordStartLength ? (double)(estimatedOnsets[visibleWord + 1] - estimatedOnsets[visibleWord]) : Double.MAX_VALUE;
            }

            float clamped = (float)MathHelper.clamp(d1 / Math.max(1.0, Math.min(wordMs, d2 * 0.8)), 0.0, 1.0);
            verse.visibleWord = visibleWord;
            verse.settledWord = clamped >= 1.0F ? visibleWord : visibleWord - 1;
            verse.wordProgress = 1.0F - (float)Math.cbrt((double)(1.0F - easeOutCubic(clamped)));
        } else {
            verse.visibleWord = -1;
            verse.settledWord = -1;
            verse.wordProgress = 1.0F;
        }
    }

    private TextLyrics.Transform wordTransform(float wordProgress) {
        if (this.display.is("Full verse")) {
            return TRANSFORM;
        } else {
            String s = settingKey(this.wordAnimation);
            if (!s.equals("pop")) {
                return this.animate(s, wordProgress);
            } else {
                float f = easeOutCubic(wordProgress);
                float strengthFactor = this.strengthFactor();
                return new TextLyrics.Transform(0.35F + 0.65F * f, 1.0F + 0.08F * (1.0F - f) * strengthFactor, 2.5F * (1.0F - f) * strengthFactor, 0.0F, 0.0F, 0.0F);
            }
        }
    }

    private float textWidth(String text) {
        return mc.textRenderer.getTextHandler().getWidth(this.styledText(text));
    }

    private static boolean endsWithPunctuation(String text) {
        return text.endsWith(",") || text.endsWith(".") || text.endsWith("!") || text.endsWith("?") || text.endsWith(";") || text.endsWith(":");
    }

    private static float randomOffset(TextLyrics.Verse verse, TextLyrics.Glyph glyph, int var2) {
        long i = verse.startMs * -7046029254386353131L + (long)glyph.index() * -4658895280553007687L + (long)var2 * -7723592293110705685L;
        i ^= i >>> 33;
        i *= -49064778989728563L;
        i ^= i >>> 33;
        i *= -4265267296055464877L;
        i ^= i >>> 33;
        return (float)(i >>> 40) / 1.6777216E7F;
    }

    private Matrix4f glyphMatrix(Matrix4f matrix, TextLyrics.Glyph glyph, TextLyrics.Verse verse, TextLyrics.Transform transform, float var5) {
        Matrix4f matrix2 = new Matrix4f(matrix);
        if (glyph.word() > verse.settledWord) {
            float f = (verse.wordStart[glyph.word()] + verse.wordEnd[glyph.word()]) * 0.5F;
            float f1 = glyph.y() + 5.0F;
            matrix2.translate(f, f1 + transform.y(), 0.0F).rotateZ(transform.roll()).scale(transform.scale(), transform.scale(), 1.0F).translate(-f, -f1, 0.0F);
        }

        if (var5 > 0.0F) {
            float f8 = easeOutCubic(disintegrateProgress(glyph, verse, var5));
            if (f8 > 0.0F) {
                double d0 = (double)randomOffset(verse, glyph, 1) * Math.PI * 2.0;
                float f2 = (14.0F + randomOffset(verse, glyph, 2) * 22.0F) * f8;
                float f3 = (float)Math.cos(d0) * f2;
                float f4 = (float)Math.sin(d0) * f2 * 0.6F - (10.0F + randomOffset(verse, glyph, 3) * 14.0F) * f8;
                float f5 = (randomOffset(verse, glyph, 4) - 0.5F) * 30.0F * f8;
                float f6 = glyph.x() + glyph.advance() * 0.5F;
                float f7 = glyph.y() + 5.0F;
                matrix2.translate(f6 + f3, f7 + f4, f5)
                    .rotateZ((randomOffset(verse, glyph, 5) - 0.5F) * 5.0F * f8)
                    .rotateX((randomOffset(verse, glyph, 6) - 0.5F) * 3.0F * f8)
                    .scale(Math.max(0.05F, 1.0F - 0.6F * f8))
                    .translate(-f6, -f7, 0.0F);
            }
        }

        return matrix2;
    }

    private void drawText(Text text, float var2, float var3, int var4, Matrix4f matrix, Immediate consumers) {
        if (var4 >>> 24 >= 26) {
            mc.textRenderer.draw(text, var2, var3, var4, false, matrix, consumers, TextLayerType.SEE_THROUGH, 0, 15728880);
        }
    }

    private void retireAll(long retired) {
        for (TextLyrics.Verse verse : this.list43) {
            if (verse.retired == 0L) {
                verse.retired = retired;
            }
        }
    }

    private float strengthFactor() {
        return MathHelper.clamp(this.strength.getValue() / 100.0F, 0.0F, 2.0F);
    }

    private static float easeOutCubic(float wordProgress) {
        float wordProgress2 = MathHelper.clamp(wordProgress, 0.0F, 1.0F);
        return 1.0F - (1.0F - wordProgress2) * (1.0F - wordProgress2) * (1.0F - wordProgress2);
    }

    private int glyphColor(TextLyrics.Verse verse, TextLyrics.Glyph glyph, double var3) {
        if (verse.emphasisWord >= 0 && verse.emphasisWord == glyph.word()) {
            return this.color2.getValue();
        } else {
            float clamped = MathHelper.clamp(0.5F + (glyph.x() + glyph.advance() * 0.5F) / Math.max(1.0F, verse.width), 0.0F, 1.0F);
            String colorMode = this.colorMode.getValue();

            return switch (colorMode) {
                    case "Gradient" -> {
                        float progress = this.gradientFlow.getValue() ? 0.5F - 0.5F * (float)Math.cos((Math.PI * 2) * ((double)clamped * 0.5 + var3 / 5.0)) : clamped;
                        yield ColorUtil.interpolateColor(this.color.getValue(), this.color2.getValue(), progress);
                    }
                    case "Theme" -> 0xFF000000 | ColorUtil.getClientColor1(1);
                    case "Rainbow" -> Color.HSBtoRGB(
                    (float)((var3 * 0.1 * (double)this.rainbowSpeed.getValue().floatValue() + (double)clamped * 0.35) % 1.0), 0.6F, 1.0F
                );
                    default -> this.color.getValue();
                }
                | 0xFF000000;
        }
    }

    private List<MediaTracker.Line> customLyrics() {
        long now = System.currentTimeMillis();
        if (now - this.lastTime56 < 4000L) {
            return this.rawLrcString;
        } else {
            this.lastTime56 = now;
            this.rawLrcString = null;
            File file = new File(mc.runDirectory, "zelesta");
            File file2 = new File(file, "lyrics.lrc");
            if (!file2.exists()) {
                file2 = new File(file, "lyrics.txt");
            }

            if (!file2.exists()) {
                return null;
            } else {
                try {
                    this.rawLrcString = MediaTracker.parseRawLrcString(Files.readString(file2.toPath()));
                } catch (IOException ioException) {
                    LOGGER_4.warn("Failed to read local lyrics file {}", file2, ioException);
                }

                return this.rawLrcString;
            }
        }
    }

    private static float disintegrateProgress(TextLyrics.Glyph glyph, TextLyrics.Verse verse, float var2) {
        float f = (float)glyph.index() / (float)Math.max(1, verse.glyphs.size());
        float f1 = 0.45F * (0.6F * f + 0.4F * randomOffset(verse, glyph, 0));
        return MathHelper.clamp((var2 - f1) / 0.55F, 0.0F, 1.0F);
    }

    private TextLyrics.Transform animate(String text, float wordProgress) {
        float wordProgress2 = MathHelper.clamp(wordProgress, 0.0F, 1.0F);
        float alpha = easeOutCubic(wordProgress2);
        float strengthFactor = this.strengthFactor();

        return switch (text) {
            case "none" -> TRANSFORM;
            case "slide" -> new TextLyrics.Transform(alpha, 1.0F, 8.0F * (1.0F - alpha) * strengthFactor, 0.0F, 0.0F, 0.0F);
            case "pop" -> {
                float f3 = wordProgress2 - 1.0F;
                float f4 = 1.0F + 2.70158F * f3 * f3 * f3 + 1.70158F * f3 * f3;
                yield new TextLyrics.Transform(alpha, Math.max(0.1F, 1.0F + 0.25F * (f4 - 1.0F) * strengthFactor), 2.5F * (1.0F - alpha) * strengthFactor, 0.0F, 0.0F, 0.0F);
            }
            case "zoom" -> new TextLyrics.Transform(alpha, Math.max(0.1F, 1.0F - 0.6F * (1.0F - alpha) * strengthFactor), 0.0F, 0.0F, 0.0F, 0.0F);
            case "flip" -> new TextLyrics.Transform(alpha, 1.0F, 0.0F, (float)Math.toRadians(75.0) * (1.0F - alpha) * strengthFactor, 0.0F, 0.0F);
            case "wave" -> new TextLyrics.Transform(
            alpha, 1.0F, (float)Math.sin((double)wordProgress2 * Math.PI * 2.0) * 3.0F * (1.0F - wordProgress2) * strengthFactor, 0.0F, (float)Math.sin((double)wordProgress2 * Math.PI) * 0.12F * strengthFactor, 0.0F
        );
            default -> new TextLyrics.Transform(alpha, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        };
    }

    private static long[] estimateWordTimings(MediaTracker.Line line, String[] texts) {
        long[] along = new long[texts.length];
        float[] afloat = new float[texts.length];
        float f = 0.0F;

        for (int i = 0; i < texts.length; i++) {
            afloat[i] = (float)Math.max(1, MediaTracker.syllables(texts[i])) + (i > 0 && endsWithPunctuation(texts[i - 1]) ? 1.0F : 0.0F);
            f += afloat[i];
        }

        long k = Math.max(1L, MediaTracker.vocalEndMs(line) - line.startMs());
        float f1 = 0.0F;

        for (int j = 0; j < texts.length; j++) {
            along[j] = line.startMs() + (long)((float)k * f1 / Math.max(1.0F, f));
            f1 += afloat[j];
        }

        return along;
    }

    private static float disintegrateAlpha(TextLyrics.Glyph glyph, TextLyrics.Verse verse, float var2) {
        return var2 <= 0.0F ? 1.0F : (float)Math.pow((double)(1.0F - disintegrateProgress(glyph, verse, var2)), 1.4);
    }

    private static String settingKey(ModeSetting modeSetting) {
        return modeSetting.getValue().toLowerCase(Locale.ROOT);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
        this.rawLrcString = null;
    }

    private List<TextLyrics.Data_ie> updateScatteredParts(MediaTracker.Line line, long var2, long retired, double var6, Vec3d cameraPos) {
        if (!this.list43.isEmpty() || !this.arrayDeque6.isEmpty()) {
            this.list43.clear();
            this.arrayDeque6.clear();
            this.line2 = null;
        }

        if (line == null) {
            if (this.retired2 == 0L) {
                this.retired2 = retired;
            }

            if (retired - this.retired2 >= 300000000L) {
                this.verse2 = null;
                this.verse3 = null;
                this.deque2.clear();
                this.line = null;
            }
        } else {
            this.retired2 = 0L;
            if (this.line == null || !isSameLine(this.line, line)) {
                this.verse3 = null;
                this.exitMs2 = 0.0F;
                if (this.verse2 != null) {
                    this.verse2.retired = retired;
                    this.verse2.retiredAlpha = this.entranceTransform((float)(retired - this.verse2.born) / 1000000.0F, this.verse2.entranceBudget).alpha();
                    this.verse2.visibleWord = Integer.MAX_VALUE;
                    this.verse2.settledWord = Integer.MAX_VALUE;
                    this.verse2.wordProgress = 1.0F;
                    if (this.historyCount.getValue() > 0.0F) {
                        this.deque2.addFirst(this.verse2);
                    } else {
                        this.verse3 = this.verse2;
                        this.exitMs2 = Math.min(
                            this.exitMs.getValue(), Math.min(this.entranceMs.getValue() * 0.32F, (float)(line.endMs() - line.startMs()) * 0.15F)
                        );
                    }
                }

                this.line = line;
                this.verse2 = this.createVerse(line, retired, cameraPos);
            }
        }

        while (this.deque2.size() > this.historyCount.getValue().intValue()) {
            this.deque2.removeLast();
        }

        this.deque2.removeIf(verse -> (double)(retired - verse.retired) / 1.0E9 >= (double)this.historyTime.getValue().floatValue());
        if (this.verse2 != null && this.retired2 == 0L) {
            this.layoutVerse(this.verse2);
            if (this.follow.getValue()) {
                float smoothing = this.smoothing.getValue();
                Vec3d position = this.findPosition(this.verse2, cameraPos);
                this.verse2
                    .position
                    .lerp(
                        new Vector3d(position.x, position.y, position.z),
                        !(smoothing <= 0.0F) && !(var6 > 0.5) ? 1.0 - Math.exp(-var6 * 1000.0 / (double)smoothing) : 1.0
                    );
            }

            this.faceCamera(this.verse2, cameraPos);
            if (this.display.is("Word by word")) {
                this.updateEmphasis(this.verse2, var2);
            } else {
                this.verse2.visibleWord = Integer.MAX_VALUE;
                this.verse2.settledWord = Integer.MAX_VALUE;
                this.verse2.wordProgress = 1.0F;
            }
        }

        ArrayList list = new ArrayList(this.deque2.size() + 2);
        float alpha = this.retired2 == 0L ? 1.0F : 1.0F - easeOutCubic((float)(retired - this.retired2) / 3.0E8F);
        int i = this.deque2.size();
        Iterator iterator = this.deque2.descendingIterator();

        while (iterator.hasNext()) {
            TextLyrics.Verse verse = (TextLyrics.Verse)iterator.next();
            this.layoutVerse(verse);
            this.faceCamera(verse, cameraPos);
            float f1 = (float)(retired - verse.retired) / 1000000.0F;
            float f2 = this.historyTime.getValue() * 1000.0F;
            float exitMs = Math.min(this.exitMs.getValue(), f2);
            TextLyrics.Transform transform = this.exitTransform(Math.max(0.0F, f1 - (f2 - exitMs)), exitMs);
            float alpha2 = alpha * verse.retiredAlpha * this.historyAlpha.getValue() / 100.0F;
            list.add(new TextLyrics.Data_ie(verse, transform, alpha2, (float)(i--) * 0.5F * easeOutCubic(f1 / 400.0F)));
        }

        if (this.verse3 != null) {
            this.layoutVerse(this.verse3);
            this.faceCamera(this.verse3, cameraPos);
            float f6 = (float)(retired - this.verse3.retired) / 1000000.0F;
            if (f6 >= this.exitMs2) {
                this.verse3 = null;
            } else {
                list.add(new TextLyrics.Data_ie(this.verse3, this.exitTransform(f6, this.exitMs2), alpha * this.verse3.retiredAlpha, 0.0F));
            }
        }

        if (this.verse2 != null && this.verse3 == null) {
            list.add(
                new TextLyrics.Data_ie(
                    this.verse2, this.entranceTransform((float)(retired - this.verse2.born) / 1000000.0F - this.exitMs2, this.verse2.entranceBudget), alpha, 0.0F
                )
            );
        }

        return list;
    }

    public void renderWorld(Matrix4f matrix, Matrix4f matrix2, float tickProgress) {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            TextLyrics.Data_lp lyrics = this.loadLyrics();
            if (lyrics == null) {
                this.resetState();
            } else {
                long now = System.nanoTime();
                double d0 = this.lastTime55 == 0L ? 0.0 : (double)(now - this.lastTime55) / 1.0E9;
                boolean flag = this.lastTime55 != 0L
                    && (
                        lyrics.position() < this.longValue33 - 500L
                            || lyrics.position() - this.longValue33 > (now - this.lastTime55) / 1000000L + 1500L
                    );
                if (!lyrics.key().equals(this.text) || flag) {
                    this.resetState();
                    this.text = lyrics.key();
                }

                this.longValue33 = lyrics.position();
                this.lastTime55 = now;
                Camera camera = mc.gameRenderer.getCamera();
                Vec3d cameraPos = camera.getCameraPos();
                this.updateCameraAxes(camera, matrix2);
                long j = lyrics.position() + this.syncOffset.getValue().longValue();
                MediaTracker.Line line = lyrics.playing() ? activeLine(lyrics.lines(), j) : null;
                double d1 = (double)now / 1.0E9;
                List<TextLyrics.Data_ie> list = this.display.is("Scattered")
                    ? this.updateVerses(line, j, now, d1, cameraPos)
                    : this.updateScatteredParts(line, j, now, d0, cameraPos);
                if (!list.isEmpty()) {
                    Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator43);
                    GpuBufferSlice shaderFog = RenderSystem.getShaderFog();
                    RenderSystem.setShaderFog(mc.gameRenderer.fogRenderer.getFogBuffer(FogType.NONE));

                    try {
                        for (int k = 0; k < 2; k++) {
                            for (TextLyrics.Data_ie data : list) {
                                this.renderVerse(matrix, data, cameraPos, k, d1, consumers);
                            }
                        }

                        consumers.draw();

                        for (int l = 2; l < 4; l++) {
                            for (TextLyrics.Data_ie data : list) {
                                this.renderVerse(matrix, data, cameraPos, l, d1, consumers);
                            }

                            consumers.draw();
                        }
                    } finally {
                        RenderSystem.setShaderFog(shaderFog);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
        this.rawLrcString = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ie(TextLyrics.Verse verse, TextLyrics.Transform transform, float alpha, float lift) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iz(String text, long[] reveal, int emphasisWord, long spawnMs) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lp(List<MediaTracker.Line> lines, String key, long position, boolean playing) {
    }

    @Environment(EnvType.CLIENT)
    private static record Glyph(String text, float x, float y, float advance, int word, int index) {
    }

    @Environment(EnvType.CLIENT)
    private static record Transform(float alpha, float scale, float y, float flip, float roll, float shatter) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Verse {
        public final String text;
        public final long startMs;
        public final long endMs;
        public final long[] wordTimes;
        public final long born;
        public final List<TextLyrics.Glyph> glyphs = new ArrayList<>();
        public final Vector3d position = new Vector3d();
        public final Quaternionf rotation = new Quaternionf();
        public final Quaternionf tilt = new Quaternionf();
        public String layoutKey;
        public float[] wordStart = new float[0];
        public float[] wordEnd = new float[0];
        public float width = 1.0F;
        public float height = 10.0F;
        public float baseScale = 0.025F;
        public float entranceBudget = 40.0F;
        public long retired;
        public float retiredAlpha = 1.0F;
        public int visibleWord = Integer.MAX_VALUE;
        public int settledWord = Integer.MAX_VALUE;
        public float wordProgress = 1.0F;
        public boolean faced;
        public long[] revealMs = new long[0];
        public long[] estimatedOnsets = new long[0];
        public long lineEndMs;
        public float bobPhase;
        public int emphasisWord = -1;

        public Verse(String text, long startMs, long endMs, long[] wordTimes, long born) {
            this.text = text;
            this.startMs = startMs;
            this.endMs = endMs;
            this.wordTimes = wordTimes;
            this.born = born;
        }
    }
}
