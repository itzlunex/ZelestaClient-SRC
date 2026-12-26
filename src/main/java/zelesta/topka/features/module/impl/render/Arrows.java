package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Matrix3x2fStack;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.player.TeamUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Arrows",
    desc = "Directional player arrows",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Arrows extends Module {
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/arrow.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/glow.png");
    private static final int INT_VALUE = 64;
    private static final float FLOAT_VALUE = 96.0F;
    public final NumberSetting arrowsDistance = new NumberSetting(this, "Distance", 25.0F, 1.0F, 60.0F, 1.0F);
    public final NumberSetting arrowSize = new NumberSetting(this, "Size", 16.0F, 8.0F, 32.0F, 1.0F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting arrowColor = new ColorSetting(this, "Color", -4057030).setVisible(() -> this.colorMode.is("Custom"));
    public final ColorSetting friendColor = new ColorSetting(this, "Friend color", -11141291);
    public final ModeSetting teammates = new ModeSetting(this, "Teammates", "Normal", "Team color", "Hide");
    public final ColorSetting teammateColor = new ColorSetting(this, "Teammate color", -13395457).setVisible(() -> this.teammates.is("Team color"));
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public final BooleanSetting shadow = new BooleanSetting(this, "Shadow", true);
    public final BooleanSetting distanceFade = new BooleanSetting(this, "Distance fade", true);
    public final BooleanSetting showOnF5 = new BooleanSetting(this, "Show on F5", false);
    private final List<Arrows.Inner_gl> list = new ArrayList<>();
    private float floatValue = -1.0F;
    private long longValue = 0L;

    public static Arrows get() {
        return Modules.get(Arrows.class);
    }

    private boolean priv_qhi() {
        return mc.player.input.getMovementInput().y != 0.0F || mc.player.input.getMovementInput().x != 0.0F;
    }

    private static float priv_hhi(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * Math.min(1.0F, var3 * var2);
    }

    private void priv_ahi() {
        HashSet hashset = new HashSet();

        for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
            if (this.priv_dhi(abstractclientplayerentity)) {
                hashset.add(abstractclientplayerentity);
                Arrows.Inner_gl arrows$inner_gl = this.priv_bhi(abstractclientplayerentity);
                if (arrows$inner_gl == null) {
                    this.list.add(new Arrows.Inner_gl(abstractclientplayerentity, new DecelerateAnimation(220, 1.0, Direction.FORWARDS)));
                } else {
                    arrows$inner_gl.fadeAnimation.setDirection(Direction.FORWARDS);
                }
            }
        }

        this.list.removeIf(var1x -> {
            if (hashset.contains(var1x.player)) {
                return false;
            } else {
                var1x.fadeAnimation.setDirection(Direction.BACKWARDS);
                return var1x.fadeAnimation.isDone();
            }
        });
    }

    private int priv_thi() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.arrowColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private boolean priv_dhi(PlayerEntity var1) {
        return var1 != mc.player && !var1.isRemoved() && var1.isAlive() && (!this.teammates.is("Hide") || !TeamUtil.isTeammate(mc.player, var1));
    }

    private static int priv_khi(int var0, float var1) {
        int i = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        return i << 24 | var0 & 16777215;
    }

    private void priv_jhi(DrawContext var1, Identifier var2, float var3, int var4) {
        if (var4 >>> 24 != 0) {
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
            float f = var3 / 64.0F;
            byte b0 = 32;
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.scale(f, f);
            var1.drawTexture(RenderPipelines.GUI_TEXTURED, var2, -b0, -b0, 0.0F, 0.0F, 64, 64, 64, 64, var4);
            matrix3x2fstack.popMatrix();
        }
    }

    private void priv_chi(DrawContext var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var2, var3);
        matrix3x2fstack.rotate((var4 + 90.0F) * (float) (Math.PI / 180.0));
        if (this.glow.getValue()) {
            this.priv_jhi(var1, IDENTIFIER_2, var5 * 2.4F, priv_khi(var6, var7 * 0.55F));
        }

        if (this.shadow.getValue()) {
            this.priv_jhi(var1, IDENTIFIER, var5 * 1.18F, priv_khi(0, var7 * 0.45F));
        }

        this.priv_jhi(var1, IDENTIFIER, var5, priv_khi(var6, var7));
        this.priv_jhi(var1, IDENTIFIER, var5 * 0.55F, priv_khi(ColorUtil.interpolateColor(var6, -1, 0.55F), var7 * 0.35F));
        matrix3x2fstack.popMatrix();
    }

    private Arrows.Inner_gl priv_bhi(PlayerEntity var1) {
        for (Arrows.Inner_gl arrows$inner_gl : this.list) {
            if (arrows$inner_gl.player == var1) {
                return arrows$inner_gl;
            }
        }

        return null;
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null && (mc.options.getPerspective() == Perspective.FIRST_PERSON || this.showOnF5.getValue())) {
            DrawContext drawcontext = var1.getDrawContext();
            float f = var1.getPartialTicks();
            long i = System.nanoTime();
            float f1 = this.longValue == 0L ? 0.0F : Math.min((float)(i - this.longValue) / 1.0E9F, 0.1F);
            this.longValue = i;
            float f2 = 45.0F + this.arrowsDistance.getValue();
            if (mc.currentScreen instanceof InventoryScreen) {
                f2 += 80.0F;
            }

            if (mc.player.isSneaking()) {
                f2 -= 20.0F;
            }

            if (this.priv_qhi()) {
                f2 += 10.0F;
            }

            this.floatValue = this.floatValue < 0.0F ? f2 : priv_hhi(this.floatValue, f2, 12.0F, f1);
            this.priv_ahi();
            float f3 = (float)mc.getWindow().getScaledWidth() / 2.0F;
            float f4 = (float)mc.getWindow().getScaledHeight() / 2.0F;
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            float f5 = mc.gameRenderer.getCamera().getYaw();
            float f6 = f5 * (float) (Math.PI / 180.0);
            float f7 = MathHelper.cos((double)f6);
            float f8 = MathHelper.sin((double)f6);
            int j = this.priv_thi();

            for (Arrows.Inner_gl arrows$inner_gl : this.list) {
                float f9 = arrows$inner_gl.fadeAnimation.getOutput();
                if (!(f9 <= 0.001F)) {
                    PlayerEntity playerentity = arrows$inner_gl.player;
                    double d0 = MathHelper.lerp((double)f, playerentity.lastRenderX, playerentity.getX()) - vec3d.x;
                    double d1 = MathHelper.lerp((double)f, playerentity.lastRenderY, playerentity.getY()) - vec3d.y;
                    double d2 = MathHelper.lerp((double)f, playerentity.lastRenderZ, playerentity.getZ()) - vec3d.z;
                    double d3 = -(d2 * (double)f7 - d0 * (double)f8);
                    double d4 = -(d0 * (double)f7 + d2 * (double)f8);
                    float f10 = (float)Math.toDegrees(Math.atan2(d3, d4));
                    if (Float.isNaN(arrows$inner_gl.angle)) {
                        arrows$inner_gl.angle = f10;
                    } else {
                        float f11 = MathHelper.wrapDegrees(f10 - arrows$inner_gl.angle);
                        arrows$inner_gl.angle = arrows$inner_gl.angle + f11 * Math.min(1.0F, f1 * 18.0F);
                    }

                    float f19 = (float)Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                    float f12 = this.distanceFade.getValue() ? 1.0F - MathHelper.clamp(f19 / 96.0F, 0.0F, 1.0F) : 1.0F;
                    float f13 = f9 * (0.45F + 0.55F * f12);
                    float f14 = (0.7F + 0.3F * f9) * (0.85F + 0.15F * f12);
                    float f15 = this.floatValue * (0.75F + 0.25F * f9);
                    float f16 = arrows$inner_gl.angle * (float) (Math.PI / 180.0);
                    float f17 = f3 + f15 * MathHelper.cos((double)f16);
                    float f18 = f4 + f15 * MathHelper.sin((double)f16);
                    boolean flag = Client.get().friendManager().isFriend(playerentity.getName().getString());
                    int k = flag
                        ? this.friendColor.getValue()
                        : (this.teammates.is("Team color") && TeamUtil.isTeammate(mc.player, playerentity) ? this.teammateColor.getValue() : j);
                    this.priv_chi(drawcontext, f17, f18, arrows$inner_gl.angle, this.arrowSize.getValue() * f14, k, f13);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
        this.floatValue = -1.0F;
        this.longValue = 0L;
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_gl {
        public final PlayerEntity player;
        public final Animation fadeAnimation;
        public float angle = Float.NaN;

        public Inner_gl(PlayerEntity var1, Animation var2) {
            this.player = var1;
            this.fadeAnimation = var2;
        }
    }
}
