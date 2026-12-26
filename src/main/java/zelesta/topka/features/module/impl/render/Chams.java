package zelesta.topka.features.module.impl.render;

import com.google.common.collect.ObjectArrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.FboRenderer;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;
import zelesta.topka.other.utils.render.ShaderEspOutlinePipeline;

@ModuleInfo(
    name = "Chams",
    category = Category.RENDER,
    desc = "Glowing shader chams"
)
@Environment(EnvType.CLIENT)
public class Chams extends Module {
    private static Chams instance;
    public BooleanSetting localPlayer = new BooleanSetting(this, "Local player", true);
    public BooleanSetting players = new BooleanSetting(this, "Players", true);
    public BooleanSetting ignoreNaked = new BooleanSetting(this, "Ignore unarmored players", false).setVisible(() -> this.players.getValue());
    public BooleanSetting hostiles = new BooleanSetting(this, "Hostiles", true);
    public BooleanSetting creatures = new BooleanSetting(this, "Creatures", true);
    public BooleanSetting droppedItems = new BooleanSetting(this, "Dropped items", false);
    public BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", false);
    public BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", true);
    public NumberSetting range = new NumberSetting(this, "Range", 128.0F, 8.0F, 256.0F, 1.0F);
    public static final String SOLID = "Solid";
    public static final String[] PATTERN_STYLES = new String[]{"Honeycomb", "Glyph", "Flame", "Crystal", "Galaxy", "Hologram", "Energy", "Circuit", "Liquid"};
    public ModeSetting style = new ModeSetting(this, "Style", (String[])ObjectArrays.concat((String[])ObjectArrays.concat("Solid", PATTERN_STYLES), "Outline"));
    public ModeSetting typeColor = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom").setVisible(() -> !this.isFlame());
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> !this.isFlame() && this.typeColor.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", -52395).setVisible(() -> !this.isFlame() && this.typeColor.is("Custom"));
    public NumberSetting fireSpeed = new NumberSetting(this, "Fire speed", 1.0F, 0.2F, 3.0F, 0.05F).setVisible(this::isFlame);
    public ColorSetting fireColor = new ColorSetting(this, "Fire color", -38374).setVisible(this::isFlame);
    public BooleanSetting onArmor = new BooleanSetting(this, "On armor", true).setVisible(() -> this.isPatternStyle());
    public NumberSetting saturation = new NumberSetting(this, "Saturation", 1.15F, 0.0F, 2.0F, 0.05F);
    public NumberSetting opacity = new NumberSetting(this, "Opacity", 1.0F, 0.05F, 1.0F, 0.01F);
    public BooleanSetting friendColor = new BooleanSetting(this, "Friend color", true);
    public ColorSetting friendTint = new ColorSetting(this, "Friend color", -11141291).setVisible(() -> this.friendColor.getValue());
    public BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.55F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.glow.getValue());
    public NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.6F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
    public NumberSetting glowFalloff = new NumberSetting(this, "Glow decay", 1.1F, 0.2F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
    public BooleanSetting fill = new BooleanSetting(this, "Fill", true);
    public NumberSetting fillOpacity = new NumberSetting(this, "Fill density", 0.45F, 0.0F, 1.5F, 0.01F).setVisible(() -> this.fill.getValue());
    public NumberSetting innerGlow = new NumberSetting(this, "Inner glow", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.fill.getValue());
    public BooleanSetting outline = new BooleanSetting(this, "Outline", true);
    public ModeSetting outlineMode = new ModeSetting(this, "Outline type", "Outside", "Inside", "Both").setVisible(this::isOutlineActive);
    public NumberSetting outlineWidth = new NumberSetting(this, "Outline width", 2.0F, 1.0F, 5.0F, 1.0F).setVisible(this::isOutlineActive);
    public NumberSetting outlineStrength = new NumberSetting(this, "Outline brightness", 1.8F, 0.0F, 3.0F, 0.05F).setVisible(this::isOutlineActive);
    public NumberSetting outlineWhite = new NumberSetting(this, "Outline whiteness", 0.45F, 0.0F, 1.0F, 0.01F).setVisible(this::isOutlineActive);
    public BooleanSetting pulse = new BooleanSetting(this, "Pulse", false);
    public NumberSetting pulseSpeed = new NumberSetting(this, "Pulse speed", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.pulse.getValue());
    public NumberSetting pulseAmount = new NumberSetting(this, "Pulse strength", 0.3F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.pulse.getValue());
    public BooleanSetting shimmer = new BooleanSetting(this, "Shimmer", false);
    public NumberSetting shimmerWidth = new NumberSetting(this, "Shimmer Width", 0.04F, 0.01F, 0.15F, 0.01F).setVisible(() -> this.shimmer.getValue());
    public NumberSetting shimmerPeriod = new NumberSetting(this, "Shimmer Period", 5.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.shimmer.getValue());
    public NumberSetting shimmerBrightness = new NumberSetting(this, "Shimmer brightness", 0.8F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.shimmer.getValue());
    private static volatile Set<Entity> allTargets = Set.of();
    public Framebuffer customFboReference;

    public static int speedCode(boolean var0, float var1) {
        return var0 ? Math.round(var1 * 100.0F) : 100;
    }

    public static int styleId(String var0) {
        return switch (var0) {
            case "Honeycomb" -> 1;
            case "Flame" -> 3;
            case "Crystal" -> 5;
            case "Galaxy" -> 6;
            case "Hologram" -> 7;
            case "Solid" -> 10;
            case "Energy" -> 13;
            case "Circuit" -> 14;
            case "Glyph" -> 2;
            case "Liquid" -> 17;
            default -> 0;
        };
    }

    public Chams() {
        instance = this;
    }

    public static Chams getInstance() {
        return instance;
    }

    public boolean isPatternStyle() {
        return !this.style.is("Solid") && this.priv_uho() != 0;
    }

    public boolean usesRainbowPattern() {
        return !this.isFlame() && this.typeColor.is("Rainbow");
    }

    public static Set<Entity> getAllTargets() {
        return allTargets;
    }

    public boolean isOutlineActive() {
        return this.outline.getValue() || this.style.is("Outline");
    }

    public static boolean drawsOutlines() {
        return instance != null && instance.isEnabled() && !allTargets.isEmpty();
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            Set set = Collections.newSetFromMap(new IdentityHashMap());

            for (Entity entity : mc.world.getEntities()) {
                if (this.priv_oho(entity)) {
                    set.add(entity);
                }
            }

            allTargets = set;
        } else {
            allTargets = Set.of();
        }
    }

    public boolean isFlame() {
        return this.style.is("Flame");
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        allTargets = Set.of();
        if (this.isEnabled()) {
            FboRenderer.getInstance().invalidate();
        }
    }

    public int getColor() {
        if (this.isFlame()) {
            return this.fireColor.getValue();
        } else {
            String s = this.typeColor.getValue();

            return switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.tintColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
        }
    }

    public void onRender3D() {
        if (mc.world != null && mc.player != null && !allTargets.isEmpty()) {
            Framebuffer framebuffer = mc.getFramebuffer();
            if (framebuffer != null) {
                Framebuffer framebuffer1 = this.customFboReference;
                if (framebuffer1 != null && framebuffer1.getColorAttachmentView() != null) {
                    FboRenderer fborenderer = FboRenderer.getInstance();
                    this.priv_vho(fborenderer.params);
                    fborenderer.params.softenMask = true;
                    fborenderer.renderFromFbo(framebuffer1, framebuffer.textureWidth, framebuffer.textureHeight);
                }
            }
        }
    }

    public int patternCode(boolean var1) {
        return this.priv_uho() | (var1 && !this.isFlame() ? 32 : 0) | speedCode(this.isFlame(), this.fireSpeed.getValue()) << 16;
    }

    @Override
    public void onDisable() {
        allTargets = Set.of();
    }

    @Override
    public void onEnable() {
        FboRenderer.getInstance().invalidate();
    }

    public static boolean isEspTarget(Entity var0) {
        return allTargets.contains(var0);
    }

    private static boolean priv_fho(PlayerEntity var0) {
        return !var0.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    private int priv_uho() {
        return styleId(this.style.getValue());
    }

    private boolean priv_gho(LivingEntity var1) {
        Vec3d vec3d = mc.player.getEyePos();
        Box box = var1.getBoundingBox();
        Vec3d vec3d1 = box.getCenter();
        Vec3d[] avec3d = new Vec3d[]{
            vec3d1, var1.getEyePos(), new Vec3d(vec3d1.x, box.minY + (box.maxY - box.minY) * 0.15, vec3d1.z)
        };

        for (Vec3d vec3d2 : avec3d) {
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
            if (blockhitresult.getType() == Type.MISS) {
                return false;
            }
        }

        return true;
    }

    private void priv_vho(ShaderEspOutlinePipeline.Params var1) {
        var1.color = this.getColor();
        var1.friendEnabled = this.friendColor.getValue();
        var1.friendColor = this.friendTint.getValue();
        var1.opacity = this.opacity.getValue();
        var1.saturation = this.saturation.getValue();
        var1.glowEnabled = this.glow.getValue();
        var1.glowRadius = this.glowRadius.getValue();
        var1.glowStrength = this.glowStrength.getValue();
        var1.glowFalloff = this.glowFalloff.getValue();
        var1.fillEnabled = this.fill.getValue();
        var1.fillOpacity = this.fillOpacity.getValue();
        var1.innerGlow = this.innerGlow.getValue();
        var1.outlineEnabled = this.outline.getValue();
        var1.outlineMode = this.outlineMode.getIndex();
        var1.outlineWidth = this.outlineWidth.getValue().intValue();
        var1.outlineStrength = this.outlineStrength.getValue();
        var1.outlineWhite = this.outlineWhite.getValue();
        var1.pulseEnabled = this.pulse.getValue();
        var1.pulseSpeed = this.pulseSpeed.getValue();
        var1.pulseAmount = this.pulseAmount.getValue();
        if (this.style.is("Outline")) {
            var1.fillEnabled = false;
            var1.outlineEnabled = true;
        }

        if (this.isPatternStyle()) {
            var1.patternView = ShaderEspArmorRenderer.view();
            var1.fillEnabled = true;
        }

        var1.shimmerEnabled = this.shimmer.getValue();
        var1.shimmerWidth = this.shimmerWidth.getValue();
        var1.shimmerPeriodSec = this.shimmerPeriod.getValue();
        var1.shimmerBrightness = this.shimmerBrightness.getValue();
    }

    private boolean priv_oho(Entity var1) {
        if (var1 == mc.player) {
            return this.localPlayer.getValue() && !mc.options.getPerspective().isFirstPerson();
        } else if (var1.squaredDistanceTo(mc.player) > (double)(this.range.getValue() * this.range.getValue())) {
            return false;
        } else if (var1 instanceof ItemEntity) {
            return this.droppedItems.getValue();
        } else {
            if (var1 instanceof LivingEntity livingentity && livingentity.isAlive() && !livingentity.isInvisible()) {
                if (livingentity instanceof PlayerEntity playerentity) {
                    if (playerentity.getCustomName() != null && playerentity.getCustomName().getString().startsWith("Ghost_")) {
                        return false;
                    }

                    if (!this.players.getValue()) {
                        return false;
                    }

                    if (this.ignoreNaked.getValue() && !priv_fho(playerentity)) {
                        return false;
                    }

                    if (this.ignoreFriends.getValue() && Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                        return false;
                    }
                } else if (livingentity instanceof Monster) {
                    if (!this.hostiles.getValue()) {
                        return false;
                    }
                } else if (!this.creatures.getValue()) {
                    return false;
                }

                return this.throughWalls.getValue() || !this.priv_gho(livingentity);
            }

            return false;
        }
    }
}
