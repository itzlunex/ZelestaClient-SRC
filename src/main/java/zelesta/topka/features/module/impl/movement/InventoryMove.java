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
    private static final double DOUBLE_VALUE = 0.0656;
    private static final double DOUBLE_VALUE_2 = 2.71875E-7;
    public final ModeSetting mode = new ModeSetting(this, "Type", "Normal", "Legit", "FunTime", "Strict NCP", "Strict NCP 2", "Matrix NCP", "Disable Clicks");
    public final BooleanSetting rotateOnArrows = new BooleanSetting(this, "Rotate on arrows", true);
    public final BooleanSetting sneak = new BooleanSetting(this, "Sneak", false);
    private final List<Packet<?>> list = new ArrayList<>();
    private final Set<Packet<?>> set = new HashSet<>();
    private final TimerUtil timerUtil = new TimerUtil();
    private boolean flag = false;
    private long longValue = 0L;
    private int intValue = 0;
    private boolean flag2 = false;

    private void priv_hgr(boolean var1) {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sprintKey
        };

        for (KeyBinding keybinding : akeybinding) {
            keybinding.setPressed(var1);
        }
    }

    private void priv_jgr(KeyBinding[] var1) {
        for (KeyBinding keybinding : var1) {
            keybinding.setPressed(KeyUtil.isDown(keybinding));
        }
    }

    @Subscribe
    public void onClose(CloseEvent var1) {
        if (this.mode.is("FunTime")) {
            boolean flagx = mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen;
            if (flagx && !this.list.isEmpty()) {
                var1.cancel();
                this.timerUtil.reset();
                this.longValue = System.currentTimeMillis() + 60L;
                this.flag = true;
            }
        }
    }

    public boolean isScreenAllowed(Screen var1) {
        if (var1 == null) {
            return false;
        } else if (var1 instanceof ChatScreen) {
            return false;
        } else if (var1 instanceof AbstractSignEditScreen) {
            return false;
        } else {
            return var1 instanceof BookEditScreen ? false : !(var1 instanceof ClickGuiScreen) || !ClickGuiScreen.searchActive;
        }
    }

    public boolean isMoving() {
        return mc.player == null
            ? false
            : mc.player.input.getMovementInput().y != 0.0F || mc.player.input.getMovementInput().x != 0.0F;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!(var1.getPacket() instanceof CraftRequestC2SPacket) && var1.getPacket() instanceof ClickSlotC2SPacket clickslotc2spacket) {
            if (this.set.contains(clickslotc2spacket)) {
                this.set.remove(clickslotc2spacket);
            } else if (var1.isSend()) {
                if (mc.player != null && (this.isMoving() || mc.options.jumpKey.isPressed()) && !mc.player.isGliding()) {
                    if (this.mode.is("Disable Clicks")) {
                        var1.cancel();
                        return;
                    }

                    if (this.mode.is("Strict NCP") || this.mode.is("Strict NCP 2")) {
                        this.priv_cgr(this.mode.is("Strict NCP") ? 0.0656 : 2.71875E-7);
                    }

                    if (this.mode.is("Matrix NCP") && mc.player.networkHandler != null) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                        mc.options.forwardKey.setPressed(false);
                    }
                }

                if (this.mode.is("Legit")) {
                    this.intValue = 2;
                }

                if (this.mode.is("FunTime") && (this.isMoving() || mc.options.jumpKey.isPressed())) {
                    boolean flagx = mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen;
                    if (flagx) {
                        this.list.add(clickslotc2spacket);
                        var1.cancel();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag2 = false;
        this.list.clear();
        this.set.clear();
        this.flag = false;
        this.intValue = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null) {
            if (this.flag2 && mc.player.networkHandler != null) {
                this.flag2 = false;
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
            }

            if (this.flag && System.currentTimeMillis() >= this.longValue) {
                this.flag = false;
                if (mc.getNetworkHandler() != null) {
                    for (Packet packet : this.list) {
                        this.set.add(packet);
                        mc.getNetworkHandler().getConnection().send(packet, null);
                    }
                }

                this.list.clear();
                if (mc.player != null) {
                    mc.execute(
                        () -> {
                            if (mc.player != null) {
                                KeyBinding[] akeybindingx = new KeyBinding[]{
                                    mc.options.forwardKey,
                                    mc.options.backKey,
                                    mc.options.leftKey,
                                    mc.options.rightKey,
                                    mc.options.jumpKey,
                                    mc.options.sprintKey
                                };
                                this.priv_jgr(akeybindingx);
                                mc.player.closeHandledScreen();
                            }
                        }
                    );
                }
            }

            if (this.intValue > 0) {
                this.intValue--;
                this.priv_hgr(false);
            } else if (this.isScreenAllowed(mc.currentScreen)) {
                KeyBinding[] akeybinding = new KeyBinding[]{
                    mc.options.forwardKey,
                    mc.options.backKey,
                    mc.options.leftKey,
                    mc.options.rightKey,
                    mc.options.jumpKey,
                    mc.options.sprintKey
                };
                this.priv_jgr(akeybinding);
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
        this.flag2 = false;
        this.priv_hgr(false);
        this.list.clear();
        this.set.clear();
        this.flag = false;
    }

    private void priv_cgr(double var1) {
        if (mc.player.isOnGround() && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, var1, 0.0))) {
            if (mc.player.isSprinting()) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                this.flag2 = true;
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
