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
    private final InteractionSettings interactionSettings3 = new InteractionSettings(this);
    private final NumberSetting scanRange = new NumberSetting(this, "Scan range", 6.0F, 2.0F, 12.0F, 0.5F);
    private final NumberSetting minDamage = new NumberSetting(this, "Min damage", 6.0F, 0.0F, 36.0F, 0.5F);
    private final BooleanSetting lethalOnly = new BooleanSetting(this, "Lethal only", false);
    private final NumberSetting shieldDelayMs = new NumberSetting(this, "Shield delay (ms)", 100.0F, 0.0F, 1000.0F, 25.0F);
    private final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true);
    private final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private long lastTime3;

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.lastTime3 = 0L;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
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
            && System.currentTimeMillis() - this.lastTime3 >= this.interactionSettings3.delay(this.shieldDelayMs.getValue().longValue())) {
            int hotbarSlot = CrystalUtil.findHotbarSlot(Items.OBSIDIAN, Items.CRYING_OBSIDIAN);
            if (hotbarSlot >= 0) {
                double scanRange = (double)this.scanRange.getValue().floatValue();
                float f = this.lethalOnly.getValue() ? SafetySettings.health(mc.player) : this.minDamage.getValue();
                BlockHitResult obsidianHit = null;

                for (EndCrystalEntity endCrystalEntity : mc.world
                    .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(scanRange), Entity::isAlive)) {
                    if (!(mc.player.squaredDistanceTo(endCrystalEntity) > scanRange * scanRange)) {
                        float f1 = ExplosionUtil.damage(endCrystalEntity.getEntityPos(), 6.0F, mc.player, null);
                        if (!(f1 <= 0.0F) && !(f1 < f)) {
                            BlockPos blockPos = endCrystalEntity.getBlockPos();
                            BlockHitResult hit = CrystalUtil.blastShieldHit(
                                blockPos,
                                endCrystalEntity.getEntityPos(),
                                pos -> !this.interactionSettings3.legit() || this.interactionSettings3.placement(pos) != null
                            );
                            if (this.interactionSettings3.reachable(hit, mc.player.getBlockInteractionRange())) {
                                obsidianHit = hit;
                                f = f1;
                            }
                        }
                    }
                }

                if (obsidianHit != null
                    && this.interactionSettings3.aim(obsidianHit, this.rotate.getValue())
                    && CrystalUtil.place(obsidianHit, hotbarSlot, this.swing.getValue())) {
                    this.lastTime3 = System.currentTimeMillis();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.lastTime3 = 0L;
        super.onDisable();
    }
}
