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
    private final TimerUtil timerUtil10 = new TimerUtil();
    private Vec3d vec3d4;
    private Vec3d entityPos4;
    private boolean flag103;

    public static AutoDodge get() {
        return Modules.get(AutoDodge.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (mc.player != null && this.vec3d4 != null && !this.mode.is("Kelp") && (!this.mode.is("Auto") || !this.canEatKelp())) {
            double deltaX = mc.player.getX() - this.vec3d4.x;
            double deltaZ = mc.player.getZ() - this.vec3d4.z;
            float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
            MovementUtil.fixMovement(moveInputEvent, mc.player.getYaw(), yaw);
            boolean flagx = !mc.player.hasStatusEffect(StatusEffects.SPEED) || mc.player.horizontalCollision;
            if (flagx) {
                PlayerInput input = moveInputEvent.getInput();
                moveInputEvent.setInput(
                    new PlayerInput(
                        input.forward(),
                        input.backward(),
                        input.left(),
                        input.right(),
                        true,
                        input.sneak(),
                        input.sprint()
                    )
                );
            }
        }
    }

    private Rotation rotationTo(Vec3d entityPos) {
        Vec3d eyePos = mc.player.getEyePos();
        double deltaX = entityPos.x - eyePos.x;
        double deltaY = entityPos.y - eyePos.y;
        double deltaZ = entityPos.z - eyePos.z;
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
        float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, length)));
        return new Rotation(yaw, pitch);
    }

    private boolean canEatKelp() {
        return this.timerUtil10.isReached(2000L) && this.findKelpSlot() != -1 && this.entityPos4 != null && mc.player.getEyePos().distanceTo(this.entityPos4) > 3.0;
    }

    private Vec3d predictImpact(PotionEntity potionEntity) {
        Vec3d velocity = potionEntity.getVelocity();
        Vec3d entityPos = potionEntity.getEntityPos();
        double d0 = 0.05;

        for (int i = 0; i < 150; i++) {
            Vec3d entityPos2 = entityPos;
            entityPos = entityPos.add(velocity);
            BlockHitResult hit = mc.world.raycast(new RaycastContext(entityPos2, entityPos, ShapeType.COLLIDER, FluidHandling.NONE, potionEntity));
            if (hit.getType() == Type.BLOCK) {
                return hit.getPos();
            }

            velocity = velocity.multiply(0.99).add(0.0, -d0, 0.0);
            if (entityPos.y < (double)mc.world.getBottomY()) {
                break;
            }
        }

        return null;
    }

    private boolean isHarmful(ItemStack stack) {
        PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
        if (potionContentsComponent == null) {
            return false;
        } else {
            for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                if (((StatusEffect)effect.getEffectType().value()).getCategory() == StatusEffectCategory.HARMFUL) {
                    return true;
                }
            }

            return false;
        }
    }

    private void useKelp(int kelpSlot) {
        if (mc.interactionManager != null && mc.player.networkHandler != null) {
            if (kelpSlot == 45) {
                mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                mc.player.swingHand(Hand.OFF_HAND);
            } else {
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(kelpSlot));
                InventoryUtil.sendSequencedPacket(
                    var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch())
                );
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                mc.player.getInventory().setSelectedSlot(selectedSlot);
            }
        }
    }

    private int findKelpSlot() {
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
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            this.vec3d4 = null;
            this.entityPos4 = null;

            for (PotionEntity potionEntity : mc.world
                .getEntitiesByClass(PotionEntity.class, mc.player.getBoundingBox().expand(40.0), potionEntity2 -> potionEntity2.isAlive())) {
                if (potionEntity.getOwner() != mc.player && this.isHarmful(potionEntity.getStack())) {
                    Vec3d vec = this.predictImpact(potionEntity);
                    if (vec != null
                        && !(vec.distanceTo(mc.player.getEntityPos()) > 8.0)
                        && (this.vec3d4 == null || vec.distanceTo(mc.player.getEntityPos()) < this.vec3d4.distanceTo(mc.player.getEntityPos()))) {
                        this.vec3d4 = vec;
                        this.entityPos4 = potionEntity.getEntityPos();
                    }
                }
            }

            if (this.vec3d4 != null) {
                this.flag103 = this.mode.is("Kelp") || this.mode.is("Auto");
                if (this.flag103 && this.timerUtil10.isReached(2000L)) {
                    int kelpSlot = this.findKelpSlot();
                    if (kelpSlot != -1 && this.entityPos4 != null && !(mc.player.getEyePos().distanceTo(this.entityPos4) <= 3.0)) {
                        Rotation rotation = this.rotationTo(this.entityPos4);
                        RotationComponent.update(rotation, 180.0F, 180.0F, 2, 90);
                        if (!(Math.abs(MathHelper.wrapDegrees(rotation.yaw - mc.player.getYaw())) > 20.0F)) {
                            this.useKelp(kelpSlot);
                            this.timerUtil10.reset();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.vec3d4 = null;
        this.entityPos4 = null;
    }
}
