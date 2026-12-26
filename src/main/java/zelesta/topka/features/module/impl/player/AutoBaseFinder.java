package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.hud.config.BlockListFile;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.impl.player.basefinder.AutoEatTask;
import zelesta.topka.features.module.impl.player.basefinder.BaseFinderEyes;
import zelesta.topka.features.module.impl.player.basefinder.BaseSites;
import zelesta.topka.features.module.impl.player.basefinder.BotControls;
import zelesta.topka.features.module.impl.player.basefinder.ChunkRect;
import zelesta.topka.features.module.impl.player.basefinder.CrystalScan;
import zelesta.topka.features.module.impl.player.basefinder.DigDownTask;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.features.module.impl.player.basefinder.FlyTask;
import zelesta.topka.features.module.impl.player.basefinder.InventoryActions;
import zelesta.topka.features.module.impl.player.basefinder.PillarUpTask;
import zelesta.topka.features.module.impl.player.basefinder.RtpTask;
import zelesta.topka.features.module.impl.player.basefinder.SearchedArea;
import zelesta.topka.features.module.impl.player.basefinder.SetHomeTask;
import zelesta.topka.features.module.impl.player.basefinder.Supplies;
import zelesta.topka.features.module.impl.utils.ChunkFinder;
import zelesta.topka.features.module.impl.utils.cave.ChunkSet;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.roles.TpaReplies;

