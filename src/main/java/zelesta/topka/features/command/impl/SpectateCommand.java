package zelesta.topka.features.command.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.player.BlockBreaker;

@Environment(EnvType.CLIENT)
public class SpectateCommand extends Command implements IMinecraft {
    private static final List<String> LIST = List.of("off", "next", "prev", "info");
    private static final int INT_VALUE = 2;
    private boolean flag = true;

    public SpectateCommand() {
        super("spec", ".spec [nick|id|off|next|prev|info]", "Possess an entity (client side only)");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] var1) {
        if (mc.player != null && mc.world != null) {
            if (var1.length != 0) {
                String s1 = var1[0].toLowerCase(Locale.ROOT);
                switch (s1) {
                    case "off":
                    case "stop":
                    case "exit":
                        if (!BlockBreaker.isActive()) {
                            ChatUtil.addChatMessage("§7You are not spectating anyone");
                            return;
                        }

                        this.priv_qbh();
                        break;
                    case "next":
                        this.priv_zbh(1);
                        break;
                    case "prev":
                        this.priv_zbh(-1);
                        break;
                    case "info":
                        this.priv_dbh();
                        break;
                    default:
                        Entity entity1 = this.priv_rbh(var1[0]);
                        if (entity1 == null) {
                            String s = var1[0];
                            ChatUtil.addChatMessage("§cNot found: §r" + s);
                            return;
                        }

                        this.priv_hbh(entity1);
                }
            } else if (BlockBreaker.isActive()) {
                this.priv_qbh();
            } else {
                Entity entity = mc.targetedEntity;
                if (entity != null && entity != mc.player) {
                    this.priv_hbh(entity);
                } else {
                    ChatUtil.addChatMessage("§7Look at an entity or specify a nick: §f.spec <nick>");
                }
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        String s = var1.toLowerCase(Locale.ROOT);
        Stream<String> stream = mc.world == null
            ? Stream.empty()
            : mc.world.getPlayers().stream().filter(var0 -> var0 != mc.player).map(var0 -> var0.getName().getString());
        return Stream.concat(stream, LIST.stream()).filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(s)).distinct().collect(Collectors.toList());
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (BlockBreaker.validate()) {
            ChatUtil.addChatMessage("§7Target lost, camera returned");
            this.flag = true;
        } else if (BlockBreaker.isActive()) {
            boolean flagx = BlockBreaker.isTerrainLoaded(BlockBreaker.getTarget());
            if (flagx != this.flag) {
                ChatUtil.addChatMessage(
                    flagx ? "§aTerrain around the target has loaded" : "§eTerrain around the target is not loaded, the server does not send those chunks"
                );
                this.flag = flagx;
            }
        }
    }

    private void priv_hbh(Entity var1) {
        if (var1 == mc.player) {
            ChatUtil.addChatMessage("§7No point in possessing yourself");
        } else if (!BlockBreaker.start(var1)) {
            ChatUtil.addChatMessage("§cFailed to possess");
        } else {
            this.flag = BlockBreaker.isTerrainLoaded(var1);
            String s2 = var1.getName().getString();
            int k = var1.getId();
            int l = (int)Math.sqrt(mc.player.squaredDistanceTo(var1));
            String s1 = this.priv_kbh(var1);
            ChatUtil.addChatMessage("§7Possessed §f" + s2 + " §8[" + k + "]§7, §f" + l + " §7blocks §8| §7terrain: " + s1);
            if (!this.flag) {
                ChatUtil.addChatMessage("§7The server does not send chunks at that point, they cannot be loaded from the client");
            }
        }
    }

    private void priv_zbh(int var1) {
        ArrayList arraylist = new ArrayList(
            mc.world
                .getPlayers()
                .stream()
                .filter(var0 -> var0 != mc.player)
                .sorted(Comparator.comparingDouble(var0 -> var0.squaredDistanceTo(mc.player)))
                .collect(Collectors.toList())
        );
        if (arraylist.isEmpty()) {
            ChatUtil.addChatMessage("§7Nobody nearby");
        } else {
            int i = arraylist.indexOf(BlockBreaker.getTarget());
            int j = i < 0 ? (var1 > 0 ? 0 : arraylist.size() - 1) : Math.floorMod(i + var1, arraylist.size());
            this.priv_hbh((Entity)arraylist.get(j));
        }
    }

    private void priv_qbh() {
        Entity entity = BlockBreaker.getTarget();
        BlockBreaker.stop();
        String s2;
        if (entity != null) {
            String s = entity.getName().getString();
            s2 = " from §f" + s;
        } else {
            s2 = "";
        }

        ChatUtil.addChatMessage("§7Camera returned" + s2);
    }

    private String priv_kbh(Entity var1) {
        int i = BlockBreaker.chunksInSquare(2);
        int j = BlockBreaker.loadedChunksAround(var1, 2);
        String s = j == i ? "§a" : (j == 0 ? "§c" : "§e");
        return s + j + "§7/§f" + i + " §7chunks";
    }

    private void priv_dbh() {
        Entity entity = BlockBreaker.getTarget();
        if (entity == null) {
            ChatUtil.addChatMessage("§7You are not spectating anyone");
        } else {
            String s2 = entity.getName().getString();
            int i = entity.getId();
            ChatUtil.addChatMessage("§7Target: §f" + s2 + " §8[" + i + "]");
            int i1 = (int)Math.sqrt(mc.player.squaredDistanceTo(entity));
            String s1 = this.priv_kbh(entity);
            ChatUtil.addChatMessage("§7Distance: §f" + i1 + " §8| §7terrain: " + s1);
            int j1 = mc.world.getChunkManager().getLoadedChunkCount();
            int l = (int)mc.worldRenderer.getViewDistance();
            ChatUtil.addChatMessage("§7Total client-side chunks: §f" + j1 + " §8| §7render: §f" + l);
        }
    }

    private Entity priv_rbh(String var1) {
        String s = var1.toLowerCase(Locale.ROOT);

        for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
            if (abstractclientplayerentity != mc.player && abstractclientplayerentity.getName().getString().equalsIgnoreCase(var1)) {
                return abstractclientplayerentity;
            }
        }

        for (AbstractClientPlayerEntity abstractclientplayerentity1 : mc.world.getPlayers()) {
            if (abstractclientplayerentity1 != mc.player && abstractclientplayerentity1.getName().getString().toLowerCase(Locale.ROOT).startsWith(s)) {
                return abstractclientplayerentity1;
            }
        }

        try {
            Entity entity = mc.world.getEntityById(Integer.parseInt(var1));
            if (entity != null && entity != mc.player) {
                return entity;
            }
        } catch (NumberFormatException var5) {
        }

        for (Entity entity1 : mc.world.getEntities()) {
            if (entity1 != mc.player && entity1.getName().getString().toLowerCase(Locale.ROOT).startsWith(s)) {
                return entity1;
            }
        }

        return null;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        BlockBreaker.reset();
        this.flag = true;
    }
}
