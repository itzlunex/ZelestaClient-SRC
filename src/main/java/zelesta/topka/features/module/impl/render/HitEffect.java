package zelesta.topka.features.module.impl.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;
import zelesta.topka.other.utils.render.JumpWavesRenderer;
import zelesta.topka.other.utils.render.shader.ScanWorldEffect;

@ModuleInfo(
    name = "Hit Effect",
    desc = "Custom hit visual FX",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class HitEffect extends Module {
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 15267071;
    private static final float FLOAT_VALUE = 0.12F;
    private static final float FLOAT_VALUE_2 = 10.0F;
    private static final float FLOAT_VALUE_3 = 0.25F;
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/bubble_1.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/effects/bubble_2.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/effects/hit_marker_x.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/visuals/jumpcircle/bubble.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/visuals/jumpcircle/bubble2.png");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "textures/visuals/jumpcircle/bubbl2e.png");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "textures/visuals/jumpcircle/type1.jpg");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "textures/visuals/jumpcircle/type2.jpg");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "textures/visuals/jumpcircle/type3.jpg");
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Bubble", "Scan", "Both", "Sprite", "X Marker");
    public final ModeSetting spriteType = new ModeSetting(this, "Sprite type", "Default", "Bubble", "Orb", "Donut", "Type 1", "Type 2", "Type 3")
        .setVisible(() -> this.mode.is("Sprite"));
    public final NumberSetting spriteSize = new NumberSetting(this, "Sprite size", 0.35F, 0.1F, 2.0F, 0.05F).setVisible(this::priv_kio);
    public final NumberSetting spriteTime = new NumberSetting(this, "Sprite time", 600.0F, 200.0F, 2000.0F, 50.0F).setVisible(this::priv_kio);
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::priv_kio);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false).setVisible(this::priv_kio);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.45F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.priv_kio() && this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.priv_kio() && this.shaderGlow.getValue());
    public final ModeSetting bubbleAnimation = new ModeSetting(this, "Bubble animation", "Smooth", "Elastic", "Pulse", "Double").setVisible(this::priv_hio);
    public final ModeSetting surface = new ModeSetting(this, "Surface", "Ripples", "Clean", "Hex").setVisible(this::priv_hio);
    public final NumberSetting bubbleRadius = new NumberSetting(this, "Bubble radius", 7.0F, 2.0F, 24.0F, 0.5F).setVisible(this::priv_hio);
    public final NumberSetting bubbleDuration = new NumberSetting(this, "Bubble duration", 1.8F, 0.5F, 5.0F, 0.1F).setVisible(this::priv_hio);
    public final NumberSetting refraction = new NumberSetting(this, "Refraction", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::priv_hio);
    public final NumberSetting frost = new NumberSetting(this, "Frost", 0.6F, 0.0F, 3.0F, 0.1F).setVisible(this::priv_hio);
    public final NumberSetting wallShift = new NumberSetting(this, "Wall shift", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::priv_hio);
    public final NumberSetting shiftWidth = new NumberSetting(this, "Shift width", 1.6F, 0.3F, 5.0F, 0.1F)
        .setVisible(() -> this.priv_hio() && this.wallShift.getValue() > 0.0F);
    public final NumberSetting chromatic = new NumberSetting(this, "Chromatic", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(this::priv_hio);
    public final NumberSetting rimGlow = new NumberSetting(this, "Rim glow", 0.7F, 0.0F, 2.0F, 0.05F).setVisible(this::priv_hio);
    public final ModeSetting tint = new ModeSetting(this, "Tint", "Normal", "Colored").setVisible(this::priv_hio);
    public final NumberSetting tintAmount = new NumberSetting(this, "Tint amount", 0.35F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.tint.is("Colored"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom")
        .setVisible(() -> this.priv_dio() || this.priv_kio() || this.priv_hio() && this.tint.is("Colored"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting scanDuration = new NumberSetting(this, "Scan duration", 2.5F, 0.5F, 8.0F, 0.1F).setVisible(this::priv_dio);
    public final NumberSetting scanWidth = new NumberSetting(this, "Scan width", 10.0F, 1.0F, 32.0F, 1.0F).setVisible(this::priv_dio);
    public final NumberSetting scanRadius = new NumberSetting(this, "Scan radius", 80.0F, 10.0F, 256.0F, 2.0F).setVisible(this::priv_dio);
    private final List<HitEffect.Data_iq> list = new ArrayList<>();
    private final List<HitEffect.Data_ir> list2 = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(8192);
    private int intValue;

    public static HitEffect get() {
        return Modules.get(HitEffect.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.list2.clear();
        ScanWorldEffect.getInstance().stopScan();
    }

    public int getColor() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.priv_hio()) {
                this.priv_sio(var1);
            }

            if (this.priv_kio()) {
                this.priv_zio(var1);
            }

            if (this.priv_dio()) {
                this.priv_uio(var1);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (var1.getTarget() != null && mc.world != null) {
            if (this.priv_hio()) {
                if (this.list.size() >= 8) {
                    this.list.remove(0);
                }

                this.list.add(new HitEffect.Data_iq(var1.getTarget().getBoundingBox().getCenter(), System.currentTimeMillis()));
            }

            if (this.priv_kio()) {
                this.list2.add(new HitEffect.Data_ir(this.priv_qio(var1.getTarget()), this.priv_rio(), System.currentTimeMillis()));
            }

            if (this.priv_dio()) {
                ScanWorldEffect.getInstance().startScan(var1.getTarget().getEntityPos());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
        this.list2.clear();
        GlowScene.getInstance().invalidate();
        ScanWorldEffect.getInstance().stopScan();
    }

    private boolean priv_kio() {
        return this.mode.is("Sprite") || this.mode.is("X Marker");
    }

    private boolean priv_hio() {
        return this.mode.is("Bubble") || this.mode.is("Both");
    }

    private Vec3d priv_qio(Entity var1) {
        if (mc.crosshairTarget instanceof EntityHitResult entityhitresult && entityhitresult.getEntity() == var1) {
            return entityhitresult.getPos();
        }

        return var1.getBoundingBox().getCenter();
    }

    private static float priv_eio(float var0) {
        if (var0 <= 0.0F) {
            return 0.0F;
        } else {
            return var0 >= 1.0F ? 1.0F : (float)(Math.pow(2.0, -10.0 * (double)var0) * Math.sin(((double)var0 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0);
        }
    }

    private void priv_sio(RenderEvent var1) {
        long i = System.currentTimeMillis();
        long j = (long)(this.bubbleDuration.getValue() * 1000.0F);
        this.list.removeIf(var4x -> i - var4x.startMs() > j);
        if (!this.list.isEmpty()) {
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            float f = this.bubbleRadius.getValue();
            ArrayList arraylist = new ArrayList(this.list.size() * 2);

            for (HitEffect.Data_iq hiteffect$data_iq : this.list) {
                float f1 = (float)(i - hiteffect$data_iq.startMs()) / 1000.0F;
                float f2 = (float)(i - hiteffect$data_iq.startMs()) / (float)j;
                arraylist.add(this.priv_xio(hiteffect$data_iq.center(), vec3d, f, f2, f1));
                if (this.bubbleAnimation.is("Double") && f2 > 0.25F) {
                    float f3 = (f2 - 0.25F) / 0.75F;
                    arraylist.add(this.priv_xio(hiteffect$data_iq.center(), vec3d, f * 0.7F, f3, f1));
                }
            }

            boolean flag = this.tint.is("Colored");
            JumpWavesRenderer.Data_ns jumpwavesrenderer$data_ns = new JumpWavesRenderer.Data_ns(
                this.surface.getIndex(),
                this.refraction.getValue(),
                this.frost.getValue() * 10.0F,
                flag ? this.getColor() : 15267071,
                flag ? this.tintAmount.getValue() : 0.12F,
                this.wallShift.getValue(),
                this.chromatic.getValue(),
                this.rimGlow.getValue()
            );
            JumpWavesRenderer.renderBubbles(
                arraylist, jumpwavesrenderer$data_ns, var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix()
            );
        }
    }

    private boolean priv_dio() {
        return this.mode.is("Scan") || this.mode.is("Both");
    }

    private JumpWavesRenderer.Bubble priv_xio(Vec3d var1, Vec3d var2, float var3, float var4, float var5) {
        float f = 1.0F - var4;
        String s = this.bubbleAnimation.getValue();

        float f1 = switch (s) {
            case "Elastic" -> priv_eio(var4);
            case "Pulse" -> (float)Math.pow((double)MathHelper.sin((double)((float) Math.PI * var4)), 0.7);
            default -> 1.0F - f * f * f;
        };
        float f2 = Math.min(1.0F, var4 * 10.0F);
        float f3 = 1.0F - priv_iio(0.55F, 1.0F, var4);
        return JumpWavesRenderer.bubble(var1, var2, var3, var3 * f1, f2 * f3, var5, this.shiftWidth.getValue());
    }

    private void priv_uio(RenderEvent var1) {
        int i = this.getColor();
        int j = i >> 16 & 0xFF;
        int k = i >> 8 & 0xFF;
        int l = i & 0xFF;
        ScanWorldEffect scanworldeffect = ScanWorldEffect.getInstance();
        scanworldeffect.setDuration(this.scanDuration.getValue());
        scanworldeffect.setWidth(this.scanWidth.getValue());
        scanworldeffect.setMaxRadius(this.scanRadius.getValue());
        scanworldeffect.setOuterColor(new Color(j, k, l, 90));
        scanworldeffect.setMidColor(new Color(j, k, l, 90));
        scanworldeffect.setInnerColor(new Color(j, k, l, 180));
        scanworldeffect.setScanlineColor(new Color(j, k, l, 90));
        scanworldeffect.render(var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix());
    }

    private static float priv_iio(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private void priv_zio(RenderEvent var1) {
        long i = System.currentTimeMillis();
        boolean flag = this.mode.is("X Marker");
        float f = (float)this.spriteTime.getValue().longValue();
        this.list2.removeIf(var3 -> (float)(i - var3.born()) >= f);
        if (!this.list2.isEmpty()) {
            int j = this.getColor();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            GlowScene glowscene = null;
            if (this.shaderGlow.getValue()) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            for (HitEffect.Data_ir hiteffect$data_ir : this.list2) {
                float f1 = (float)(i - hiteffect$data_ir.born()) / f;
                float f2;
                float f3;
                float f4;
                if (flag) {
                    if (f1 < 0.15F) {
                        f2 = f1 / 0.15F;
                    } else if (f1 < 0.55F) {
                        f2 = 1.0F;
                    } else {
                        f2 = 1.0F - (f1 - 0.55F) / 0.45F;
                    }

                    f3 = 0.65F + Math.min(f1 / 0.2F, 1.0F) * 0.35F;
                    f4 = f1 * 30.0F;
                } else {
                    f2 = f1 < 0.15F ? f1 / 0.15F : (1.0F - f1) / 0.3F;
                    f3 = f1 < 0.2F ? 0.4F + f1 * 4.0F : 1.0F;
                    f4 = f1 * 90.0F * this.spinSpeed.getValue();
                }

                f2 = MathHelper.clamp(f2, 0.0F, 1.0F);
                if (!(f2 <= 0.02F)) {
                    int k = j & 16777215 | (int)(f2 * 255.0F) << 24;
                    BillboardPipeline.draw(
                        immediate,
                        matrix4f,
                        hiteffect$data_ir.texture(),
                        mc.gameRenderer.getCamera(),
                        vec3d,
                        hiteffect$data_ir.position(),
                        this.spriteSize.getValue() * f3,
                        f4,
                        k
                    );
                }
            }

            immediate.draw();
            if (glowscene != null) {
                glowscene.finishSolid(j, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    private Identifier priv_rio() {
        if (this.mode.is("X Marker")) {
            return IDENTIFIER_3;
        } else {
            String s = this.spriteType.getValue();

            return switch (s) {
                case "Bubble" -> IDENTIFIER_4;
                case "Orb" -> IDENTIFIER_5;
                case "Donut" -> IDENTIFIER_6;
                case "Type 1" -> IDENTIFIER_7;
                case "Type 2" -> IDENTIFIER_8;
                case "Type 3" -> IDENTIFIER_9;
                default -> (this.intValue++ & 1) == 0 ? IDENTIFIER : IDENTIFIER_2;
            };
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iq(Vec3d center, long startMs) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ir(Vec3d position, Identifier texture, long born) {
    }
}
