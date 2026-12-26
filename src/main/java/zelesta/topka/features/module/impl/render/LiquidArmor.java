package zelesta.topka.features.module.impl.render;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.registry.Registries;
import net.minecraft.client.render.entity.equipment.EquipmentModel.LayerType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ArmorGlassPipeline;
import zelesta.topka.other.utils.render.FboRenderer;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;
import zelesta.topka.other.utils.render.ShaderEspOutlinePipeline;

@ModuleInfo(
    name = "Liquid Armor",
    desc = "Glass armor shader",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class LiquidArmor extends Module {
    private static LiquidArmor instance;
    public final ModeSetting style = new ModeSetting(this, "Style", "Zelesta", "BK Glass");
    public final NumberSetting glassOpacity = new NumberSetting(this, "Glass opacity", 38.0F, 0.0F, 100.0F, 1.0F).setVisible(this::glassStyle);
    public final NumberSetting refraction = new NumberSetting(this, "Refraction", 6.0F, 0.0F, 20.0F, 0.5F).setVisible(this::glassStyle);
    public final NumberSetting shine = new NumberSetting(this, "Shine", 1.2F, 0.0F, 3.0F, 0.05F).setVisible(this::glassStyle);
    public final NumberSetting edges = new NumberSetting(this, "Edges", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::glassStyle);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 0.6F, 0.0F, 3.0F, 0.05F).setVisible(this::glassStyle);
    public final BooleanSetting players = new BooleanSetting(this, "Players", true);
    public final BooleanSetting hostiles = new BooleanSetting(this, "Hostiles", true);
    public final BooleanSetting creatures = new BooleanSetting(this, "Creatures", false);
    public final BooleanSetting netheriteOnly = new BooleanSetting(this, "Netherite only", false);
    public final BooleanSetting localPlayer = new BooleanSetting(this, "Local player", true);
    public final NumberSetting range = new NumberSetting(this, "Range", 128.0F, 8.0F, 256.0F, 1.0F);
    public final ColorSetting tint = new ColorSetting(this, "Tint", -3028993);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", false);
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 0.8F, 0.0F, 3.0F, 0.05F)
        .setVisible(() -> this.priv_aiz() && this.glow.getValue());
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", false);
    public final NumberSetting outlineWidth = new NumberSetting(this, "Outline width", 2.0F, 1.0F, 5.0F, 1.0F)
        .setVisible(() -> this.priv_aiz() && this.outline.getValue());
    private final Set<LivingEntityRenderState> set = Collections.newSetFromMap(new WeakHashMap<>());

    public LiquidArmor() {
        instance = this;
    }

    public static LiquidArmor getInstance() {
        return instance;
    }

    public int glassColor() {
        int i = Math.round(this.glassOpacity.getValue() / 100.0F * 255.0F);
        return i << 24 | this.tint.getValue() & 16777215;
    }

    private boolean priv_biz(LivingEntity var1) {
        return var1 == mc.player
            ? this.localPlayer.getValue()
            : var1 instanceof PlayerEntity ? this.players.getValue() : (var1 instanceof Monster ? this.hostiles.getValue() : this.creatures.getValue());
    }

    private boolean priv_aiz() {
        return this.style.is("Zelesta");
    }

    public boolean glassStyle() {
        return this.style.is("BK Glass");
    }

    public void trackWearer(LivingEntity var1, LivingEntityRenderState var2) {
        Chams chams = Chams.getInstance();
        if (this.isEnabled()
            && mc.world != null
            && mc.player != null
            && var1.getEntityWorld() == mc.world
            && var1.squaredDistanceTo(mc.player) <= (double)(this.range.getValue() * this.range.getValue())
            && this.priv_biz(var1)
            && (chams == null || !chams.isEnabled() || !chams.onArmor.getValue() || !Chams.isEspTarget(var1))) {
            this.set.add(var2);
        } else {
            this.set.remove(var2);
        }
    }

    public int glassMaterial() {
        return ArmorGlassPipeline.packMaterial(this.refraction.getValue(), this.shine.getValue(), this.edges.getValue(), this.speed.getValue());
    }

    public boolean applies(Object var1, ItemStack var2, LayerType var3) {
        if (this.isEnabled() && this.set.contains(var1)) {
            return var3 != LayerType.HUMANOID && var3 != LayerType.HUMANOID_LEGGINGS && var3 != LayerType.WINGS
                ? false
                : !this.netheriteOnly.getValue() || Registries.ITEM.getId(var2.getItem()).getPath().contains("netherite");
        } else {
            return false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.set.clear();
    }

    public void onRender3D() {
        Framebuffer framebuffer = ShaderEspArmorRenderer.armorFramebuffer();
        Framebuffer framebuffer1 = mc.getFramebuffer();
        if (framebuffer != null && framebuffer1 != null) {
            FboRenderer fborenderer = FboRenderer.getInstance();
            ShaderEspOutlinePipeline.Params shaderespoutlinepipeline$params = fborenderer.params;
            shaderespoutlinepipeline$params.color = this.tint.getValue() | 0xFF000000;
            shaderespoutlinepipeline$params.friendEnabled = false;
            shaderespoutlinepipeline$params.opacity = 1.0F;
            shaderespoutlinepipeline$params.saturation = 1.0F;
            shaderespoutlinepipeline$params.glowEnabled = this.glow.getValue();
            shaderespoutlinepipeline$params.glowRadius = 0.5F;
            shaderespoutlinepipeline$params.glowStrength = this.glowStrength.getValue();
            shaderespoutlinepipeline$params.glowFalloff = 1.2F;
            shaderespoutlinepipeline$params.fillEnabled = true;
            shaderespoutlinepipeline$params.fillOpacity = 1.0F;
            shaderespoutlinepipeline$params.innerGlow = 0.0F;
            shaderespoutlinepipeline$params.outlineEnabled = this.outline.getValue();
            shaderespoutlinepipeline$params.outlineMode = 0;
            shaderespoutlinepipeline$params.outlineWidth = this.outlineWidth.getValue().intValue();
            shaderespoutlinepipeline$params.outlineStrength = 1.4F;
            shaderespoutlinepipeline$params.outlineWhite = 0.35F;
            shaderespoutlinepipeline$params.pulseEnabled = false;
            shaderespoutlinepipeline$params.shimmerEnabled = false;
            shaderespoutlinepipeline$params.patternView = framebuffer.getColorAttachmentView();
            shaderespoutlinepipeline$params.maskFromAlpha = true;
            fborenderer.renderFromFbo(framebuffer, framebuffer1.textureWidth, framebuffer1.textureHeight);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set.clear();
    }
}
