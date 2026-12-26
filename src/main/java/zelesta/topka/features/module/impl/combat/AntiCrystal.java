package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.combat.ExplosionUtil;

@ModuleInfo(
    name = "Anti Crystal",
    desc = "Shields you from dangerous crystals with obsidian",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiCrystal extends Module {
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final NumberSetting scanRange = new NumberSetting(this, "Scan range", 6.0F, 2.0F, 12.0F, 0.5F);
    private final NumberSetting minDamage = new NumberSetting(this, "Min damage", 6.0F, 0.0F, 36.0F, 0.5F);
    private final BooleanSetting lethalOnly = new BooleanSetting(this, "Lethal only", false);
    private final NumberSetting shieldDelayMs = new NumberSetting(this, "Shield delay (ms)", 100.0F, 0.0F, 1000.0F, 25.0F);
    private final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true);
    private final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private long longValue;

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.longValue = 0L;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.currentScreen == null
            && mc.player.isAlive()
            && !mc.player.isSpectator()
            && !AutoTotem.get().isSwapping()
            && !AntiAnchor.get().isShielding()
            && !mc.player.isUsingItem()
            && !AnchorMacro.get().busy()
            && System.currentTimeMillis() - this.longValue >= this.interactionSettings.delay(this.shieldDelayMs.getValue().longValue())) {
            int i = CrystalUtil.findHotbarSlot(Items.OBSIDIAN, Items.CRYING_OBSIDIAN);
            if (i >= 0) {
                double d0 = (double)this.scanRange.getValue().floatValue();
                float f = this.lethalOnly.getValue() ? SafetySettings.health(mc.player) : this.minDamage.getValue();
                BlockHitResult blockhitresult = null;

                for (EndCrystalEntity endcrystalentity : mc.world
                    .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(d0), Entity::isAlive)) {
                    if (!(mc.player.squaredDistanceTo(endcrystalentity) > d0 * d0)) {
                        float f1 = ExplosionUtil.damage(endcrystalentity.getEntityPos(), 6.0F, mc.player, null);
                        if (!(f1 <= 0.0F) && !(f1 < f)) {
                            BlockPos blockpos = endcrystalentity.getBlockPos();
                            BlockHitResult blockhitresult1 = CrystalUtil.blastShieldHit(
                                blockpos,
                                endcrystalentity.getEntityPos(),
                                var1x -> !this.interactionSettings.legit() || this.interactionSettings.placement(var1x) != null
                            );
                            if (this.interactionSettings.reachable(blockhitresult1, mc.player.getBlockInteractionRange())) {
                                blockhitresult = blockhitresult1;
                                f = f1;
                            }
                        }
                    }
                }

                if (blockhitresult != null
                    && this.interactionSettings.aim(blockhitresult, this.rotate.getValue())
                    && CrystalUtil.place(blockhitresult, i, this.swing.getValue())) {
                    this.longValue = System.currentTimeMillis();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.longValue = 0L;
        super.onDisable();
    }
}
