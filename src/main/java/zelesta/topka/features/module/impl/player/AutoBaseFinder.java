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
    private static final int INT_VALUE_70 = -1531075;
    private static final int INT_VALUE_71 = 40;
    private static final int INT_VALUE_72 = 15;
    private static final int INT_VALUE_73 = 2400;
    private static final int INT_VALUE_74 = 5;
    private static final int INT_VALUE_75 = 8;
    private static final int INT_VALUE_76 = 60;
    private static final double DOUBLE_VALUE_94 = 40.0;
    private static final double DOUBLE_VALUE_95 = 140.0;
    private static final double DOUBLE_VALUE_96 = 8.0;
    private static final double DOUBLE_VALUE_97 = 220.0;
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
    private final List<Vec3d> list7 = new ArrayList<>();
    private final Set<Long> set6 = new HashSet<>();
    private final BlockListFile findings = new BlockListFile(ConfigPaths.MODULES.resolve("findings").resolve("judged.txt"));
    private AutoBaseFinder.Mode_mf go = AutoBaseFinder.Mode_mf.READY;
    private BaseFinderEyes baseFinderEyes;
    private SearchedArea searchedArea;
    private ChunkRect chunkRect;
    private int[] intValues;
    private BaseSites.Site site;
    private Vec3d vec3d3;
    private int intValue81;
    private int intValue82;
    private int intValue83;
    private int intValue84;
    private int intValue85;
    private int intValue86;
    private int intValue87;
    private int intValue88;
    private int intValue89;
    private int intValue90;
    private boolean flag96;
    private boolean flag97;
    private boolean flag98;
    private boolean flag99;
    private boolean flag100;
    private boolean flag101;
    private boolean flag102;
    private String text = "";

    public AutoBaseFinder() {
        new ButtonSetting(this, "Open bases.txt", () -> FinderReport.openLog("bases.txt"));
        new ButtonSetting(this, "Forget Findings", () -> {
            this.list7.clear();
            this.findings.clear();
            this.text = "";
        });
        ClientReceiveMessageEvents.GAME.register(this::onChatMessage);
        ClientReceiveMessageEvents.GAME_CANCELED.register(this::onChatMessage);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        PlayerInput input = moveInputEvent.getInput();
        if (input != null
            && (input.forward() || input.backward() || input.left() || input.right() || input.jump())) {
            this.flag96 = true;
        }

        this.botControls.apply(moveInputEvent);
    }

    private void onChatMessage(Text text, boolean var2) {
        if (!var2 && this.isEnabled()) {
            String s = text.getString().toLowerCase().strip();
            this.rtpTask.heard(s);
            this.setHomeTask.heard(s);
        }
    }

    private void beginLanding() {
        this.rtpTask.stop();
        this.intValue82 = this.intValue81;
        this.go = AutoBaseFinder.Mode_mf.LAND;
    }

    private void handleAlarms() {
        for (AutoEatTask.Alarm alarm : this.autoEatTask.alarms()) {
            if (alarm == AutoEatTask.Alarm.PLAYER) {
                String playerCloseBy = this.playerCloseBy.getValue();
                String who = this.autoEatTask.who();
                this.handleDanger(playerCloseBy, "Player " + who + " is close");
            } else {
                String whenInDanger = this.whenInDanger.getValue();
                String s1 = alarm.name().toLowerCase();
                this.handleDanger(whenInDanger, s1 + " alarm");
            }
        }
    }

    private void tickTravel(ClientPlayerEntity player, SearchedArea searchedArea, BaseFinderEyes baseFinderEyes, int[] var4) {
        if (this.digDownTask.state() == DigDownTask.Mode_qw.IDLE && this.intValue84 == 0) {
            this.digDownTask.to(player, this.supplies, var4[0], this.digY.getValue().intValue(), var4[1], 3);
        }

        this.digDownTask.tick(mc, player, this.supplies, this.botControls);
        if (this.digDownTask.state() == DigDownTask.Mode_qw.THERE) {
            this.digDownTask.stop();
            this.intValue84 = this.intValue81 + 15;
        } else if (this.digDownTask.state() == DigDownTask.Mode_qw.STUCK) {
            int blockX = player.getBlockX();
            int blockY = player.getBlockY();
            int blockZ = player.getBlockZ();
            String why = this.digDownTask.why();
            this.writeLog("Tunnel stopped at " + blockX + ", " + blockY + ", " + blockZ + ": " + why);
            searchedArea.see(player.getX(), player.getZ(), baseFinderEyes.radius());
            this.markBlocked(searchedArea, var4);
            this.digDownTask.stop();
            this.intValues = null;
            return;
        }

        if (this.intValue84 != 0) {
            this.botControls.keys(false, false, false, false, false, false);
            if (this.intValue81 >= this.intValue84) {
                searchedArea.see(player.getX(), player.getZ(), baseFinderEyes.radius());
                this.markPassed(searchedArea);
                this.intValues = null;
                this.intValue84 = 0;
            }
        }
    }

    private void stopTasks() {
        if (mc.player != null) {
            this.autoEatTask.stop(mc);
        }

        this.digDownTask.stop();
        this.flyTask.stop(mc);
        this.pillarUpTask.stop(mc);
        this.setHomeTask.stop();
        this.flag101 = false;
        this.flag100 = false;
        this.intValues = null;
        this.site = null;
    }

    private void notifyUser(String text) {
        ChatUtil.addChatMessage("[Auto Base Finder] " + text);
        if (this.notify.getValue()) {
            ModuleToast.show(ModuleToast.Kind.INFO, "Auto Base Finder", text);
        }
    }

    private void planNextTarget(ClientPlayerEntity player) {
        SearchedArea searchedArea = this.searchedArea;
        BaseFinderEyes baseFinderEyes = this.baseFinderEyes;
        if (searchedArea != null && baseFinderEyes != null) {
            this.scanSurroundings(player);
            if (this.intValue81 % 60 == 0) {
                searchedArea.known(this::isScannedAt);
            }

            if (!this.selectSite(player)) {
                if (this.intValues == null && !this.followClue(player, searchedArea)) {
                    this.intValues = searchedArea.next(player.getX(), player.getZ(), baseFinderEyes.radius());
                    this.intValue84 = 0;
                    if (this.intValues == null || searchedArea.done() >= 0.985) {
                        this.onAreaDone("area searched");
                        return;
                    }
                }

                int[] aint = this.intValues;
                boolean flagx = player.getY() <= (double)this.digY.getValue().floatValue() + 10.0;
                if (flagx) {
                    this.tickTravel(player, searchedArea, baseFinderEyes, aint);
                } else {
                    double length = Math.hypot((double)aint[0] + 0.5 - player.getX(), (double)aint[1] + 0.5 - player.getZ());
                    if (length <= 8.0) {
                        this.flyTask.stop(mc);
                        this.go = AutoBaseFinder.Mode_mf.DOWN;
                    } else {
                        if (this.flyTask.state() == FlyTask.Mode_rb.IDLE) {
                            this.flyTask.pace(this.pace.getValue());
                            this.flyTask.to(mc, player, this.supplies, this.elytra.getValue(), (double)aint[0] + 0.5, (double)aint[1] + 0.5, 6.0);
                        }

                        this.flyTask.tick(mc, player, this.supplies, this.botControls);
                        if (this.flyTask.state() == FlyTask.Mode_rb.THERE) {
                            this.flyTask.stop(mc);
                            this.go = AutoBaseFinder.Mode_mf.DOWN;
                        } else if (this.flyTask.state() == FlyTask.Mode_rb.FAILED) {
                            int k = aint[0];
                            int l = aint[1];
                            String why = this.flyTask.why();
                            this.writeLog("Could not reach " + k + ", " + l + ": " + why);
                            this.markBlocked(searchedArea, aint);
                            this.flyTask.stop(mc);
                            this.intValues = null;
                        }
                    }
                }
            }
        } else {
            this.beginLanding();
        }
    }

    private void handleDanger(String whenInDanger, String text) {
        if (this.intValue81 >= this.intValue86 && !whenInDanger.equals("Go on")) {
            boolean flagx = whenInDanger.equals("RTP away") || whenInDanger.equals("Home, then RTP away");
            if (!flagx || this.go != AutoBaseFinder.Mode_mf.RTP && this.go != AutoBaseFinder.Mode_mf.READY) {
                this.intValue86 = this.intValue81 + 200;
                switch (whenInDanger) {
                    case "Log out":
                        this.notifyUser(text + ", logging out");
                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler().getConnection().disconnect(Text.literal("Auto Base Finder: " + text));
                        }

                        this.setEnabled(false);
                        break;
                    case "Pause":
                        this.notifyUser(text + ", paused. Turn the module off and on to go on");
                        this.stopTasks();
                        this.flag98 = true;
                        break;
                    case "Home, then RTP away":
                        this.notifyUser(text + ", setting a home and leaving");
                        this.stopTasks();
                        this.botControls.keys(false, false, false, false, false, false);
                        this.setHomeTask.begin("escape");
                        this.flag101 = true;
                        this.go = AutoBaseFinder.Mode_mf.HOME;
                        break;
                    default:
                        this.notifyUser(text + ", leaving");
                        this.beginRtp();
                }
            }
        }
    }

    private void tickLanding(ClientPlayerEntity player) {
        this.botControls.keys(false, false, false, false, false, false);
        if (this.intValue81 - this.intValue82 >= 40) {
            if (this.baseFinderEyes != null) {
                this.baseFinderEyes.stop();
            }

            this.baseFinderEyes = new BaseFinderEyes();
            this.chunkSet.world(mc.world.getRegistryKey().getValue().toString());
            this.loadKnownBases();
            this.set6.clear();
            this.flag100 = false;
            this.chunkRect = ChunkRect.here(mc);
            int areaRadius = this.areaRadius.getValue().intValue();
            int blockX = player.getBlockX();
            int blockZ = player.getBlockZ();
            SearchedArea.Clip clip = new SearchedArea.Clip(blockX - areaRadius, blockZ - areaRadius, blockX + areaRadius, blockZ + areaRadius);
            if (this.chunkRect != null) {
                clip = this.chunkRect.clip(clip);
            }

            if (clip == null) {
                this.notifyUser("This spot is outside the world border");
                this.beginRtp();
            } else {
                this.searchedArea = new SearchedArea(List.of(clip));
                this.searchedArea.lay(this.baseFinderEyes.radius(), player.getX(), player.getZ());
                this.searchedArea.known(this::isScannedAt);
                this.intValue89++;
                this.intValues = null;
                this.go = AutoBaseFinder.Mode_mf.GO;
            }
        }
    }

    private void beginRtp() {
        this.stopTasks();
        this.botControls.keys(false, false, false, false, false, false);
        this.rtpTask.begin();
        this.go = AutoBaseFinder.Mode_mf.RTP;
    }

    private void stopWithMessage(String renderer) {
        this.notifyUser(renderer);
        this.setEnabled(false);
    }

    private String worldKey() {
        String address = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
        String s1 = String.valueOf(mc.world.getRegistryKey().getValue());
        return address + "@" + s1;
    }

    private void tickPrepare(ClientPlayerEntity player) {
        if (this.supplies.tool == -1) {
            this.stopWithMessage("Put a pickaxe in your inventory");
        } else if (this.elytra.getValue() && this.supplies.change() && this.intValue88 < 3) {
            if (this.intValue81 >= this.intValue87
                && InventoryActions.ready(mc, player)
                && InventoryActions.wear(mc, player, this.supplies.spareElytra, this.supplies.hotbarRoom(player))) {
                this.intValue88++;
                this.intValue87 = this.intValue81 + 15;
            }
        } else {
            if (!this.flag99) {
                this.flag99 = true;
                String words = this.supplies.words();
                this.notifyUser("Ready: " + words);
            }

            if (this.rtpFirst.getValue()) {
                this.beginRtp();
            } else {
                this.beginLanding();
            }
        }
    }

    private void tickDigDown(ClientPlayerEntity player) {
        if (this.searchedArea != null && this.intValues != null) {
            this.scanSurroundings(player);
            if (this.digDownTask.state() == DigDownTask.Mode_qw.IDLE) {
                this.digDownTask.down(player, this.supplies, this.digY.getValue().intValue(), 3);
            }

            this.digDownTask.tick(mc, player, this.supplies, this.botControls);
            if (this.digDownTask.state() == DigDownTask.Mode_qw.THERE) {
                this.digDownTask.stop();
                this.go = AutoBaseFinder.Mode_mf.GO;
            } else if (this.digDownTask.state() == DigDownTask.Mode_qw.STUCK) {
                String why = this.digDownTask.why();
                this.digDownTask.stop();
                if (player.getY() > 40.0) {
                    this.writeLog("Could not dig down: " + why);
                    this.markBlocked(this.searchedArea, this.intValues);
                    this.intValues = null;
                }

                this.go = AutoBaseFinder.Mode_mf.GO;
            }
        } else {
            this.go = AutoBaseFinder.Mode_mf.GO;
        }
    }

    private void tickSiteVisit(ClientPlayerEntity player) {
        BaseSites.Site site = this.site;
        if (site == null) {
            this.go = AutoBaseFinder.Mode_mf.GO;
        } else {
            if (this.intValue81 - this.intValue83 > 2400) {
                this.pillarUpTask.stop(mc);
            }

            this.pillarUpTask.tick(mc, player, this.supplies, this.digDownTask, this.botControls);
            if (!this.pillarUpTask.working()) {
                this.digDownTask.stop();
                boolean flagx = site.farmSize() > 0 && site.storage() == 0 && site.spawners() == 0;
                PillarUpTask.Finish finish = this.pillarUpTask.finish(mc, site, flagx);
                this.go = AutoBaseFinder.Mode_mf.GO;
                this.site = null;
                this.finishSite(site, finish);
            }
        }
    }

    private void loadKnownBases() {
        String worldKey = this.worldKey();
        if (!worldKey.equals(this.text)) {
            this.text = worldKey;

            for (Vec3d vec : this.findings.load(worldKey)) {
                if (!this.isNearKnownBase(vec)) {
                    this.list7.add(vec);
                }
            }
        }
    }

    private boolean isNearKnownBase(Vec3d vec) {
        for (Vec3d vec2 : this.list7) {
            if (vec2.distanceTo(vec) < 40.0) {
                return true;
            }
        }

        return false;
    }

    private void tickRtp(boolean var1) {
        this.botControls.keys(false, false, false, false, false, false);
        if (!var1 && this.rtpTask.state() != RtpTask.Mode_pn.LANDED) {
            this.rtpTask.send(mc, this.tpaReplies, this.command.getValue(), this.region.getValue());
            if (this.rtpTask.state() == RtpTask.Mode_pn.FAILED) {
                this.stopWithMessage(this.rtpTask.why());
            }
        } else {
            this.beginLanding();
        }
    }

    private void tickSetHome() {
        this.botControls.keys(false, false, false, false, false, false);
        this.setHomeTask.tick(mc, this.tpaReplies, this.homeCommand.getValue());
        if (!this.setHomeTask.working()) {
            if (this.flag101) {
                this.flag101 = false;
                this.beginRtp();
            } else {
                this.afterBaseFound();
            }
        }
    }

    private boolean isScannedAt(int var1, int var2) {
        int clamped = Math.clamp((long)(this.digY.getValue().intValue() - mc.world.getBottomY() >> 4), 0, 3);
        return this.chunkSet.has(var1, clamped, var2);
    }

    private void rememberBase(Vec3d vec) {
        this.list7.add(vec);
        if (mc.world != null) {
            this.findings.add(this.worldKey(), vec);
        }
    }

    private void markPassed(SearchedArea searchedArea) {
        if (this.flag100) {
            this.flag100 = false;
        } else {
            searchedArea.passed();
        }
    }

    private void markBlocked(SearchedArea searchedArea, int[] var2) {
        if (this.flag100) {
            this.flag100 = false;
        } else {
            searchedArea.blocked(var2);
        }
    }

    private void writeLog(String renderer) {
        if (this.log.getValue()) {
            FinderReport.log("bases.txt", renderer);
        }
    }

    private void scanSurroundings(ClientPlayerEntity player) {
        BaseFinderEyes baseFinderEyes = this.baseFinderEyes;
        if (baseFinderEyes != null) {
            if (this.intValue81 % 8 == 0) {
                baseFinderEyes.look(mc.world, player.getEntityPos(), this.chunkRect, null);
            }

            if (baseFinderEyes.drain(this.chunkSet) && this.searchedArea != null && this.intValue81 % 60 == 0) {
                this.searchedArea.known(this::isScannedAt);
            }
        }
    }

    private boolean selectSite(ClientPlayerEntity player) {
        BaseFinderEyes baseFinderEyes = this.baseFinderEyes;
        if (baseFinderEyes == null) {
            return false;
        } else {
            for (BaseSites.Site site : baseFinderEyes.sites()) {
                if (site.qualifies(
                    this.minStorage.getValue().intValue(), this.bigBasesOnly.getValue(), this.farms.getValue(), this.loneSpawners.getValue()
                )) {
                    Vec3d vec = new Vec3d(site.x(), site.y(), site.z());
                    if (!this.isNearKnownBase(vec) && !(vec.distanceTo(player.getEntityPos()) > 140.0)) {
                        this.digDownTask.stop();
                        this.flyTask.stop(mc);
                        this.site = site;
                        if (this.openChests.getValue()) {
                            this.pillarUpTask.begin(mc, player, site, baseFinderEyes.spawners, this.chunkRect);
                            this.intValue83 = this.intValue81;
                            this.go = AutoBaseFinder.Mode_mf.PEEK;
                        } else {
                            this.finishSite(site, site.certain() ? PillarUpTask.Finish.WHOLE : PillarUpTask.Finish.UNSURE);
                        }

                        return true;
                    }
                }
            }

            return false;
        }
    }

    private void onAreaDone(String text) {
        int j = this.intValue90;
        int i = this.intValue89;
        this.notifyUser("Done here (" + text + "). Places: " + i + ", bases: " + j);
        this.beginRtp();
    }

    private void finishSite(BaseSites.Site site, PillarUpTask.Finish finish) {
        Vec3d vec = new Vec3d(site.x(), site.y(), site.z());
        this.rememberBase(vec);
        BlockPos pos = BlockPos.ofFloored(vec);
        if (finish == PillarUpTask.Finish.RAIDED) {
            String s = this.pillarUpTask.damage() == CrystalScan.Damage.CLEAR ? "looted" : this.pillarUpTask.damage().name().toLowerCase().replace('_', ' ');
            String s1 = FinderReport.coordinates(pos);
            this.writeLog("Raided base (" + s + ") at " + s1);
        } else if (finish == PillarUpTask.Finish.WHOLE || site.certain()) {
            this.reportBase(site, pos);
        }
    }

    private void reportBase(BaseSites.Site site, BlockPos pos) {
        this.intValue90++;
        this.vec3d3 = Vec3d.ofCenter(pos);
        int l = site.nearbyStorage();
        int i1 = site.spawners();
        String s3;
        if (site.farmSize() > 0) {
            int i = site.farmSize();
            s3 = ", farm of " + i;
        } else {
            s3 = "";
        }

        String s2 = FinderReport.coordinates(pos);
        String renderer = l + " storage, " + i1 + " spawners" + s3 + " at " + s2;
        FinderReport.announce("Auto Base Finder", renderer, this.notify.getValue());
        if (this.log.getValue()) {
            FinderReport.log("bases.txt", renderer);
        }

        if (this.waypoints.getValue()) {
            FinderReport.saveWaypoint("Base", pos, -1531075);
        }

        if (this.setHome.getValue()) {
            this.setHomeTask.begin("base");
            this.go = AutoBaseFinder.Mode_mf.HOME;
        } else {
            this.afterBaseFound();
        }
    }

    private void afterBaseFound() {
        if (this.afterFind.is("Stop")) {
            int i = this.intValue90;
            this.notifyUser("Base found, stopping. Bases: " + i);
            this.setEnabled(false);
        } else {
            this.onAreaDone("found a base");
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.tpaReplies.tick();
        this.intValue81++;
        ClientPlayerEntity player = mc.player;
        if (player != null && mc.world != null) {
            boolean flagx = this.rtpTask.tick(mc, player);
            boolean flag1 = this.flag96;
            this.flag96 = false;
            if (this.flag98) {
                this.botControls.take(false);
            } else {
                if (this.intValue81 % 5 == 0) {
                    this.supplies.read(player, true);
                }

                if (this.takeOver.getValue() && flag1 && this.go != AutoBaseFinder.Mode_mf.READY && this.go != AutoBaseFinder.Mode_mf.RTP) {
                    if (!this.flag97) {
                        this.flag97 = true;
                        this.stopTasks();
                        this.notifyUser("You took over, going on in " + this.resumeAfter.getValue().intValue() + "s");
                    }

                    this.intValue85 = this.intValue81 + this.resumeAfter.getValue().intValue() * 20;
                }

                if (this.flag97) {
                    this.botControls.take(false);
                    if (this.intValue81 < this.intValue85) {
                        return;
                    }

                    this.flag97 = false;
                    this.notifyUser("Going on");
                    if (this.go == AutoBaseFinder.Mode_mf.PEEK || this.go == AutoBaseFinder.Mode_mf.HOME || this.go == AutoBaseFinder.Mode_mf.DOWN) {
                        this.go = AutoBaseFinder.Mode_mf.GO;
                    }
                }

                this.botControls.take(true);
                if (flagx && this.go != AutoBaseFinder.Mode_mf.RTP && this.go != AutoBaseFinder.Mode_mf.READY) {
                    this.stopTasks();
                    this.beginLanding();
                } else {
                    AutoEatTask.Data_qg data = new AutoEatTask.Data_qg(
                        (double)this.dangerHealth.getValue().floatValue(),
                        this.watchPlayers.getValue(),
                        this.playerBelowY0.getValue(),
                        (double)this.playerRange.getValue().floatValue(),
                        this.fightMobs.getValue()
                    );
                    if (!this.autoEatTask.tick(mc, player, this.supplies, data, this.flyTask.flying(), this.botControls)) {
                        this.handleAlarms();
                        if (this.isEnabled() && !this.flag98) {
                            switch (this.go) {
                                case READY:
                                    this.tickPrepare(player);
                                    break;
                                case RTP:
                                    this.tickRtp(flagx);
                                    break;
                                case LAND:
                                    this.tickLanding(player);
                                    break;
                                case GO:
                                    this.planNextTarget(player);
                                    break;
                                case DOWN:
                                    this.tickDigDown(player);
                                    break;
                                case PEEK:
                                    this.tickSiteVisit(player);
                                    break;
                                case HOME:
                                    this.tickSetHome();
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
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend()) {
            this.tpaReplies.packetSent(packetEvent.getPacket());
        } else {
            this.tpaReplies.packetReceived(packetEvent.getPacket());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.tpaReplies.reset();
        this.autoEatTask.reset();
        this.stopTasks();
        this.flag97 = false;
        this.flag98 = false;
    }

    private boolean followClue(ClientPlayerEntity player, SearchedArea searchedArea) {
        if (this.followClues.getValue() && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkFinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkFinder != null && chunkFinder.isEnabled()) {
                Vec3d entityPos = player.getEntityPos();
                BlockPos lastFinding = null;
                double d0 = 220.0;

                for (BlockPos pos : chunkFinder.clueSpots().stream().sorted(Comparator.comparingDouble(pos2 -> pos2.getSquaredDistance(entityPos))).toList()) {
                    long i = (long)(pos.getX() >> 4) << 32 ^ (long)(pos.getZ() >> 4) & 4294967295L;
                    if (!this.set6.contains(i) && searchedArea.contains((double)pos.getX(), (double)pos.getZ())) {
                        double length = Math.hypot(
                            (double)pos.getX() + 0.5 - entityPos.x, (double)pos.getZ() + 0.5 - entityPos.z
                        );
                        if (!(length > d0) && !this.isNearKnownBase(Vec3d.ofCenter(pos))) {
                            lastFinding = pos;
                            this.set6.add(i);
                            break;
                        }
                    }
                }

                if (lastFinding == null) {
                    return false;
                } else {
                    this.intValues = new int[]{lastFinding.getX(), lastFinding.getZ()};
                    this.flag100 = true;
                    this.intValue84 = 0;
                    String s = FinderReport.coordinates(lastFinding);
                    this.writeLog("Following a clue at " + s);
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
        this.stopTasks();
        if (this.baseFinderEyes != null) {
            this.baseFinderEyes.stop();
        }

        this.baseFinderEyes = null;
        this.searchedArea = null;
        this.rtpTask.stop();
        this.botControls.take(false);
        if (this.flag102 && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkFinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkFinder != null && chunkFinder.isEnabled()) {
                chunkFinder.setEnabled(false);
            }
        }

        this.flag102 = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.go = AutoBaseFinder.Mode_mf.READY;
        this.intValue89 = 0;
        this.intValue90 = 0;
        this.intValue88 = 0;
        this.intValue87 = 0;
        this.intValue85 = 0;
        this.intValue86 = 0;
        this.flag97 = false;
        this.flag98 = false;
        this.flag96 = false;
        this.flag99 = false;
        this.flag100 = false;
        this.flag101 = false;
        this.text = "";
        this.intValues = null;
        this.site = null;
        this.searchedArea = null;
        this.flag102 = false;
        if (this.followClues.getValue() && Client.get() != null && Client.get().moduleManager() != null) {
            ChunkFinder chunkFinder = Client.get().moduleManager().get(ChunkFinder.class);
            if (chunkFinder != null && !chunkFinder.isEnabled()) {
                chunkFinder.setEnabled(true);
                this.flag102 = true;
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
