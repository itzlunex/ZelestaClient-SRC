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
    private final Set<UUID> set2 = new HashSet<>();

    public static AntiBot get() {
        return Modules.get(AntiBot.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && this.armoredSpawn.getValue()) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && player.age <= 3 && mc.player.squaredDistanceTo(player) <= 36.0 && hasFullArmor(player)
                    )
                 {
                    this.set2.add(player.getUuid());
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.set2.clear();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set2.clear();
    }

    public static boolean isBot(PlayerEntity target) {
        AntiBot antiBot = get();
        return antiBot != null && antiBot.isEnabled() && antiBot.detectBot(target);
    }

    private static boolean hasFullArmor(PlayerEntity player) {
        for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS) {
            if (player.getEquippedStack(equipmentSlot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private boolean detectBot(PlayerEntity target) {
        if (target != mc.player && mc.getNetworkHandler() != null) {
            if (this.set2.contains(target.getUuid())) {
                return true;
            } else {
                String s = target.getName().getString();
                if (this.invalidName.getValue() && !PATTERN.matcher(s).matches()) {
                    return true;
                } else {
                    PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(target.getUuid());
                    if (this.tabList.getValue() && playerListEntry == null) {
                        return true;
                    } else {
                        return this.zeroPing.getValue() && playerListEntry != null && playerListEntry.getLatency() == 0
                            ? true
                            : this.offlineUUID.getValue()
                                && !target.getUuid().equals(UUID.nameUUIDFromBytes(("OfflinePlayer:" + s).getBytes(StandardCharsets.UTF_8)));
                    }
                }
            }
        } else {
            return false;
        }
    }
}
