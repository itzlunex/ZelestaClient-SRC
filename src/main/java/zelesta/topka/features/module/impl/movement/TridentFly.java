package zelesta.topka.features.module.impl.movement;

import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.TridentItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.registry.RegistryKeys;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "TridentFly",
    desc = "Riptide flight boost",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class TridentFly extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Motion", "Factor", "Velocity");
    public final NumberSetting factor = new NumberSetting(this, "Factor", 1.0F, 0.1F, 20.0F, 0.1F);
    public final NumberSetting cooldown = new NumberSetting(this, "Cooldown", 10.0F, 0.0F, 20.0F, 1.0F);
    public final BooleanSetting anyWeather = new BooleanSetting(this, "AnyWeather", true);
    public final NumberSetting velocityMultiplier = new NumberSetting(this, "Velocity multiplier", 1.05F, 1.0F, 1.2F, 0.01F)
        .setVisible(() -> this.mode.is("Velocity"));
    public final BooleanSetting blink = new BooleanSetting(this, "Blink", false).setVisible(() -> !this.mode.is("Velocity"));
    public final NumberSetting blinkDelay = new NumberSetting(this, "Blink Delay", 5.0F, 0.0F, 10.0F, 1.0F).setVisible(() -> this.blink.getValue());
    public final NumberSetting blinkDuration = new NumberSetting(this, "Blink Duration", 400.0F, 1.0F, 1000.0F, 10.0F).setVisible(() -> this.blink.getValue());
    private final Queue<Packet<?>> queue = new LinkedList<>();
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private boolean flag = false;
    private boolean flag2 = false;
    private boolean flag3 = false;
    private int intValue = Integer.MIN_VALUE;

    public static TridentFly get() {
        return Modules.get(TridentFly.class);
    }

    private void priv_hfy() {
        if (mc.player.isGliding()) {
            Vec3d vec3d = mc.player.getVelocity();
            if (Math.abs(vec3d.y) > 0.1) {
                double d0 = (double)this.velocityMultiplier.getValue().floatValue() + Math.random() * 0.01;
                mc.player.setVelocity(vec3d.x * d0, vec3d.y, vec3d.z * d0);
                if (mc.player.horizontalCollision) {
                    mc.player.setVelocity(vec3d.x * 0.95, vec3d.y, vec3d.z * 0.95);
                }
            }
        }
    }

    private void priv_kfy() {
        this.queue.clear();
        this.flag2 = false;
        this.flag3 = false;
        this.intValue = Integer.MIN_VALUE;
    }

    private void priv_dfy() {
        if (!this.flag && !this.queue.isEmpty() && mc.player != null && mc.player.networkHandler != null) {
            this.flag = true;

            Packet packet;
            try {
                while ((packet = this.queue.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag = false;
            }
        }
    }

    @Subscribe
    public void onUseItem(UseItemEvent var1) {
        if (var1.getType() == -1
            && mc.player != null
            && mc.world != null
            && mc.player.getMainHandStack().getItem() instanceof TridentItem
            && (this.intValue == Integer.MIN_VALUE || !((float)(mc.player.age - this.intValue) < this.cooldown.getValue()))) {
            var optional = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RIPTIDE.getValue());
            int i = optional.<Integer>map(var0 -> EnchantmentHelper.getLevel(var0, mc.player.getMainHandStack())).orElse(0);
            if (i > 0 && (this.anyWeather.getValue() || mc.player.isTouchingWaterOrRain())) {
                float f = mc.player.getYaw();
                float f1 = mc.player.getPitch();
                float f2 = -MathHelper.sin((double)(f * (float) (Math.PI / 180.0)))
                    * MathHelper.cos((double)(f1 * (float) (Math.PI / 180.0)));
                float f3 = -MathHelper.sin((double)(f1 * (float) (Math.PI / 180.0)));
                float f4 = MathHelper.cos((double)(f * (float) (Math.PI / 180.0))) * MathHelper.cos((double)(f1 * (float) (Math.PI / 180.0)));
                float f5 = MathHelper.sqrt(f2 * f2 + f3 * f3 + f4 * f4);
                float f6 = this.mode.is("Factor") ? this.factor.getValue() * 3.0F * ((1.0F + (float)i) / 4.0F) : this.factor.getValue();
                mc.player.setVelocity((double)(f2 * f6 / f5), (double)(f3 * f6 / f5), (double)(f4 * f6 / f5));
                this.intValue = mc.player.age;
                if (this.blink.getValue()) {
                    this.flag3 = true;
                    this.cooldownTimer.reset();
                }

                var1.cancel();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.isSend() && !this.flag && this.flag2 && mc.player != null) {
            Packet packet = var1.getPacket();
            if (packet instanceof PlayerMoveC2SPacket || packet instanceof PlayerInteractEntityC2SPacket || packet instanceof PlayerInteractBlockC2SPacket || packet instanceof PlayerInteractItemC2SPacket) {
                this.queue.add(packet);
                var1.cancel();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_kfy();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null) {
            if (this.mode.is("Velocity")) {
                this.priv_hfy();
            } else {
                if (this.flag3 && this.cooldownTimer.finished((double)(this.blinkDelay.getValue() * 1000.0F))) {
                    this.flag3 = false;
                    this.flag2 = true;
                    this.cooldownTimer.reset();
                }

                if (this.flag2 && this.cooldownTimer.finished((double)this.blinkDuration.getValue().floatValue())) {
                    this.flag2 = false;
                    this.priv_dfy();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag2 = false;
        this.flag3 = false;
        this.priv_dfy();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_kfy();
    }
}
