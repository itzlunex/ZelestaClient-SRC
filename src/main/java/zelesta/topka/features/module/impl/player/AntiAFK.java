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
    private static final int INT_VALUE = 6;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 10;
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
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private int intValue5;

    public static AntiAFK get() {
        return Modules.get(AntiAFK.class);
    }

    private boolean priv_kga() {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sneakKey,
            mc.options.attackKey,
            mc.options.useKey
        };

        for (KeyBinding keybinding : akeybinding) {
            if (keybinding.isPressed()) {
                return true;
            }
        }

        return false;
    }

    private void priv_dga() {
        if (mc.player != null) {
            this.floatValue2 = mc.player.getYaw();
            this.floatValue3 = mc.player.getPitch();
            this.intValue5 = mc.player.getInventory().getSelectedSlot();
        }
    }

    private void priv_cga() {
        ArrayList arraylist = new ArrayList();
        boolean flag = mc.player.isOnGround() && !mc.player.hasVehicle() && !mc.player.isTouchingWater() && !mc.player.isClimbing();
        if (this.actions.getValue("Jump") && flag) {
            arraylist.add(AntiAFK.Mode_hk.JUMP);
        }

        if (this.actions.getValue("Sneak") && flag) {
            arraylist.add(AntiAFK.Mode_hk.SNEAK);
        }

        if (this.actions.getValue("Turn")) {
            arraylist.add(AntiAFK.Mode_hk.TURN);
        }

        if (this.actions.getValue("Swing")) {
            arraylist.add(AntiAFK.Mode_hk.SWING);
        }

        if (this.actions.getValue("Walk") && flag) {
            arraylist.add(AntiAFK.Mode_hk.WALK);
        }

        if (!arraylist.isEmpty()) {
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
            this.modeHk = (AntiAFK.Mode_hk)arraylist.get(threadlocalrandom.nextInt(arraylist.size()));
            this.intValue = 0;

            this.intValue2 = switch (this.modeHk) {
                case JUMP, SWING -> 2;
                case SNEAK -> threadlocalrandom.nextInt(5, 21);
                case TURN -> 10;
                case WALK -> 18;
            };
            if (this.modeHk == AntiAFK.Mode_hk.TURN) {
                this.floatValue = (float)(threadlocalrandom.nextDouble(15.0, 60.0) * (threadlocalrandom.nextBoolean() ? 1.0 : -1.0)) / 10.0F;
            }
        }
    }

    private void priv_qga() {
        this.modeHk = null;
        this.intValue = 0;
        this.intValue3 = 0;
        this.intValue4 = 0;
    }

    private void priv_tga() {
        if (this.modeHk != null) {
            this.intValue++;
            if (this.intValue >= this.intValue2) {
                this.modeHk = null;
                this.intValue4 = this.priv_jga();
                return;
            }
        } else {
            if (this.intValue4 > 0) {
                this.intValue4--;
                return;
            }

            this.priv_cga();
            if (this.modeHk == null) {
                return;
            }
        }

        if (this.modeHk == AntiAFK.Mode_hk.TURN) {
            mc.player.setYaw(mc.player.getYaw() + this.floatValue);
        } else if (this.modeHk == AntiAFK.Mode_hk.SWING && this.intValue == 0) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    @Subscribe
    public void onInput(InputEvent var1) {
        if (mc.player != null && this.modeHk != null) {
            if (this.priv_kga()) {
                this.priv_qga();
            } else {
                switch (this.modeHk) {
                    case JUMP:
                        var1.setJumping(this.intValue == 0);
                        break;
                    case SNEAK:
                        var1.setSneaking(true);
                    case TURN:
                    case SWING:
                    default:
                        break;
                    case WALK:
                        var1.setSneaking(true);
                        boolean flag = this.intValue < 6;
                        boolean flag1 = this.intValue >= 8 && this.intValue < 14;
                        var1.setDirectional(flag, flag1, false, false);
                }
            }
        }
    }

    private boolean priv_hga() {
        return !(mc.currentScreen instanceof ChatScreen) && !(mc.currentScreen instanceof HandledScreen)
            ? this.priv_kga()
                || Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - this.floatValue2)) > 0.01F
                || Math.abs(mc.player.getPitch() - this.floatValue3) > 0.01F
                || mc.player.getInventory().getSelectedSlot() != this.intValue5
            : true;
    }

    private int priv_jga() {
        int i = (int)(this.intervalSeconds.getValue() * 20.0F);
        return ThreadLocalRandom.current().nextInt(i / 2, i * 3 / 2 + 1);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_qga();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.priv_hga()) {
                this.priv_qga();
            } else if ((float)(++this.intValue3) >= this.idleSeconds.getValue() * 20.0F) {
                this.priv_tga();
            }

            this.priv_dga();
        } else {
            this.priv_qga();
        }
    }

    @Override
    public void onDisable() {
        this.priv_qga();
    }

    @Override
    public void onEnable() {
        this.priv_qga();
        this.priv_dga();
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
