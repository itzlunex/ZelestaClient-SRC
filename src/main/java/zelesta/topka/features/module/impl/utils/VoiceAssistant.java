package zelesta.topka.features.module.impl.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.boot.BootManager;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Voice Assistant",
    desc = "Voice event callouts",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class VoiceAssistant extends Module {
    private static final String[] TEXTS = new String[]{"kill1", "kill2", "kill3", "kill4"};
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final long LONG_VALUE = 4000L;
    private static final long LONG_VALUE_2 = 2500L;
    private static final double DOUBLE_VALUE = 144.0;
    private static final long LONG_VALUE_3 = 2500L;
    private static final long LONG_VALUE_4 = 2500L;
    private static final long LONG_VALUE_5 = 300L;
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 5;
    private static final Pattern PATTERN = Pattern.compile("([\\w*.]{2,16})\\s*(?:->|→|»|>>|➜)\\s*([^\\s\\]):]+)\\s*[\\]):]");
    private static final Pattern PATTERN_2 = Pattern.compile(
        "whispers to you|whispers:|шепчет (?:вам|тебе)|szepcze do ciebie|\\[(?:лс|л\\.с\\.|pm|pw|msg|priv)\\]", 66
    );
    private static final Set<String> SET = Set.of("me", "я", "мне", "вам", "тебе", "ty", "ja", "mnie", "you");
    private static VoiceAssistant voiceAssistant;
    private final NumberSetting volume = new NumberSetting(this, "Volume", 100.0F, 0.0F, 200.0F, 5.0F);
    private final BooleanSetting kills = new BooleanSetting(this, "Kills", true);
    private final BooleanSetting crystalAndAnchorKills = new BooleanSetting(this, "Crystal and anchor kills", true);
    private final BooleanSetting totemPops = new BooleanSetting(this, "Totem pops", true);
    private final BooleanSetting armorAlert = new BooleanSetting(this, "Armor alert", true);
    private final BooleanSetting moduleToggles = new BooleanSetting(this, "Module toggles", true);
    private final BooleanSetting configSaveAndLoad = new BooleanSetting(this, "Config save and load", true);
    private final BooleanSetting privateMessages = new BooleanSetting(this, "Private messages", true);
    private final BooleanSetting chatMentions = new BooleanSetting(this, "Chat mentions", true);
    private final Map<Integer, Long> map = new HashMap<>();
    private final Set<Integer> set = new HashSet<>();
    private final boolean[] flags = new boolean[EQUIPMENT_SLOTS.length];
    private String text = "";
    private long longValue;
    private Vec3d vec3d;
    private long longValue2;
    private Vec3d vec3d2;
    private SoundInstance soundInstance;
    private int intValue;
    private long longValue3;
    private long longValue4;
    private long longValue5;

    public VoiceAssistant() {
        voiceAssistant = this;
    }

    public static boolean isOn() {
        return voiceAssistant != null && voiceAssistant.isEnabled();
    }

    private void priv_ana(String var1, boolean var2, boolean var3) {
        boolean flag;
        boolean flag2;
        label44: {
            String s = mc.player.getName().getString();
            flag = var2 || !var3 && priv_bna(var1, s);
            String s1 = var3 ? var1 : priv_tna(var1, s);
            if (!flag && s1 != null) {
                String s2 = Pattern.quote(s);
                if (Pattern.compile("(?<![\\w])" + s2 + "(?![\\w])", 66).matcher(s1).find()) {
                    flag2 = true;
                    break label44;
                }
            }

            flag2 = false;
        }

        if (flag ? this.privateMessages.getValue() : flag2 && this.chatMentions.getValue()) {
            long i = System.currentTimeMillis();
            if (i - this.longValue5 >= 2500L) {
                this.longValue5 = i;
                this.priv_ymz(flag ? "private_message" : "chat_mention", 2);
            }
        }
    }

    private static boolean priv_bna(String var0, String var1) {
        Matcher matcher = PATTERN.matcher(var0);
        if (matcher.find()) {
            String s = matcher.group(1);
            String s1 = matcher.group(2).toLowerCase();
            if (!s.equalsIgnoreCase(var1) && (SET.contains(s1) || s1.equalsIgnoreCase(var1))) {
                return true;
            }
        }

        return PATTERN_2.matcher(var0).find();
    }

    private static String priv_tna(String var0, String var1) {
        int i = -1;

        for (String s : new String[]{": ", "» ", "> "}) {
            int j = var0.indexOf(s);
            if (j >= 0 && (i < 0 || j < i)) {
                i = j + s.length();
            }
        }

        if (i < 0) {
            return null;
        } else {
            String s1 = var0.substring(0, i);
            return s1.toLowerCase().contains(var1.toLowerCase()) ? null : var0.substring(i);
        }
    }

    @Subscribe
    public void onWorld(WorldLoadEvent var1) {
        this.map.clear();
        this.set.clear();
        this.longValue = 0L;
        this.longValue2 = 0L;
        Arrays.fill(this.flags, false);
    }

    private boolean priv_ymz(String var1, int var2) {
        long i = System.currentTimeMillis();
        if (this.soundInstance != null && (i - this.longValue3 < 300L || mc.getSoundManager().isPlaying(this.soundInstance))) {
            if (var2 < this.intValue || var2 == this.intValue && var2 != 0) {
                return false;
            }

            mc.getSoundManager().stop(this.soundInstance);
        }

        this.soundInstance = BootManager.play(var1);
        this.intValue = var2;
        this.longValue3 = i;
        return this.soundInstance != null;
    }

    private void priv_bbmz(long var1) {
        boolean flag = this.vec3d != null && var1 - this.longValue <= 2500L;
        boolean flag1 = this.vec3d2 != null && var1 - this.longValue2 <= 2500L;
        if (!flag && !flag1) {
            this.set.clear();
        } else {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player && priv_cna(playerentity) && this.set.add(playerentity.getId())) {
                    boolean flag2 = flag1 && playerentity.squaredDistanceTo(this.vec3d2) <= 144.0 && (!flag || this.longValue2 >= this.longValue);
                    boolean flag3 = flag && playerentity.squaredDistanceTo(this.vec3d) <= 144.0;
                    if (flag2 || flag3) {
                        this.map.remove(playerentity.getId());
                        this.priv_jna(flag2 ? "anchor_kill" : "crystal_kill", var1);
                        return;
                    }
                }
            }
        }
    }

    private static boolean priv_cna(LivingEntity var0) {
        return var0.isDead() || var0.getHealth() <= 0.0F;
    }

    private void priv_hna(long var1) {
        String s;
        do {
            s = TEXTS[ThreadLocalRandom.current().nextInt(TEXTS.length)];
        } while (s.equals(this.text));

        this.text = s;
        this.priv_jna(s, var1);
    }

    private void priv_kna() {
        for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
            ItemStack itemstack = mc.player.getEquippedStack(EQUIPMENT_SLOTS[i]);
            boolean flag = itemstack.isDamageable()
                && itemstack.getMaxDamage() > 0
                && (float)(itemstack.getMaxDamage() - itemstack.getDamage()) / (float)itemstack.getMaxDamage() < 0.1F;
            this.flags[i] = flag && (this.flags[i] || this.priv_ymz("armor_alert", 3));
        }
    }

    private void priv_aamz(PlayerInteractBlockC2SPacket var1) {
        if (mc.player != null && mc.world != null) {
            BlockPos blockpos = var1.getBlockHitResult().getBlockPos();
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (blockstate.isOf(Blocks.RESPAWN_ANCHOR)) {
                int i = (Integer)blockstate.get(RespawnAnchorBlock.CHARGES);
                boolean flag = mc.player.getStackInHand(var1.getHand()).isOf(Items.GLOWSTONE) && i < 4;
                if (i > 0 && !flag) {
                    this.longValue2 = System.currentTimeMillis();
                    this.vec3d2 = Vec3d.ofCenter(blockpos);
                }
            }
        }
    }

    private static VoiceAssistant priv_nmz() {
        VoiceAssistant voiceassistant = voiceAssistant;
        return voiceassistant != null && voiceassistant.isEnabled() && mc.player != null ? voiceassistant : null;
    }

    private void priv_jna(String var1, long var2) {
        if (var2 - this.longValue4 >= 2500L && this.priv_ymz(var1, 4)) {
            this.longValue4 = var2;
        }
    }

    public static void configChanged(boolean var0) {
        VoiceAssistant voiceassistant = priv_nmz();
        if (voiceassistant != null && voiceassistant.configSaveAndLoad.getValue()) {
            voiceassistant.priv_ymz(var0 ? "config_save" : "config_load", 1);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.isSend()) {
            if (var1.getPacket() instanceof PlayerInteractBlockC2SPacket playerinteractblockc2spacket) {
                this.priv_aamz(playerinteractblockc2spacket);
            }
        } else {
            if (var1.getPacket() instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getStatus() == 35 && this.totemPops.getValue()) {
                mc.execute(() -> {
                    if (mc.player != null && mc.world != null && entitystatuss2cpacket.getEntity(mc.world) == mc.player) {
                        this.priv_ymz("totem_pop", 5);
                    }
                });
                return;
            }

            if (var1.getPacket() instanceof ChatMessageS2CPacket chatmessages2cpacket) {
                boolean flag = chatmessages2cpacket.serializedParameters().type().matchesKey(MessageType.MSG_COMMAND_INCOMING);
                UUID uuid = chatmessages2cpacket.sender();
                String s = chatmessages2cpacket.body().content();
                mc.execute(() -> {
                    if (mc.player != null && (flag || !uuid.equals(mc.player.getUuid()))) {
                        this.priv_ana(s, flag, true);
                    }
                });
            } else if (var1.getPacket() instanceof ProfilelessChatMessageS2CPacket profilelesschatmessages2cpacket) {
                boolean flag1 = profilelesschatmessages2cpacket.chatType().type().matchesKey(MessageType.MSG_COMMAND_INCOMING);
                String s2 = profilelesschatmessages2cpacket.message().getString();
                String s3 = profilelesschatmessages2cpacket.chatType().name().getString();
                mc.execute(() -> {
                    if (mc.player != null && (flag1 || !s3.equalsIgnoreCase(mc.player.getName().getString()))) {
                        this.priv_ana(s2, flag1, true);
                    }
                });
            } else if (var1.getPacket() instanceof GameMessageS2CPacket gamemessages2cpacket && !gamemessages2cpacket.overlay()) {
                String s1 = gamemessages2cpacket.content().getString();
                mc.execute(() -> {
                    if (mc.player != null) {
                        this.priv_ana(s1, false, false);
                    }
                });
            }
        }
    }

    public static void moduleToggled(boolean var0) {
        VoiceAssistant voiceassistant = priv_nmz();
        if (voiceassistant != null && voiceassistant.moduleToggles.getValue()) {
            voiceassistant.priv_ymz(var0 ? "enable" : "disable", 0);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            if (this.crystalAndAnchorKills.getValue()) {
                this.priv_bbmz(i);
            }

            Iterator iterator = this.map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                Entity entity = mc.world.getEntityById((Integer)entry.getKey());
                if (entity instanceof LivingEntity livingentity && priv_cna(livingentity)) {
                    iterator.remove();
                    if (i - (Long)entry.getValue() <= 4000L) {
                        this.priv_hna(i);
                    }
                    continue;
                }

                if (entity == null || i - (Long)entry.getValue() > 4000L) {
                    iterator.remove();
                }
            }

            if (this.armorAlert.getValue()) {
                this.priv_kna();
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (var1.getTarget() instanceof EndCrystalEntity endcrystalentity) {
            this.longValue = System.currentTimeMillis();
            this.vec3d = endcrystalentity.getEntityPos();
        } else if (this.kills.getValue() && var1.getTarget() instanceof LivingEntity livingentity && livingentity.isAlive()) {
            this.map.put(livingentity.getId(), System.currentTimeMillis());
        }
    }

    @Override
    public void onDisable() {
        this.map.clear();
        this.set.clear();
    }

    public static float volume() {
        return voiceAssistant == null ? 1.0F : voiceAssistant.volume.getValue() / 100.0F;
    }
}
