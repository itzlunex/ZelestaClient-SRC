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
        .setVisible(() -> this.isZelestaStyle() && this.glow.getValue());
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", false);
    public final NumberSetting outlineWidth = new NumberSetting(this, "Outline width", 2.0F, 1.0F, 5.0F, 1.0F)
        .setVisible(() -> this.isZelestaStyle() && this.outline.getValue());
    private final Set<LivingEntityRenderState> set12 = Collections.newSetFromMap(new WeakHashMap<>());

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

    private boolean isTargetEnabled(LivingEntity living) {
        return living == mc.player
            ? this.localPlayer.getValue()
            : living instanceof PlayerEntity ? this.players.getValue() : (living instanceof Monster ? this.hostiles.getValue() : this.creatures.getValue());
    }

    private boolean isZelestaStyle() {
        return this.style.is("Zelesta");
    }

    public boolean glassStyle() {
        return this.style.is("BK Glass");
    }

    public void trackWearer(LivingEntity living, LivingEntityRenderState livingEntityRenderState) {
        Chams chams = Chams.getInstance();
        if (this.isEnabled()
            && mc.world != null
            && mc.player != null
            && living.getEntityWorld() == mc.world
            && living.squaredDistanceTo(mc.player) <= (double)(this.range.getValue() * this.range.getValue())
            && this.isTargetEnabled(living)
            && (chams == null || !chams.isEnabled() || !chams.onArmor.getValue() || !Chams.isEspTarget(living))) {
            this.set12.add(livingEntityRenderState);
        } else {
            this.set12.remove(livingEntityRenderState);
        }
    }

    public int glassMaterial() {
        return ArmorGlassPipeline.packMaterial(this.refraction.getValue(), this.shine.getValue(), this.edges.getValue(), this.speed.getValue());
    }

    public boolean applies(Object object, ItemStack stack, LayerType layerType) {
        if (this.isEnabled() && this.set12.contains(object)) {
            return layerType != LayerType.HUMANOID && layerType != LayerType.HUMANOID_LEGGINGS && layerType != LayerType.WINGS
                ? false
                : !this.netheriteOnly.getValue() || Registries.ITEM.getId(stack.getItem()).getPath().contains("netherite");
        } else {
            return false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.set12.clear();
    }

    public void onRender3D() {
        Framebuffer armorFramebuffer = ShaderEspArmorRenderer.armorFramebuffer();
        Framebuffer framebuffer = mc.getFramebuffer();
        if (armorFramebuffer != null && framebuffer != null) {
            FboRenderer fboRenderer = FboRenderer.getInstance();
            ShaderEspOutlinePipeline.Params params = fboRenderer.params;
            params.color = this.tint.getValue() | 0xFF000000;
            params.friendEnabled = false;
            params.opacity = 1.0F;
            params.saturation = 1.0F;
            params.glowEnabled = this.glow.getValue();
            params.glowRadius = 0.5F;
            params.glowStrength = this.glowStrength.getValue();
            params.glowFalloff = 1.2F;
            params.fillEnabled = true;
            params.fillOpacity = 1.0F;
            params.innerGlow = 0.0F;
            params.outlineEnabled = this.outline.getValue();
            params.outlineMode = 0;
            params.outlineWidth = this.outlineWidth.getValue().intValue();
            params.outlineStrength = 1.4F;
            params.outlineWhite = 0.35F;
            params.pulseEnabled = false;
            params.shimmerEnabled = false;
            params.patternView = armorFramebuffer.getColorAttachmentView();
            params.maskFromAlpha = true;
            fboRenderer.renderFromFbo(armorFramebuffer, framebuffer.textureWidth, framebuffer.textureHeight);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set12.clear();
    }
}
