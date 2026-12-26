package zelesta.topka.other.utils.roles;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.GameMode;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.Team;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

@Environment(EnvType.CLIENT)
public final class PlayerNames {
    private static final Pattern PATTERN = Pattern.compile("[.*]?[A-Za-z0-9_]{3,16}");
    private static final StaffRanks.Data_im STAR_RANK = new StaffRanks.Data_im("Star + rank", Map.of(), StaffRanks.WORDS, "★☆✦✧✪✩✫✬✭✮✯⭐✰❂⚝✴✵✶✷✸✹⍟", true);
    private final Map<UUID, PlayerNames.Data_cl> map = new HashMap<>();
    private List<String> names = List.of();
    private int media;
    private int staff;
    private int entries;
    private int listed;

    public void clear() {
        this.map.clear();
        this.names = List.of();
        this.media = 0;
        this.staff = 0;
        this.entries = 0;
        this.listed = 0;
    }

    public void read(MinecraftClient client, boolean media, boolean staff) {
        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();
        if (networkHandler != null && client.player != null) {
            UUID uuid = client.player.getUuid();
            Collection listedPlayerListEntries = networkHandler.getListedPlayerListEntries();
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            int entries = 0;
            int listed = 0;
            int k = 0;

            for (PlayerListEntry playerListEntry : networkHandler.getPlayerList()) {
                UUID uuid2 = playerListEntry.getProfile().id();
                if (uuid2 != null && !uuid2.equals(uuid)) {
                    entries++;
                    listed += listedPlayerListEntries.contains(playerListEntry) ? 1 : 0;
                    PlayerNames.Data_cl data = this.readEntry(uuid2, playerListEntry);
                    if ((data.media() || data.staff() != null) && playerListEntry.getGameMode() != GameMode.SPECTATOR) {
                        list.add(playerListEntry);
                        list2.add(data);
                        k += data.staff() != null && data.staff().iconOnly() ? 1 : 0;
                    }
                }
            }

            if (this.map.size() > entries) {
                HashSet set = new HashSet();

                for (PlayerListEntry playerListEntry : networkHandler.getPlayerList()) {
                    set.add(playerListEntry.getProfile().id());
                }

                this.map.keySet().retainAll(set);
            }

            boolean flag1 = (float)k <= Math.max(6.0F, (float)entries * 0.3F);
            ArrayList names = new ArrayList();
            int media2 = 0;
            int staff2 = 0;

            for (int l = 0; l < list.size(); l++) {
                PlayerNames.Data_cl data = (PlayerNames.Data_cl)list2.get(l);
                boolean flag = data.staff() != null && (flag1 || !data.staff().iconOnly());
                media2 += data.media() ? 1 : 0;
                staff2 += flag ? 1 : 0;
                if (media && data.media() || staff && flag) {
                    names.add(((PlayerListEntry)list.get(l)).getProfile().name());
                }
            }

            this.names = names;
            this.media = media2;
            this.staff = staff2;
            this.entries = entries;
            this.listed = listed;
        } else {
            this.clear();
        }
    }

    public int entries() {
        return this.entries;
    }

    public List<String> names() {
        return this.names;
    }

    private PlayerNames.Data_cl readEntry(UUID uuid, PlayerListEntry playerListEntry) {
        Text displayName = playerListEntry.getDisplayName();
        Team scoreboardTeam = playerListEntry.getScoreboardTeam();
        Text prefix = scoreboardTeam == null ? null : scoreboardTeam.getPrefix();
        Text suffix = scoreboardTeam == null ? null : scoreboardTeam.getSuffix();
        PlayerNames.Data_cl data = this.map.get(uuid);
        if (data != null
            && data.display() == displayName
            && data.team() == scoreboardTeam
            && data.prefix() == prefix
            && data.suffix() == suffix) {
            return data;
        } else {
            String s = playerListEntry.getProfile().name();
            String name = scoreboardTeam == null ? null : scoreboardTeam.getName();
            boolean isRealPlayer = isRealPlayer(playerListEntry.getProfile());
            PlayerNames.Data_cl data2 = new PlayerNames.Data_cl(
                displayName, scoreboardTeam, prefix, suffix, isRealPlayer && StaffRanks.media(s, displayName, prefix, name), isRealPlayer ? StaffRanks.classify(s, displayName, prefix, suffix, name, STAR_RANK) : null
            );
            this.map.put(uuid, data2);
            return data2;
        }
    }

    public int listed() {
        return this.listed;
    }

    public int staff() {
        return this.staff;
    }

    public int media() {
        return this.media;
    }

    public static boolean isRealPlayer(GameProfile profile) {
        return profile != null && profile.id() != null && profile.id().version() != 2 && profile.name() != null && PATTERN.matcher(profile.name()).matches();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cl(Text display, Team team, Text prefix, Text suffix, boolean media, StaffRanks.Staff staff) {
    }
}
