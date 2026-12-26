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
    private final Set<BlockPos> set18 = new HashSet<>();
    private BlockPos blockPos12 = null;
    private final Set<BlockPos> set19 = new HashSet<>();
    private final SimpleTimer simpleTimer7 = new SimpleTimer();
    private final SimpleTimer simpleTimer8 = new SimpleTimer();
    private final SimpleTimer simpleTimer9 = new SimpleTimer();
    private final SimpleTimer simpleTimer10 = new SimpleTimer();
    private long longValue37 = 0L;
    private BlockPos blockPos13 = null;
    private boolean flag150 = false;
    private ChestStealer.Mode_ls idle4 = ChestStealer.Mode_ls.IDLE;

    public boolean isValuableItem(ItemStack stack) {
        Item item = stack.getItem();
        String s = stack.getName().getString();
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
    public void onLoadWorld(WorldLoadEvent worldLoadEvent) {
        this.set18.clear();
        this.blockPos12 = null;
        this.set19.clear();
        this.idle4 = ChestStealer.Mode_ls.IDLE;
        this.simpleTimer9.reset();
        this.simpleTimer8.reset();
        this.simpleTimer7.reset();
        this.flag150 = false;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if ((this.mode.is("Warden") || this.mode.is("Danj")) && !this.autoOpen.getValue()) {
                Screen currentScreen = mc.currentScreen;
                if (mc.currentScreen instanceof GenericContainerScreen) {
                    GenericContainerScreen currentScreen2 = (GenericContainerScreen)currentScreen;
                    if (this.simpleTimer10.hasTimePassed(500L)) {
                        String s = currentScreen2.getTitle().getString();
                        boolean flagx = s.contains("0:00") || s.contains("0.00");
                        boolean isContainerEmpty = this.isContainerEmpty(currentScreen2);
                        if (flagx || isContainerEmpty && this.flag150) {
                            mc.player.closeHandledScreen();
                            this.simpleTimer10.reset();
                            this.flag150 = true;
                            return;
                        }

                        if (!isContainerEmpty) {
                            this.flag150 = false;
                        }
                    }
                }
            }

            if (this.idle4 != ChestStealer.Mode_ls.IDLE) {
                this.tickEnderChestSwap();
            } else {
                Screen currentScreen = mc.currentScreen;
                if (currentScreen instanceof GenericContainerScreen genericContainerScreen) {
                    if (this.mode.is("Warden") || this.mode.is("Danj")) {
                        double x = mc.player.getX();
                        double y = mc.player.getY();
                        double z = mc.player.getZ();
                        boolean flag2 = Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
                        if (!flag2) {
                            return;
                        }

                        if (!this.isExpectedContainer()) {
                            return;
                        }

                        if (((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getRows() == 6) {
                            return;
                        }
                    }

                    if (this.simpleTimer7.hasTimePassed(this.longValue37)) {
                        this.stealItems(genericContainerScreen);
                    }
                } else {
                    this.longValue37 = 0L;
                    if (currentScreen == null) {
                        this.tickOpenEnderChest();
                    }
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            boolean flag1 = this.mode.is("Warden") || this.mode.is("Danj");
            if ((flag1 || this.autoOpen.getValue()) && this.autoOpen.getValue() && !(mc.currentScreen instanceof GenericContainerScreen)) {
                double x = mc.player.getX();
                double z = mc.player.getZ();
                boolean flagx = Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
                if (!flag1 || flagx) {
                    BlockPos container = this.findContainer();
                    if (container != null) {
                        float[] afloat = this.anglesTo(container);
                        float yaw = this.limitTurn(mc.player.getYaw(), afloat[0], 15.0F);
                        float pitch = this.limitTurn(mc.player.getPitch(), afloat[1], 15.0F);
                        RotationComponent.update(new Rotation(yaw, pitch), 400.0F, 400.0F, 1, 1);
                        if (this.simpleTimer8.hasTimePassed(200L)) {
                            double d2 = 16.0;
                            if (mc.player.squaredDistanceTo(container.toCenterPos()) < d2) {
                                BlockHitResult hit = new BlockHitResult(container.toCenterPos(), Direction.UP, container, false);
                                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                                mc.player.swingHand(Hand.MAIN_HAND);
                                this.set19.add(container);
                                this.simpleTimer8.reset();
                            }
                        }
                    }
                }
            }
        }
    }

    private void tickOpenEnderChest() {
        if (this.openEnderChests.getValue() && this.simpleTimer8.hasTimePassed(200L)) {
            if (this.blockPos12 == null || !this.isUsableEnderChest(this.blockPos12)) {
                this.blockPos12 = null;
                BlockPos blockPos = mc.player.getBlockPos();

                for (BlockPos pos : BlockPos.iterate(blockPos.add(-4, -4, -4), blockPos.add(4, 4, 4))) {
                    if (this.isUsableEnderChest(pos)) {
                        this.blockPos12 = pos.toImmutable();
                        break;
                    }
                }
            }

            if (this.blockPos12 != null) {
                Vec3d pos = Vec3d.ofCenter(this.blockPos12);
                CrystalUtil.aimAt(pos);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(pos, Direction.UP, this.blockPos12, false));
                mc.player.swingHand(Hand.MAIN_HAND);
                this.simpleTimer8.reset();
            }
        }
    }

    private BlockPos findContainer() {
        BlockPos blockPos = mc.player.getBlockPos();
        BlockPos pos = null;
        double squaredDistance = 16.0;

        for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) {
                for (int k = -4; k <= 4; k++) {
                    BlockPos pos2 = blockPos.add(i, j, k);
                    boolean flagx = false;
                    if (this.mode.is("Warden")) {
                        flagx = mc.world.getBlockState(pos2).getBlock() == Blocks.CHEST
                            || mc.world.getBlockState(pos2).getBlock() == Blocks.TRAPPED_CHEST;
                    } else if (this.mode.is("Danj")) {
                        flagx = mc.world.getBlockState(pos2).getBlock() == Blocks.BARREL;
                    } else {
                        flagx = mc.world.getBlockState(pos2).getBlock() == Blocks.CHEST
                            || mc.world.getBlockState(pos2).getBlock() == Blocks.TRAPPED_CHEST
                            || mc.world.getBlockState(pos2).getBlock() == Blocks.BARREL;
                    }

                    double squaredDistance2;
                    if (flagx
                        && !((squaredDistance2 = pos2.toCenterPos().squaredDistanceTo(mc.player.getEntityPos())) >= 16.0)
                        && !this.set19.contains(pos2)
                        && !this.isUnlocked(pos2)
                        && squaredDistance2 < squaredDistance) {
                        squaredDistance = squaredDistance2;
                        pos = pos2;
                    }
                }
            }
        }

        return pos;
    }

    private float[] anglesTo(BlockPos container) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = container.toCenterPos();
        double deltaX = vec.x - eyePos.x;
        double deltaY = vec.y - eyePos.y;
        double deltaZ = vec.z - eyePos.z;
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float f = (float)(Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI) - 90.0F;
        float f1 = (float)(-(Math.atan2(deltaY, length) * 180.0 / Math.PI));
        return new float[]{f, f1};
    }

    private float limitTurn(float yaw, float var2, float var3) {
        float f = MathHelper.wrapDegrees(var2 - yaw);
        if (f > var3) {
            f = var3;
        }

        if (f < -var3) {
            f = -var3;
        }

        return yaw + f;
    }

    private boolean isUsableEnderChest(BlockPos pos) {
        return mc.world.getBlockState(pos).isOf(Blocks.ENDER_CHEST)
            && mc.player.squaredDistanceTo(pos.toCenterPos()) < 16.0
            && !this.set18.contains(pos);
    }

    private void stealItems(GenericContainerScreen genericContainerScreen) {
        int rows = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getRows();
        int j = rows * 9;
        boolean flagx = false;
        boolean flag1 = true;
        if (!this.mode.is("FunTime") || !mc.player.getItemCooldownManager().isCoolingDown(Items.GUNPOWDER.getDefaultStack())) {
            for (int k : this.slotOrder(j)) {
                Slot slot = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getSlot(k);
                if (slot.hasStack()) {
                    flag1 = false;
                    boolean isWhitelisted = true;
                    if (this.mode.is("Warden") || this.mode.is("Danj")) {
                        isWhitelisted = this.isValuableItem(slot.getStack());
                    } else if (this.mode.is("WhiteList")) {
                        isWhitelisted = this.isWhitelisted(slot.getStack());
                    }

                    if (isWhitelisted) {
                        flagx = true;
                        mc.interactionManager.clickSlot(((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).syncId, k, 0, SlotActionType.QUICK_MOVE, mc.player);
                        this.simpleTimer7.reset();
                        this.longValue37 = this.randomDelay.getValue() ? (long)MathHelper2.random(0.0, 100.0) : (long)this.delay.getValue().floatValue();
                        return;
                    }
                }
            }

            if (flag1) {
                if (this.blockPos12 != null) {
                    this.set18.add(this.blockPos12);
                    this.blockPos12 = null;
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
                    this.idle4 = ChestStealer.Mode_ls.WAITING_EC;
                    this.simpleTimer9.reset();
                    mc.player.networkHandler.sendChatCommand("ec");
                }
            }
        }
    }

    private List<Integer> slotOrder(int var1) {
        ArrayList list = new ArrayList(var1);
        String lootOrder = this.lootOrder.getValue();
        switch (lootOrder) {
            case "Bottom":
                for (int l = var1 - 1; l >= 0; l--) {
                    list.add(l);
                }
                break;
            case "Center":
                int k = var1 / 2;

                for (int j = 0; j <= k; j++) {
                    if (k - j >= 0) {
                        list.add(k - j);
                    }

                    if (j > 0 && k + j < var1) {
                        list.add(k + j);
                    }
                }
                break;
            default:
                for (int i = 0; i < var1; i++) {
                    list.add(i);
                }

                if (this.lootOrder.is("Random")) {
                    Collections.shuffle(list);
                }
        }

        return list;
    }

    private boolean isExpectedContainer() {
        String screenTitle = this.screenTitle();
        if (this.mode.is("Warden")) {
            return screenTitle.contains("Сундук");
        } else {
            return this.mode.is("Danj") ? screenTitle.contains("Бочка") : true;
        }
    }

    private boolean isContainerEmpty(GenericContainerScreen currentScreen) {
        int rows = ((GenericContainerScreenHandler)currentScreen.getScreenHandler()).getRows();
        int j = rows * 9;

        for (int k = 0; k < j; k++) {
            if (((GenericContainerScreenHandler)currentScreen.getScreenHandler()).getSlot(k).hasStack()) {
                return false;
            }
        }

        return true;
    }

    private void tickEnderChestSwap() {
        switch (this.idle4) {
            case WAITING_EC:
                if (mc.currentScreen instanceof GenericContainerScreen) {
                    this.idle4 = ChestStealer.Mode_ls.MOVING_TO_EC;
                    this.simpleTimer9.reset();
                    this.longValue37 = (long)MathHelper2.random(120.0, 150.0);
                } else if (this.simpleTimer9.hasTimePassed(5000L)) {
                    this.idle4 = ChestStealer.Mode_ls.IDLE;
                }
                break;
            case MOVING_TO_EC:
                if (!(mc.currentScreen instanceof GenericContainerScreen genericContainerScreen)) {
                    this.idle4 = ChestStealer.Mode_ls.IDLE;
                    return;
                }

                if (!this.simpleTimer9.hasTimePassed(this.longValue37)) {
                    return;
                }

                int rows = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getRows();
                int j = rows * 9;
                int slotCount = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).slots.size();
                boolean flagx = false;

                for (int l = j; l < slotCount; l++) {
                    Slot slot = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getSlot(l);
                    if (slot.hasStack() && this.isValuableItem(slot.getStack())) {
                        mc.interactionManager.clickSlot(((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).syncId, l, 0, SlotActionType.QUICK_MOVE, mc.player);
                        this.longValue37 = (long)MathHelper2.random(120.0, 150.0);
                        this.simpleTimer9.reset();
                        flagx = true;
                        return;
                    }
                }

                if (!flagx) {
                    this.idle4 = ChestStealer.Mode_ls.CLOSING_EC;
                }
                break;
            case CLOSING_EC:
                if (mc.currentScreen != null) {
                    mc.player.closeHandledScreen();
                }

                this.idle4 = ChestStealer.Mode_ls.IDLE;
        }
    }

    private boolean isWhitelisted(ItemStack stack) {
        Item item = stack.getItem();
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

    private String screenTitle() {
        return mc.currentScreen instanceof GenericContainerScreen genericContainerScreen ? genericContainerScreen.getTitle().getString() : "";
    }

    private boolean isUnlocked(BlockPos pos) {
        Box box = new Box(pos).expand(0.0, 2.0, 0.0);

        for (ArmorStandEntity armorStandEntity : mc.world.getEntitiesByClass(ArmorStandEntity.class, box, armorStandEntity2 -> true)) {
            String s;
            if (armorStandEntity.hasCustomName() && ((s = armorStandEntity.getCustomName().getString()).matches(".*\\d.*") || s.contains(":"))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.set19.clear();
        this.idle4 = ChestStealer.Mode_ls.IDLE;
        this.blockPos13 = null;
        this.flag150 = false;
        this.set18.clear();
        this.blockPos12 = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.set19.clear();
        this.simpleTimer7.reset();
        this.simpleTimer8.reset();
        this.idle4 = ChestStealer.Mode_ls.IDLE;
        this.simpleTimer10.reset();
        this.blockPos13 = null;
        this.flag150 = false;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ls {
        IDLE,
        WAITING_EC,
        MOVING_TO_EC,
        CLOSING_EC;
    }
}
