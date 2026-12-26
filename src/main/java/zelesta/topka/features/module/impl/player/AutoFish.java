package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "AutoFish",
    desc = "Auto fishing helper",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoFish extends Module {
    private static final long LONG_VALUE_26 = 350L;
    private static final long LONG_VALUE_27 = 500L;
    private final CooldownTimer cooldownTimer22 = new CooldownTimer();
    private final CooldownTimer cooldownTimer23 = new CooldownTimer();
    private boolean flag104;
    private int selectedSlot15 = -1;
    private Hand mainHand = Hand.MAIN_HAND;

    public static AutoFish get() {
        return Modules.get(AutoFish.class);
    }

    private void restoreSlot() {
        if (mc.player != null && this.selectedSlot15 >= 0 && mc.player.getInventory().getSelectedSlot() != this.selectedSlot15) {
            this.selectSlot(this.selectedSlot15);
        }
    }

    private int findRodSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.FISHING_ROD) {
                return i;
            }
        }

        return -1;
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
    }

    private boolean isHoldingRod() {
        return mc.player.getMainHandStack().getItem() == Items.FISHING_ROD || mc.player.getOffHandStack().getItem() == Items.FISHING_ROD;
    }

    private void useRod() {
        mc.interactionManager.interactItem(mc.player, this.mainHand);
        mc.player.swingHand(this.mainHand);
        this.cooldownTimer22.reset();
        this.cooldownTimer23.reset();
    }

    private void resetState() {
        this.cooldownTimer22.reset();
        this.cooldownTimer23.reset();
        this.flag104 = false;
        this.selectedSlot15 = -1;
        this.mainHand = Hand.MAIN_HAND;
    }

    private boolean ensureRodSelected() {
        if (mc.player.getMainHandStack().getItem() == Items.FISHING_ROD) {
            this.mainHand = Hand.MAIN_HAND;
            return true;
        } else if (mc.player.getOffHandStack().getItem() == Items.FISHING_ROD) {
            this.mainHand = Hand.OFF_HAND;
            return true;
        } else {
            int rodSlot = this.findRodSlot();
            if (rodSlot == -1) {
                return false;
            } else {
                if (mc.player.getInventory().getSelectedSlot() != rodSlot) {
                    this.selectedSlot15 = mc.player.getInventory().getSelectedSlot();
                    this.selectSlot(rodSlot);
                }

                this.mainHand = Hand.MAIN_HAND;
                return true;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket) {
            if (!((SoundEvent)playSoundS2CPacket.getSound().value()).id().equals(SoundEvents.ENTITY_FISHING_BOBBER_SPLASH.id())) {
                return;
            }

            Vec3d vec = new Vec3d(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ());
            mc.execute(
                () -> {
                    if (this.isEnabled()
                        && mc.player != null
                        && mc.player.fishHook != null
                        && vec.distanceTo(mc.player.fishHook.getEntityPos()) <= 1.2) {
                        this.flag104 = true;
                        this.cooldownTimer23.reset();
                    }
                }
            );
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player == null || mc.world == null) {
            this.resetState();
        } else if (!this.isHoldingRod() && !this.ensureRodSelected()) {
            this.resetState();
        } else {
            FishingBobberEntity fishHook = mc.player.fishHook;
            if (this.flag104) {
                if (this.cooldownTimer23.finished(500.0)) {
                    this.useRod();
                    this.flag104 = false;
                    this.cooldownTimer22.reset();
                }
            } else if (fishHook == null && this.cooldownTimer22.finished(350.0)) {
                this.useRod();
            }
        }
    }

    @Override
    public void onDisable() {
        this.restoreSlot();
        this.resetState();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }
}
