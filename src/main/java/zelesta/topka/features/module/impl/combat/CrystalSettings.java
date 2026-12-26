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

    public boolean attack(EndCrystalEntity crystal, boolean aimAtBlock) {
        if (this.interactionSettings.grim() || aimAtBlock && !this.interactionSettings.legit()) {
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d vec = Vec3d.fromPolar(mc.player.lastPitchClient, mc.player.lastYawClient);
            Box box = crystal.getBoundingBox();
            if (!box.contains(eyePos) && box.raycast(eyePos, eyePos.add(vec.multiply(this.range()))).isEmpty()) {
                CrystalUtil.aimAt(box.getCenter());
                if (this.interactionSettings.grim() || this.interactionSettings.custom() && !this.lookingAt(crystal)) {
                    return false;
                }
            }
        }

        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        int selectedSlot2 = selectedSlot;
        if (this.antiWeakness.getValue() && mc.player.hasStatusEffect(StatusEffects.WEAKNESS) && !this.isWeaponSlot(selectedSlot)) {
            for (int selectedSlot3 = 0; selectedSlot3 < 9; selectedSlot3++) {
                if (this.isWeaponSlot(selectedSlot3)) {
                    selectedSlot2 = selectedSlot3;
                    break;
                }
            }
        }

        boolean flag;
        try {
            if (selectedSlot2 != selectedSlot) {
                this.selectSlot(selectedSlot2);
            }

            mc.interactionManager.attackEntity(mc.player, crystal);
            mc.player.swingHand(Hand.MAIN_HAND);
            if (this.removeOnBreak.getValue()) {
                mc.world.removeEntity(crystal.getId(), RemovalReason.KILLED);
            }

            flag = true;
        } finally {
            if (selectedSlot2 != selectedSlot) {
                this.selectSlot(selectedSlot);
            }
        }

        return flag;
    }

    public CrystalSettings(Module parent, InteractionSettings interactionSettings) {
        this.interactionSettings = interactionSettings;
        this.autoPlace = new BooleanSetting(parent, "Auto place", true);
        this.autoBreak = new BooleanSetting(parent, "Auto break", true);
        this.breakRange = new NumberSetting(parent, "Break range", 5.0F, 1.0F, 10.0F, 0.1F).setVisible(this.autoBreak::getValue);
        this.crystalAge = new NumberSetting(parent, "Crystal age", 0.0F, 0.0F, 10.0F, 1.0F).setVisible(this.autoBreak::getValue);
        this.antiWeakness = new BooleanSetting(parent, "Anti weakness", true).setVisible(this.autoBreak::getValue);
        this.removeOnBreak = new BooleanSetting(parent, "Remove on break", true).setVisible(() -> this.autoBreak.getValue() && !interactionSettings.singleAction());
    }

    public double range() {
        return this.interactionSettings.singleAction()
            ? Math.min((double)this.breakRange.getValue().floatValue(), mc.player.getEntityInteractionRange())
            : (double)this.breakRange.getValue().floatValue();
    }

    public boolean eligible(EndCrystalEntity crystal) {
        if (crystal.isAlive() && !((float)crystal.age < this.crystalAge.getValue())) {
            Vec3d eyePos = mc.player.getEyePos();
            Box box = crystal.getBoundingBox();
            if (box.squaredMagnitude(eyePos) > this.range() * this.range()) {
                return false;
            } else if (this.interactionSettings.legit()) {
                return this.lookingAt(crystal);
            } else if (this.interactionSettings.grim() && !box.contains(eyePos)) {
                Vec3d vec = box.raycast(eyePos, box.getCenter()).orElse(box.getCenter());
                return mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.COLLIDER, FluidHandling.NONE, mc.player)).getType()
                    == Type.MISS;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean lookingAt(EndCrystalEntity crystal) {
        if (mc.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() == crystal) {
            return true;
        }

        return false;
    }

    public static boolean fits(BlockPos blockPos) {
        if (!mc.world.getBlockState(blockPos.up()).isAir()) {
            return false;
        } else {
            Box box = new Box(blockPos.up()).stretch(0.0, 1.0, 0.0);
            return mc.world.getOtherEntities(null, box, entity -> !entity.isSpectator()).isEmpty();
        }
    }

    public boolean breaking() {
        return this.autoBreak.getValue();
    }

    public boolean placing() {
        return this.autoPlace.getValue();
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.interactionManager.syncSelectedSlot();
    }

    private boolean isWeaponSlot(int selectedSlot) {
        ItemStack stack = mc.player.getInventory().getStack(selectedSlot);
        return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES);
    }
}
