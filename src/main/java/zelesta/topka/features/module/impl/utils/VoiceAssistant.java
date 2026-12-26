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
    private static final long LONG_VALUE_72 = 4000L;
    private static final long LONG_VALUE_73 = 2500L;
    private static final double DOUBLE_VALUE_156 = 144.0;
    private static final long LONG_VALUE_74 = 2500L;
    private static final long LONG_VALUE_75 = 2500L;
    private static final long LONG_VALUE_76 = 300L;
    private static final int INT_VALUE_214 = 0;
    private static final int INT_VALUE_215 = 1;
    private static final int INT_VALUE_216 = 2;
    private static final int INT_VALUE_217 = 3;
    private static final int INT_VALUE_218 = 4;
    private static final int INT_VALUE_219 = 5;
    private static final Pattern PATTERN_8 = Pattern.compile("([\\w*.]{2,16})\\s*(?:->|→|»|>>|➜)\\s*([^\\s\\]):]+)\\s*[\\]):]");
    private static final Pattern PATTERN_9 = Pattern.compile(
        "whispers to you|whispers:|шепчет (?:вам|тебе)|szepcze do ciebie|\\[(?:лс|л\\.с\\.|pm|pw|msg|priv)\\]", 66
    );
    private static final Set<String> SET_4 = Set.of("me", "я", "мне", "вам", "тебе", "ty", "ja", "mnie", "you");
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
    private final Map<Integer, Long> map49 = new HashMap<>();
    private final Set<Integer> set25 = new HashSet<>();
    private final boolean[] flags = new boolean[EQUIPMENT_SLOTS.length];
    private String text = "";
    private long lastTime72;
    private Vec3d entityPos7;
    private long lastTime73;
    private Vec3d vec3d10;
    private SoundInstance soundInstance;
    private int intValue130;
    private long lastTime74;
    private long lastTime75;
    private long lastTime76;

    public VoiceAssistant() {
        voiceAssistant = this;
    }

    public static boolean isOn() {
        return voiceAssistant != null && voiceAssistant.isEnabled();
    }

    private void handleChatMessage(String text, boolean var2, boolean var3) {
        boolean flag;
        boolean flag2;
        label44: {
            String s = mc.player.getName().getString();
            flag = var2 || !var3 && isMentioned(text, s);
            String s1 = var3 ? text : extractMessage(text, s);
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
            long now = System.currentTimeMillis();
            if (now - this.lastTime76 >= 2500L) {
                this.lastTime76 = now;
                this.play(flag ? "private_message" : "chat_mention", 2);
            }
        }
    }

    private static boolean isMentioned(String text, String text2) {
        Matcher matcher = PATTERN_8.matcher(text);
        if (matcher.find()) {
            String s = matcher.group(1);
            String s1 = matcher.group(2).toLowerCase();
            if (!s.equalsIgnoreCase(text2) && (SET_4.contains(s1) || s1.equalsIgnoreCase(text2))) {
                return true;
            }
        }

        return PATTERN_9.matcher(text).find();
    }

    private static String extractMessage(String text, String text2) {
        int i = -1;

        for (String s : new String[]{": ", "» ", "> "}) {
            int index = text.indexOf(s);
            if (index >= 0 && (i < 0 || index < i)) {
                i = index + s.length();
            }
        }

        if (i < 0) {
            return null;
        } else {
            String s1 = text.substring(0, i);
            return s1.toLowerCase().contains(text2.toLowerCase()) ? null : text.substring(i);
        }
    }

    @Subscribe
    public void onWorld(WorldLoadEvent worldLoadEvent) {
        this.map49.clear();
        this.set25.clear();
        this.lastTime72 = 0L;
        this.lastTime73 = 0L;
        Arrays.fill(this.flags, false);
    }

    private boolean play(String text, int var2) {
        long now = System.currentTimeMillis();
        if (this.soundInstance != null && (now - this.lastTime74 < 300L || mc.getSoundManager().isPlaying(this.soundInstance))) {
            if (var2 < this.intValue130 || var2 == this.intValue130 && var2 != 0) {
                return false;
            }

            mc.getSoundManager().stop(this.soundInstance);
        }

        this.soundInstance = BootManager.play(text);
        this.intValue130 = var2;
        this.lastTime74 = now;
        return this.soundInstance != null;
    }

    private void checkPlayers(long lastTime) {
        boolean flag = this.entityPos7 != null && lastTime - this.lastTime72 <= 2500L;
        boolean flag1 = this.vec3d10 != null && lastTime - this.lastTime73 <= 2500L;
        if (!flag && !flag1) {
            this.set25.clear();
        } else {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && isDead(player) && this.set25.add(player.getId())) {
                    boolean flag2 = flag1 && player.squaredDistanceTo(this.vec3d10) <= 144.0 && (!flag || this.lastTime73 >= this.lastTime72);
                    boolean flag3 = flag && player.squaredDistanceTo(this.entityPos7) <= 144.0;
                    if (flag2 || flag3) {
                        this.map49.remove(player.getId());
                        this.playReminder(flag2 ? "anchor_kill" : "crystal_kill", lastTime);
                        return;
                    }
                }
            }
        }
    }

    private static boolean isDead(LivingEntity player) {
        return player.isDead() || player.getHealth() <= 0.0F;
    }

    private void playRandomLine(long lastTime) {
        String text;
        do {
            text = TEXTS[ThreadLocalRandom.current().nextInt(TEXTS.length)];
        } while (text.equals(this.text));

        this.text = text;
        this.playReminder(text, lastTime);
    }

    private void checkArmor() {
        for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
            ItemStack equippedStack = mc.player.getEquippedStack(EQUIPMENT_SLOTS[i]);
            boolean flag = equippedStack.isDamageable()
                && equippedStack.getMaxDamage() > 0
                && (float)(equippedStack.getMaxDamage() - equippedStack.getDamage()) / (float)equippedStack.getMaxDamage() < 0.1F;
            this.flags[i] = flag && (this.flags[i] || this.play("armor_alert", 3));
        }
    }

    private void handleBlockInteraction(PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
        if (mc.player != null && mc.world != null) {
            BlockPos blockPos = playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos();
            BlockState blockState = mc.world.getBlockState(blockPos);
            if (blockState.isOf(Blocks.RESPAWN_ANCHOR)) {
                int i = (Integer)blockState.get(RespawnAnchorBlock.CHARGES);
                boolean flag = mc.player.getStackInHand(playerInteractBlockC2SPacket.getHand()).isOf(Items.GLOWSTONE) && i < 4;
                if (i > 0 && !flag) {
                    this.lastTime73 = System.currentTimeMillis();
                    this.vec3d10 = Vec3d.ofCenter(blockPos);
                }
            }
        }
    }

    private static VoiceAssistant activeInstance() {
        VoiceAssistant voiceAssistant2 = voiceAssistant;
        return voiceAssistant2 != null && voiceAssistant2.isEnabled() && mc.player != null ? voiceAssistant2 : null;
    }

    private void playReminder(String text, long lastTime) {
        if (lastTime - this.lastTime75 >= 2500L && this.play(text, 4)) {
            this.lastTime75 = lastTime;
        }
    }

    public static void configChanged(boolean var0) {
        VoiceAssistant activeInstance = activeInstance();
        if (activeInstance != null && activeInstance.configSaveAndLoad.getValue()) {
            activeInstance.play(var0 ? "config_save" : "config_load", 1);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend()) {
            if (packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
                this.handleBlockInteraction(playerInteractBlockC2SPacket);
            }
        } else {
            if (packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 35 && this.totemPops.getValue()) {
                mc.execute(() -> {
                    if (mc.player != null && mc.world != null && entityStatusS2CPacket.getEntity(mc.world) == mc.player) {
                        this.play("totem_pop", 5);
                    }
                });
                return;
            }

            if (packetEvent.getPacket() instanceof ChatMessageS2CPacket chatMessageS2CPacket) {
                boolean flag = chatMessageS2CPacket.serializedParameters().type().matchesKey(MessageType.MSG_COMMAND_INCOMING);
                UUID uuid = chatMessageS2CPacket.sender();
                String s = chatMessageS2CPacket.body().content();
                mc.execute(() -> {
                    if (mc.player != null && (flag || !uuid.equals(mc.player.getUuid()))) {
                        this.handleChatMessage(s, flag, true);
                    }
                });
            } else if (packetEvent.getPacket() instanceof ProfilelessChatMessageS2CPacket profilelessChatMessageS2CPacket) {
                boolean flag1 = profilelessChatMessageS2CPacket.chatType().type().matchesKey(MessageType.MSG_COMMAND_INCOMING);
                String s2 = profilelessChatMessageS2CPacket.message().getString();
                String s3 = profilelessChatMessageS2CPacket.chatType().name().getString();
                mc.execute(() -> {
                    if (mc.player != null && (flag1 || !s3.equalsIgnoreCase(mc.player.getName().getString()))) {
                        this.handleChatMessage(s2, flag1, true);
                    }
                });
            } else if (packetEvent.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket && !gameMessageS2CPacket.overlay()) {
                String s1 = gameMessageS2CPacket.content().getString();
                mc.execute(() -> {
                    if (mc.player != null) {
                        this.handleChatMessage(s1, false, false);
                    }
                });
            }
        }
    }

    public static void moduleToggled(boolean var0) {
        VoiceAssistant activeInstance = activeInstance();
        if (activeInstance != null && activeInstance.moduleToggles.getValue()) {
            activeInstance.play(var0 ? "enable" : "disable", 0);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            if (this.crystalAndAnchorKills.getValue()) {
                this.checkPlayers(now);
            }

            Iterator iterator = this.map49.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                Entity entityById = mc.world.getEntityById((Integer)entry.getKey());
                if (entityById instanceof LivingEntity player && isDead(player)) {
                    iterator.remove();
                    if (now - (Long)entry.getValue() <= 4000L) {
                        this.playRandomLine(now);
                    }
                    continue;
                }

                if (entityById == null || now - (Long)entry.getValue() > 4000L) {
                    iterator.remove();
                }
            }

            if (this.armorAlert.getValue()) {
                this.checkArmor();
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (attackEvent.getTarget() instanceof EndCrystalEntity endCrystalEntity) {
            this.lastTime72 = System.currentTimeMillis();
            this.entityPos7 = endCrystalEntity.getEntityPos();
        } else if (this.kills.getValue() && attackEvent.getTarget() instanceof LivingEntity living && living.isAlive()) {
            this.map49.put(living.getId(), System.currentTimeMillis());
        }
    }

    @Override
    public void onDisable() {
        this.map49.clear();
        this.set25.clear();
    }

    public static float volume() {
        return voiceAssistant == null ? 1.0F : voiceAssistant.volume.getValue() / 100.0F;
    }
}