@ModuleInfo(
    name = "Auto Base Finder",
    desc = "Auto base & spawner scan",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public final class AutoBaseFinder extends Module {
    private static final int INT_VALUE = -1531075;
    private static final int INT_VALUE_2 = 40;
    private static final int INT_VALUE_3 = 15;
    private static final int INT_VALUE_4 = 2400;
    private static final int INT_VALUE_5 = 5;
    private static final int INT_VALUE_6 = 8;
    private static final int INT_VALUE_7 = 60;
    private static final double DOUBLE_VALUE = 40.0;
    private static final double DOUBLE_VALUE_2 = 140.0;
    private static final double DOUBLE_VALUE_3 = 8.0;
    private static final double DOUBLE_VALUE_4 = 220.0;
    private final BooleanSetting rtpFirst = new BooleanSetting(this, "RTP First", true);
    private final StringSetting command = new StringSetting(this, "Command", "rtp");
    private final StringSetting region = new StringSetting(this, "Region", "");
    private final NumberSetting areaRadius = new NumberSetting(this, "Area Radius", 500.0F, 100.0F, 3000.0F, 50.0F);
    private final NumberSetting digY = new NumberSetting(this, "Dig Y", -30.0F, -60.0F, 20.0F, 1.0F);
    private final NumberSetting minStorage = new NumberSetting(this, "Min Storage", 12.0F, 1.0F, 100.0F, 1.0F);
    private final BooleanSetting bigBasesOnly = new BooleanSetting(this, "Big Bases Only", false);
    private final BooleanSetting farms = new BooleanSetting(this, "Farms", true);
    private final BooleanSetting loneSpawners = new BooleanSetting(this, "Lone Spawners", true);
    private final BooleanSetting followClues = new BooleanSetting(this, "Follow Clues", true);
    private final BooleanSetting openChests = new BooleanSetting(this, "Open Chests", true);
    private final BooleanSetting elytra = new BooleanSetting(this, "Elytra", true);
    private final ModeSetting pace = new ModeSetting(this, "Pace", "Normal", "Fast", "Save fireworks").setVisible(this.elytra::getValue);
    private final ModeSetting whenInDanger = new ModeSetting(this, "When In Danger", "RTP away", "Home, then RTP away", "Log out", "Pause", "Go on");
    private final NumberSetting dangerHealth = new NumberSetting(this, "Danger Health", 6.0F, 1.0F, 9.0F, 0.5F);
    private final BooleanSetting watchPlayers = new BooleanSetting(this, "Watch Players", true);
    private final ModeSetting playerCloseBy = new ModeSetting(this, "Player Close By", "RTP away", "Home, then RTP away", "Log out", "Pause", "Go on")
        .setVisible(this.watchPlayers::getValue);
    private final NumberSetting playerRange = new NumberSetting(this, "Player Range", 100.0F, 20.0F, 300.0F, 10.0F).setVisible(this.watchPlayers::getValue);
    private final BooleanSetting playerBelowY0 = new BooleanSetting(this, "Player Below Y 0", true);
    private final BooleanSetting fightMobs = new BooleanSetting(this, "Fight Mobs", true);
    private final BooleanSetting takeOver = new BooleanSetting(this, "Take Over", true);
    private final NumberSetting resumeAfter = new NumberSetting(this, "Resume After", 8.0F, 2.0F, 60.0F, 1.0F).setVisible(this.takeOver::getValue);
    private final ModeSetting afterFind = new ModeSetting(this, "After Find", "Keep going", "Stop");
    private final BooleanSetting setHome = new BooleanSetting(this, "Set Home", false);
    private final StringSetting homeCommand = new StringSetting(this, "Home Command", "sethome").setVisible(this.setHome::getValue);
    private final BooleanSetting notify = new BooleanSetting(this, "Notify", true);
    private final BooleanSetting log = new BooleanSetting(this, "Log", true);
    private final BooleanSetting waypoints = new BooleanSetting(this, "Waypoints", true);
    private final TpaReplies tpaReplies = new TpaReplies();
    private final Supplies supplies = new Supplies();
    private final AutoEatTask autoEatTask = new AutoEatTask();
    private final RtpTask rtpTask = new RtpTask();
    private final FlyTask flyTask = new FlyTask();
    private final DigDownTask digDownTask = new DigDownTask();
    private final PillarUpTask pillarUpTask = new PillarUpTask();
    private final SetHomeTask setHomeTask = new SetHomeTask();
    private final BotControls botControls = new BotControls();
    private final ChunkSet chunkSet = new ChunkSet();
    private final List<Vec3d> list = new ArrayList<>();
    private final Set<Long> set = new HashSet<>();
    private final BlockListFile findings = new BlockListFile(ConfigPaths.MODULES.resolve("findings").resolve("judged.txt"));
    private AutoBaseFinder.Mode_mf modeMf = AutoBaseFinder.Mode_mf.READY;
    private BaseFinderEyes baseFinderEyes;
    private SearchedArea searchedArea;
    private ChunkRect chunkRect;
    private int[] intValues;
    private BaseSites.Site site;
    private Vec3d vec3d;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private int intValue9;
    private int intValue10;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;
    private boolean flag7;
    private String text = "";

    public AutoBaseFinder() {
        new ButtonSetting(this, "Open bases.txt", () -> FinderReport.openLog("bases.txt"));
        new ButtonSetting(this, "Forget Findings", () -> {
            this.list.clear();
            this.findings.clear();
            this.text = "";
        });
        ClientReceiveMessageEvents.GAME.register(this::priv_hge);
        ClientReceiveMessageEvents.GAME_CANCELED.register(this::priv_hge);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        PlayerInput playerinput = var1.getInput();
        if (playerinput != null
            && (playerinput.forward() || playerinput.backward() || playerinput.left() || playerinput.right() || playerinput.jump())) {
            this.flag = true;
        }

        this.botControls.apply(var1);
    }

    private void priv_hge(Text var1, boolean var2) {
        if (!var2 && this.isEnabled()) {
            String s = var1.getString().toLowerCase().strip();
            this.rtpTask.heard(s);
            this.setHomeTask.heard(s);
        }
    }

    private void priv_sge() {
        this.rtpTask.stop();
        this.intValue2 = this.intValue;
        this.modeMf = AutoBaseFinder.Mode_mf.LAND;
    }

    private void priv_kge() {
        for (AutoEatTask.Alarm autoeattask$alarm : this.autoEatTask.alarms()) {
            if (autoeattask$alarm == AutoEatTask.Alarm.PLAYER) {
                String s3 = this.playerCloseBy.getValue();
                String s = this.autoEatTask.who();
                this.priv_dge(s3, "Player " + s + " is close");
            } else {
                String s2 = this.whenInDanger.getValue();
                String s1 = autoeattask$alarm.name().toLowerCase();
                this.priv_dge(s2, s1 + " alarm");
            }
        }
    }

    private void priv_mge(ClientPlayerEntity var1, SearchedArea var2, BaseFinderEyes var3, int[] var4) {
        if (this.digDownTask.state() == DigDownTask.Mode_qw.IDLE && this.intValue4 == 0) {
            this.digDownTask.to(var1, this.supplies, var4[0], this.digY.getValue().intValue(), var4[1], 3);
        }

        this.digDownTask.tick(mc, var1, this.supplies, this.botControls);
        if (this.digDownTask.state() == DigDownTask.Mode_qw.THERE) {
            this.digDownTask.stop();
            this.intValue4 = this.intValue + 15;
        } else if (this.digDownTask.state() == DigDownTask.Mode_qw.STUCK) {
            int l = var1.getBlockX();
            int i1 = var1.getBlockY();
            int j1 = var1.getBlockZ();
            String s = this.digDownTask.why();
            this.priv_hgf("Tunnel stopped at " + l + ", " + i1 + ", " + j1 + ": " + s);
            var2.see(var1.getX(), var1.getZ(), var3.radius());
            this.priv_vge(var2, var4);
            this.digDownTask.stop();
            this.intValues = null;
            return;
        }

        if (this.intValue4 != 0) {
            this.botControls.keys(false, false, false, false, false, false);
            if (this.intValue >= this.intValue4) {
                var2.see(var1.getX(), var1.getZ(), var3.radius());
                this.priv_oge(var2);
                this.intValues = null;
                this.intValue4 = 0;
            }
        }
    }

    private void priv_jge() {
        if (mc.player != null) {
            this.autoEatTask.stop(mc);
        }

        this.digDownTask.stop();
        this.flyTask.stop(mc);
        this.pillarUpTask.stop(mc);
        this.setHomeTask.stop();
        this.flag6 = false;
        this.flag5 = false;
        this.intValues = null;
        this.site = null;
    }

    private void priv_kgf(String var1) {
        ChatUtil.addChatMessage("[Auto Base Finder] " + var1);
        if (this.notify.getValue()) {
            ModuleToast.show(ModuleToast.Kind.INFO, "Auto Base Finder", var1);
        }
    }

    private void priv_wge(ClientPlayerEntity var1) {
        SearchedArea searchedarea = this.searchedArea;
        BaseFinderEyes basefindereyes = this.baseFinderEyes;
        if (searchedarea != null && basefindereyes != null) {
            this.priv_pge(var1);
            if (this.intValue % 60 == 0) {
                searchedarea.known(this::priv_fge);
            }

            if (!this.priv_nge(var1)) {
                if (this.intValues == null && !this.priv_gge(var1, searchedarea)) {
                    this.intValues = searchedarea.next(var1.getX(), var1.getZ(), basefindereyes.radius());
                    this.intValue4 = 0;
                    if (this.intValues == null || searchedarea.done() >= 0.985) {
                        this.priv_cgf("area searched");
                        return;
                    }
                }

                int[] aint = this.intValues;
                boolean flagx = var1.getY() <= (double)this.digY.getValue().floatValue() + 10.0;
                if (flagx) {
                    this.priv_mge(var1, searchedarea, basefindereyes, aint);
                } else {
                    double d0 = Math.hypot((double)aint[0] + 0.5 - var1.getX(), (double)aint[1] + 0.5 - var1.getZ());
                    if (d0 <= 8.0) {
                        this.flyTask.stop(mc);
                        this.modeMf = AutoBaseFinder.Mode_mf.DOWN;
                    } else {
                        if (this.flyTask.state() == FlyTask.Mode_rb.IDLE) {
                            this.flyTask.pace(this.pace.getValue());
                            this.flyTask.to(mc, var1, this.supplies, this.elytra.getValue(), (double)aint[0] + 0.5, (double)aint[1] + 0.5, 6.0);
                        }

                        this.flyTask.tick(mc, var1, this.supplies, this.botControls);
                        if (this.flyTask.state() == FlyTask.Mode_rb.THERE) {
                            this.flyTask.stop(mc);
                            this.modeMf = AutoBaseFinder.Mode_mf.DOWN;
                        } else if (this.flyTask.state() == FlyTask.Mode_rb.FAILED) {
                            int k = aint[0];
                            int l = aint[1];
                            String s = this.flyTask.why();
                            this.priv_hgf("Could not reach " + k + ", " + l + ": " + s);
                            this.priv_vge(searchedarea, aint);
                            this.flyTask.stop(mc);
                            this.intValues = null;
                        }
                    }
                }
            }
        } else {
            this.priv_sge();
        }
    }

    private void priv_dge(String var1, String var2) {
        if (this.intValue >= this.intValue6 && !var1.equals("Go on")) {
            boolean flagx = var1.equals("RTP away") || var1.equals("Home, then RTP away");
            if (!flagx || this.modeMf != AutoBaseFinder.Mode_mf.RTP && this.modeMf != AutoBaseFinder.Mode_mf.READY) {
                this.intValue6 = this.intValue + 200;
                switch (var1) {
                    case "Log out":
                        this.priv_kgf(var2 + ", logging out");
                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler().getConnection().disconnect(Text.literal("Auto Base Finder: " + var2));
                        }

                        this.setEnabled(false);
                        break;
                    case "Pause":
                        this.priv_kgf(var2 + ", paused. Turn the module off and on to go on");
                        this.priv_jge();
                        this.flag3 = true;
                        break;
                    case "Home, then RTP away":
                        this.priv_kgf(var2 + ", setting a home and leaving");
                        this.priv_jge();
                        this.botControls.keys(false, false, false, false, false, false);
                        this.setHomeTask.begin("escape");
                        this.flag6 = true;
                        this.modeMf = AutoBaseFinder.Mode_mf.HOME;
                        break;
                    default:
                        this.priv_kgf(var2 + ", leaving");
                        this.priv_rge();
                }
            }
        }
    }

    private void priv_xge(ClientPlayerEntity var1) {
        this.botControls.keys(false, false, false, false, false, false);
        if (this.intValue - this.intValue2 >= 40) {
            if (this.baseFinderEyes != null) {
                this.baseFinderEyes.stop();
            }

            this.baseFinderEyes = new BaseFinderEyes();
            this.chunkSet.world(mc.world.getRegistryKey().getValue().toString());
            this.priv_ige();
            this.set.clear();
            this.flag5 = false;
            this.chunkRect = ChunkRect.here(mc);
            int i = this.areaRadius.getValue().intValue();
            int j = var1.getBlockX();
            int k = var1.getBlockZ();
            SearchedArea.Clip searchedarea$clip = new SearchedArea.Clip(j - i, k - i, j + i, k + i);
            if (this.chunkRect != null) {
                searchedarea$clip = this.chunkRect.clip(searchedarea$clip);
            }

            if (searchedarea$clip == null) {
                this.priv_kgf("This spot is outside the world border");
                this.priv_rge();
            } else {
                this.searchedArea = new SearchedArea(List.of(searchedarea$clip));
                this.searchedArea.lay(this.baseFinderEyes.radius(), var1.getX(), var1.getZ());
                this.searchedArea.known(this::priv_fge);
                this.intValue9++;
                this.intValues = null;
                this.modeMf = AutoBaseFinder.Mode_mf.GO;
            }
        }
    }

    private void priv_rge() {
        this.priv_jge();
        this.botControls.keys(false, false, false, false, false, false);
        this.rtpTask.begin();
        this.modeMf = AutoBaseFinder.Mode_mf.RTP;
    }

    private void priv_jgf(String var1) {
        this.priv_kgf(var1);
        this.setEnabled(false);
    }

    private String priv_ege() {
        String s = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
        String s1 = String.valueOf(mc.world.getRegistryKey().getValue());
        return s + "@" + s1;
    }

    private void priv_qge(ClientPlayerEntity var1) {
        if (this.supplies.tool == -1) {
            this.priv_jgf("Put a pickaxe in your inventory");
        } else if (this.elytra.getValue() && this.supplies.change() && this.intValue8 < 3) {
            if (this.intValue >= this.intValue7
                && InventoryActions.ready(mc, var1)
                && InventoryActions.wear(mc, var1, this.supplies.spareElytra, this.supplies.hotbarRoom(var1))) {
                this.intValue8++;
                this.intValue7 = this.intValue + 15;
            }
        } else {
            if (!this.flag4) {
                this.flag4 = true;
                String s = this.supplies.words();
                this.priv_kgf("Ready: " + s);
            }

            if (this.rtpFirst.getValue()) {
                this.priv_rge();
            } else {
                this.priv_sge();
            }
        }
    }

    private void priv_lge(ClientPlayerEntity var1) {
        if (this.searchedArea != null && this.intValues != null) {
            this.priv_pge(var1);
            if (this.digDownTask.state() == DigDownTask.Mode_qw.IDLE) {
                this.digDownTask.down(var1, this.supplies, this.digY.getValue().intValue(), 3);
            }

            this.digDownTask.tick(mc, var1, this.supplies, this.botControls);
            if (this.digDownTask.state() == DigDownTask.Mode_qw.THERE) {
                this.digDownTask.stop();
                this.modeMf = AutoBaseFinder.Mode_mf.GO;
            } else if (this.digDownTask.state() == DigDownTask.Mode_qw.STUCK) {
                String s = this.digDownTask.why();
                this.digDownTask.stop();
                if (var1.getY() > 40.0) {
                    this.priv_hgf("Could not dig down: " + s);
                    this.priv_vge(this.searchedArea, this.intValues);
                    this.intValues = null;
                }

                this.modeMf = AutoBaseFinder.Mode_mf.GO;
            }
        } else {
            this.modeMf = AutoBaseFinder.Mode_mf.GO;
        }
    }

    private void priv_aage(ClientPlayerEntity var1) {
        BaseSites.Site basesites$site = this.site;
        if (basesites$site == null) {
            this.modeMf = AutoBaseFinder.Mode_mf.GO;
        } else {
            if (this.intValue - this.intValue3 > 2400) {
                this.pillarUpTask.stop(mc);
            }

            this.pillarUpTask.tick(mc, var1, this.supplies, this.digDownTask, this.botControls);
            if (!this.pillarUpTask.working()) {
                this.digDownTask.stop();
                boolean flagx = basesites$site.farmSize() > 0 && basesites$site.storage() == 0 && basesites$site.spawners() == 0;
                PillarUpTask.Finish pillaruptask$finish = this.pillarUpTask.finish(mc, basesites$site, flagx);
                this.modeMf = AutoBaseFinder.Mode_mf.GO;
                this.site = null;
                this.priv_bbge(basesites$site, pillaruptask$finish);
            }
        }
    }

    private void priv_ige() {
        String s = this.priv_ege();
        if (!s.equals(this.text)) {
            this.text = s;

            for (Vec3d vec3dx : this.findings.load(s)) {
                if (!this.priv_yge(vec3dx)) {
                    this.list.add(vec3dx);
                }
            }
        }
    }

    private boolean priv_yge(Vec3d var1) {
        for (Vec3d vec3dx : this.list) {
            if (vec3dx.distanceTo(var1) < 40.0) {
                return true;
            }
        }

        return false;
    }

    private void priv_zge(boolean var1) {
        this.botControls.keys(false, false, false, false, false, false);
        if (!var1 && this.rtpTask.state() != RtpTask.Mode_pn.LANDED) {
            this.rtpTask.send(mc, this.tpaReplies, this.command.getValue(), this.region.getValue());
            if (this.rtpTask.state() == RtpTask.Mode_pn.FAILED) {
                this.priv_jgf(this.rtpTask.why());
            }
        } else {
            this.priv_sge();
        }
    }

    private void priv_bgf() {
        this.botControls.keys(false, false, false, false, false, false);
        this.setHomeTask.tick(mc, this.tpaReplies, this.homeCommand.getValue());
        if (!this.setHomeTask.working()) {
            if (this.flag6) {
                this.flag6 = false;
                this.priv_rge();
            } else {
                this.priv_tgf();
            }
        }
    }

    private boolean priv_fge(int var1, int var2) {
        int i = Math.clamp((long)(this.digY.getValue().intValue() - mc.world.getBottomY() >> 4), 0, 3);
        return this.chunkSet.has(var1, i, var2);
    }

    private void priv_uge(Vec3d var1) {
        this.list.add(var1);
        if (mc.world != null) {
            this.findings.add(this.priv_ege(), var1);
        }
    }

    private void priv_oge(SearchedArea var1) {
        if (this.flag5) {
            this.flag5 = false;
        } else {
            var1.passed();
        }
    }

    private void priv_vge(SearchedArea var1, int[] var2) {
        if (this.flag5) {
            this.flag5 = false;
        } else {
            var1.blocked(var2);
        }
    }

    private void priv_hgf(String var1) {
        if (this.log.getValue()) {
            FinderReport.log("bases.txt", var1);
        }
    }

    private void priv_pge(ClientPlayerEntity var1) {
        BaseFinderEyes basefindereyes = this.baseFinderEyes;
        if (basefindereyes != null) {
            if (this.intValue % 8 == 0) {
                basefindereyes.look(mc.world, var1.getEntityPos(), this.chunkRect, null);
            }

            if (basefindereyes.drain(this.chunkSet) && this.searchedArea != null && this.intValue % 60 == 0) {
                this.searchedArea.known(this::priv_fge);
            }
        }
    }

    private boolean priv_nge(ClientPlayerEntity var1) {
        BaseFinderEyes basefindereyes = this.baseFinderEyes;
        if (basefindereyes == null) {
            return false;
        } else {
            for (BaseSites.Site basesites$site : basefindereyes.sites()) {
                if (basesites$site.qualifies(
                    this.minStorage.getValue().intValue(), this.bigBasesOnly.getValue(), this.farms.getValue(), this.loneSpawners.getValue()
                )) {
                    Vec3d vec3dx = new Vec3d(basesites$site.x(), basesites$site.y(), basesites$site.z());
                    if (!this.priv_yge(vec3dx) && !(vec3dx.distanceTo(var1.getEntityPos()) > 140.0)) {
                        this.digDownTask.stop();
                        this.flyTask.stop(mc);
                        this.site = basesites$site;
                        if (this.openChests.getValue()) {
                            this.pillarUpTask.begin(mc, var1, basesites$site, basefindereyes.spawners, this.chunkRect);
                            this.intValue3 = this.intValue;
                            this.modeMf = AutoBaseFinder.Mode_mf.PEEK;
                        } else {
                            this.priv_bbge(basesites$site, basesites$site.certain() ? PillarUpTask.Finish.WHOLE : PillarUpTask.Finish.UNSURE);
                        }

                        return true;
                    }
                }
            }

            return false;
        }
    }

    private void priv_cgf(String var1) {
        int j = this.intValue10;
        int i = this.intValue9;
        this.priv_kgf("Done here (" + var1 + "). Places: " + i + ", bases: " + j);
        this.priv_rge();
    }

    private void priv_bbge(BaseSites.Site var1, PillarUpTask.Finish var2) {
        Vec3d vec3dx = new Vec3d(var1.x(), var1.y(), var1.z());
        this.priv_uge(vec3dx);
        BlockPos blockpos = BlockPos.ofFloored(vec3dx);
        if (var2 == PillarUpTask.Finish.RAIDED) {
            String s = this.pillarUpTask.damage() == CrystalScan.Damage.CLEAR ? "looted" : this.pillarUpTask.damage().name().toLowerCase().replace('_', ' ');
            String s1 = FinderReport.coordinates(blockpos);
            this.priv_hgf("Raided base (" + s + ") at " + s1);
        } else if (var2 == PillarUpTask.Finish.WHOLE || var1.certain()) {
            this.priv_agf(var1, blockpos);
        }
    }

    private void priv_agf(BaseSites.Site var1, BlockPos var2) {
        this.intValue10++;
        this.vec3d = Vec3d.ofCenter(var2);
        int l = var1.nearbyStorage();
        int i1 = var1.spawners();
        String s3;
        if (var1.farmSize() > 0) {
            int i = var1.farmSize();
            s3 = ", farm of " + i;
        } else {
            s3 = "";
        }

        String s2 = FinderReport.coordinates(var2);
        String s = l + " storage, " + i1 + " spawners" + s3 + " at " + s2;
        FinderReport.announce("Auto Base Finder", s, this.notify.getValue());
        if (this.log.getValue()) {
            FinderReport.log("bases.txt", s);
        }

        if (this.waypoints.getValue()) {
            FinderReport.saveWaypoint("Base", var2, -1531075);
        }

        if (this.setHome.getValue()) {
            this.setHomeTask.begin("base");
            this.modeMf = AutoBaseFinder.Mode_mf.HOME;
        } else {
            this.priv_tgf();
        }
    }

    private void priv_tgf() {
        if (this.afterFind.is("Stop")) {
            int i = this.intValue10;
            this.priv_kgf("Base found, stopping. Bases: " + i);
            this.setEnabled(false);
        } else {
            this.priv_cgf("found a base");
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.tpaReplies.tick();
        this.intValue++;
        ClientPlayerEntity clientplayerentity = mc.player;
        if (clientplayerentity != null && mc.world != null) {
            boolean flagx = this.rtpTask.tick(mc, clientplayerentity);
            boolean flag1 = this.flag;
            this.flag = false;
            if (this.flag3) {
                this.botControls.take(false);
            } else {
                if (this.intValue % 5 == 0) {
                    this.supplies.read(clientplayerentity, true);
                }

                if (this.takeOver.getValue() && flag1 && this.modeMf != AutoBaseFinder.Mode_mf.READY && this.modeMf != AutoBaseFinder.Mode_mf.RTP) {
                    if (!this.flag2) {
                        this.flag2 = true;
                        this.priv_jge();
                        this.priv_kgf("You took over, going on in " + this.resumeAfter.getValue().intValue() + "s");
                    }

                    this.intValue5 = this.intValue + this.resumeAfter.getValue().intValue() * 20;
                }

                if (this.flag2) {
                    this.botControls.take(false);
                    if (this.intValue < this.intValue5) {
                        return;
                    }

                    this.flag2 = false;
                    this.priv_kgf("Going on");
                    if (this.modeMf == AutoBaseFinder.Mode_mf.PEEK || this.modeMf == AutoBaseFinder.Mode_mf.HOME || this.modeMf == AutoBaseFinder.Mode_mf.DOWN) {
                        this.modeMf = AutoBaseFinder.Mode_mf.GO;
                    }
                }

                this.botControls.take(true);
                if (flagx && this.modeMf != AutoBaseFinder.Mode_mf.RTP && this.modeMf != AutoBaseFinder.Mode_mf.READY) {
                    this.priv_jge();
                    this.priv_sge();
                } else {
                    AutoEatTask.Data_qg autoeattask$data_qg = new AutoEatTask.Data_qg(
                        (double)this.dangerHealth.getValue().floatValue(),
                        this.watchPlayers.getValue(),
                        this.playerBelowY0.getValue(),
                        (double)this.playerRange.getValue().floatValue(),
                        this.fightMobs.getValue()
                    );
                    if (!this.autoEatTask.tick(mc, clientplayerentity, this.supplies, autoeattask$data_qg, this.flyTask.flying(), this.botControls)) {
                        this.priv_kge();
                        if (this.isEnabled() && !this.flag3) {
                            switch (this.modeMf) {
                                case READY:
                                    this.priv_qge(clientplayerentity);
                                    break;
                                case RTP:
                                    this.priv_zge(flagx);
                                    break;
                                case LAND:
                                    this.priv_xge(clientplayerentity);
                                    break;
                                case GO:
                                    this.priv_wge(clientplayerentity);
                                    break;
                                case DOWN:
                                    this.priv_lge(clientplayerentity);
                                    break;
                                case PEEK:
                                    this.priv_aage(clientplayerentity);
                                    break;
                                case HOME:
                                    this.priv_bgf();
                            }
                        }
                    }
                }
            }
        } else {
            this.botControls.take(false);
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
        this.tpaReplies.reset();
        this.autoEatTask.reset();
        this.priv_jge();
        this.flag2 = false;
        this.flag3 = false;
    }

    private boolean priv_gge(ClientPlayerEntity var1, SearchedArea var2) {
        if (this.followClues.getValue() && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkfinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkfinder != null && chunkfinder.isEnabled()) {
                Vec3d vec3dx = var1.getEntityPos();
                BlockPos blockpos = null;
                double d0 = 220.0;

                for (BlockPos blockpos1 : chunkfinder.clueSpots().stream().sorted(Comparator.comparingDouble(var1x -> var1x.getSquaredDistance(vec3dx))).toList()) {
                    long i = (long)(blockpos1.getX() >> 4) << 32 ^ (long)(blockpos1.getZ() >> 4) & 4294967295L;
                    if (!this.set.contains(i) && var2.contains((double)blockpos1.getX(), (double)blockpos1.getZ())) {
                        double d1 = Math.hypot(
                            (double)blockpos1.getX() + 0.5 - vec3dx.x, (double)blockpos1.getZ() + 0.5 - vec3dx.z
                        );
                        if (!(d1 > d0) && !this.priv_yge(Vec3d.ofCenter(blockpos1))) {
                            blockpos = blockpos1;
                            this.set.add(i);
                            break;
                        }
                    }
                }

                if (blockpos == null) {
                    return false;
                } else {
                    this.intValues = new int[]{blockpos.getX(), blockpos.getZ()};
                    this.flag5 = true;
                    this.intValue4 = 0;
                    String s = FinderReport.coordinates(blockpos);
                    this.priv_hgf("Following a clue at " + s);
                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_jge();
        if (this.baseFinderEyes != null) {
            this.baseFinderEyes.stop();
        }

        this.baseFinderEyes = null;
        this.searchedArea = null;
        this.rtpTask.stop();
        this.botControls.take(false);
        if (this.flag7 && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkfinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkfinder != null && chunkfinder.isEnabled()) {
                chunkfinder.setEnabled(false);
            }
        }

        this.flag7 = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.modeMf = AutoBaseFinder.Mode_mf.READY;
        this.intValue9 = 0;
        this.intValue10 = 0;
        this.intValue8 = 0;
        this.intValue7 = 0;
        this.intValue5 = 0;
        this.intValue6 = 0;
        this.flag2 = false;
        this.flag3 = false;
        this.flag = false;
        this.flag4 = false;
        this.flag5 = false;
        this.flag6 = false;
        this.text = "";
        this.intValues = null;
        this.site = null;
        this.searchedArea = null;
        this.flag7 = false;
        if (this.followClues.getValue() && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkfinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkfinder != null && !chunkfinder.isEnabled()) {
                chunkfinder.setEnabled(true);
                this.flag7 = true;
            }
        }

        this.autoEatTask.reset();
        this.tpaReplies.reset();
        this.rtpTask.stop();
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_mf {
        READY,
        RTP,
        LAND,
        GO,
        DOWN,
        PEEK,
        HOME;
    }
}
