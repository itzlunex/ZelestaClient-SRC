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
    private static final int INT_VALUE = 200;
    private static final int INT_VALUE_2 = 2;
    private static final double DOUBLE_VALUE = 0.05;
    private static final double DOUBLE_VALUE_2 = 1.5;
    private AutoCart.Mode_hi modeHi = AutoCart.Mode_hi.IDLE;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private BlockPos blockPos;
    private Direction direction;
    private Vec3d vec3d;
    private BlockPos blockPos2;
    private Vec3d vec3d2;
    private float floatValue;
    private float floatValue2;
    private long longValue;
    private int intValue5 = -1;
    private int intValue6 = -1;
    private int intValue7 = -1;
    private int intValue8 = -1;
    private final ArrayDeque<Integer> arrayDeque = new ArrayDeque<>();
    private boolean flag;
    private boolean flag2;

    public static AutoCart get() {
        return Modules.get(AutoCart.class);
    }

    private void priv_ncs() {
        while (!this.arrayDeque.isEmpty()) {
            int i = this.arrayDeque.pop();
            int j = mc.player.getInventory().getSelectedSlot();
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, j, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
        }

        if (this.intValue5 != -1 && mc.player.getInventory().getSelectedSlot() != this.intValue5) {
            this.priv_ycs(this.intValue5);
        }

        this.intValue5 = -1;
    }

    private void priv_aacs(Vec3d var1, Direction var2, BlockPos var3) {
        BlockHitResult blockhitresult = new BlockHitResult(var1, var2, var3, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void priv_act() {
        if (mc.player != null && mc.interactionManager != null) {
            this.priv_bbcs();
            if (this.modeHi != AutoCart.Mode_hi.IDLE) {
                this.priv_ncs();
            }
        }

        this.arrayDeque.clear();
        this.modeHi = AutoCart.Mode_hi.IDLE;
        this.intValue = 0;
        this.intValue3 = 0;
        this.intValue2 = 0;
        this.intValue4 = 0;
        this.longValue = 0L;
        this.flag = false;
        this.intValue6 = -1;
        this.intValue7 = -1;
        this.intValue8 = -1;
        this.intValue5 = -1;
    }

    private float priv_lcs(double var1, double var3, double var5) {
        double d0 = 0.05;
        double d1 = var5 * var5;
        double d2 = d1 * d1 - d0 * (d0 * var1 * var1 + 2.0 * var3 * d1);
        if (d2 < 0.0) {
            return -45.0F;
        } else {
            double d3 = Math.sqrt(d2);
            double d4 = (d1 - d3) / (d0 * var1);
            return (float)(-Math.toDegrees(Math.atan(d4)));
        }
    }

    private void priv_fcs() {
        this.intValue3++;
        if (!mc.player.isUsingItem()) {
            this.priv_act();
        } else {
            mc.options.useKey.setPressed(true);
            if (this.intValue3 >= this.placeDelay.getValue().intValue() && this.intValue4 >= 2) {
                this.priv_bbcs();
                mc.interactionManager.stopUsingItem(mc.player);
                this.intValue4 = 0;
                this.modeHi = this.priv_tct() ? AutoCart.Mode_hi.PLACE_RAIL : AutoCart.Mode_hi.RESTORE;
            }
        }
    }

    private static float priv_jct(Vec3d var0) {
        double d0 = Math.sqrt(var0.x * var0.x + var0.z * var0.z);
        return (float)(-Math.toDegrees(Math.atan2(var0.y, d0)));
    }

    private int priv_bct(Item var1) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(var1)) {
                return i;
            }
        }

        return -1;
    }

    private void priv_bbcs() {
        if (this.flag2) {
            mc.options.useKey.setPressed(false);
            this.flag2 = false;
        }
    }

    private void priv_ocs() {
        this.priv_mcs(this.intValue7);
        this.priv_aacs(Vec3d.ofCenter(this.blockPos2), Direction.UP, this.blockPos2);
        this.modeHi = this.priv_tct() ? AutoCart.Mode_hi.RESTORE : AutoCart.Mode_hi.USE;
    }

    private void priv_ucs() {
        if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
            this.intValue6 = this.priv_bct(Items.RAIL);
            this.intValue7 = this.priv_bct(Items.MINECART);
            this.intValue8 = this.priv_bct(Items.BOW);
            if (this.intValue6 != -1 && this.intValue7 != -1 && this.intValue8 != -1) {
                this.blockPos = blockhitresult.getBlockPos().toImmutable();
                this.direction = blockhitresult.getSide();
                Vec3d vec3dx = Vec3d.ofCenter(this.blockPos);
                this.vec3d = vec3dx.add(
                    (double)this.direction.getOffsetX() * 0.5, (double)this.direction.getOffsetY() * 0.5, (double)this.direction.getOffsetZ() * 0.5
                );
                this.blockPos2 = this.blockPos.offset(this.direction);
                this.vec3d2 = Vec3d.ofCenter(this.blockPos2).add(0.0, 0.0625, 0.0);
                this.intValue5 = mc.player.getInventory().getSelectedSlot();
                this.arrayDeque.clear();
                this.intValue3 = 0;
                this.intValue2 = 0;
                this.intValue4 = 0;
                this.intValue = 0;
                this.longValue = 0L;
                this.floatValue = mc.player.getYaw();
                this.floatValue2 = mc.player.getPitch();
                this.modeHi = this.priv_tct() ? AutoCart.Mode_hi.USE : AutoCart.Mode_hi.PLACE_RAIL;
            } else {
                this.intValue6 = -1;
                this.intValue7 = -1;
                this.intValue8 = -1;
            }
        }
    }

    private void priv_ycs(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
    }

    private void priv_wcs() {
        if (this.modeHi != AutoCart.Mode_hi.USE && this.modeHi != AutoCart.Mode_hi.HOLD) {
            Vec3d vec3d1 = this.vec3d.subtract(mc.player.getEyePos());
            this.floatValue = priv_cct(vec3d1.x, vec3d1.z);
            this.floatValue2 = priv_jct(vec3d1);
        } else {
            int i = Math.max(this.intValue3 + 1, this.chargeTicks.getValue().intValue());
            float f = Math.min((float)i / 20.0F, 1.0F);
            float f1 = (f * f + f + f) / 3.0F * 3.0F;
            Vec3d vec3dx = mc.player.getEyePos();
            double d0 = this.vec3d2.x - vec3dx.x;
            double d1 = this.vec3d2.y - vec3dx.y;
            double d2 = this.vec3d2.z - vec3dx.z;
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            this.floatValue = priv_cct(d0, d2);
            this.floatValue2 = d3 > 0.001 ? this.priv_lcs(d3, d1, (double)f1) : priv_jct(this.vec3d2.subtract(vec3dx));
        }

        double d4 = (double)MathHelper.wrapDegrees(this.floatValue - mc.player.getYaw());
        double d5 = (double)(this.floatValue2 - mc.player.getPitch());
        if (Math.sqrt(d4 * d4 + d5 * d5) < 1.5) {
            this.intValue4++;
        } else {
            this.intValue4 = 0;
        }
    }

    private boolean priv_tct() {
        return this.mode.is("Order 2");
    }

    private void priv_gcs() {
        this.priv_mcs(this.intValue8);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        if (!mc.player.isUsingItem()) {
            this.priv_act();
        } else {
            this.flag2 = true;
            mc.options.useKey.setPressed(true);
            this.intValue3 = 0;
            this.modeHi = AutoCart.Mode_hi.HOLD;
        }
    }

    private void priv_pcs() {
        this.priv_ncs();
        this.priv_bbcs();
        this.modeHi = AutoCart.Mode_hi.IDLE;
        this.intValue3 = 0;
        this.intValue2 = 0;
        this.intValue = 0;
        this.flag = false;
        if (this.autoDisable.getValue()) {
            this.setEnabled(false);
        }
    }

    private void priv_vcs() {
        this.priv_mcs(this.intValue6);
        if (this.intValue4 >= 2) {
            this.priv_aacs(this.vec3d, this.direction, this.blockPos);
            this.modeHi = AutoCart.Mode_hi.PLACE_CART;
            this.intValue2 = Math.max(0, this.placeDelay.getValue().intValue() - 1);
        }
    }

    private void priv_mcs(int var1) {
        if (var1 < 9) {
            if (mc.player.getInventory().getSelectedSlot() != var1) {
                this.priv_ycs(var1);
            }
        } else {
            int i = mc.player.getInventory().getSelectedSlot();
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var1, i, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            this.arrayDeque.push(var1);
        }
    }

    private static float priv_cct(double var0, double var2) {
        return (float)Math.toDegrees(Math.atan2(-var0, var2));
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.flag) {
                this.flag = false;
                if (this.modeHi == AutoCart.Mode_hi.IDLE && mc.currentScreen == null) {
                    this.priv_ucs();
                }
            }

            if (this.modeHi != AutoCart.Mode_hi.IDLE) {
                this.intValue++;
                if (this.intValue >= 200) {
                    this.priv_act();
                } else {
                    this.priv_wcs();
                    if (this.intValue2 > 0) {
                        this.intValue2--;
                    } else {
                        switch (this.modeHi) {
                            case PLACE_RAIL:
                                this.priv_vcs();
                                break;
                            case PLACE_CART:
                                this.priv_ocs();
                                break;
                            case USE:
                                this.priv_gcs();
                                break;
                            case HOLD:
                                this.priv_fcs();
                                break;
                            case RESTORE:
                                this.priv_pcs();
                        }
                    }
                }
            }
        } else {
            this.priv_act();
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.modeHi != AutoCart.Mode_hi.IDLE && mc.player != null && mc.currentScreen == null) {
            long i = System.nanoTime();
            double d0 = this.longValue == 0L ? 0.0 : (double)(i - this.longValue) / 1.0E9;
            this.longValue = i;
            double d1 = (double)MathHelper.wrapDegrees(this.floatValue - mc.player.getYaw());
            double d2 = (double)(this.floatValue2 - mc.player.getPitch());
            if (!(Math.abs(d1) < 0.05) || !(Math.abs(d2) < 0.05)) {
                double d3 = MathHelper.clamp(this.aimSpeed.getValue().doubleValue() * 0.8 * d0, 0.01, 0.95);
                float f = mc.player.getYaw() + (float)(d3 * d1);
                float f1 = MathHelper.clamp(mc.player.getPitch() + (float)(d3 * d2), -90.0F, 90.0F);
                mc.player.setYaw(f);
                mc.player.setPitch(f1);
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (this.activate.getValue() != -1 && var1.getKey() == this.activate.getValue()) {
            this.flag = true;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_act();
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
