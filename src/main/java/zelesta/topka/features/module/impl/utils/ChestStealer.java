package zelesta.topka.features.module.impl.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.other.SimpleTimer;

@ModuleInfo(
    name = "Chest Stealer",
    desc = "Steals items from containers",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ChestStealer extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Normal", "Warden", "Danj", "FunTime", "WhiteList");
    public final NumberSetting delay = new NumberSetting(this, "Delay", 100.0F, 0.0F, 1000.0F, 10.0F);
    public final MultiModeSetting whitelist = new MultiModeSetting(
        this,
        "Whitelist",
        new BooleanSetting("Player Head", true),
        new BooleanSetting("Totem", true),
        new BooleanSetting("Elytra", true),
        new BooleanSetting("Netherite Sword", true),
        new BooleanSetting("Netherite Armor", true),
        new BooleanSetting("Netherite Materials", true)
    );
    public final BooleanSetting autoEc = new BooleanSetting(this, "Auto /ec", false);
    public final BooleanSetting closeEmpty = new BooleanSetting(this, "Close when empty", true);
    public final BooleanSetting autoOpen = new BooleanSetting(this, "AutoOpen", true);
    public final BooleanSetting randomDelay = new BooleanSetting(this, "Random delay", false);
    public final ModeSetting lootOrder = new ModeSetting(this, "Loot order", "Top", "Bottom", "Center", "Random");
    public final BooleanSetting disableWhenEmpty = new BooleanSetting(this, "Disable when empty", false);
    public final BooleanSetting openEnderChests = new BooleanSetting(this, "Open ender chests", false);
    private final Set<BlockPos> set = new HashSet<>();
    private BlockPos blockPos = null;
    private final Set<BlockPos> set2 = new HashSet<>();
    private final SimpleTimer simpleTimer = new SimpleTimer();
    private final SimpleTimer simpleTimer2 = new SimpleTimer();
    private final SimpleTimer simpleTimer3 = new SimpleTimer();
    private final SimpleTimer simpleTimer4 = new SimpleTimer();
    private long longValue = 0L;
    private BlockPos blockPos2 = null;
    private boolean flag = false;
    private ChestStealer.Mode_ls modeLs = ChestStealer.Mode_ls.IDLE;

    public boolean isValuableItem(ItemStack var1) {
        Item item = var1.getItem();
        String s = var1.getName().getString();
        if (item == Items.ARROW || s.contains("Стрела")) {
            return false;
        } else if (s.contains("Хлопушка")) {
            return false;
        } else {
            return s.contains("★")
                ? true
                : item == Items.SPLASH_POTION
                    || item == Items.DRAGON_HEAD
                    || item == Items.VILLAGER_SPAWN_EGG
                    || item == Items.ZOMBIE_VILLAGER_SPAWN_EGG
                    || item == Items.DIAMOND
                    || item == Items.NETHERITE_SCRAP
                    || item == Items.NETHERITE_INGOT
                    || item == Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE
                    || item == Items.ENCHANTED_GOLDEN_APPLE
                    || item == Items.EMERALD_ORE
                    || item == Items.ENDER_EYE
                    || item == Items.TNT
                    || item == Items.NETHER_STAR
                    || item == Items.GOLDEN_APPLE
                    || item == Items.WITHER_SKELETON_SKULL
                    || item == Items.DIAMOND_BLOCK
                    || item == Items.NETHERITE_SWORD
                    || item == Items.NETHERITE_HELMET
                    || item == Items.NETHERITE_LEGGINGS
                    || item == Items.NETHERITE_CHESTPLATE
                    || item == Items.NETHERITE_BOOTS
                    || item == Items.TRIPWIRE_HOOK
                    || item == Items.BEACON
                    || item == Items.SNOWBALL
                    || item == Items.IRON_NUGGET
                    || item == Items.TOTEM_OF_UNDYING
                    || item == Items.ELYTRA
                    || item == Items.REINFORCED_DEEPSLATE;
        }
    }

    @Subscribe
    public void onLoadWorld(WorldLoadEvent var1) {
        this.set.clear();
        this.blockPos = null;
        this.set2.clear();
        this.modeLs = ChestStealer.Mode_ls.IDLE;
        this.simpleTimer3.reset();
        this.simpleTimer2.reset();
        this.simpleTimer.reset();
        this.flag = false;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if ((this.mode.is("Warden") || this.mode.is("Danj")) && !this.autoOpen.getValue()) {
                Screen screen = mc.currentScreen;
                if (mc.currentScreen instanceof GenericContainerScreen) {
                    GenericContainerScreen genericcontainerscreen = (GenericContainerScreen)screen;
                    if (this.simpleTimer4.hasTimePassed(500L)) {
                        String s = genericcontainerscreen.getTitle().getString();
                        boolean flagx = s.contains("0:00") || s.contains("0.00");
                        boolean flag1 = this.priv_dmo(genericcontainerscreen);
                        if (flagx || flag1 && this.flag) {
                            mc.player.closeHandledScreen();
                            this.simpleTimer4.reset();
                            this.flag = true;
                            return;
                        }

                        if (!flag1) {
                            this.flag = false;
                        }
                    }
                }
            }

            if (this.modeLs != ChestStealer.Mode_ls.IDLE) {
                this.priv_hmo();
            } else {
                Screen screen1 = mc.currentScreen;
                if (screen1 instanceof GenericContainerScreen genericcontainerscreen1) {
                    if (this.mode.is("Warden") || this.mode.is("Danj")) {
                        double d2 = mc.player.getX();
                        double d0 = mc.player.getY();
                        double d1 = mc.player.getZ();
                        boolean flag2 = Math.abs(Math.abs(d2) - 2000.0) <= 150.0 && Math.abs(Math.abs(d1) - 2000.0) <= 150.0;
                        if (!flag2) {
                            return;
                        }

                        if (!this.priv_amo()) {
                            return;
                        }

                        if (((GenericContainerScreenHandler)genericcontainerscreen1.getScreenHandler()).getRows() == 6) {
                            return;
                        }
                    }

                    if (this.simpleTimer.hasTimePassed(this.longValue)) {
                        this.priv_bmo(genericcontainerscreen1);
                    }
                } else {
                    this.longValue = 0L;
                    if (screen1 == null) {
                        this.priv_cmo();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flag1 = this.mode.is("Warden") || this.mode.is("Danj");
            if ((flag1 || this.autoOpen.getValue()) && this.autoOpen.getValue() && !(mc.currentScreen instanceof GenericContainerScreen)) {
                double d0 = mc.player.getX();
                double d1 = mc.player.getZ();
                boolean flagx = Math.abs(Math.abs(d0) - 2000.0) <= 150.0 && Math.abs(Math.abs(d1) - 2000.0) <= 150.0;
                if (!flag1 || flagx) {
                    BlockPos blockpos = this.priv_kmo();
                    if (blockpos != null) {
                        float[] afloat = this.priv_rmo(blockpos);
                        float f = this.priv_zmo(mc.player.getYaw(), afloat[0], 15.0F);
                        float f1 = this.priv_zmo(mc.player.getPitch(), afloat[1], 15.0F);
                        RotationComponent.update(new Rotation(f, f1), 400.0F, 400.0F, 1, 1);
                        if (this.simpleTimer2.hasTimePassed(200L)) {
                            double d2 = 16.0;
                            if (mc.player.squaredDistanceTo(blockpos.toCenterPos()) < d2) {
                                BlockHitResult blockhitresult = new BlockHitResult(blockpos.toCenterPos(), Direction.UP, blockpos, false);
                                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
                                mc.player.swingHand(Hand.MAIN_HAND);
                                this.set2.add(blockpos);
                                this.simpleTimer2.reset();
                            }
                        }
                    }
                }
            }
        }
    }

    private void priv_cmo() {
        if (this.openEnderChests.getValue() && this.simpleTimer2.hasTimePassed(200L)) {
            if (this.blockPos == null || !this.priv_jmo(this.blockPos)) {
                this.blockPos = null;
                BlockPos blockpos = mc.player.getBlockPos();

                for (BlockPos blockpos1 : BlockPos.iterate(blockpos.add(-4, -4, -4), blockpos.add(4, 4, 4))) {
                    if (this.priv_jmo(blockpos1)) {
                        this.blockPos = blockpos1.toImmutable();
                        break;
                    }
                }
            }

            if (this.blockPos != null) {
                Vec3d vec3d = Vec3d.ofCenter(this.blockPos);
                CrystalUtil.aimAt(vec3d);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(vec3d, Direction.UP, this.blockPos, false));
                mc.player.swingHand(Hand.MAIN_HAND);
                this.simpleTimer2.reset();
            }
        }
    }

    private BlockPos priv_kmo() {
        BlockPos blockpos = mc.player.getBlockPos();
        BlockPos blockpos1 = null;
        double d0 = 16.0;

        for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) {
                for (int k = -4; k <= 4; k++) {
                    BlockPos blockpos2 = blockpos.add(i, j, k);
                    boolean flagx = false;
                    if (this.mode.is("Warden")) {
                        flagx = mc.world.getBlockState(blockpos2).getBlock() == Blocks.CHEST
                            || mc.world.getBlockState(blockpos2).getBlock() == Blocks.TRAPPED_CHEST;
                    } else if (this.mode.is("Danj")) {
                        flagx = mc.world.getBlockState(blockpos2).getBlock() == Blocks.BARREL;
                    } else {
                        flagx = mc.world.getBlockState(blockpos2).getBlock() == Blocks.CHEST
                            || mc.world.getBlockState(blockpos2).getBlock() == Blocks.TRAPPED_CHEST
                            || mc.world.getBlockState(blockpos2).getBlock() == Blocks.BARREL;
                    }

                    double d1;
                    if (flagx
                        && !((d1 = blockpos2.toCenterPos().squaredDistanceTo(mc.player.getEntityPos())) >= 16.0)
                        && !this.set2.contains(blockpos2)
                        && !this.priv_qmo(blockpos2)
                        && d1 < d0) {
                        d0 = d1;
                        blockpos1 = blockpos2;
                    }
                }
            }
        }

        return blockpos1;
    }

    private float[] priv_rmo(BlockPos var1) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = var1.toCenterPos();
        double d0 = vec3d1.x - vec3d.x;
        double d1 = vec3d1.y - vec3d.y;
        double d2 = vec3d1.z - vec3d.z;
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
        float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
        return new float[]{f, f1};
    }

    private float priv_zmo(float var1, float var2, float var3) {
        float f = MathHelper.wrapDegrees(var2 - var1);
        if (f > var3) {
            f = var3;
        }

        if (f < -var3) {
            f = -var3;
        }

        return var1 + f;
    }

    private boolean priv_jmo(BlockPos var1) {
        return mc.world.getBlockState(var1).isOf(Blocks.ENDER_CHEST)
            && mc.player.squaredDistanceTo(var1.toCenterPos()) < 16.0
            && !this.set.contains(var1);
    }

    private void priv_bmo(GenericContainerScreen var1) {
        int i = ((GenericContainerScreenHandler)var1.getScreenHandler()).getRows();
        int j = i * 9;
        boolean flagx = false;
        boolean flag1 = true;
        if (!this.mode.is("FunTime") || !mc.player.getItemCooldownManager().isCoolingDown(Items.GUNPOWDER.getDefaultStack())) {
            for (int k : this.priv_tmo(j)) {
                Slot slot = ((GenericContainerScreenHandler)var1.getScreenHandler()).getSlot(k);
                if (slot.hasStack()) {
                    flag1 = false;
                    boolean flag2 = true;
                    if (this.mode.is("Warden") || this.mode.is("Danj")) {
                        flag2 = this.isValuableItem(slot.getStack());
                    } else if (this.mode.is("WhiteList")) {
                        flag2 = this.priv_smo(slot.getStack());
                    }

                    if (flag2) {
                        flagx = true;
                        mc.interactionManager.clickSlot(((GenericContainerScreenHandler)var1.getScreenHandler()).syncId, k, 0, SlotActionType.QUICK_MOVE, mc.player);
                        this.simpleTimer.reset();
                        this.longValue = this.randomDelay.getValue() ? (long)MathHelper2.random(0.0, 100.0) : (long)this.delay.getValue().floatValue();
                        return;
                    }
                }
            }

            if (flag1) {
                if (this.blockPos != null) {
                    this.set.add(this.blockPos);
                    this.blockPos = null;
                }

                if (this.disableWhenEmpty.getValue()) {
                    mc.player.closeHandledScreen();
                    this.setEnabled(false);
                    return;
                }
            }

            if (!flagx && flag1 && this.closeEmpty.getValue()) {
                mc.player.closeHandledScreen();
                if (this.autoEc.getValue() && mc.player.networkHandler != null) {
                    this.modeLs = ChestStealer.Mode_ls.WAITING_EC;
                    this.simpleTimer3.reset();
                    mc.player.networkHandler.sendChatCommand("ec");
                }
            }
        }
    }

    private List<Integer> priv_tmo(int var1) {
        ArrayList arraylist = new ArrayList(var1);
        String s = this.lootOrder.getValue();
        switch (s) {
            case "Bottom":
                for (int l = var1 - 1; l >= 0; l--) {
                    arraylist.add(l);
                }
                break;
            case "Center":
                int k = var1 / 2;

                for (int j = 0; j <= k; j++) {
                    if (k - j >= 0) {
                        arraylist.add(k - j);
                    }

                    if (j > 0 && k + j < var1) {
                        arraylist.add(k + j);
                    }
                }
                break;
            default:
                for (int i = 0; i < var1; i++) {
                    arraylist.add(i);
                }

                if (this.lootOrder.is("Random")) {
                    Collections.shuffle(arraylist);
                }
        }

        return arraylist;
    }

    private boolean priv_amo() {
        String s = this.priv_bbmn();
        if (this.mode.is("Warden")) {
            return s.contains("Сундук");
        } else {
            return this.mode.is("Danj") ? s.contains("Бочка") : true;
        }
    }

    private boolean priv_dmo(GenericContainerScreen var1) {
        int i = ((GenericContainerScreenHandler)var1.getScreenHandler()).getRows();
        int j = i * 9;

        for (int k = 0; k < j; k++) {
            if (((GenericContainerScreenHandler)var1.getScreenHandler()).getSlot(k).hasStack()) {
                return false;
            }
        }

        return true;
    }

    private void priv_hmo() {
        switch (this.modeLs) {
            case WAITING_EC:
                if (mc.currentScreen instanceof GenericContainerScreen) {
                    this.modeLs = ChestStealer.Mode_ls.MOVING_TO_EC;
                    this.simpleTimer3.reset();
                    this.longValue = (long)MathHelper2.random(120.0, 150.0);
                } else if (this.simpleTimer3.hasTimePassed(5000L)) {
                    this.modeLs = ChestStealer.Mode_ls.IDLE;
                }
                break;
            case MOVING_TO_EC:
                if (!(mc.currentScreen instanceof GenericContainerScreen genericcontainerscreen)) {
                    this.modeLs = ChestStealer.Mode_ls.IDLE;
                    return;
                }

                if (!this.simpleTimer3.hasTimePassed(this.longValue)) {
                    return;
                }

                int i = ((GenericContainerScreenHandler)genericcontainerscreen.getScreenHandler()).getRows();
                int j = i * 9;
                int k = ((GenericContainerScreenHandler)genericcontainerscreen.getScreenHandler()).slots.size();
                boolean flagx = false;

                for (int l = j; l < k; l++) {
                    Slot slot = ((GenericContainerScreenHandler)genericcontainerscreen.getScreenHandler()).getSlot(l);
                    if (slot.hasStack() && this.isValuableItem(slot.getStack())) {
                        mc.interactionManager.clickSlot(((GenericContainerScreenHandler)genericcontainerscreen.getScreenHandler()).syncId, l, 0, SlotActionType.QUICK_MOVE, mc.player);
                        this.longValue = (long)MathHelper2.random(120.0, 150.0);
                        this.simpleTimer3.reset();
                        flagx = true;
                        return;
                    }
                }

                if (!flagx) {
                    this.modeLs = ChestStealer.Mode_ls.CLOSING_EC;
                }
                break;
            case CLOSING_EC:
                if (mc.currentScreen != null) {
                    mc.player.closeHandledScreen();
                }

                this.modeLs = ChestStealer.Mode_ls.IDLE;
        }
    }

    private boolean priv_smo(ItemStack var1) {
        Item item = var1.getItem();
        if (this.whitelist.getValue("Player Head") && item == Items.PLAYER_HEAD) {
            return true;
        } else if (this.whitelist.getValue("Totem") && item == Items.TOTEM_OF_UNDYING) {
            return true;
        } else if (this.whitelist.getValue("Elytra") && item == Items.ELYTRA) {
            return true;
        } else if (this.whitelist.getValue("Netherite Sword") && item == Items.NETHERITE_SWORD) {
            return true;
        } else {
            return !this.whitelist.getValue("Netherite Armor")
                    || item != Items.NETHERITE_HELMET && item != Items.NETHERITE_CHESTPLATE && item != Items.NETHERITE_LEGGINGS && item != Items.NETHERITE_BOOTS
                ? this.whitelist.getValue("Netherite Materials")
                    && (item == Items.NETHERITE_INGOT || item == Items.NETHERITE_SCRAP || item == Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                : true;
        }
    }

    private String priv_bbmn() {
        return mc.currentScreen instanceof GenericContainerScreen genericcontainerscreen ? genericcontainerscreen.getTitle().getString() : "";
    }

    private boolean priv_qmo(BlockPos var1) {
        Box box = new Box(var1).expand(0.0, 2.0, 0.0);

        for (ArmorStandEntity armorstandentity : mc.world.getEntitiesByClass(ArmorStandEntity.class, box, var0 -> true)) {
            String s;
            if (armorstandentity.hasCustomName() && ((s = armorstandentity.getCustomName().getString()).matches(".*\\d.*") || s.contains(":"))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set2.clear();
        this.modeLs = ChestStealer.Mode_ls.IDLE;
        this.blockPos2 = null;
        this.flag = false;
        this.set.clear();
        this.blockPos = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.set2.clear();
        this.simpleTimer.reset();
        this.simpleTimer2.reset();
        this.modeLs = ChestStealer.Mode_ls.IDLE;
        this.simpleTimer4.reset();
        this.blockPos2 = null;
        this.flag = false;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ls {
        IDLE,
        WAITING_EC,
        MOVING_TO_EC,
        CLOSING_EC;
    }
}
