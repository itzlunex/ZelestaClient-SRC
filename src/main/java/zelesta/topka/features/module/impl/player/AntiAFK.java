package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.InputEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Anti AFK",
    category = Category.PLAYER,
    desc = "Acts like a player while you are idle"
)
@Environment(EnvType.CLIENT)
public class AntiAFK extends Module {
    private static final int INT_VALUE_67 = 6;
    private static final int INT_VALUE_68 = 2;
    private static final int INT_VALUE_69 = 10;
    private final MultiModeSetting actions = new MultiModeSetting(
        this,
        "Actions",
        new BooleanSetting("Jump", true),
        new BooleanSetting("Sneak", true),
        new BooleanSetting("Turn", true),
        new BooleanSetting("Swing", true),
        new BooleanSetting("Walk", false)
    );
    private final NumberSetting idleSeconds = new NumberSetting(this, "Idle seconds", 30.0F, 5.0F, 300.0F, 5.0F);
    private final NumberSetting intervalSeconds = new NumberSetting(this, "Interval seconds", 10.0F, 2.0F, 60.0F, 1.0F);
    private AntiAFK.Mode_hk modeHk;
    private int intValue77;
    private int intValue78;
    private int intValue79;
    private int intValue80;
    private float floatValue10;
    private float yaw9;
    private float pitch6;
    private int selectedSlot14;

    public static AntiAFK get() {
        return Modules.get(AntiAFK.class);
    }

    private boolean isMovementKeyPressed() {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sneakKey,
            mc.options.attackKey,
            mc.options.useKey
        };

        for (KeyBinding keyBinding : keyBindings) {
            if (keyBinding.isPressed()) {
                return true;
            }
        }

        return false;
    }

    private void rememberState() {
        if (mc.player != null) {
            this.yaw9 = mc.player.getYaw();
            this.pitch6 = mc.player.getPitch();
            this.selectedSlot14 = mc.player.getInventory().getSelectedSlot();
        }
    }

    private void startRandomAction() {
        ArrayList list = new ArrayList();
        boolean flag = mc.player.isOnGround() && !mc.player.hasVehicle() && !mc.player.isTouchingWater() && !mc.player.isClimbing();
        if (this.actions.getValue("Jump") && flag) {
            list.add(AntiAFK.Mode_hk.JUMP);
        }

        if (this.actions.getValue("Sneak") && flag) {
            list.add(AntiAFK.Mode_hk.SNEAK);
        }

        if (this.actions.getValue("Turn")) {
            list.add(AntiAFK.Mode_hk.TURN);
        }

        if (this.actions.getValue("Swing")) {
            list.add(AntiAFK.Mode_hk.SWING);
        }

        if (this.actions.getValue("Walk") && flag) {
            list.add(AntiAFK.Mode_hk.WALK);
        }

        if (!list.isEmpty()) {
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            this.modeHk = (AntiAFK.Mode_hk)list.get(threadLocalRandom.nextInt(list.size()));
            this.intValue77 = 0;

            this.intValue78 = switch (this.modeHk) {
                case JUMP, SWING -> 2;
                case SNEAK -> threadLocalRandom.nextInt(5, 21);
                case TURN -> 10;
                case WALK -> 18;
            };
            if (this.modeHk == AntiAFK.Mode_hk.TURN) {
                this.floatValue10 = (float)(threadLocalRandom.nextDouble(15.0, 60.0) * (threadLocalRandom.nextBoolean() ? 1.0 : -1.0)) / 10.0F;
            }
        }
    }

    private void resetState() {
        this.modeHk = null;
        this.intValue77 = 0;
        this.intValue79 = 0;
        this.intValue80 = 0;
    }

    private void tickAction() {
        if (this.modeHk != null) {
            this.intValue77++;
            if (this.intValue77 >= this.intValue78) {
                this.modeHk = null;
                this.intValue80 = this.nextInterval();
                return;
            }
        } else {
            if (this.intValue80 > 0) {
                this.intValue80--;
                return;
            }

            this.startRandomAction();
            if (this.modeHk == null) {
                return;
            }
        }

        if (this.modeHk == AntiAFK.Mode_hk.TURN) {
            mc.player.setYaw(mc.player.getYaw() + this.floatValue10);
        } else if (this.modeHk == AntiAFK.Mode_hk.SWING && this.intValue77 == 0) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    @Subscribe
    public void onInput(InputEvent inputEvent) {
        if (mc.player != null && this.modeHk != null) {
            if (this.isMovementKeyPressed()) {
                this.resetState();
            } else {
                switch (this.modeHk) {
                    case JUMP:
                        inputEvent.setJumping(this.intValue77 == 0);
                        break;
                    case SNEAK:
                        inputEvent.setSneaking(true);
                    case TURN:
                    case SWING:
                    default:
                        break;
                    case WALK:
                        inputEvent.setSneaking(true);
                        boolean flag = this.intValue77 < 6;
                        boolean flag1 = this.intValue77 >= 8 && this.intValue77 < 14;
                        inputEvent.setDirectional(flag, flag1, false, false);
                }
            }
        }
    }

    private boolean hasPlayerActed() {
        return !(mc.currentScreen instanceof ChatScreen) && !(mc.currentScreen instanceof HandledScreen)
            ? this.isMovementKeyPressed()
                || Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - this.yaw9)) > 0.01F
                || Math.abs(mc.player.getPitch() - this.pitch6) > 0.01F
                || mc.player.getInventory().getSelectedSlot() != this.selectedSlot14
            : true;
    }

    private int nextInterval() {
        int i = (int)(this.intervalSeconds.getValue() * 20.0F);
        return ThreadLocalRandom.current().nextInt(i / 2, i * 3 / 2 + 1);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.hasPlayerActed()) {
                this.resetState();
            } else if ((float)(++this.intValue79) >= this.idleSeconds.getValue() * 20.0F) {
                this.tickAction();
            }

            this.rememberState();
        } else {
            this.resetState();
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    @Override
    public void onEnable() {
        this.resetState();
        this.rememberState();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_hk {
        JUMP,
        SNEAK,
        TURN,
        SWING,
        WALK;
    }
}
