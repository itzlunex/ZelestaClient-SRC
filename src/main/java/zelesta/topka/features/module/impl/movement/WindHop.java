package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Wind Hop",
    desc = "Wind charge jumps",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class WindHop extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Landing", "Jump boost", "Manual");
    public final NumberSetting minFall = new NumberSetting(this, "Min fall distance", 4.0F, 1.0F, 20.0F, 0.5F).setVisible(() -> this.mode.is("Landing"));
    public final BooleanSetting lookDown = new BooleanSetting(this, "Look down", true).setVisible(() -> this.mode.is("Landing"));
    public final BooleanSetting jumpPrediction = new BooleanSetting(this, "Jump prediction", true).setVisible(() -> this.mode.is("Jump boost"));
    public final BindSetting throwKey = new BindSetting(this, "Throw bind").setVisible(() -> this.mode.is("Manual"));
    public final NumberSetting cooldown = new NumberSetting(this, "Cooldown", 1.0F, 0.2F, 5.0F, 0.1F);
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();
    private boolean flag;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private boolean flag2;

    public static WindHop get() {
        return Modules.get(WindHop.class);
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        if (this.mode.is("Jump boost") && mc.player != null) {
            this.priv_rfz();
            if (this.jumpPrediction.getValue()) {
                this.intValue2 = 1 + (int)(Math.random() * 3.0);
            } else if (this.priv_xfz() != -1) {
                this.priv_sfz(mc.player.getYaw());
                this.flag = true;
            }
        }
    }

    private void priv_sfz(float var1) {
        int i = this.priv_xfz();
        if (i != -1) {
            int j = mc.player.getInventory().getSelectedSlot();
            if (i != j) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
            }

            float f = 78.0F + (float)(Math.random() * 12.0);
            InventoryUtil.sendSequencedPacket(var2x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var2x, var1, f));
            if (i != j) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
            }

            this.cooldownTimer.reset();
        }
    }

    private void priv_zfz() {
        if (this.flag2) {
            this.intValue3++;
            RotationComponent.update(new Rotation(mc.player.getYaw(), 90.0F), 360.0F, 360.0F, 2, 200);
            boolean flagx = mc.player.getPitch() >= 80.0F && this.intValue3 >= 2;
            if (flagx) {
                InventoryUtil.inventorySwapClick(Items.WIND_CHARGE, true);
                this.flag2 = false;
            } else if (this.intValue3 > 10) {
                this.flag2 = false;
                RotationComponent.resetParentTimeout();
            }
        }
    }

    private int priv_xfz() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.WIND_CHARGE)) {
                return i;
            }
        }

        return -1;
    }

    private void priv_rfz() {
        this.flag = false;
        this.intValue = 0;
        this.intValue2 = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.mode.is("Manual")) {
                this.priv_zfz();
            } else if (this.mode.is("Jump boost")) {
                if (mc.player.isOnGround()) {
                    this.priv_rfz();
                } else if (!this.flag && this.cooldownTimer.finished((double)(this.cooldown.getValue() * 1000.0F)) && this.priv_xfz() != -1) {
                    this.intValue++;
                    if (this.intValue2 <= 0 || this.intValue >= this.intValue2) {
                        this.priv_sfz(mc.player.getYaw() + (float)((Math.random() * 2.0 - 1.0) * 4.0));
                        this.flag = true;
                    }
                }
            } else if (!mc.player.isOnGround()
                && !mc.player.isGliding()
                && !mc.player.isClimbing()
                && !mc.player.isSubmergedInWater()
                && !mc.player.hasVehicle()
                && !(mc.player.fallDistance < (double)this.minFall.getValue().floatValue())
                && this.cooldownTimer.finished((double)(this.cooldown.getValue() * 1000.0F))) {
                int i = this.priv_xfz();
                if (i == -1) {
                    if (this.cooldownTimer2.every(5000.0)) {
                        Notifications.send("Wind Hop: no wind charges in hotbar", Notifications.Mode_nr.WARNING, 3000L);
                    }
                } else {
                    boolean flagx = this.lookDown.getValue();
                    if (flagx) {
                        RotationComponent.update(new Rotation(mc.player.getYaw(), 90.0F), 180.0F, 180.0F, 0, 16);
                    }

                    float f = flagx ? 90.0F : mc.player.getPitch();
                    int j = mc.player.getInventory().getSelectedSlot();
                    if (i != j) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                    }

                    InventoryUtil.sendSequencedPacket(var1x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var1x, mc.player.getYaw(), f));
                    if (i != j) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
                    }

                    this.cooldownTimer.reset();
                }
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (this.mode.is("Manual")
            && mc.player != null
            && mc.world != null
            && this.throwKey.get() != -1
            && var1.getKey() == this.throwKey.get()
            && !this.flag2
            && this.cooldownTimer.finished(100.0)) {
            if (InventoryUtil.getItemIndex(Items.WIND_CHARGE) != -1 || this.priv_xfz() != -1) {
                this.flag2 = true;
                this.intValue3 = 0;
                this.cooldownTimer.reset();
            } else if (this.cooldownTimer2.every(5000.0)) {
                Notifications.send("Wind Hop: no wind charges in inventory", Notifications.Mode_nr.WARNING, 3000L);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rfz();
        this.flag2 = false;
        this.intValue3 = 0;
    }
}
