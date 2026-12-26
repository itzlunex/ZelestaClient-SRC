package zelesta.topka.features.module.impl.combat;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Anti Bot",
    desc = "Ignores anticheat bots",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiBot extends Module {
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int INT_VALUE = 3;
    private static final double DOUBLE_VALUE = 6.0;
    private final BooleanSetting tabList = new BooleanSetting(this, "Tab list", true);
    private final BooleanSetting invalidName = new BooleanSetting(this, "Invalid name", true);
    private final BooleanSetting zeroPing = new BooleanSetting(this, "Zero ping", false);
    private final BooleanSetting offlineUUID = new BooleanSetting(this, "Offline UUID", false);
    private final BooleanSetting armoredSpawn = new BooleanSetting(this, "Armored spawn", true);
    private final Set<UUID> set = new HashSet<>();

    public static AntiBot get() {
        return Modules.get(AntiBot.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && this.armoredSpawn.getValue()) {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player && playerentity.age <= 3 && mc.player.squaredDistanceTo(playerentity) <= 36.0 && priv_aacj(playerentity)
                    )
                 {
                    this.set.add(playerentity.getUuid());
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.set.clear();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set.clear();
    }

    public static boolean isBot(PlayerEntity var0) {
        AntiBot antibot = get();
        return antibot != null && antibot.isEnabled() && antibot.priv_ycj(var0);
    }

    private static boolean priv_aacj(PlayerEntity var0) {
        for (EquipmentSlot equipmentslot : EQUIPMENT_SLOTS) {
            if (var0.getEquippedStack(equipmentslot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private boolean priv_ycj(PlayerEntity var1) {
        if (var1 != mc.player && mc.getNetworkHandler() != null) {
            if (this.set.contains(var1.getUuid())) {
                return true;
            } else {
                String s = var1.getName().getString();
                if (this.invalidName.getValue() && !PATTERN.matcher(s).matches()) {
                    return true;
                } else {
                    PlayerListEntry playerlistentry = mc.getNetworkHandler().getPlayerListEntry(var1.getUuid());
                    if (this.tabList.getValue() && playerlistentry == null) {
                        return true;
                    } else {
                        return this.zeroPing.getValue() && playerlistentry != null && playerlistentry.getLatency() == 0
                            ? true
                            : this.offlineUUID.getValue()
                                && !var1.getUuid().equals(UUID.nameUUIDFromBytes(("OfflinePlayer:" + s).getBytes(StandardCharsets.UTF_8)));
                    }
                }
            }
        } else {
            return false;
        }
    }
}
