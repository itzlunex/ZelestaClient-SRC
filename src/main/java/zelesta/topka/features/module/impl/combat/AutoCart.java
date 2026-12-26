package zelesta.topka.features.module.impl.combat;

import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Auto Cart",
    desc = "Auto TNT minecart",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoCart extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Order", "Order 2");
    private final BindSetting activate = new BindSetting(this, "Activate", -1);
    private final NumberSetting chargeTicks = new NumberSetting(this, "Charge ticks", 7.0F, 5.0F, 20.0F, 1.0F);
    private final NumberSetting placeDelay = new NumberSetting(this, "Place delay", 1.0F, 1.0F, 10.0F, 1.0F);
    private final NumberSetting aimSpeed = new NumberSetting(this, "Aim speed", 1.0F, 0.5F, 10.0F, 0.5F);
    private final BooleanSetting autoDisable = new BooleanSetting(this, "Auto disable", false);
    private static final int INT_VALUE_16 = 200;
    private static final int INT_VALUE_17 = 2;
    private static final double DOUBLE_VALUE_19 = 0.05;
    private static final double DOUBLE_VALUE_20 = 1.5;
    private AutoCart.Mode_hi idle = AutoCart.Mode_hi.IDLE;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private int intValue9;
    private BlockPos blockPos5;
    private Direction up;
    private Vec3d vec3d;
    private BlockPos blockPos6;
    private Vec3d vec3d2;
    private float yaw2;
    private float pitch;
    private long lastTime4;
    private int selectedSlot2 = -1;
    private int inventorySlot = -1;
    private int inventorySlot2 = -1;
    private int inventorySlot3 = -1;
    private final ArrayDeque<Integer> arrayDeque = new ArrayDeque<>();
    private boolean flag8;
    private boolean flag9;

    public static AutoCart get() {
        return Modules.get(AutoCart.class);
    }

    private void restoreSwaps() {
        while (!this.arrayDeque.isEmpty()) {
            int i = this.arrayDeque.pop();
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, selectedSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
        }

        if (this.selectedSlot2 != -1 && mc.player.getInventory().getSelectedSlot() != this.selectedSlot2) {
            this.selectSlot(this.selectedSlot2);
        }

        this.selectedSlot2 = -1;
    }

    private void interact(Vec3d vec, Direction up, BlockPos blockPos) {
        BlockHitResult hit = new BlockHitResult(vec, up, blockPos, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void cancel() {
        if (mc.player != null && mc.interactionManager != null) {
            this.releaseUseKey();
            if (this.idle != AutoCart.Mode_hi.IDLE) {
                this.restoreSwaps();
            }
        }

        this.arrayDeque.clear();
        this.idle = AutoCart.Mode_hi.IDLE;
        this.intValue6 = 0;
        this.intValue8 = 0;
        this.intValue7 = 0;
        this.intValue9 = 0;
        this.lastTime4 = 0L;
        this.flag8 = false;
        this.inventorySlot = -1;
        this.inventorySlot2 = -1;
        this.inventorySlot3 = -1;
        this.selectedSlot2 = -1;
    }

    private float ballisticPitch(double length, double deltaY, double var5) {
        double d0 = 0.05;
        double d1 = var5 * var5;
        double d2 = d1 * d1 - d0 * (d0 * length * length + 2.0 * deltaY * d1);
        if (d2 < 0.0) {
            return -45.0F;
        } else {
            double length2 = Math.sqrt(d2);
            double d4 = (d1 - length2) / (d0 * length);
            return (float)(-Math.toDegrees(Math.atan(d4)));
        }
    }

    private void tickHold() {
        this.intValue8++;
        if (!mc.player.isUsingItem()) {
            this.cancel();
        } else {
            mc.options.useKey.setPressed(true);
            if (this.intValue8 >= this.placeDelay.getValue().intValue() && this.intValue9 >= 2) {
                this.releaseUseKey();
                mc.interactionManager.stopUsingItem(mc.player);
                this.intValue9 = 0;
                this.idle = this.isSecondOrder() ? AutoCart.Mode_hi.PLACE_RAIL : AutoCart.Mode_hi.RESTORE;
            }
        }
    }

    private static float pitchOf(Vec3d vec) {
        double length = Math.sqrt(vec.x * vec.x + vec.z * vec.z);
        return (float)(-Math.toDegrees(Math.atan2(vec.y, length)));
    }

    private int findInventorySlot(Item item) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }

        return -1;
    }

    private void releaseUseKey() {
        if (this.flag9) {
            mc.options.useKey.setPressed(false);
            this.flag9 = false;
        }
    }

    private void placeCart() {
        this.moveToHotbar(this.inventorySlot2);
        this.interact(Vec3d.ofCenter(this.blockPos6), Direction.UP, this.blockPos6);
        this.idle = this.isSecondOrder() ? AutoCart.Mode_hi.RESTORE : AutoCart.Mode_hi.USE;
    }

    private void begin() {
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
            this.inventorySlot = this.findInventorySlot(Items.RAIL);
            this.inventorySlot2 = this.findInventorySlot(Items.MINECART);
            this.inventorySlot3 = this.findInventorySlot(Items.BOW);
            if (this.inventorySlot != -1 && this.inventorySlot2 != -1 && this.inventorySlot3 != -1) {
                this.blockPos5 = hit.getBlockPos().toImmutable();
                this.up = hit.getSide();
                Vec3d vec = Vec3d.ofCenter(this.blockPos5);
                this.vec3d = vec.add(
                    (double)this.up.getOffsetX() * 0.5, (double)this.up.getOffsetY() * 0.5, (double)this.up.getOffsetZ() * 0.5
                );
                this.blockPos6 = this.blockPos5.offset(this.up);
                this.vec3d2 = Vec3d.ofCenter(this.blockPos6).add(0.0, 0.0625, 0.0);
                this.selectedSlot2 = mc.player.getInventory().getSelectedSlot();
                this.arrayDeque.clear();
                this.intValue8 = 0;
                this.intValue7 = 0;
                this.intValue9 = 0;
                this.intValue6 = 0;
                this.lastTime4 = 0L;
                this.yaw2 = mc.player.getYaw();
                this.pitch = mc.player.getPitch();
                this.idle = this.isSecondOrder() ? AutoCart.Mode_hi.USE : AutoCart.Mode_hi.PLACE_RAIL;
            } else {
                this.inventorySlot = -1;
                this.inventorySlot2 = -1;
                this.inventorySlot3 = -1;
            }
        }
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.interactionManager.syncSelectedSlot();
    }

    private void aim() {
        if (this.idle != AutoCart.Mode_hi.USE && this.idle != AutoCart.Mode_hi.HOLD) {
            Vec3d vec = this.vec3d.subtract(mc.player.getEyePos());
            this.yaw2 = yawOf(vec.x, vec.z);
            this.pitch = pitchOf(vec);
        } else {
            int i = Math.max(this.intValue8 + 1, this.chargeTicks.getValue().intValue());
            float f = Math.min((float)i / 20.0F, 1.0F);
            float f1 = (f * f + f + f) / 3.0F * 3.0F;
            Vec3d eyePos = mc.player.getEyePos();
            double deltaX = this.vec3d2.x - eyePos.x;
            double deltaY = this.vec3d2.y - eyePos.y;
            double deltaZ = this.vec3d2.z - eyePos.z;
            double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            this.yaw2 = yawOf(deltaX, deltaZ);
            this.pitch = length > 0.001 ? this.ballisticPitch(length, deltaY, (double)f1) : pitchOf(this.vec3d2.subtract(eyePos));
        }

        double deltaYaw = (double)MathHelper.wrapDegrees(this.yaw2 - mc.player.getYaw());
        double deltaPitch = (double)(this.pitch - mc.player.getPitch());
        if (Math.sqrt(deltaYaw * deltaYaw + deltaPitch * deltaPitch) < 1.5) {
            this.intValue9++;
        } else {
            this.intValue9 = 0;
        }
    }

    private boolean isSecondOrder() {
        return this.mode.is("Order 2");
    }

    private void startUse() {
        this.moveToHotbar(this.inventorySlot3);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        if (!mc.player.isUsingItem()) {
            this.cancel();
        } else {
            this.flag9 = true;
            mc.options.useKey.setPressed(true);
            this.intValue8 = 0;
            this.idle = AutoCart.Mode_hi.HOLD;
        }
    }

    private void finish() {
        this.restoreSwaps();
        this.releaseUseKey();
        this.idle = AutoCart.Mode_hi.IDLE;
        this.intValue8 = 0;
        this.intValue7 = 0;
        this.intValue6 = 0;
        this.flag8 = false;
        if (this.autoDisable.getValue()) {
            this.setEnabled(false);
        }
    }

    private void placeRail() {
        this.moveToHotbar(this.inventorySlot);
        if (this.intValue9 >= 2) {
            this.interact(this.vec3d, this.up, this.blockPos5);
            this.idle = AutoCart.Mode_hi.PLACE_CART;
            this.intValue7 = Math.max(0, this.placeDelay.getValue().intValue() - 1);
        }
    }

    private void moveToHotbar(int inventorySlot) {
        if (inventorySlot < 9) {
            if (mc.player.getInventory().getSelectedSlot() != inventorySlot) {
                this.selectSlot(inventorySlot);
            }
        } else {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, inventorySlot, selectedSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            this.arrayDeque.push(inventorySlot);
        }
    }

    private static float yawOf(double x, double z) {
        return (float)Math.toDegrees(Math.atan2(-x, z));
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.flag8) {
                this.flag8 = false;
                if (this.idle == AutoCart.Mode_hi.IDLE && mc.currentScreen == null) {
                    this.begin();
                }
            }

            if (this.idle != AutoCart.Mode_hi.IDLE) {
                this.intValue6++;
                if (this.intValue6 >= 200) {
                    this.cancel();
                } else {
                    this.aim();
                    if (this.intValue7 > 0) {
                        this.intValue7--;
                    } else {
                        switch (this.idle) {
                            case PLACE_RAIL:
                                this.placeRail();
                                break;
                            case PLACE_CART:
                                this.placeCart();
                                break;
                            case USE:
                                this.startUse();
                                break;
                            case HOLD:
                                this.tickHold();
                                break;
                            case RESTORE:
                                this.finish();
                        }
                    }
                }
            }
        } else {
            this.cancel();
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.idle != AutoCart.Mode_hi.IDLE && mc.player != null && mc.currentScreen == null) {
            long now = System.nanoTime();
            double d0 = this.lastTime4 == 0L ? 0.0 : (double)(now - this.lastTime4) / 1.0E9;
            this.lastTime4 = now;
            double deltaYaw = (double)MathHelper.wrapDegrees(this.yaw2 - mc.player.getYaw());
            double deltaPitch = (double)(this.pitch - mc.player.getPitch());
            if (!(Math.abs(deltaYaw) < 0.05) || !(Math.abs(deltaPitch) < 0.05)) {
                double clamped = MathHelper.clamp(this.aimSpeed.getValue().doubleValue() * 0.8 * d0, 0.01, 0.95);
                float f = mc.player.getYaw() + (float)(clamped * deltaYaw);
                float clamped2 = MathHelper.clamp(mc.player.getPitch() + (float)(clamped * deltaPitch), -90.0F, 90.0F);
                mc.player.setYaw(f);
                mc.player.setPitch(clamped2);
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (this.activate.getValue() != -1 && keyEvent.getKey() == this.activate.getValue()) {
            this.flag8 = true;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.cancel();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_hi {
        IDLE,
        PLACE_RAIL,
        PLACE_CART,
        USE,
        HOLD,
        RESTORE;
    }
}
