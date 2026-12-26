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
    private static final long LONG_VALUE_30 = 60L;
    private AutoTool.Mode_hl idle2 = AutoTool.Mode_hl.IDLE;
    private final SimpleTimer simpleTimer2 = new SimpleTimer();
    private int bestTool = -1;
    private int selectedSlot16 = -1;

    private void restorePreviousSlot() {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.idle2 == AutoTool.Mode_hl.MINING || this.idle2 == AutoTool.Mode_hl.PREPARE_RESTORE) {
                if (this.bestTool >= 9) {
                    this.swapBack();
                    this.closeInventory();
                } else {
                    this.returnToPreviousSlot();
                }
            }

            this.setMovementKeysPressed(true);
        }

        this.idle2 = AutoTool.Mode_hl.IDLE;
        this.bestTool = -1;
        this.selectedSlot16 = -1;
    }

    private void tickIdle() {
        BlockState targetedBlock = this.targetedBlock();
        if (targetedBlock != null && mc.options.attackKey.isPressed()) {
            int bestTool = this.findBestTool(targetedBlock);
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            if (bestTool != -1 && bestTool != selectedSlot) {
                this.bestTool = bestTool;
                this.selectedSlot16 = selectedSlot;
                if (bestTool < 9) {
                    mc.player.getInventory().setSelectedSlot(bestTool);
                    mc.interactionManager.syncSelectedSlot();
                    this.idle2 = AutoTool.Mode_hl.MINING;
                } else {
                    this.simpleTimer2.reset();
                    this.idle2 = AutoTool.Mode_hl.PREPARE_SWAP;
                }
            }
        }
    }

    private void returnToPreviousSlot() {
        if (this.selectedSlot16 >= 0 && this.selectedSlot16 <= 8) {
            mc.player.getInventory().setSelectedSlot(this.selectedSlot16);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    private BlockState targetedBlock() {
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
            return mc.world.getBlockState(hit.getBlockPos());
        }

        return null;
    }

    private void setMovementKeysPressed(boolean movementKeysPressed) {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keyBinding : keyBindings) {
            boolean isKeyPressed = false;
            if (movementKeysPressed) {
                Key key = InputUtil.fromTranslationKey(keyBinding.getBoundKeyTranslationKey());
                if (key.getCategory() == InputUtil.Type.MOUSE) {
                    isKeyPressed = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), key.getCode()) == 1;
                } else if (key.getCode() > 0) {
                    isKeyPressed = InputUtil.isKeyPressed(mc.getWindow(), key.getCode());
                }
            }

            keyBinding.setPressed(isKeyPressed);
        }
    }

    private void prepareSwap() {
        if (mc.options.attackKey.isPressed() && this.targetedBlock() != null) {
            this.setMovementKeysPressed(false);
            if (this.simpleTimer2.hasTimePassed(60L)) {
                this.setMovementKeysPressed(true);
                this.swapBack();
                this.idle2 = AutoTool.Mode_hl.MINING;
            }
        } else {
            this.resetState();
        }
    }

    private void swapBack() {
        if (this.bestTool >= 9 && this.selectedSlot16 >= 0 && this.selectedSlot16 <= 8) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.bestTool, this.selectedSlot16, SlotActionType.SWAP, mc.player);
        }
    }

    private void tickMining() {
        BlockState targetedBlock = this.targetedBlock();
        if (mc.options.attackKey.isPressed() && targetedBlock != null) {
            if (this.bestTool < 9) {
                int bestTool = this.findBestTool(targetedBlock);
                if (bestTool != -1 && bestTool < 9 && bestTool != mc.player.getInventory().getSelectedSlot()) {
                    this.bestTool = bestTool;
                    mc.player.getInventory().setSelectedSlot(bestTool);
                    mc.interactionManager.syncSelectedSlot();
                }
            }
        } else if (this.bestTool < 9) {
            this.returnToPreviousSlot();
            this.resetState();
        } else {
            this.simpleTimer2.reset();
            this.idle2 = AutoTool.Mode_hl.PREPARE_RESTORE;
        }
    }

    private int findBestTool(BlockState targetedBlock) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        int selectedSlot2 = this.isUsableTool(mc.player.getInventory().getStack(selectedSlot)) ? selectedSlot : -1;
        float miningSpeedMultiplier = selectedSlot2 == -1 ? 1.0F : mc.player.getInventory().getStack(selectedSlot2).getMiningSpeedMultiplier(targetedBlock);
        boolean flag = selectedSlot2 != -1 && (!targetedBlock.isToolRequired() || mc.player.getInventory().getStack(selectedSlot2).isSuitableFor(targetedBlock));

        for (int selectedSlot3 = 0; selectedSlot3 < 36; selectedSlot3++) {
            ItemStack stack = mc.player.getInventory().getStack(selectedSlot3);
            if (this.isUsableTool(stack)) {
                float miningSpeedMultiplier2 = stack.getMiningSpeedMultiplier(targetedBlock);
                boolean flag1 = !targetedBlock.isToolRequired() || stack.isSuitableFor(targetedBlock);
                if (flag1 && !flag || flag1 == flag && miningSpeedMultiplier2 > miningSpeedMultiplier) {
                    selectedSlot2 = selectedSlot3;
                    miningSpeedMultiplier = miningSpeedMultiplier2;
                    flag = flag1;
                }
            }
        }

        return selectedSlot2;
    }

    private void prepareRestore() {
        this.setMovementKeysPressed(false);
        if (this.simpleTimer2.hasTimePassed(60L)) {
            this.swapBack();
            this.closeInventory();
            this.resetState();
        }
    }

    private void resetState() {
        this.setMovementKeysPressed(true);
        this.idle2 = AutoTool.Mode_hl.IDLE;
        this.bestTool = -1;
        this.selectedSlot16 = -1;
    }

    private void closeInventory() {
        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
        mc.player.closeHandledScreen();
    }

    private boolean isUsableTool(ItemStack stack) {
        return !stack.isEmpty() && (!stack.isDamageable() || stack.getMaxDamage() - stack.getDamage() > 1);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.idle2 = AutoTool.Mode_hl.IDLE;
            this.bestTool = -1;
            this.selectedSlot16 = -1;
        } else if (mc.currentScreen == null) {
            switch (this.idle2) {
                case IDLE:
                    this.tickIdle();
                    break;
                case PREPARE_SWAP:
                    this.prepareSwap();
                    break;
                case MINING:
                    this.tickMining();
                    break;
                case PREPARE_RESTORE:
                    this.prepareRestore();
            }
        }
    }

    @Override
    public void onDisable() {
        this.restorePreviousSlot();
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
