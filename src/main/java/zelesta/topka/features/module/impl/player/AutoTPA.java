package zelesta.topka.features.module.impl.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.roles.CommandBudget;
import zelesta.topka.other.utils.roles.PlayerNames;
import zelesta.topka.other.utils.roles.TpaReplies;

@ModuleInfo(
    name = "Auto TPA",
    desc = "Auto TPA requester",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public final class AutoTPA extends Module {
    private static final double DOUBLE_VALUE = 5.0;
    private static final double DOUBLE_VALUE_2 = 32.0;
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 40;
    private static final int INT_VALUE_3 = 6000;
    private static final int INT_VALUE_4 = 12000;
    private static final int INT_VALUE_5 = 3600;
    private static final int INT_VALUE_6 = 600;
    private static final int INT_VALUE_7 = 100;
    private static final int INT_VALUE_8 = 8;
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private final StringSetting players = new StringSetting(this, "Players", "");
    private final ModeSetting request = new ModeSetting(this, "Request", "TPA", "TPAHere");
    private final BooleanSetting media = new BooleanSetting(this, "Media", false);
    private final BooleanSetting staff = new BooleanSetting(this, "Staff", false);
    private final BooleanSetting fullSpeed = new BooleanSetting(this, "Full Speed", true).setVisible(this::priv_ogj);
    private final NumberSetting interval = new NumberSetting(this, "Interval", 3.0F, 1.0F, 60.0F, 0.5F).setVisible(() -> !this.priv_ggj());
    private final NumberSetting humanize = new NumberSetting(this, "Humanize", 0.25F, 0.0F, 0.5F, 0.05F).setVisible(() -> !this.priv_ggj());
    private final ModeSetting whileMoving = new ModeSetting(this, "While Moving", "Wait", "Pause");
    private final BooleanSetting stopWhenTogether = new BooleanSetting(this, "Stop When Together", true);
    private final BooleanSetting notify = new BooleanSetting(this, "Notify", false);
    private final Random random = new Random();
    private final PlayerNames playerNames = new PlayerNames();
    private final TpaReplies tpaReplies = new TpaReplies();
    private final Map<String, Integer> map = new HashMap<>();
    private final Map<String, Integer> map2 = new HashMap<>();
    private final ArrayDeque<AutoTPA.Data_ha> arrayDeque = new ArrayDeque<>();
    private final Map<String, Integer> map3 = new HashMap<>();
    private final Map<String, CommandBudget.Status> map4 = new HashMap<>();
    private final Map<String, Double> map5 = new HashMap<>();
    private final Set<String> set = new HashSet<>();
    private final Set<String> set2 = new HashSet<>();
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;

    public AutoTPA() {
        ClientReceiveMessageEvents.GAME.register(this::priv_lgj);
        ClientReceiveMessageEvents.GAME_CANCELED.register(this::priv_lgj);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.flag2) {
            var1.setInput(new PlayerInput(false, false, false, false, false, false, false));
            var1.setForward(0.0F);
            var1.setStrafe(0.0F);
        }
    }

    private String priv_cgk(List<String> var1) {
        String s = null;
        int i = Integer.MAX_VALUE;

        for (String s1 : var1) {
            String s2 = CommandBudget.key(s1);
            int j = this.map.getOrDefault(s2, -1);
            if (j < i) {
                Integer integer = this.map2.get(s2);
                if ((integer == null || this.intValue - integer >= this.intValue7) && !this.priv_dgk(s2, 32.0)) {
                    s = s1;
                    i = j;
                }
            }
        }

        return s;
    }

    private boolean priv_ggj() {
        return this.priv_ogj() && this.fullSpeed.getValue();
    }

    private boolean priv_dgk(String var1, double var2) {
        Double d0 = this.map5.get(var1);
        return d0 != null && d0 <= var2 * var2;
    }

    private void priv_wgj(String var1) {
        String s = (this.request.is("TPAHere") ? "tpahere " : "tpa ") + var1;
        if (this.tpaReplies.send(mc, s)) {
            String s1 = CommandBudget.key(var1);
            Integer integer = this.map.put(s1, this.intValue3++);
            Integer integer1 = this.map2.put(s1, this.intValue);
            this.arrayDeque.addLast(new AutoTPA.Data_ha(s1, this.intValue, integer1 == null ? -1 : integer1, integer == null ? -1 : integer));
            this.intValue2 = this.priv_ggj() ? 8 : this.priv_qgk();
            if (this.notify.getValue()) {
                this.priv_fgj("Sent /" + s);
            }
        }
    }

    private AutoTPA.Data_ha priv_mgj(CommandBudget.Read var1) {
        if (var1.name() != null) {
            String s = CommandBudget.key(var1.name());
            AutoTPA.Data_ha autotpa$data_ha;
            if (this.arrayDeque.stream().anyMatch(var1x -> var1x.key().equals(s))) {
                while ((autotpa$data_ha = this.arrayDeque.pollFirst()) != null) {
                    if (autotpa$data_ha.key().equals(s)) {
                        return autotpa$data_ha;
                    }
                }
            }
        }

        return this.arrayDeque.pollFirst();
    }

    private void priv_lgj(Text var1, boolean var2) {
        if (!var2 && !this.arrayDeque.isEmpty() && this.isEnabled()) {
            CommandBudget.Read commandbudget$read = CommandBudget.read(var1.getString());
            if (commandbudget$read != null) {
                AutoTPA.Data_ha autotpa$data_ha = this.priv_mgj(commandbudget$read);
                if (autotpa$data_ha != null) {
                    String s = autotpa$data_ha.key();
                    this.map4.put(s, commandbudget$read.kind());
                    switch (commandbudget$read.kind()) {
                        case SENT:
                        default:
                            break;
                        case OFF:
                            this.map3.put(s, this.intValue + 12000);
                            break;
                        case OFFLINE:
                            this.map3.put(s, this.intValue + 3600);
                            break;
                        case UNSAFE:
                            this.map3.put(s, this.intValue + 600);
                            break;
                        case COOLDOWN:
                            this.priv_ngj(autotpa$data_ha);
                            this.map4.remove(s);
                            this.map2.put(s, this.intValue);
                            int i = autotpa$data_ha.previousTick() >= 0 ? autotpa$data_ha.tick() - autotpa$data_ha.previousTick() : 1200;
                            this.intValue7 = Math.min(6000, Math.max(this.intValue7, i * 3 / 2 + 100));
                            break;
                        case WAIT:
                            this.priv_ngj(autotpa$data_ha);
                            this.map4.remove(s);
                            this.intValue6 = Math.max(this.intValue6, this.intValue + (int)Math.ceil(commandbudget$read.seconds() * 20.0) + 2);
                    }
                }
            }
        }
    }

    private List<String> priv_pgj() {
        ArrayList arraylist = new ArrayList();

        for (String s : this.players.getValue().split("[,;\\s]+")) {
            if (!s.isBlank()) {
                arraylist.add(s.strip());
            }
        }

        return arraylist;
    }

    private void priv_bbgj() {
        if (!this.priv_ogj()) {
            this.intValue8 = 0;
        } else {
            if (--this.intValue4 <= 0) {
                this.intValue4 = 5;
                this.playerNames.read(mc, this.media.getValue(), this.staff.getValue());
            }

            if (this.intValue5 > 0) {
                this.intValue5--;
            } else {
                int i = (this.media.getValue() ? 1 : 0) | (this.staff.getValue() ? 2 : 0);
                if (i != this.intValue8) {
                    this.intValue8 = i;
                    this.priv_fgj(this.priv_agk(i));
                }
            }
        }
    }

    private void priv_ygj() {
        while (!this.arrayDeque.isEmpty() && this.intValue - this.arrayDeque.peekFirst().tick() > 100) {
            this.arrayDeque.pollFirst();
        }
    }

    private void priv_kgk(ClientPlayerEntity var1) {
        this.map5.clear();

        for (PlayerEntity playerentity : mc.world.getPlayers()) {
            if (playerentity != var1) {
                double d0 = playerentity.squaredDistanceTo(var1);
                if (d0 <= 1024.0) {
                    this.map5.put(CommandBudget.key(playerentity.getGameProfile().name()), d0);
                }
            }
        }
    }

    private void priv_aagj(List<String> var1) {
        if (!this.flag && !this.map4.isEmpty() && this.arrayDeque.isEmpty()) {
            for (String s : var1) {
                String s1 = CommandBudget.key(s);
                if (!this.map4.containsKey(s1) && !this.priv_dgk(s1, 32.0)) {
                    return;
                }
            }

            this.flag = true;
            int i = 0;
            int j = 0;

            for (CommandBudget.Status commandbudget$status : this.map4.values()) {
                if (commandbudget$status == CommandBudget.Status.SENT) {
                    i++;
                } else if (commandbudget$status == CommandBudget.Status.OFF) {
                    j++;
                }
            }

            this.priv_fgj("Everyone asked: " + i + " got it, " + j + " have requests off");
        }
    }

    private void priv_ngj(AutoTPA.Data_ha var1) {
        String s = var1.key();
        if (var1.previousTurn() < 0) {
            this.map.remove(s);
        } else {
            this.map.put(s, var1.previousTurn());
        }

        if (var1.previousTick() < 0) {
            this.map2.remove(s);
        } else {
            this.map2.put(s, var1.previousTick());
        }
    }

    private List<String> priv_bgk(ClientPlayerEntity var1) {
        String s = var1.getGameProfile().name();
        LinkedHashMap linkedhashmap = new LinkedHashMap();

        for (String s1 : this.priv_pgj()) {
            if (!PATTERN.matcher(s1).matches()) {
                if (this.set2.add(CommandBudget.key(s1))) {
                    this.priv_fgj(s1 + ": use 3-16 letters, digits or _");
                }
            } else if (this.priv_tgk(s1, s)) {
                linkedhashmap.put(CommandBudget.key(s1), s1);
            }
        }

        if (this.priv_ogj()) {
            for (String s2 : this.playerNames.names()) {
                if (PATTERN.matcher(s2).matches() && this.priv_tgk(s2, s)) {
                    linkedhashmap.putIfAbsent(CommandBudget.key(s2), s2);
                }
            }
        }

        return new ArrayList<>(linkedhashmap.values());
    }

    private boolean priv_ogj() {
        return this.media.getValue() || this.staff.getValue();
    }

    private void priv_fgj(String var1) {
        ModuleToast.show(ModuleToast.Kind.INFO, "Auto TPA", var1);
    }

    private boolean priv_jgk(List<String> var1) {
        boolean flagx = this.request.is("TPAHere");

        for (String s : var1) {
            String s1 = CommandBudget.key(s);
            if (this.map.containsKey(s1) && this.priv_dgk(s1, flagx ? 32.0 : 5.0)) {
                this.set.add(s1);
                this.map.remove(s1);
                if (!flagx) {
                    this.priv_fgj("You're with " + s);
                    if (this.stopWhenTogether.getValue()) {
                        this.setEnabled(false);
                        return true;
                    }
                } else {
                    if (this.stopWhenTogether.getValue() && var1.size() - this.priv_hgk(var1) == 0) {
                        this.priv_fgj(var1.size() == 1 && this.set.size() == 1 ? "You're with " + s : "Everyone is with you");
                        this.setEnabled(false);
                        return true;
                    }

                    this.priv_fgj(s + " is with you");
                }
            }
        }

        return false;
    }

    private int priv_qgk() {
        double d0 = 1.0 + (this.random.nextDouble() * 2.0 - 1.0) * (double)this.humanize.getValue().floatValue();
        return (int)Math.max(1L, Math.round((double)this.interval.getValue().floatValue() * 20.0 * d0));
    }

    private String priv_agk(int var1) {
        if (this.playerNames.names().isEmpty()) {
            return "Nobody with that role is online yet";
        } else {
            String var10000;
            switch (var1) {
                case 1:
                    int i = this.playerNames.media();
                    var10000 = "Found " + i + " media";
                    break;
                case 2:
                    int j = this.playerNames.staff();
                    var10000 = "Found " + j + " staff";
                    break;
                default:
                    int l = this.playerNames.media();
                    int k = this.playerNames.staff();
                    var10000 = "Found " + k + " staff and " + l + " media";
            }

            return var10000;
        }
    }

    private boolean priv_tgk(String var1, String var2) {
        String s = CommandBudget.key(var1);
        if (!var1.equalsIgnoreCase(var2) && !this.set.contains(s)) {
            Integer integer = this.map3.get(s);
            if (integer == null) {
                return true;
            } else if (this.intValue < integer) {
                return false;
            } else {
                this.map3.remove(s);
                return true;
            }
        } else {
            return false;
        }
    }

    private int priv_hgk(List<String> var1) {
        int i = 0;

        for (String s : var1) {
            if (this.set.contains(CommandBudget.key(s))) {
                i++;
            }
        }

        return i;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.tpaReplies.tick();
        this.intValue++;
        ClientPlayerEntity clientplayerentity = mc.player;
        if (clientplayerentity != null && mc.world != null) {
            this.priv_bbgj();
            this.priv_ygj();
            this.priv_kgk(clientplayerentity);
            List list = this.priv_bgk(clientplayerentity);
            if (list.isEmpty()) {
                this.flag2 = false;
            } else if (!this.priv_jgk(list)) {
                this.priv_aagj(list);
                if (this.priv_ggj() && this.intValue2 > 8) {
                    this.intValue2 = 8;
                }

                if (this.intValue2 > 0) {
                    this.intValue2--;
                } else {
                    String s = this.intValue < this.intValue6 ? null : this.priv_cgk(list);
                    if (s == null) {
                        this.flag2 = false;
                    } else {
                        switch (this.tpaReplies.status(mc)) {
                            case READY:
                                this.priv_wgj(s);
                                this.flag2 = false;
                                break;
                            case MOVING:
                                if (this.whileMoving.is("Pause")) {
                                    this.flag2 = true;
                                } else if (!this.flag3) {
                                    this.flag3 = true;
                                    this.priv_fgj("Sends once you stand still");
                                }
                                break;
                            case CHAT_HIDDEN:
                                if (!this.flag4) {
                                    this.flag4 = true;
                                    this.priv_fgj("Can't send while your chat is hidden");
                                }
                                break;
                            default:
                                this.flag2 = false;
                        }
                    }
                }
            }
        } else {
            this.flag2 = false;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.isSend()) {
            this.tpaReplies.packetSent(var1.getPacket());
        } else {
            this.tpaReplies.packetReceived(var1.getPacket());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag2 = false;
        this.intValue2 = 0;
        this.playerNames.clear();
        this.intValue4 = 0;
        this.intValue5 = 40;
        this.intValue8 = 0;
        this.arrayDeque.clear();
        this.map3.clear();
        this.intValue6 = 0;
        this.intValue7 = 0;
        this.tpaReplies.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag2 = false;
        this.playerNames.clear();
        this.arrayDeque.clear();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.intValue4 = 0;
        this.intValue5 = 0;
        this.intValue6 = 0;
        this.intValue7 = 0;
        this.map.clear();
        this.map2.clear();
        this.arrayDeque.clear();
        this.map3.clear();
        this.map4.clear();
        this.set.clear();
        this.set2.clear();
        this.intValue8 = 0;
        this.flag = false;
        this.flag3 = false;
        this.flag4 = false;
        if (this.priv_pgj().isEmpty() && !this.priv_ogj()) {
            this.priv_fgj("Choose players, Media or Staff first");
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ha(String key, int tick, int previousTick, int previousTurn) {
    }
}
