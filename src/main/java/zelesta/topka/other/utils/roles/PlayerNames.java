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

    public void read(MinecraftClient var1, boolean var2, boolean var3) {
        ClientPlayNetworkHandler clientplaynetworkhandler = var1.getNetworkHandler();
        if (clientplaynetworkhandler != null && var1.player != null) {
            UUID uuid = var1.player.getUuid();
            Collection collection = clientplaynetworkhandler.getListedPlayerListEntries();
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();
            int i = 0;
            int j = 0;
            int k = 0;

            for (PlayerListEntry playerlistentry : clientplaynetworkhandler.getPlayerList()) {
                UUID uuid1 = playerlistentry.getProfile().id();
                if (uuid1 != null && !uuid1.equals(uuid)) {
                    i++;
                    j += collection.contains(playerlistentry) ? 1 : 0;
                    PlayerNames.Data_cl playernames$data_cl = this.priv_btb(uuid1, playerlistentry);
                    if ((playernames$data_cl.media() || playernames$data_cl.staff() != null) && playerlistentry.getGameMode() != GameMode.SPECTATOR) {
                        arraylist.add(playerlistentry);
                        arraylist1.add(playernames$data_cl);
                        k += playernames$data_cl.staff() != null && playernames$data_cl.staff().iconOnly() ? 1 : 0;
                    }
                }
            }

            if (this.map.size() > i) {
                HashSet hashset = new HashSet();

                for (PlayerListEntry playerlistentry1 : clientplaynetworkhandler.getPlayerList()) {
                    hashset.add(playerlistentry1.getProfile().id());
                }

                this.map.keySet().retainAll(hashset);
            }

            boolean flag1 = (float)k <= Math.max(6.0F, (float)i * 0.3F);
            ArrayList arraylist2 = new ArrayList();
            int i1 = 0;
            int j1 = 0;

            for (int l = 0; l < arraylist.size(); l++) {
                PlayerNames.Data_cl playernames$data_cl1 = (PlayerNames.Data_cl)arraylist1.get(l);
                boolean flag = playernames$data_cl1.staff() != null && (flag1 || !playernames$data_cl1.staff().iconOnly());
                i1 += playernames$data_cl1.media() ? 1 : 0;
                j1 += flag ? 1 : 0;
                if (var2 && playernames$data_cl1.media() || var3 && flag) {
                    arraylist2.add(((PlayerListEntry)arraylist.get(l)).getProfile().name());
                }
            }

            this.names = arraylist2;
            this.media = i1;
            this.staff = j1;
            this.entries = i;
            this.listed = j;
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

    private PlayerNames.Data_cl priv_btb(UUID var1, PlayerListEntry var2) {
        Text text = var2.getDisplayName();
        Team team = var2.getScoreboardTeam();
        Text text1 = team == null ? null : team.getPrefix();
        Text text2 = team == null ? null : team.getSuffix();
        PlayerNames.Data_cl playernames$data_cl = this.map.get(var1);
        if (playernames$data_cl != null
            && playernames$data_cl.display() == text
            && playernames$data_cl.team() == team
            && playernames$data_cl.prefix() == text1
            && playernames$data_cl.suffix() == text2) {
            return playernames$data_cl;
        } else {
            String s = var2.getProfile().name();
            String s1 = team == null ? null : team.getName();
            boolean flag = isRealPlayer(var2.getProfile());
            PlayerNames.Data_cl playernames$data_cl1 = new PlayerNames.Data_cl(
                text, team, text1, text2, flag && StaffRanks.media(s, text, text1, s1), flag ? StaffRanks.classify(s, text, text1, text2, s1, STAR_RANK) : null
            );
            this.map.put(var1, playernames$data_cl1);
            return playernames$data_cl1;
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

    public static boolean isRealPlayer(GameProfile var0) {
        return var0 != null && var0.id() != null && var0.id().version() != 2 && var0.name() != null && PATTERN.matcher(var0.name()).matches();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cl(Text display, Team team, Text prefix, Text suffix, boolean media, StaffRanks.Staff staff) {
    }
}
