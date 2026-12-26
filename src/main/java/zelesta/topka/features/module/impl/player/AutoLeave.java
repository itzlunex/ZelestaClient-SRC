package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.other.SimpleTimer;

@ModuleInfo(
    name = "Auto Leave",
    desc = "Leaves on danger",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoLeave extends Module {
    public final ModeSetting leaveMode = new ModeSetting(this, "Command", "/hub", "/spawn", "/darena", "Custom", "Disconnect");
    public final StringSetting customCommand = new StringSetting(this, "Custom command", "/warp pvp").setVisible(() -> this.leaveMode.is("Custom"));
    public final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    public final BooleanSetting onLowHealth = new BooleanSetting(this, "Low health", false);
    public final NumberSetting healthThreshold = new NumberSetting(this, "Health threshold", 6.0F, 1.0F, 20.0F, 0.5F).setVisible(this.onLowHealth::getValue);
    public final BooleanSetting onPlayerNearby = new BooleanSetting(this, "Nearby player", true);
    public final NumberSetting playerRange = new NumberSetting(this, "Player distance", 20.0F, 10.0F, 50.0F, 1.0F);
    public final BooleanSetting onPvpEnd = new BooleanSetting(this, "PvP ended", false);
    public final BooleanSetting onCrystal = new BooleanSetting(this, "End crystal nearby", false);
    public final NumberSetting crystalDistance = new NumberSetting(this, "Crystal distance", 4.0F, 1.0F, 16.0F, 0.5F).setVisible(this.onCrystal::getValue);
    public final BooleanSetting onTnt = new BooleanSetting(this, "TNT nearby", false);
    public final NumberSetting tntDistance = new NumberSetting(this, "TNT distance", 6.0F, 1.0F, 16.0F, 0.5F).setVisible(this.onTnt::getValue);
    public final NumberSetting tntFuse = new NumberSetting(this, "Max TNT fuse", 40.0F, 0.0F, 80.0F, 5.0F).setVisible(this.onTnt::getValue);
    private final SimpleTimer simpleTimer = new SimpleTimer();
    private boolean flag = false;
    private boolean flag2 = false;
    private int intValue = 0;
    private boolean flag3 = false;
    private static final long LONG_VALUE = 5000L;
    private static final long LONG_VALUE_2 = 10000L;
    private long longValue = 0L;

    public static AutoLeave get() {
        return Modules.get(AutoLeave.class);
    }

    private void priv_xgg(String var1) {
        this.simpleTimer.reset();
        this.longValue = System.currentTimeMillis();
        String s = this.leaveMode.getValue();
        ChatUtil.addChatMessage("§e[AutoLeave] §c" + var1 + " §7→ §a" + s);
        switch (s) {
            case "/hub":
                mc.player.networkHandler.sendChatCommand("hub");
                this.flag2 = true;
                break;
            case "/spawn":
                mc.player.networkHandler.sendChatCommand("spawn");
                this.flag2 = true;
                break;
            case "/darena":
                mc.player.networkHandler.sendChatCommand("darena");
                this.flag = true;
                this.intValue = 0;
                break;
            case "Custom":
                String s1 = this.customCommand.getValue().trim();
                if (s1.startsWith("/")) {
                    mc.player.networkHandler.sendChatCommand(s1.substring(1));
                } else if (!s1.isEmpty()) {
                    mc.player.networkHandler.sendChatMessage(s1);
                }

                this.flag2 = true;
                break;
            case "Disconnect":
                mc.world.disconnect(Text.literal("AutoLeave"));
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.flag2 && !this.leaveMode.is("/darena")) {
                double d0 = Math.abs(mc.player.getX());
                double d1 = Math.abs(mc.player.getZ());
                if (d0 <= 5.0 && d1 <= 5.0) {
                    ChatUtil.addChatMessage("§e[AutoLeave] §aTeleport successful, disabling.");
                    this.flag2 = false;
                    this.setEnabled(false);
                    return;
                }
            }

            if (this.flag) {
                this.intValue++;
                if (mc.currentScreen instanceof GenericContainerScreen genericcontainerscreen) {
                    GenericContainerScreenHandler genericcontainerscreenhandler = (GenericContainerScreenHandler)genericcontainerscreen.getScreenHandler();
                    int i = genericcontainerscreenhandler.getRows() * 9;

                    for (int j = 0; j < i; j++) {
                        Slot slot = genericcontainerscreenhandler.getSlot(j);
                        if (slot.hasStack() && slot.getStack().getItem() == Items.PUFFERFISH) {
                            mc.interactionManager.clickSlot(genericcontainerscreenhandler.syncId, j, 0, SlotActionType.PICKUP, mc.player);
                            this.flag = false;
                            this.intValue = 0;
                            return;
                        }
                    }

                    if (this.intValue > 40) {
                        this.flag = false;
                        this.intValue = 0;
                    }
                } else if (this.intValue > 60) {
                    this.flag = false;
                    this.intValue = 0;
                }
            } else if (System.currentTimeMillis() - this.longValue >= 10000L && this.simpleTimer.hasTimePassed(5000L)) {
                boolean flagx = false;
                String s = "";
                if (this.onLowHealth.getValue() && mc.player.getHealth() + mc.player.getAbsorptionAmount() <= this.healthThreshold.getValue()) {
                    flagx = true;
                    s = "Low health";
                }

                if (this.onPlayerNearby.getValue()) {
                    float f = this.playerRange.getValue();

                    for (PlayerEntity playerentity : mc.world.getPlayers()) {
                        if (playerentity != mc.player
                            && playerentity.isAlive()
                            && (!this.ignoreFriends.getValue() || !Client.get().friendManager().isFriend(playerentity.getName().getString()))) {
                            double d2 = (double)mc.player.distanceTo(playerentity);
                            if (d2 <= (double)f) {
                                flagx = true;
                                s = "Player " + playerentity.getName().getString() + " nearby (" + (int)d2 + "m)";
                                break;
                            }
                        }
                    }
                }

                boolean flag1 = ServerUtil.isPvp();
                boolean flag2x = this.flag3 && !flag1;
                this.flag3 = flag1;
                if (!flagx && this.onPvpEnd.getValue() && flag2x) {
                    flagx = true;
                    s = "PvP ended";
                }

                if (!flagx && this.onCrystal.getValue()) {
                    double d3 = (double)this.crystalDistance.getValue().floatValue();

                    for (EndCrystalEntity endcrystalentity : mc.world.getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(d3), var0 -> true)) {
                        if ((double)mc.player.distanceTo(endcrystalentity) <= d3) {
                            flagx = true;
                            s = "End crystal nearby";
                            break;
                        }
                    }
                }

                if (!flagx && this.onTnt.getValue()) {
                    double d4 = (double)this.tntDistance.getValue().floatValue();

                    for (TntEntity tntentity : mc.world
                        .getEntitiesByClass(TntEntity.class, mc.player.getBoundingBox().expand(d4), var0 -> var0.getFuse() >= 0)) {
                        if ((double)mc.player.distanceTo(tntentity) <= d4 && tntentity.getFuse() <= this.tntFuse.getValue().intValue()) {
                            flagx = true;
                            s = "TNT nearby";
                            break;
                        }
                    }
                }

                if (flagx) {
                    this.priv_xgg(s);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        if (this.flag2) {
            this.flag2 = false;
            this.setEnabled(false);
        }

        this.flag = false;
        this.intValue = 0;
        this.flag3 = false;
    }

    @Override
    public void onDisable() {
        this.flag = false;
        this.intValue = 0;
        this.flag2 = false;
        this.flag3 = false;
        super.onDisable();
    }
}
