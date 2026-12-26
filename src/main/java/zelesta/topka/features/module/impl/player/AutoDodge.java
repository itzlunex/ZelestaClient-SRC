package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Auto Dodge",
    desc = "Dodges splash potions",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoDodge extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Auto", "Move", "Kelp");
    private final TimerUtil timerUtil = new TimerUtil();
    private Vec3d vec3d;
    private Vec3d vec3d2;
    private boolean flag;

    public static AutoDodge get() {
        return Modules.get(AutoDodge.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (mc.player != null && this.vec3d != null && !this.mode.is("Kelp") && (!this.mode.is("Auto") || !this.priv_xgf())) {
            double d0 = mc.player.getX() - this.vec3d.x;
            double d1 = mc.player.getZ() - this.vec3d.z;
            float f = (float)Math.toDegrees(Math.atan2(d1, d0)) - 90.0F;
            MovementUtil.fixMovement(var1, mc.player.getYaw(), f);
            boolean flagx = !mc.player.hasStatusEffect(StatusEffects.SPEED) || mc.player.horizontalCollision;
            if (flagx) {
                PlayerInput playerinput = var1.getInput();
                var1.setInput(
                    new PlayerInput(
                        playerinput.forward(),
                        playerinput.backward(),
                        playerinput.left(),
                        playerinput.right(),
                        true,
                        playerinput.sneak(),
                        playerinput.sprint()
                    )
                );
            }
        }
    }

    private Rotation priv_ogf(Vec3d var1) {
        Vec3d vec3dx = mc.player.getEyePos();
        double d0 = var1.x - vec3dx.x;
        double d1 = var1.y - vec3dx.y;
        double d2 = var1.z - vec3dx.z;
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        float f = (float)Math.toDegrees(Math.atan2(d2, d0)) - 90.0F;
        float f1 = (float)(-Math.toDegrees(Math.atan2(d1, d3)));
        return new Rotation(f, f1);
    }

    private boolean priv_xgf() {
        return this.timerUtil.isReached(2000L) && this.priv_ugf() != -1 && this.vec3d2 != null && mc.player.getEyePos().distanceTo(this.vec3d2) > 3.0;
    }

    private Vec3d priv_egf(PotionEntity var1) {
        Vec3d vec3dx = var1.getVelocity();
        Vec3d vec3d1 = var1.getEntityPos();
        double d0 = 0.05;

        for (int i = 0; i < 150; i++) {
            Vec3d vec3d2x = vec3d1;
            vec3d1 = vec3d1.add(vec3dx);
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3d2x, vec3d1, ShapeType.COLLIDER, FluidHandling.NONE, var1));
            if (blockhitresult.getType() == Type.BLOCK) {
                return blockhitresult.getPos();
            }

            vec3dx = vec3dx.multiply(0.99).add(0.0, -d0, 0.0);
            if (vec3d1.y < (double)mc.world.getBottomY()) {
                break;
            }
        }

        return null;
    }

    private boolean priv_igf(ItemStack var1) {
        PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)var1.get(DataComponentTypes.POTION_CONTENTS);
        if (potioncontentscomponent == null) {
            return false;
        } else {
            for (StatusEffectInstance statuseffectinstance : potioncontentscomponent.getEffects()) {
                if (((StatusEffect)statuseffectinstance.getEffectType().value()).getCategory() == StatusEffectCategory.HARMFUL) {
                    return true;
                }
            }

            return false;
        }
    }

    private void priv_vgf(int var1) {
        if (mc.interactionManager != null && mc.player.networkHandler != null) {
            if (var1 == 45) {
                mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                mc.player.swingHand(Hand.OFF_HAND);
            } else {
                int i = mc.player.getInventory().getSelectedSlot();
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
                InventoryUtil.sendSequencedPacket(
                    var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch())
                );
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                mc.player.getInventory().setSelectedSlot(i);
            }
        }
    }

    private int priv_ugf() {
        if (mc.player.getOffHandStack().isOf(Items.DRIED_KELP)) {
            return 45;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.DRIED_KELP)) {
                    return i;
                }
            }

            return -1;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.vec3d = null;
            this.vec3d2 = null;

            for (PotionEntity potionentity : mc.world
                .getEntitiesByClass(PotionEntity.class, mc.player.getBoundingBox().expand(40.0), var0 -> var0.isAlive())) {
                if (potionentity.getOwner() != mc.player && this.priv_igf(potionentity.getStack())) {
                    Vec3d vec3dx = this.priv_egf(potionentity);
                    if (vec3dx != null
                        && !(vec3dx.distanceTo(mc.player.getEntityPos()) > 8.0)
                        && (this.vec3d == null || vec3dx.distanceTo(mc.player.getEntityPos()) < this.vec3d.distanceTo(mc.player.getEntityPos()))) {
                        this.vec3d = vec3dx;
                        this.vec3d2 = potionentity.getEntityPos();
                    }
                }
            }

            if (this.vec3d != null) {
                this.flag = this.mode.is("Kelp") || this.mode.is("Auto");
                if (this.flag && this.timerUtil.isReached(2000L)) {
                    int i = this.priv_ugf();
                    if (i != -1 && this.vec3d2 != null && !(mc.player.getEyePos().distanceTo(this.vec3d2) <= 3.0)) {
                        Rotation rotation = this.priv_ogf(this.vec3d2);
                        RotationComponent.update(rotation, 180.0F, 180.0F, 2, 90);
                        if (!(Math.abs(MathHelper.wrapDegrees(rotation.yaw - mc.player.getYaw())) > 20.0F)) {
                            this.priv_vgf(i);
                            this.timerUtil.reset();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.vec3d = null;
        this.vec3d2 = null;
    }
}
