package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.client.util.InputUtil.Key;
import org.lwjgl.glfw.GLFW;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.SimpleTimer;

@ModuleInfo(
    name = "Auto Tool",
    desc = "Picks best mining tool",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoTool extends Module {
    private static final long LONG_VALUE = 60L;
    private AutoTool.Mode_hl modeHl = AutoTool.Mode_hl.IDLE;
    private final SimpleTimer simpleTimer = new SimpleTimer();
    private int intValue = -1;
    private int intValue2 = -1;

    private void priv_mgh() {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.modeHl == AutoTool.Mode_hl.MINING || this.modeHl == AutoTool.Mode_hl.PREPARE_RESTORE) {
                if (this.intValue >= 9) {
                    this.priv_vgh();
                    this.priv_ogh();
                } else {
                    this.priv_ggh();
                }
            }

            this.priv_ngh(true);
        }

        this.modeHl = AutoTool.Mode_hl.IDLE;
        this.intValue = -1;
        this.intValue2 = -1;
    }

    private void priv_xgh() {
        BlockState blockstate = this.priv_fgh();
        if (blockstate != null && mc.options.attackKey.isPressed()) {
            int i = this.priv_pgh(blockstate);
            int j = mc.player.getInventory().getSelectedSlot();
            if (i != -1 && i != j) {
                this.intValue = i;
                this.intValue2 = j;
                if (i < 9) {
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.syncSelectedSlot();
                    this.modeHl = AutoTool.Mode_hl.MINING;
                } else {
                    this.simpleTimer.reset();
                    this.modeHl = AutoTool.Mode_hl.PREPARE_SWAP;
                }
            }
        }
    }

    private void priv_ggh() {
        if (this.intValue2 >= 0 && this.intValue2 <= 8) {
            mc.player.getInventory().setSelectedSlot(this.intValue2);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    private BlockState priv_fgh() {
        if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
            return mc.world.getBlockState(blockhitresult.getBlockPos());
        }

        return null;
    }

    private void priv_ngh(boolean var1) {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keybinding : akeybinding) {
            boolean flag = false;
            if (var1) {
                Key key = InputUtil.fromTranslationKey(keybinding.getBoundKeyTranslationKey());
                if (key.getCategory() == InputUtil.Type.MOUSE) {
                    flag = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), key.getCode()) == 1;
                } else if (key.getCode() > 0) {
                    flag = InputUtil.isKeyPressed(mc.getWindow(), key.getCode());
                }
            }

            keybinding.setPressed(flag);
        }
    }

    private void priv_egh() {
        if (mc.options.attackKey.isPressed() && this.priv_fgh() != null) {
            this.priv_ngh(false);
            if (this.simpleTimer.hasTimePassed(60L)) {
                this.priv_ngh(true);
                this.priv_vgh();
                this.modeHl = AutoTool.Mode_hl.MINING;
            }
        } else {
            this.priv_lgh();
        }
    }

    private void priv_vgh() {
        if (this.intValue >= 9 && this.intValue2 >= 0 && this.intValue2 <= 8) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue, this.intValue2, SlotActionType.SWAP, mc.player);
        }
    }

    private void priv_igh() {
        BlockState blockstate = this.priv_fgh();
        if (mc.options.attackKey.isPressed() && blockstate != null) {
            if (this.intValue < 9) {
                int i = this.priv_pgh(blockstate);
                if (i != -1 && i < 9 && i != mc.player.getInventory().getSelectedSlot()) {
                    this.intValue = i;
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.syncSelectedSlot();
                }
            }
        } else if (this.intValue < 9) {
            this.priv_ggh();
            this.priv_lgh();
        } else {
            this.simpleTimer.reset();
            this.modeHl = AutoTool.Mode_hl.PREPARE_RESTORE;
        }
    }

    private int priv_pgh(BlockState var1) {
        int i = mc.player.getInventory().getSelectedSlot();
        int j = this.priv_wgh(mc.player.getInventory().getStack(i)) ? i : -1;
        float f = j == -1 ? 1.0F : mc.player.getInventory().getStack(j).getMiningSpeedMultiplier(var1);
        boolean flag = j != -1 && (!var1.isToolRequired() || mc.player.getInventory().getStack(j).isSuitableFor(var1));

        for (int k = 0; k < 36; k++) {
            ItemStack itemstack = mc.player.getInventory().getStack(k);
            if (this.priv_wgh(itemstack)) {
                float f1 = itemstack.getMiningSpeedMultiplier(var1);
                boolean flag1 = !var1.isToolRequired() || itemstack.isSuitableFor(var1);
                if (flag1 && !flag || flag1 == flag && f1 > f) {
                    j = k;
                    f = f1;
                    flag = flag1;
                }
            }
        }

        return j;
    }

    private void priv_ugh() {
        this.priv_ngh(false);
        if (this.simpleTimer.hasTimePassed(60L)) {
            this.priv_vgh();
            this.priv_ogh();
            this.priv_lgh();
        }
    }

    private void priv_lgh() {
        this.priv_ngh(true);
        this.modeHl = AutoTool.Mode_hl.IDLE;
        this.intValue = -1;
        this.intValue2 = -1;
    }

    private void priv_ogh() {
        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
        mc.player.closeHandledScreen();
    }

    private boolean priv_wgh(ItemStack var1) {
        return !var1.isEmpty() && (!var1.isDamageable() || var1.getMaxDamage() - var1.getDamage() > 1);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.modeHl = AutoTool.Mode_hl.IDLE;
            this.intValue = -1;
            this.intValue2 = -1;
        } else if (mc.currentScreen == null) {
            switch (this.modeHl) {
                case IDLE:
                    this.priv_xgh();
                    break;
                case PREPARE_SWAP:
                    this.priv_egh();
                    break;
                case MINING:
                    this.priv_igh();
                    break;
                case PREPARE_RESTORE:
                    this.priv_ugh();
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_mgh();
        super.onDisable();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_hl {
        IDLE,
        PREPARE_SWAP,
        MINING,
        PREPARE_RESTORE;
    }
}
