package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.combat.CrystalUtil;

@Environment(EnvType.CLIENT)
public final class CrystalSettings implements IMinecraft {
    private final InteractionSettings interactionSettings;
    private final BooleanSetting autoPlace;
    private final BooleanSetting autoBreak;
    private final NumberSetting breakRange;
    private final NumberSetting crystalAge;
    private final BooleanSetting antiWeakness;
    private final BooleanSetting removeOnBreak;

    public boolean attack(EndCrystalEntity var1, boolean var2) {
        if (this.interactionSettings.grim() || var2 && !this.interactionSettings.legit()) {
            Vec3d vec3d = mc.player.getEyePos();
            Vec3d vec3d1 = Vec3d.fromPolar(mc.player.lastPitchClient, mc.player.lastYawClient);
            Box box = var1.getBoundingBox();
            if (!box.contains(vec3d) && box.raycast(vec3d, vec3d.add(vec3d1.multiply(this.range()))).isEmpty()) {
                CrystalUtil.aimAt(box.getCenter());
                if (this.interactionSettings.grim() || this.interactionSettings.custom() && !this.lookingAt(var1)) {
                    return false;
                }
            }
        }

        int i = mc.player.getInventory().getSelectedSlot();
        int j = i;
        if (this.antiWeakness.getValue() && mc.player.hasStatusEffect(StatusEffects.WEAKNESS) && !this.priv_tdi(i)) {
            for (int k = 0; k < 9; k++) {
                if (this.priv_tdi(k)) {
                    j = k;
                    break;
                }
            }
        }

        boolean flag;
        try {
            if (j != i) {
                this.priv_cdi(j);
            }

            mc.interactionManager.attackEntity(mc.player, var1);
            mc.player.swingHand(Hand.MAIN_HAND);
            if (this.removeOnBreak.getValue()) {
                mc.world.removeEntity(var1.getId(), RemovalReason.KILLED);
            }

            flag = true;
        } finally {
            if (j != i) {
                this.priv_cdi(i);
            }
        }

        return flag;
    }

    public CrystalSettings(Module var1, InteractionSettings var2) {
        this.interactionSettings = var2;
        this.autoPlace = new BooleanSetting(var1, "Auto place", true);
        this.autoBreak = new BooleanSetting(var1, "Auto break", true);
        this.breakRange = new NumberSetting(var1, "Break range", 5.0F, 1.0F, 10.0F, 0.1F).setVisible(this.autoBreak::getValue);
        this.crystalAge = new NumberSetting(var1, "Crystal age", 0.0F, 0.0F, 10.0F, 1.0F).setVisible(this.autoBreak::getValue);
        this.antiWeakness = new BooleanSetting(var1, "Anti weakness", true).setVisible(this.autoBreak::getValue);
        this.removeOnBreak = new BooleanSetting(var1, "Remove on break", true).setVisible(() -> this.autoBreak.getValue() && !var2.singleAction());
    }

    public double range() {
        return this.interactionSettings.singleAction()
            ? Math.min((double)this.breakRange.getValue().floatValue(), mc.player.getEntityInteractionRange())
            : (double)this.breakRange.getValue().floatValue();
    }

    public boolean eligible(EndCrystalEntity var1) {
        if (var1.isAlive() && !((float)var1.age < this.crystalAge.getValue())) {
            Vec3d vec3d = mc.player.getEyePos();
            Box box = var1.getBoundingBox();
            if (box.squaredMagnitude(vec3d) > this.range() * this.range()) {
                return false;
            } else if (this.interactionSettings.legit()) {
                return this.lookingAt(var1);
            } else if (this.interactionSettings.grim() && !box.contains(vec3d)) {
                Vec3d vec3d1 = box.raycast(vec3d, box.getCenter()).orElse(box.getCenter());
                return mc.world.raycast(new RaycastContext(vec3d, vec3d1, ShapeType.COLLIDER, FluidHandling.NONE, mc.player)).getType()
                    == Type.MISS;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean lookingAt(EndCrystalEntity var1) {
        if (mc.crosshairTarget instanceof EntityHitResult entityhitresult && entityhitresult.getEntity() == var1) {
            return true;
        }

        return false;
    }

    public static boolean fits(BlockPos var0) {
        if (!mc.world.getBlockState(var0.up()).isAir()) {
            return false;
        } else {
            Box box = new Box(var0.up()).stretch(0.0, 1.0, 0.0);
            return mc.world.getOtherEntities(null, box, var0x -> !var0x.isSpectator()).isEmpty();
        }
    }

    public boolean breaking() {
        return this.autoBreak.getValue();
    }

    public boolean placing() {
        return this.autoPlace.getValue();
    }

    private void priv_cdi(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
    }

    private boolean priv_tdi(int var1) {
        ItemStack itemstack = mc.player.getInventory().getStack(var1);
        return itemstack.isIn(ItemTags.SWORDS) || itemstack.isIn(ItemTags.AXES);
    }
}
