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
    private final CooldownTimer cooldownTimer19 = new CooldownTimer();
    private final CooldownTimer cooldownTimer20 = new CooldownTimer();
    private boolean flag92;
    private int intValue74;
    private int intValue75;
    private int intValue76;
    private boolean flag93;

    public static WindHop get() {
        return Modules.get(WindHop.class);
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        if (this.mode.is("Jump boost") && mc.player != null) {
            this.resetState();
            if (this.jumpPrediction.getValue()) {
                this.intValue75 = 1 + (int)(Math.random() * 3.0);
            } else if (this.findWindChargeSlot() != -1) {
                this.useWindCharge(mc.player.getYaw());
                this.flag92 = true;
            }
        }
    }

    private void useWindCharge(float yaw) {
        int windChargeSlot = this.findWindChargeSlot();
        if (windChargeSlot != -1) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            if (windChargeSlot != selectedSlot) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(windChargeSlot));
            }

            float f = 78.0F + (float)(Math.random() * 12.0);
            InventoryUtil.sendSequencedPacket(var2x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var2x, yaw, f));
            if (windChargeSlot != selectedSlot) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
            }

            this.cooldownTimer19.reset();
        }
    }

    private void tickRotation() {
        if (this.flag93) {
            this.intValue76++;
            RotationComponent.update(new Rotation(mc.player.getYaw(), 90.0F), 360.0F, 360.0F, 2, 200);
            boolean flagx = mc.player.getPitch() >= 80.0F && this.intValue76 >= 2;
            if (flagx) {
                InventoryUtil.inventorySwapClick(Items.WIND_CHARGE, true);
                this.flag93 = false;
            } else if (this.intValue76 > 10) {
                this.flag93 = false;
                RotationComponent.resetParentTimeout();
            }
        }
    }

    private int findWindChargeSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.WIND_CHARGE)) {
                return i;
            }
        }

        return -1;
    }

    private void resetState() {
        this.flag92 = false;
        this.intValue74 = 0;
        this.intValue75 = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.mode.is("Manual")) {
                this.tickRotation();
            } else if (this.mode.is("Jump boost")) {
                if (mc.player.isOnGround()) {
                    this.resetState();
                } else if (!this.flag92 && this.cooldownTimer19.finished((double)(this.cooldown.getValue() * 1000.0F)) && this.findWindChargeSlot() != -1) {
                    this.intValue74++;
                    if (this.intValue75 <= 0 || this.intValue74 >= this.intValue75) {
                        this.useWindCharge(mc.player.getYaw() + (float)((Math.random() * 2.0 - 1.0) * 4.0));
                        this.flag92 = true;
                    }
                }
            } else if (!mc.player.isOnGround()
                && !mc.player.isGliding()
                && !mc.player.isClimbing()
                && !mc.player.isSubmergedInWater()
                && !mc.player.hasVehicle()
                && !(mc.player.fallDistance < (double)this.minFall.getValue().floatValue())
                && this.cooldownTimer19.finished((double)(this.cooldown.getValue() * 1000.0F))) {
                int windChargeSlot = this.findWindChargeSlot();
                if (windChargeSlot == -1) {
                    if (this.cooldownTimer20.every(5000.0)) {
                        Notifications.send("Wind Hop: no wind charges in hotbar", Notifications.Mode_nr.WARNING, 3000L);
                    }
                } else {
                    boolean lookDown = this.lookDown.getValue();
                    if (lookDown) {
                        RotationComponent.update(new Rotation(mc.player.getYaw(), 90.0F), 180.0F, 180.0F, 0, 16);
                    }

                    float pitch = lookDown ? 90.0F : mc.player.getPitch();
                    int selectedSlot = mc.player.getInventory().getSelectedSlot();
                    if (windChargeSlot != selectedSlot) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(windChargeSlot));
                    }

                    InventoryUtil.sendSequencedPacket(var1x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var1x, mc.player.getYaw(), pitch));
                    if (windChargeSlot != selectedSlot) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                    }

                    this.cooldownTimer19.reset();
                }
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (this.mode.is("Manual")
            && mc.player != null
            && mc.world != null
            && this.throwKey.get() != -1
            && keyEvent.getKey() == this.throwKey.get()
            && !this.flag93
            && this.cooldownTimer19.finished(100.0)) {
            if (InventoryUtil.getItemIndex(Items.WIND_CHARGE) != -1 || this.findWindChargeSlot() != -1) {
                this.flag93 = true;
                this.intValue76 = 0;
                this.cooldownTimer19.reset();
            } else if (this.cooldownTimer20.every(5000.0)) {
                Notifications.send("Wind Hop: no wind charges in inventory", Notifications.Mode_nr.WARNING, 3000L);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
        this.flag93 = false;
        this.intValue76 = 0;
    }
}
