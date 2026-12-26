package zelesta.topka.features.module.impl.movement;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.CloseEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.KeyUtil;

@ModuleInfo(
    name = "Inventory Move",
    desc = "Move inside GUIs",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class InventoryMove extends Module {
    private static final double DOUBLE_VALUE_72 = 0.0656;
    private static final double DOUBLE_VALUE_73 = 2.71875E-7;
    public final ModeSetting mode = new ModeSetting(this, "Type", "Normal", "Legit", "FunTime", "Strict NCP", "Strict NCP 2", "Matrix NCP", "Disable Clicks");
    public final BooleanSetting rotateOnArrows = new BooleanSetting(this, "Rotate on arrows", true);
    public final BooleanSetting sneak = new BooleanSetting(this, "Sneak", false);
    private final List<Packet<?>> list3 = new ArrayList<>();
    private final Set<Packet<?>> set5 = new HashSet<>();
    private final TimerUtil timerUtil4 = new TimerUtil();
    private boolean flag60 = false;
    private long longValue12 = 0L;
    private int intValue50 = 0;
    private boolean flag61 = false;

    private void setMovementKeysPressed(boolean movementKeysPressed) {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sprintKey
        };

        for (KeyBinding keyBinding : keyBindings) {
            keyBinding.setPressed(movementKeysPressed);
        }
    }

    private void restoreKeys(KeyBinding[] keyBindings) {
        for (KeyBinding sprintKey : keyBindings) {
            sprintKey.setPressed(KeyUtil.isDown(sprintKey));
        }
    }

    @Subscribe
    public void onClose(CloseEvent closeEvent) {
        if (this.mode.is("FunTime")) {
            boolean flagx = mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen;
            if (flagx && !this.list3.isEmpty()) {
                closeEvent.cancel();
                this.timerUtil4.reset();
                this.longValue12 = System.currentTimeMillis() + 60L;
                this.flag60 = true;
            }
        }
    }

    public boolean isScreenAllowed(Screen currentScreen) {
        if (currentScreen == null) {
            return false;
        } else if (currentScreen instanceof ChatScreen) {
            return false;
        } else if (currentScreen instanceof AbstractSignEditScreen) {
            return false;
        } else {
            return currentScreen instanceof BookEditScreen ? false : !(currentScreen instanceof ClickGuiScreen) || !ClickGuiScreen.searchActive;
        }
    }

    public boolean isMoving() {
        return mc.player == null
            ? false
            : mc.player.input.getMovementInput().y != 0.0F || mc.player.input.getMovementInput().x != 0.0F;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!(packetEvent.getPacket() instanceof CraftRequestC2SPacket) && packetEvent.getPacket() instanceof ClickSlotC2SPacket clickSlotC2SPacket) {
            if (this.set5.contains(clickSlotC2SPacket)) {
                this.set5.remove(clickSlotC2SPacket);
            } else if (packetEvent.isSend()) {
                if (mc.player != null && (this.isMoving() || mc.options.jumpKey.isPressed()) && !mc.player.isGliding()) {
                    if (this.mode.is("Disable Clicks")) {
                        packetEvent.cancel();
                        return;
                    }

                    if (this.mode.is("Strict NCP") || this.mode.is("Strict NCP 2")) {
                        this.boostDescent(this.mode.is("Strict NCP") ? 0.0656 : 2.71875E-7);
                    }

                    if (this.mode.is("Matrix NCP") && mc.player.networkHandler != null) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                        mc.options.forwardKey.setPressed(false);
                    }
                }

                if (this.mode.is("Legit")) {
                    this.intValue50 = 2;
                }

                if (this.mode.is("FunTime") && (this.isMoving() || mc.options.jumpKey.isPressed())) {
                    boolean flagx = mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen;
                    if (flagx) {
                        this.list3.add(clickSlotC2SPacket);
                        packetEvent.cancel();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag61 = false;
        this.list3.clear();
        this.set5.clear();
        this.flag60 = false;
        this.intValue50 = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null) {
            if (this.flag61 && mc.player.networkHandler != null) {
                this.flag61 = false;
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
            }

            if (this.flag60 && System.currentTimeMillis() >= this.longValue12) {
                this.flag60 = false;
                if (mc.getNetworkHandler() != null) {
                    for (Packet packet : this.list3) {
                        this.set5.add(packet);
                        mc.getNetworkHandler().getConnection().send(packet, null);
                    }
                }

                this.list3.clear();
                if (mc.player != null) {
                    mc.execute(
                        () -> {
                            if (mc.player != null) {
                                KeyBinding[] keyBindings = new KeyBinding[]{
                                    mc.options.forwardKey,
                                    mc.options.backKey,
                                    mc.options.leftKey,
                                    mc.options.rightKey,
                                    mc.options.jumpKey,
                                    mc.options.sprintKey
                                };
                                this.restoreKeys(keyBindings);
                                mc.player.closeHandledScreen();
                            }
                        }
                    );
                }
            }

            if (this.intValue50 > 0) {
                this.intValue50--;
                this.setMovementKeysPressed(false);
            } else if (this.isScreenAllowed(mc.currentScreen)) {
                KeyBinding[] keyBindings = new KeyBinding[]{
                    mc.options.forwardKey,
                    mc.options.backKey,
                    mc.options.leftKey,
                    mc.options.rightKey,
                    mc.options.jumpKey,
                    mc.options.sprintKey
                };
                this.restoreKeys(keyBindings);
                if (this.sneak.getValue()) {
                    mc.options.sneakKey.setPressed(KeyUtil.isDown(mc.options.sneakKey));
                }

                if (this.rotateOnArrows.getValue()) {
                    float f1 = 0.0F;
                    float f = 0.0F;
                    if (InputUtil.isKeyPressed(mc.getWindow(), 264)) {
                        f += 30.0F;
                    }

                    if (InputUtil.isKeyPressed(mc.getWindow(), 265)) {
                        f -= 30.0F;
                    }

                    if (InputUtil.isKeyPressed(mc.getWindow(), 262)) {
                        f1 += 30.0F;
                    }

                    if (InputUtil.isKeyPressed(mc.getWindow(), 263)) {
                        f1 -= 30.0F;
                    }

                    if (f1 != 0.0F || f != 0.0F) {
                        mc.player.changeLookDirection((double)f1, (double)f);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag61 = false;
        this.setMovementKeysPressed(false);
        this.list3.clear();
        this.set5.clear();
        this.flag60 = false;
    }

    private void boostDescent(double var1) {
        if (mc.player.isOnGround() && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, var1, 0.0))) {
            if (mc.player.isSprinting()) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                this.flag61 = true;
            }

            mc.player
                .networkHandler
                .sendPacket(
                    new PositionAndOnGround(
                        mc.player.getX(), mc.player.getY() + var1, mc.player.getZ(), false, mc.player.horizontalCollision
                    )
                );
        }
    }
}
