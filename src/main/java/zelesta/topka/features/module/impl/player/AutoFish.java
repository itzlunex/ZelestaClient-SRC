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
    private static final long LONG_VALUE = 350L;
    private static final long LONG_VALUE_2 = 500L;
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();
    private boolean flag;
    private int intValue = -1;
    private Hand hand = Hand.MAIN_HAND;

    public static AutoFish get() {
        return Modules.get(AutoFish.class);
    }

    private void priv_tgg() {
        if (mc.player != null && this.intValue >= 0 && mc.player.getInventory().getSelectedSlot() != this.intValue) {
            this.priv_bgg(this.intValue);
        }
    }

    private int priv_bbgf() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.FISHING_ROD) {
                return i;
            }
        }

        return -1;
    }

    private void priv_bgg(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
    }

    private boolean priv_ygf() {
        return mc.player.getMainHandStack().getItem() == Items.FISHING_ROD || mc.player.getOffHandStack().getItem() == Items.FISHING_ROD;
    }

    private void priv_agg() {
        mc.interactionManager.interactItem(mc.player, this.hand);
        mc.player.swingHand(this.hand);
        this.cooldownTimer.reset();
        this.cooldownTimer2.reset();
    }

    private void priv_cgg() {
        this.cooldownTimer.reset();
        this.cooldownTimer2.reset();
        this.flag = false;
        this.intValue = -1;
        this.hand = Hand.MAIN_HAND;
    }

    private boolean priv_aagf() {
        if (mc.player.getMainHandStack().getItem() == Items.FISHING_ROD) {
            this.hand = Hand.MAIN_HAND;
            return true;
        } else if (mc.player.getOffHandStack().getItem() == Items.FISHING_ROD) {
            this.hand = Hand.OFF_HAND;
            return true;
        } else {
            int i = this.priv_bbgf();
            if (i == -1) {
                return false;
            } else {
                if (mc.player.getInventory().getSelectedSlot() != i) {
                    this.intValue = mc.player.getInventory().getSelectedSlot();
                    this.priv_bgg(i);
                }

                this.hand = Hand.MAIN_HAND;
                return true;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof PlaySoundS2CPacket playsounds2cpacket) {
            if (!((SoundEvent)playsounds2cpacket.getSound().value()).id().equals(SoundEvents.ENTITY_FISHING_BOBBER_SPLASH.id())) {
                return;
            }

            Vec3d vec3d = new Vec3d(playsounds2cpacket.getX(), playsounds2cpacket.getY(), playsounds2cpacket.getZ());
            mc.execute(
                () -> {
                    if (this.isEnabled()
                        && mc.player != null
                        && mc.player.fishHook != null
                        && vec3d.distanceTo(mc.player.fishHook.getEntityPos()) <= 1.2) {
                        this.flag = true;
                        this.cooldownTimer2.reset();
                    }
                }
            );
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_cgg();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player == null || mc.world == null) {
            this.priv_cgg();
        } else if (!this.priv_ygf() && !this.priv_aagf()) {
            this.priv_cgg();
        } else {
            FishingBobberEntity fishingbobberentity = mc.player.fishHook;
            if (this.flag) {
                if (this.cooldownTimer2.finished(500.0)) {
                    this.priv_agg();
                    this.flag = false;
                    this.cooldownTimer.reset();
                }
            } else if (fishingbobberentity == null && this.cooldownTimer.finished(350.0)) {
                this.priv_agg();
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_tgg();
        this.priv_cgg();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_cgg();
    }
}
