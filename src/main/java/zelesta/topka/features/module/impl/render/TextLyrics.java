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
    private static final Logger LOGGER = LoggerFactory.getLogger("client/TextLyrics");
    private static final StyleSpriteSource ZELESTA = new Font(Identifier.of("zelesta", "lyrics_onest"));
    private static final StyleSpriteSource ZELESTA_2 = new Font(Identifier.of("zelesta", "lyrics_unbounded"));
    private static final long LONG_VALUE = 4000L;
    private static final String LOCAL = "local";
    private static final int INT_VALUE = 15728880;
    private static final float FLOAT_VALUE = 10.0F;
    private static final float FLOAT_VALUE_2 = 0.025F;
    private static final float FLOAT_VALUE_3 = 0.06F;
    private static final long LONG_VALUE_2 = 300000000L;
    private static final long LONG_VALUE_3 = 350L;
    private static final long LONG_VALUE_4 = 250L;
    private static final float FLOAT_VALUE_4 = 360.0F;
    private static final double DOUBLE_VALUE = 0.28;
    private static final int INT_VALUE_2 = 10;
    private static final float FLOAT_VALUE_5 = 0.5F;
    private static final float FLOAT_VALUE_6 = 1.1F;
    private static final int INT_VALUE_3 = 3;
    private static final float FLOAT_VALUE_7 = 0.6F;
    private static final float[][] FLOAT_VALUES = new float[][]{{0.28F, 0.36F}, {0.72F, 0.32F}, {0.38F, 0.64F}, {0.64F, 0.58F}, {0.24F, 0.52F}, {0.56F, 0.42F}};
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
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final Deque<TextLyrics.Verse> deque = new ArrayDeque<>();
    private final List<TextLyrics.Verse> list = new ArrayList<>();
    private final ArrayDeque<TextLyrics.Data_iz> arrayDeque = new ArrayDeque<>();
    private final Random random = new Random();
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private TextLyrics.Verse verse;
    private TextLyrics.Verse verse2;
    private MediaTracker.Line line;
    private MediaTracker.Line line2;
    private String text = "";
    private long longValue;
    private long longValue2;
    private long longValue3;
    private float floatValue;
    private int intValue = -1;
    private float floatValue2 = 1.0F;
    private float floatValue3 = 1.0F;
    private long longValue4;
    private List<MediaTracker.Line> list2;

    private Text priv_dkb(String var1) {
        MutableText mutabletext = Text.literal(var1);
        String s = this.fontMode.getValue();

        return switch (s) {
            case "Onest" -> mutabletext.styled(var0 -> var0.withFont(ZELESTA));
            case "Unbounded" -> mutabletext.styled(var0 -> var0.withFont(ZELESTA_2));
            default -> mutabletext;
        };
    }

    public static TextLyrics get() {
        return Modules.get(TextLyrics.class);
    }

    private static MediaTracker.Line priv_xkb(List<MediaTracker.Line> var0, long var1) {
        return MediaTracker.activeLine(var0, var1);
    }

    private List<TextLyrics.Data_ie> priv_dka(MediaTracker.Line var1, long var2, long var4, double var6, Vec3d var8) {
        if (this.verse != null || this.verse2 != null || !this.deque.isEmpty()) {
            this.verse = null;
            this.verse2 = null;
            this.deque.clear();
            this.line = null;
        }

        float f = Math.max(100.0F, this.exitMs.getValue());
        if (var1 == null) {
            if (this.longValue3 == 0L) {
                this.longValue3 = var4;
            }

            if (var4 - this.longValue3 >= 300000000L) {
                this.arrayDeque.clear();
                this.line2 = null;
                this.priv_mka(var4);
            }
        } else {
            this.longValue3 = 0L;
            if (this.line2 == null || !priv_skb(this.line2, var1)) {
                this.line2 = var1;
                this.arrayDeque.clear();
                this.arrayDeque.addAll(this.priv_pka(var1));
            }

            while (!this.arrayDeque.isEmpty() && this.arrayDeque.peekFirst().spawnMs() <= var2) {
                this.priv_wka(this.arrayDeque.pollFirst(), var1, var4, var8);
            }
        }

        for (TextLyrics.Verse textlyrics$verse : this.list) {
            if (textlyrics$verse.retired == 0L && var1 != null && var2 > textlyrics$verse.lineEndMs + 350L) {
                textlyrics$verse.retired = var4;
            }

            if (this.longValue3 == 0L) {
                priv_nka(textlyrics$verse, var2);
            }
        }

        this.list.removeIf(var3 -> var3.retired != 0L && (float)(var4 - var3.retired) / 1000000.0F >= f);
        float f2 = this.longValue3 == 0L ? 1.0F : 1.0F - priv_jkb((float)(var4 - this.longValue3) / 3.0E8F);
        ArrayList arraylist = new ArrayList(this.list.size());

        for (TextLyrics.Verse textlyrics$verse1 : this.list) {
            this.priv_hkb(textlyrics$verse1);
            float f1 = 1.0F + 0.35F * (1.0F - priv_jkb((float)((var6 - (double)textlyrics$verse1.born / 1.0E9) / 0.28)));
            TextLyrics.Transform textlyrics$transform = textlyrics$verse1.retired == 0L
                ? new TextLyrics.Transform(1.0F, f1, 0.0F, 0.0F, 0.0F, 0.0F)
                : this.priv_bbka((float)(var4 - textlyrics$verse1.retired) / 1000000.0F, f);
            arraylist.add(
                new TextLyrics.Data_ie(textlyrics$verse1, textlyrics$transform, f2, (float)Math.sin(var6 / 0.9 + (double)textlyrics$verse1.bobPhase) * 0.06F)
            );
        }

        return arraylist;
    }

    private static boolean priv_skb(MediaTracker.Line var0, MediaTracker.Line var1) {
        return var0.startMs() == var1.startMs() && var0.text().equals(var1.text());
    }

    private void priv_fka(Camera var1, Matrix4f var2) {
        float f = var1.getYaw() * (float) (Math.PI / 180.0);
        float f1 = var1.getPitch() * (float) (Math.PI / 180.0);
        this.vector3f
            .set(
                -MathHelper.sin((double)f) * MathHelper.cos((double)f1),
                -MathHelper.sin((double)f1),
                MathHelper.cos((double)f) * MathHelper.cos((double)f1)
            );
        this.vector3f2.set(-MathHelper.cos((double)f), 0.0F, -MathHelper.sin((double)f));
        this.vector3f2.cross(this.vector3f, this.vector3f3);
        this.floatValue2 = Math.max(0.001F, Math.abs(var2.m00()));
        this.floatValue3 = Math.max(0.001F, Math.abs(var2.m11()));
    }

    private TextLyrics.Transform priv_aaka(float var1, float var2) {
        float f = this.entranceMs.getValue();
        float f1 = Math.min(1.0F, Math.max(1.0F, var2) / f);
        return this.priv_bkb(priv_ckb(this.entrance), MathHelper.clamp(var1 / Math.max(1.0F, f * f1), 0.0F, 1.0F));
    }

    private TextLyrics.Verse priv_vka(MediaTracker.Line var1, long var2, Vec3d var4) {
        TextLyrics.Verse textlyrics$verse = new TextLyrics.Verse(var1.text().trim(), var1.startMs(), var1.endMs(), priv_qkb(var1), var2);
        textlyrics$verse.estimatedOnsets = priv_rkb(var1, textlyrics$verse.text.isEmpty() ? new String[0] : textlyrics$verse.text.split("\\s+"));
        this.priv_hkb(textlyrics$verse);
        Vec3d vec3d = this.priv_oka(textlyrics$verse, var4);
        textlyrics$verse.position.set(vec3d.x, vec3d.y, vec3d.z);
        this.priv_gka(textlyrics$verse, var4);
        float f = this.distance.getValue();
        float f1 = (float)(vec3d.distanceTo(var4) / Math.max(0.001, (double)f));
        textlyrics$verse.baseScale = Math.min(
                0.025F, Math.min(1.2F * f / (this.floatValue2 * textlyrics$verse.width), 0.42F * f / (this.floatValue3 * textlyrics$verse.height))
            )
            * Math.min(1.0F, f1);
        textlyrics$verse.entranceBudget = Math.max(40.0F, (float)(MediaTracker.displayEndMs(var1) - var1.startMs()) * 0.45F);
        return textlyrics$verse;
    }

    private void priv_hkb(TextLyrics.Verse var1) {
        String s = this.fontMode.getValue() + ":" + this.wrap.getValue();
        if (!s.equals(var1.layoutKey)) {
            var1.layoutKey = s;
            var1.glyphs.clear();
            String[] astring = var1.text.isEmpty() ? new String[0] : var1.text.split("\\s+");
            float f = this.priv_kkb(" ");
            float f1 = this.wrap.getValue();
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();
            float[] afloat = new float[astring.length];
            float f2 = 0.0F;

            for (int i = 0; i < astring.length; i++) {
                afloat[i] = this.priv_kkb(astring[i]);
                if (arraylist.isEmpty() || f2 > 0.0F && f2 + f + afloat[i] > f1) {
                    if (!arraylist.isEmpty()) {
                        arraylist1.add(f2);
                    }

                    arraylist.add(new ArrayList());
                    f2 = 0.0F;
                }

                f2 += (f2 > 0.0F ? f : 0.0F) + afloat[i];
                ((List)arraylist.getLast()).add(i);
            }

            if (!arraylist.isEmpty()) {
                arraylist1.add(f2);
            }

            var1.wordStart = new float[astring.length];
            var1.wordEnd = new float[astring.length];
            var1.width = 1.0F;
            var1.height = (float)Math.max(1, arraylist.size()) * 10.0F;
            int j1 = 0;

            for (int j = 0; j < arraylist.size(); j++) {
                float f3 = -(Float)arraylist1.get(j) * 0.5F;
                float f4 = (float)j * 10.0F - var1.height * 0.5F;
                var1.width = Math.max(var1.width, (Float)arraylist1.get(j));

                for (int k : (List<Integer>)arraylist.get(j)) {
                    var1.wordStart[k] = f3;
                    String s1 = astring[k];
                    int l = 0;

                    while (l < s1.length()) {
                        int i1 = s1.codePointAt(l);
                        String s2 = new String(Character.toChars(i1));
                        float f5 = this.priv_kkb(s2);
                        var1.glyphs.add(new TextLyrics.Glyph(s2, f3, f4, f5, k, j1++));
                        f3 += f5;
                        l += Character.charCount(i1);
                    }

                    var1.wordEnd[k] = f3;
                    f3 += f;
                }
            }
        }
    }

    private Vec3d priv_oka(TextLyrics.Verse var1, Vec3d var2) {
        float f = this.distance.getValue();
        float f1 = f / this.floatValue3 * 0.55F;
        float f2 = MathHelper.clamp(this.height.getValue(), -f1, f1);
        Vector3f vector3fx = new Vector3f(this.vector3f).mul(f).add(this.vector3f3.x * f2, this.vector3f3.y * f2, this.vector3f3.z * f2);
        float f3 = 1.0F;
        if (!this.throughWalls.getValue()) {
            float f4 = 0.025F * this.size.getValue() / 100.0F;
            float f5 = (var1.width * 0.5F + 2.0F) * f4;
            float f6 = (var1.height * 0.5F + 2.0F) * f4;

            for (int i = 0; i < 5; i++) {
                Vector3f vector3f1 = new Vector3f(vector3fx);
                if (i < 4) {
                    float f7 = i % 2 == 0 ? -f5 : f5;
                    float f8 = i < 2 ? -f6 : f6;
                    vector3f1.add(
                        this.vector3f2.x * f7 + this.vector3f3.x * f8,
                        this.vector3f2.y * f7 + this.vector3f3.y * f8,
                        this.vector3f2.z * f7 + this.vector3f3.z * f8
                    );
                }

                Vec3d vec3d = var2.add((double)vector3f1.x, (double)vector3f1.y, (double)vector3f1.z);
                BlockHitResult blockhitresult = mc.world
                    .raycast(new RaycastContext(var2, vec3d, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                if (blockhitresult.getType() != Type.MISS) {
                    f3 = Math.min(f3, (float)(var2.distanceTo(blockhitresult.getPos()) / var2.distanceTo(vec3d)) * 0.8F);
                }
            }
        }

        vector3fx.mul(Math.max(0.02F, f3));
        return var2.add((double)vector3fx.x, (double)vector3fx.y, (double)vector3fx.z);
    }

    private void priv_gka(TextLyrics.Verse var1, Vec3d var2) {
        if (this.facePlayer.getValue() || !var1.faced) {
            double d0 = var2.x - var1.position.x;
            double d1 = var2.y - var1.position.y;
            double d2 = var2.z - var1.position.z;
            if (d0 * d0 + d1 * d1 + d2 * d2 > 1.0E-10) {
                var1.rotation.rotationY((float)Math.atan2(d0, d2)).rotateX((float)(-Math.atan2(d1, Math.hypot(d0, d2))));
                var1.rotation.mul(var1.tilt);
                var1.faced = true;
            }
        }
    }

    private void priv_qka(Matrix4f var1, TextLyrics.Data_ie var2, Vec3d var3, int var4, double var5, Immediate var7) {
        if ((var4 != 0 || this.glow.getValue()) && (var4 != 1 || this.shadow.getValue()) && (var4 != 2 || this.outline.getValue())) {
            TextLyrics.Verse textlyrics$verse = var2.verse();
            TextLyrics.Transform textlyrics$transform = var2.transform();
            float f = var2.alpha() * textlyrics$transform.alpha() * this.opacity.getValue() / 100.0F;
            if (!(f < 0.02F)) {
                float f1 = textlyrics$verse.baseScale * this.size.getValue() / 100.0F;
                Matrix4f matrix4f = new Matrix4f(var1)
                    .translate(
                        (float)(textlyrics$verse.position.x - var3.x),
                        (float)(textlyrics$verse.position.y - var3.y + (double)var2.lift()),
                        (float)(textlyrics$verse.position.z - var3.z)
                    )
                    .rotate(textlyrics$verse.rotation)
                    .scale(f1, -f1, f1)
                    .translate(0.0F, textlyrics$transform.y(), 0.0F)
                    .rotateX(textlyrics$transform.flip())
                    .rotateZ(textlyrics$transform.roll())
                    .scale(textlyrics$transform.scale());
                TextLyrics.Transform textlyrics$transform1 = this.priv_akb(textlyrics$verse.wordProgress);

                for (TextLyrics.Glyph textlyrics$glyph : textlyrics$verse.glyphs) {
                    if (textlyrics$glyph.word() <= textlyrics$verse.visibleWord) {
                        Matrix4f matrix4f1 = this.priv_zka(matrix4f, textlyrics$glyph, textlyrics$verse, textlyrics$transform1, textlyrics$transform.shatter());
                        float f2 = f
                            * (textlyrics$glyph.word() > textlyrics$verse.settledWord ? textlyrics$transform1.alpha() : 1.0F)
                            * priv_xka(textlyrics$glyph, textlyrics$verse, textlyrics$transform.shatter());
                        if (!(f2 < 0.004F)) {
                            Text textx = this.priv_dkb(textlyrics$glyph.text());
                            switch (var4) {
                                case 0:
                                    float f3 = this.glowPower.getValue() / 100.0F;
                                    float f4 = f3 > 0.0F ? f2 * (0.11F + 0.21F * f3) : 0.0F;

                                    for (int i1 = 1; i1 <= 3; i1++) {
                                        int k = priv_uka(this.priv_ika(textlyrics$verse, textlyrics$glyph, var5), f4 / (float)i1);

                                        for (int l = 0; l < 8; l++) {
                                            double d1 = ((double)l + (double)i1 * 0.5) * Math.PI / 4.0;
                                            this.priv_rka(
                                                textx,
                                                textlyrics$glyph.x() + (float)Math.cos(d1) * 1.1F * (float)i1,
                                                textlyrics$glyph.y() + (float)Math.sin(d1) * 1.1F * (float)i1,
                                                k,
                                                matrix4f1,
                                                var7
                                            );
                                        }
                                    }
                                    break;
                                case 1:
                                    this.priv_rka(
                                        textx, textlyrics$glyph.x() + 1.0F, textlyrics$glyph.y() + 1.0F, priv_uka(-16777216, f2 * 0.45F), matrix4f1, var7
                                    );
                                    break;
                                case 2:
                                    int i = priv_uka(this.outlineColor.getValue(), f2);

                                    for (int j = 0; j < 8; j++) {
                                        double d0 = (double)j * Math.PI / 4.0;
                                        this.priv_rka(
                                            textx,
                                            textlyrics$glyph.x() + (float)Math.cos(d0) * 0.6F,
                                            textlyrics$glyph.y() + (float)Math.sin(d0) * 0.6F,
                                            i,
                                            matrix4f1,
                                            var7
                                        );
                                    }
                                    break;
                                default:
                                    this.priv_rka(
                                        textx,
                                        textlyrics$glyph.x(),
                                        textlyrics$glyph.y(),
                                        priv_uka(this.priv_ika(textlyrics$verse, textlyrics$glyph, var5), f2),
                                        matrix4f1,
                                        var7
                                    );
                            }
                        }
                    }
                }
            }
        }
    }

    private void priv_ikb() {
        this.verse = null;
        this.verse2 = null;
        this.deque.clear();
        this.list.clear();
        this.arrayDeque.clear();
        this.line = null;
        this.line2 = null;
        this.text = "";
        this.longValue = 0L;
        this.longValue2 = 0L;
        this.longValue3 = 0L;
        this.floatValue = 0.0F;
    }

    private TextLyrics.Data_lp priv_ekb() {
        MediaTracker.Track mediatracker$track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        boolean flag = mediatracker$track != null && mediatracker$track.present();
        List listx = flag ? MediaTracker.lyrics(mediatracker$track) : null;
        String s = flag ? mediatracker$track.artist() + "|" + mediatracker$track.message() : "local";
        boolean flag1 = flag && mediatracker$track.isPlaying();
        if (listx == null || listx.isEmpty()) {
            listx = this.priv_ukb();
            s = "local";
            flag1 = true;
        }

        if (listx != null && !listx.isEmpty()) {
            long i = MediaTracker.getSessionPositionMs();
            if (i < 0L) {
                i = System.currentTimeMillis() % 180000L;
            }

            return new TextLyrics.Data_lp(listx, s, i, flag1);
        } else {
            return null;
        }
    }

    private TextLyrics.Transform priv_bbka(float var1, float var2) {
        float f = this.exitMs.getValue();
        float f1 = Math.min(1.0F, Math.max(1.0F, var2) / f);
        float f2 = MathHelper.clamp(var1 / Math.max(1.0F, f * f1), 0.0F, 1.0F);
        float f3 = priv_jkb(f2);
        float f4 = this.priv_tkb();
        String s = priv_ckb(this.exit);

        return switch (s) {
            case "none" -> new TextLyrics.Transform(f2 >= 1.0F ? 0.0F : 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            case "float" -> new TextLyrics.Transform(1.0F - f3, 1.0F, -12.0F * f3 * f4, 0.0F, 0.0F, 0.0F);
            case "shrink" -> new TextLyrics.Transform(1.0F - f3, Math.max(0.1F, 1.0F - 0.6F * f3 * f4), 0.0F, 0.0F, 0.0F, 0.0F);
            case "disintegrate" -> new TextLyrics.Transform(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, f2);
            default -> new TextLyrics.Transform(1.0F - f3, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        };
    }

    private List<TextLyrics.Data_iz> priv_pka(MediaTracker.Line var1) {
        String[] astring = var1.text().trim().split("\\s+");
        long[] along = priv_qkb(var1);
        long[] along1 = priv_rkb(var1, astring);
        int i = Math.max(1, this.scatterWords.getValue().intValue());
        ArrayList arraylist = new ArrayList();

        for (int j = 0; j < astring.length; j += i) {
            int k = Math.min(astring.length, j + i);
            long[] along2 = new long[k - j];
            int l = -1;
            int i1 = 3;

            for (int j1 = j; j1 < k; j1++) {
                along2[j1 - j] = along != null ? along[j1] : along1[j1];
                if (this.emphasis.getValue() && astring[j1].length() > i1) {
                    i1 = astring[j1].length();
                    l = j1 - j;
                }
            }

            arraylist.add(new TextLyrics.Data_iz(String.join(" ", Arrays.copyOfRange(astring, j, k)), along2, l, along2[0] - 250L));
        }

        return arraylist;
    }

    private void priv_wka(TextLyrics.Data_iz var1, MediaTracker.Line var2, long var3, Vec3d var5) {
        TextLyrics.Verse textlyrics$verse = new TextLyrics.Verse(var1.text(), var1.reveal()[0], var2.endMs(), null, var3);
        textlyrics$verse.revealMs = var1.reveal();
        textlyrics$verse.lineEndMs = MediaTracker.displayEndMs(var2);
        textlyrics$verse.emphasisWord = var1.emphasisWord();
        textlyrics$verse.bobPhase = this.random.nextFloat() * (float) (Math.PI * 2);
        textlyrics$verse.visibleWord = -1;
        textlyrics$verse.settledWord = -1;
        this.priv_hkb(textlyrics$verse);
        float f = MathHelper.clamp(this.scatterSpread.getValue() / 100.0F * 0.7F, 0.0F, 1.75F);
        int i = this.random.nextInt(FLOAT_VALUES.length);
        if (i == this.intValue) {
            i = (i + 1 + this.random.nextInt(FLOAT_VALUES.length - 1)) % FLOAT_VALUES.length;
        }

        this.intValue = i;
        float f1 = 0.5F + (FLOAT_VALUES[i][0] - 0.5F) * f + (this.random.nextFloat() * 2.0F - 1.0F) * 0.04F;
        float f2 = 0.5F + (FLOAT_VALUES[i][1] - 0.5F) * f + (this.random.nextFloat() * 2.0F - 1.0F) * 0.04F;
        float f3 = (f1 * 2.0F - 1.0F) / this.floatValue2;
        float f4 = (1.0F - f2 * 2.0F) / this.floatValue3;
        Vector3f vector3fx = new Vector3f(this.vector3f)
            .add(this.vector3f2.x * f3 + this.vector3f3.x * f4, this.vector3f2.y * f3 + this.vector3f3.y * f4, this.vector3f2.z * f3 + this.vector3f3.z * f4)
            .normalize();
        float f5 = Math.max(1.8F, this.distance.getValue() + (this.random.nextFloat() * 2.0F - 1.0F) * 0.8F);
        if (!this.throughWalls.getValue()) {
            Vec3d vec3d = var5.add(
                (double)vector3fx.x * ((double)f5 + 0.6), (double)vector3fx.y * ((double)f5 + 0.6), (double)vector3fx.z * ((double)f5 + 0.6)
            );
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var5, vec3d, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
            if (blockhitresult.getType() != Type.MISS) {
                f5 = (float)Math.max(1.8, var5.distanceTo(blockhitresult.getPos()) - 0.6);
            }
        }

        textlyrics$verse.position
            .set(var5.x + (double)(vector3fx.x * f5), var5.y + (double)(vector3fx.y * f5), var5.z + (double)(vector3fx.z * f5));
        float f6 = (float)Math.toRadians((double)this.scatterTilt.getValue().floatValue());
        textlyrics$verse.tilt
            .rotationY((this.random.nextFloat() * 2.0F - 1.0F) * f6)
            .rotateX((this.random.nextFloat() * 2.0F - 1.0F) * f6 * 0.43F)
            .rotateZ((this.random.nextFloat() * 2.0F - 1.0F) * f6 * 0.25F);
        this.priv_gka(textlyrics$verse, var5);
        textlyrics$verse.baseScale = 0.06F;
        Vector3d vector3d = new Vector3d(
            var5.x + (double)(this.vector3f.x * f5),
            var5.y + (double)(this.vector3f.y * f5),
            var5.z + (double)(this.vector3f.z * f5)
        );

        for (int j = 0; j < 8 && !this.priv_lka(textlyrics$verse, var5); j++) {
            if (j < 5) {
                textlyrics$verse.position.lerp(vector3d, 0.3);
                this.priv_gka(textlyrics$verse, var5);
            } else {
                textlyrics$verse.baseScale *= 0.82F;
            }
        }

        int l = 0;

        for (int k = this.list.size() - 1; k >= 0; k--) {
            TextLyrics.Verse textlyrics$verse1 = this.list.get(k);
            if (textlyrics$verse1.retired == 0L) {
                if (++l >= 2) {
                    textlyrics$verse1.retired = var3;
                }
            }
        }

        this.list.add(textlyrics$verse);

        while (this.list.size() > 10) {
            this.list.removeFirst();
        }
    }

    private static int priv_uka(int var0, float var1) {
        int i = Math.round((float)(var0 >>> 24 & 0xFF) * MathHelper.clamp(var1, 0.0F, 1.0F));
        return i << 24 | var0 & 16777215;
    }

    private static void priv_nka(TextLyrics.Verse var0, long var1) {
        int i = -1;

        for (int j = 0; j < var0.revealMs.length; j++) {
            if (var1 + 250L >= var0.revealMs[j]) {
                i = j;
            }
        }

        if (i < 0) {
            var0.visibleWord = -1;
            var0.settledWord = -1;
            var0.wordProgress = 0.0F;
        } else {
            float f = MathHelper.clamp((float)(var1 + 250L - var0.revealMs[i]) / 360.0F, 0.0F, 1.0F);
            var0.visibleWord = i;
            var0.settledWord = f >= 1.0F ? i : i - 1;
            var0.wordProgress = f;
        }
    }

    private static long[] priv_qkb(MediaTracker.Line var0) {
        if (!var0.hasWordTimings()) {
            return null;
        } else {
            String[] astring = var0.text().trim().split("\\s+");
            return astring.length == var0.wordStartMs().length ? var0.wordStartMs() : null;
        }
    }

    private boolean priv_lka(TextLyrics.Verse var1, Vec3d var2) {
        float f = var1.baseScale * this.size.getValue() / 100.0F;
        float f1 = var1.width * 0.5F * f;
        float f2 = var1.height * 0.5F * f;
        Vector3f vector3fx = new Vector3f();

        for (int i = 0; i < 4; i++) {
            vector3fx.set(i % 2 == 0 ? -f1 : f1, i < 2 ? -f2 : f2, 0.0F).rotate(var1.rotation);
            float f3 = (float)(var1.position.x - var2.x) + vector3fx.x;
            float f4 = (float)(var1.position.y - var2.y) + vector3fx.y;
            float f5 = (float)(var1.position.z - var2.z) + vector3fx.z;
            float f6 = f3 * this.vector3f.x + f4 * this.vector3f.y + f5 * this.vector3f.z;
            if (f6 < 0.05F) {
                return false;
            }

            float f7 = (f3 * this.vector3f2.x + f4 * this.vector3f2.y + f5 * this.vector3f2.z) * this.floatValue2 / f6;
            float f8 = (f3 * this.vector3f3.x + f4 * this.vector3f3.y + f5 * this.vector3f3.z) * this.floatValue3 / f6;
            if (Math.abs(f7) > 0.84F || Math.abs(f8) > 0.8F) {
                return false;
            }
        }

        return true;
    }

    private void priv_yka(TextLyrics.Verse var1, long var2) {
        int i = var1.wordStart.length;
        if (i != 0 && var2 >= var1.startMs) {
            double d0 = Math.max(1.0, (double)this.wordMs.getValue().floatValue());
            int j;
            double d1;
            double d2;
            if (var1.wordTimes != null && var1.wordTimes.length == i) {
                if (var2 < var1.wordTimes[0]) {
                    var1.visibleWord = -1;
                    var1.settledWord = -1;
                    return;
                }

                j = 0;

                while (j + 1 < i && var2 >= var1.wordTimes[j + 1]) {
                    j++;
                }

                d1 = (double)(var2 - var1.wordTimes[j]);
                d2 = j + 1 < i ? (double)(var1.wordTimes[j + 1] - var1.wordTimes[j]) : Double.MAX_VALUE;
            } else {
                long[] along = var1.estimatedOnsets;
                j = 0;

                while (j + 1 < i && var2 >= along[j + 1]) {
                    j++;
                }

                d1 = (double)(var2 - along[j]);
                d2 = j + 1 < i ? (double)(along[j + 1] - along[j]) : Double.MAX_VALUE;
            }

            float f = (float)MathHelper.clamp(d1 / Math.max(1.0, Math.min(d0, d2 * 0.8)), 0.0, 1.0);
            var1.visibleWord = j;
            var1.settledWord = f >= 1.0F ? j : j - 1;
            var1.wordProgress = 1.0F - (float)Math.cbrt((double)(1.0F - priv_jkb(f)));
        } else {
            var1.visibleWord = -1;
            var1.settledWord = -1;
            var1.wordProgress = 1.0F;
        }
    }

    private TextLyrics.Transform priv_akb(float var1) {
        if (this.display.is("Full verse")) {
            return TRANSFORM;
        } else {
            String s = priv_ckb(this.wordAnimation);
            if (!s.equals("pop")) {
                return this.priv_bkb(s, var1);
            } else {
                float f = priv_jkb(var1);
                float f1 = this.priv_tkb();
                return new TextLyrics.Transform(0.35F + 0.65F * f, 1.0F + 0.08F * (1.0F - f) * f1, 2.5F * (1.0F - f) * f1, 0.0F, 0.0F, 0.0F);
            }
        }
    }

    private float priv_kkb(String var1) {
        return mc.textRenderer.getTextHandler().getWidth(this.priv_dkb(var1));
    }

    private static boolean priv_zkb(String var0) {
        return var0.endsWith(",") || var0.endsWith(".") || var0.endsWith("!") || var0.endsWith("?") || var0.endsWith(";") || var0.endsWith(":");
    }

    private static float priv_eka(TextLyrics.Verse var0, TextLyrics.Glyph var1, int var2) {
        long i = var0.startMs * -7046029254386353131L + (long)var1.index() * -4658895280553007687L + (long)var2 * -7723592293110705685L;
        i ^= i >>> 33;
        i *= -49064778989728563L;
        i ^= i >>> 33;
        i *= -4265267296055464877L;
        i ^= i >>> 33;
        return (float)(i >>> 40) / 1.6777216E7F;
    }

    private Matrix4f priv_zka(Matrix4f var1, TextLyrics.Glyph var2, TextLyrics.Verse var3, TextLyrics.Transform var4, float var5) {
        Matrix4f matrix4f = new Matrix4f(var1);
        if (var2.word() > var3.settledWord) {
            float f = (var3.wordStart[var2.word()] + var3.wordEnd[var2.word()]) * 0.5F;
            float f1 = var2.y() + 5.0F;
            matrix4f.translate(f, f1 + var4.y(), 0.0F).rotateZ(var4.roll()).scale(var4.scale(), var4.scale(), 1.0F).translate(-f, -f1, 0.0F);
        }

        if (var5 > 0.0F) {
            float f8 = priv_jkb(priv_ska(var2, var3, var5));
            if (f8 > 0.0F) {
                double d0 = (double)priv_eka(var3, var2, 1) * Math.PI * 2.0;
                float f2 = (14.0F + priv_eka(var3, var2, 2) * 22.0F) * f8;
                float f3 = (float)Math.cos(d0) * f2;
                float f4 = (float)Math.sin(d0) * f2 * 0.6F - (10.0F + priv_eka(var3, var2, 3) * 14.0F) * f8;
                float f5 = (priv_eka(var3, var2, 4) - 0.5F) * 30.0F * f8;
                float f6 = var2.x() + var2.advance() * 0.5F;
                float f7 = var2.y() + 5.0F;
                matrix4f.translate(f6 + f3, f7 + f4, f5)
                    .rotateZ((priv_eka(var3, var2, 5) - 0.5F) * 5.0F * f8)
                    .rotateX((priv_eka(var3, var2, 6) - 0.5F) * 3.0F * f8)
                    .scale(Math.max(0.05F, 1.0F - 0.6F * f8))
                    .translate(-f6, -f7, 0.0F);
            }
        }

        return matrix4f;
    }

    private void priv_rka(Text var1, float var2, float var3, int var4, Matrix4f var5, Immediate var6) {
        if (var4 >>> 24 >= 26) {
            mc.textRenderer.draw(var1, var2, var3, var4, false, var5, var6, TextLayerType.SEE_THROUGH, 0, 15728880);
        }
    }

    private void priv_mka(long var1) {
        for (TextLyrics.Verse textlyrics$verse : this.list) {
            if (textlyrics$verse.retired == 0L) {
                textlyrics$verse.retired = var1;
            }
        }
    }

    private float priv_tkb() {
        return MathHelper.clamp(this.strength.getValue() / 100.0F, 0.0F, 2.0F);
    }

    private static float priv_jkb(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
    }

    private int priv_ika(TextLyrics.Verse var1, TextLyrics.Glyph var2, double var3) {
        if (var1.emphasisWord >= 0 && var1.emphasisWord == var2.word()) {
            return this.color2.getValue();
        } else {
            float f = MathHelper.clamp(0.5F + (var2.x() + var2.advance() * 0.5F) / Math.max(1.0F, var1.width), 0.0F, 1.0F);
            String s = this.colorMode.getValue();

            return switch (s) {
                    case "Gradient" -> {
                        float f1 = this.gradientFlow.getValue() ? 0.5F - 0.5F * (float)Math.cos((Math.PI * 2) * ((double)f * 0.5 + var3 / 5.0)) : f;
                        yield ColorUtil.interpolateColor(this.color.getValue(), this.color2.getValue(), f1);
                    }
                    case "Theme" -> 0xFF000000 | ColorUtil.getClientColor1(1);
                    case "Rainbow" -> Color.HSBtoRGB(
                    (float)((var3 * 0.1 * (double)this.rainbowSpeed.getValue().floatValue() + (double)f * 0.35) % 1.0), 0.6F, 1.0F
                );
                    default -> this.color.getValue();
                }
                | 0xFF000000;
        }
    }

    private List<MediaTracker.Line> priv_ukb() {
        long i = System.currentTimeMillis();
        if (i - this.longValue4 < 4000L) {
            return this.list2;
        } else {
            this.longValue4 = i;
            this.list2 = null;
            File file1 = new File(mc.runDirectory, "zelesta");
            File file2 = new File(file1, "lyrics.lrc");
            if (!file2.exists()) {
                file2 = new File(file1, "lyrics.txt");
            }

            if (!file2.exists()) {
                return null;
            } else {
                try {
                    this.list2 = MediaTracker.parseRawLrcString(Files.readString(file2.toPath()));
                } catch (IOException var6) {
                    LOGGER.warn("Failed to read local lyrics file {}", file2, var6);
                }

                return this.list2;
            }
        }
    }

    private static float priv_ska(TextLyrics.Glyph var0, TextLyrics.Verse var1, float var2) {
        float f = (float)var0.index() / (float)Math.max(1, var1.glyphs.size());
        float f1 = 0.45F * (0.6F * f + 0.4F * priv_eka(var1, var0, 0));
        return MathHelper.clamp((var2 - f1) / 0.55F, 0.0F, 1.0F);
    }

    private TextLyrics.Transform priv_bkb(String var1, float var2) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        float f1 = priv_jkb(f);
        float f2 = this.priv_tkb();

        return switch (var1) {
            case "none" -> TRANSFORM;
            case "slide" -> new TextLyrics.Transform(f1, 1.0F, 8.0F * (1.0F - f1) * f2, 0.0F, 0.0F, 0.0F);
            case "pop" -> {
                float f3 = f - 1.0F;
                float f4 = 1.0F + 2.70158F * f3 * f3 * f3 + 1.70158F * f3 * f3;
                yield new TextLyrics.Transform(f1, Math.max(0.1F, 1.0F + 0.25F * (f4 - 1.0F) * f2), 2.5F * (1.0F - f1) * f2, 0.0F, 0.0F, 0.0F);
            }
            case "zoom" -> new TextLyrics.Transform(f1, Math.max(0.1F, 1.0F - 0.6F * (1.0F - f1) * f2), 0.0F, 0.0F, 0.0F, 0.0F);
            case "flip" -> new TextLyrics.Transform(f1, 1.0F, 0.0F, (float)Math.toRadians(75.0) * (1.0F - f1) * f2, 0.0F, 0.0F);
            case "wave" -> new TextLyrics.Transform(
            f1, 1.0F, (float)Math.sin((double)f * Math.PI * 2.0) * 3.0F * (1.0F - f) * f2, 0.0F, (float)Math.sin((double)f * Math.PI) * 0.12F * f2, 0.0F
        );
            default -> new TextLyrics.Transform(f1, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        };
    }

    private static long[] priv_rkb(MediaTracker.Line var0, String[] var1) {
        long[] along = new long[var1.length];
        float[] afloat = new float[var1.length];
        float f = 0.0F;

        for (int i = 0; i < var1.length; i++) {
            afloat[i] = (float)Math.max(1, MediaTracker.syllables(var1[i])) + (i > 0 && priv_zkb(var1[i - 1]) ? 1.0F : 0.0F);
            f += afloat[i];
        }

        long k = Math.max(1L, MediaTracker.vocalEndMs(var0) - var0.startMs());
        float f1 = 0.0F;

        for (int j = 0; j < var1.length; j++) {
            along[j] = var0.startMs() + (long)((float)k * f1 / Math.max(1.0F, f));
            f1 += afloat[j];
        }

        return along;
    }

    private static float priv_xka(TextLyrics.Glyph var0, TextLyrics.Verse var1, float var2) {
        return var2 <= 0.0F ? 1.0F : (float)Math.pow((double)(1.0F - priv_ska(var0, var1, var2)), 1.4);
    }

    private static String priv_ckb(ModeSetting var0) {
        return var0.getValue().toLowerCase(Locale.ROOT);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ikb();
        this.list2 = null;
    }

    private List<TextLyrics.Data_ie> priv_kka(MediaTracker.Line var1, long var2, long var4, double var6, Vec3d var8) {
        if (!this.list.isEmpty() || !this.arrayDeque.isEmpty()) {
            this.list.clear();
            this.arrayDeque.clear();
            this.line2 = null;
        }

        if (var1 == null) {
            if (this.longValue3 == 0L) {
                this.longValue3 = var4;
            }

            if (var4 - this.longValue3 >= 300000000L) {
                this.verse = null;
                this.verse2 = null;
                this.deque.clear();
                this.line = null;
            }
        } else {
            this.longValue3 = 0L;
            if (this.line == null || !priv_skb(this.line, var1)) {
                this.verse2 = null;
                this.floatValue = 0.0F;
                if (this.verse != null) {
                    this.verse.retired = var4;
                    this.verse.retiredAlpha = this.priv_aaka((float)(var4 - this.verse.born) / 1000000.0F, this.verse.entranceBudget).alpha();
                    this.verse.visibleWord = Integer.MAX_VALUE;
                    this.verse.settledWord = Integer.MAX_VALUE;
                    this.verse.wordProgress = 1.0F;
                    if (this.historyCount.getValue() > 0.0F) {
                        this.deque.addFirst(this.verse);
                    } else {
                        this.verse2 = this.verse;
                        this.floatValue = Math.min(
                            this.exitMs.getValue(), Math.min(this.entranceMs.getValue() * 0.32F, (float)(var1.endMs() - var1.startMs()) * 0.15F)
                        );
                    }
                }

                this.line = var1;
                this.verse = this.priv_vka(var1, var4, var8);
            }
        }

        while (this.deque.size() > this.historyCount.getValue().intValue()) {
            this.deque.removeLast();
        }

        this.deque.removeIf(var3 -> (double)(var4 - var3.retired) / 1.0E9 >= (double)this.historyTime.getValue().floatValue());
        if (this.verse != null && this.longValue3 == 0L) {
            this.priv_hkb(this.verse);
            if (this.follow.getValue()) {
                float f = this.smoothing.getValue();
                Vec3d vec3d = this.priv_oka(this.verse, var8);
                this.verse
                    .position
                    .lerp(
                        new Vector3d(vec3d.x, vec3d.y, vec3d.z),
                        !(f <= 0.0F) && !(var6 > 0.5) ? 1.0 - Math.exp(-var6 * 1000.0 / (double)f) : 1.0
                    );
            }

            this.priv_gka(this.verse, var8);
            if (this.display.is("Word by word")) {
                this.priv_yka(this.verse, var2);
            } else {
                this.verse.visibleWord = Integer.MAX_VALUE;
                this.verse.settledWord = Integer.MAX_VALUE;
                this.verse.wordProgress = 1.0F;
            }
        }

        ArrayList arraylist = new ArrayList(this.deque.size() + 2);
        float f5 = this.longValue3 == 0L ? 1.0F : 1.0F - priv_jkb((float)(var4 - this.longValue3) / 3.0E8F);
        int i = this.deque.size();
        Iterator iterator = this.deque.descendingIterator();

        while (iterator.hasNext()) {
            TextLyrics.Verse textlyrics$verse = (TextLyrics.Verse)iterator.next();
            this.priv_hkb(textlyrics$verse);
            this.priv_gka(textlyrics$verse, var8);
            float f1 = (float)(var4 - textlyrics$verse.retired) / 1000000.0F;
            float f2 = this.historyTime.getValue() * 1000.0F;
            float f3 = Math.min(this.exitMs.getValue(), f2);
            TextLyrics.Transform textlyrics$transform = this.priv_bbka(Math.max(0.0F, f1 - (f2 - f3)), f3);
            float f4 = f5 * textlyrics$verse.retiredAlpha * this.historyAlpha.getValue() / 100.0F;
            arraylist.add(new TextLyrics.Data_ie(textlyrics$verse, textlyrics$transform, f4, (float)(i--) * 0.5F * priv_jkb(f1 / 400.0F)));
        }

        if (this.verse2 != null) {
            this.priv_hkb(this.verse2);
            this.priv_gka(this.verse2, var8);
            float f6 = (float)(var4 - this.verse2.retired) / 1000000.0F;
            if (f6 >= this.floatValue) {
                this.verse2 = null;
            } else {
                arraylist.add(new TextLyrics.Data_ie(this.verse2, this.priv_bbka(f6, this.floatValue), f5 * this.verse2.retiredAlpha, 0.0F));
            }
        }

        if (this.verse != null && this.verse2 == null) {
            arraylist.add(
                new TextLyrics.Data_ie(
                    this.verse, this.priv_aaka((float)(var4 - this.verse.born) / 1000000.0F - this.floatValue, this.verse.entranceBudget), f5, 0.0F
                )
            );
        }

        return arraylist;
    }

    public void renderWorld(Matrix4f var1, Matrix4f var2, float var3) {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            TextLyrics.Data_lp textlyrics$data_lp = this.priv_ekb();
            if (textlyrics$data_lp == null) {
                this.priv_ikb();
            } else {
                long i = System.nanoTime();
                double d0 = this.longValue == 0L ? 0.0 : (double)(i - this.longValue) / 1.0E9;
                boolean flag = this.longValue != 0L
                    && (
                        textlyrics$data_lp.position() < this.longValue2 - 500L
                            || textlyrics$data_lp.position() - this.longValue2 > (i - this.longValue) / 1000000L + 1500L
                    );
                if (!textlyrics$data_lp.key().equals(this.text) || flag) {
                    this.priv_ikb();
                    this.text = textlyrics$data_lp.key();
                }

                this.longValue2 = textlyrics$data_lp.position();
                this.longValue = i;
                Camera camera = mc.gameRenderer.getCamera();
                Vec3d vec3d = camera.getCameraPos();
                this.priv_fka(camera, var2);
                long j = textlyrics$data_lp.position() + this.syncOffset.getValue().longValue();
                MediaTracker.Line mediatracker$line = textlyrics$data_lp.playing() ? priv_xkb(textlyrics$data_lp.lines(), j) : null;
                double d1 = (double)i / 1.0E9;
                List<TextLyrics.Data_ie> listx = this.display.is("Scattered")
                    ? this.priv_dka(mediatracker$line, j, i, d1, vec3d)
                    : this.priv_kka(mediatracker$line, j, i, d0, vec3d);
                if (!listx.isEmpty()) {
                    Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                    GpuBufferSlice gpubufferslice = RenderSystem.getShaderFog();
                    RenderSystem.setShaderFog(mc.gameRenderer.fogRenderer.getFogBuffer(FogType.NONE));

                    try {
                        for (int k = 0; k < 2; k++) {
                            for (TextLyrics.Data_ie textlyrics$data_ie : listx) {
                                this.priv_qka(var1, textlyrics$data_ie, vec3d, k, d1, immediate);
                            }
                        }

                        immediate.draw();

                        for (int l = 2; l < 4; l++) {
                            for (TextLyrics.Data_ie textlyrics$data_ie1 : listx) {
                                this.priv_qka(var1, textlyrics$data_ie1, vec3d, l, d1, immediate);
                            }

                            immediate.draw();
                        }
                    } finally {
                        RenderSystem.setShaderFog(gpubufferslice);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_ikb();
        this.list2 = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_ikb();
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

        public Verse(String var1, long var2, long var4, long[] var6, long var7) {
            this.text = var1;
            this.startMs = var2;
            this.endMs = var4;
            this.wordTimes = var6;
            this.born = var7;
        }
    }
}
