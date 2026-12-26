package zelesta.topka.features.module.impl.render;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.BundleItem;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import org.joml.Matrix3x2fStack;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.TintSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Shulker Preview",
    desc = "Container previews",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ShulkerPreview extends Module {
    private static final int INT_VALUE_162 = 27;
    private static final int INT_VALUE_163 = 18;
    private static final int INT_VALUE_164 = 256;
    private static final double DOUBLE_VALUE_119 = 64.0;
    private static final long LONG_VALUE_47 = 3000L;
    private static final long LONG_VALUE_48 = 5000L;
    public final BooleanSetting onGround = new BooleanSetting(this, "On ground", true);
    public final BooleanSetting onHover = new BooleanSetting(this, "On hover", true);
    private final TintSettings borderColor = new TintSettings(this, "Border color", "Custom border color", -2542593).defaultTo("Custom");
    private final Map<Integer, ShulkerPreview.Data_rq> map36 = new HashMap<>();
    private final Map<Integer, ShulkerPreview.Data_rq> map37 = new HashMap<>();

    public static ShulkerPreview get() {
        return Modules.get(ShulkerPreview.class);
    }

    public void renderHover(DrawContext drawContext, Slot focusedSlot, int x, int var4) {
        if (this.isEnabled() && this.onHover.getValue() && mc.player != null && focusedSlot != null && focusedSlot.hasStack()) {
            ItemStack stack = focusedSlot.getStack();
            if (this.isContainerItem(stack)) {
                List contents = this.readContents(stack);
                if (!contents.isEmpty()) {
                    this.drawPreview(drawContext, (float)x, (float)var4 - 6.0F, 0.75F, contents);
                }
            }
        }
    }

    private List<ItemStack> contentsFor(ItemStack stack, Entity entity, double distance) {
        List contents = this.readContents(stack);
        if (!contents.isEmpty()) {
            return contents;
        } else {
            ShulkerPreview.Data_rq data = this.map36.get(entity.getId());
            if (data != null && System.currentTimeMillis() - data.time() <= 3000L) {
                return data.stacks();
            } else {
                ShulkerPreview.Data_rq remembered = this.findRemembered(entity);
                return remembered != null ? remembered.stacks() : List.of();
            }
        }
    }

    private void drawPreview(DrawContext drawContext, float x, float y, float var4, List<ItemStack> contents) {
        int contentCount = Math.min(contents.size(), 27);
        int length = Math.max(2, (int)Math.ceil(Math.sqrt((double)contentCount + 1.0)));
        int k = (int)Math.ceil((double)contentCount / (double)length);
        int l = length * 18 + 8;
        int i1 = k * 18 + 8;
        int borderColor = this.borderColor.get();
        int color = ColorUtil.getColor(0, 0, 0, 190);
        int color2 = ColorUtil.getColor(255, 255, 255, 40);
        TextRenderer textRenderer = mc.textRenderer;
        Matrix3x2fStack matrices = drawContext.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(var4, var4);
        drawContext.fill(-l / 2 - 1, -i1 - 1, l / 2 + 1, 1, borderColor);
        drawContext.fill(-l / 2, -i1, l / 2, 0, color);

        for (int i2 = 0; i2 < contentCount; i2++) {
            int j2 = -l / 2 + 4 + i2 % length * 18;
            int k2 = -i1 + 4 + i2 / length * 18;
            drawContext.fill(j2, k2, j2 + 18, k2 + 18, color2);
            drawContext.drawItem(contents.get(i2), j2 + 1, k2 + 1);
            drawContext.drawStackOverlay(textRenderer, contents.get(i2), j2 + 1, k2 + 1);
        }

        matrices.popMatrix();
    }

    private boolean isContainerItem(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            boolean var10000;
            if (stack.getItem() instanceof BundleItem) {
                var10000 = true;
            } else {
                if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
                    return true;
                }

                var10000 = false;
            }

            return var10000;
        } else {
            return false;
        }
    }

    private List<ItemStack> readContents(ItemStack stack) {
        ArrayList list = new ArrayList();
        ContainerComponent containerComponent = (ContainerComponent)stack.get(DataComponentTypes.CONTAINER);
        if (containerComponent != null) {
            DefaultedList<ItemStack> defaultedList = DefaultedList.ofSize(27, ItemStack.EMPTY);
            containerComponent.copyTo(defaultedList);

            for (ItemStack stack2 : defaultedList) {
                if (!stack2.isEmpty()) {
                    list.add(stack2);
                }
            }

            return list;
        } else {
            BundleContentsComponent bundleContentsComponent = (BundleContentsComponent)stack.get(DataComponentTypes.BUNDLE_CONTENTS);
            if (bundleContentsComponent != null) {
                bundleContentsComponent.iterateCopy().forEach(list::add);
            }

            return list;
        }
    }

    private ShulkerPreview.Data_rq findRemembered(Entity entity) {
        long now = System.currentTimeMillis();
        this.map37.values().removeIf(data -> now - data.time() > 5000L);
        if (!this.map37.isEmpty() && mc.world != null) {
            ShulkerPreview.Data_rq data = null;
            double distance = 64.0;

            for (Entry entry : this.map37.entrySet()) {
                Entity entityById = mc.world.getEntityById((Integer)entry.getKey() / 2);
                if (entityById instanceof LivingEntity) {
                    double distance2 = (double)entityById.distanceTo(entity);
                    if (distance2 < distance) {
                        distance = distance2;
                        data = (ShulkerPreview.Data_rq)entry.getValue();
                    }
                }
            }

            return data;
        } else {
            return null;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && mc.player != null) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket) {
                for (SerializedEntry serializedEntry : entityTrackerUpdateS2CPacket.trackedValues()) {
                    Object val = serializedEntry.value();
                    if (val instanceof ItemStack stack) {
                        if (this.isContainerItem(stack)) {
                            List contents = this.readContents(stack);
                            if (!contents.isEmpty()) {
                                if (this.map36.size() >= 256) {
                                    this.map36.clear();
                                }

                                this.map36.put(entityTrackerUpdateS2CPacket.id(), new ShulkerPreview.Data_rq(contents, System.currentTimeMillis()));
                            }
                        }
                    }
                }
            } else if (packet instanceof EntityEquipmentUpdateS2CPacket entityEquipmentUpdateS2CPacket) {
                for (Pair pair : entityEquipmentUpdateS2CPacket.getEquipmentList()) {
                    if (pair.getFirst() == EquipmentSlot.MAINHAND || pair.getFirst() == EquipmentSlot.OFFHAND) {
                        int i = entityEquipmentUpdateS2CPacket.getEntityId() * 2 + (pair.getFirst() == EquipmentSlot.OFFHAND ? 1 : 0);
                        if (this.isContainerItem((ItemStack)pair.getSecond())) {
                            List contents = this.readContents((ItemStack)pair.getSecond());
                            if (!contents.isEmpty()) {
                                if (this.map37.size() >= 256) {
                                    this.map37.clear();
                                }

                                this.map37.put(i, new ShulkerPreview.Data_rq(contents, System.currentTimeMillis()));
                            }
                        } else {
                            this.map37.remove(i);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.map36.clear();
        this.map37.clear();
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.onGround.getValue() && mc.player != null && mc.world != null && mc.currentScreen == null) {
            long now = System.currentTimeMillis();
            this.map36.values().removeIf(data -> now - data.time() > 3000L);

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof ItemEntity) {
                    ItemEntity entity2 = (ItemEntity)entity;
                    if (entity2.isAlive()) {
                        ItemStack stack = entity2.getStack();
                        if (this.isContainerItem(stack)) {
                            double distance = (double)mc.player.distanceTo(entity2);
                            if (!(distance > 64.0)) {
                                List contents = this.contentsFor(stack, entity2, distance);
                                if (!contents.isEmpty()) {
                                    Vec3d vec = MathUtil.worldSpaceToScreenSpace(
                                        entity2.getEntityPos().add(0.0, (double)entity2.getHeight() + 0.25, 0.0)
                                    );
                                    if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                                        float f = Math.max(0.5F, 1.1F - (float)distance * 0.006F);
                                        this.drawPreview(displayEvent.getDrawContext(), (float)vec.x, (float)vec.y, f, contents);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map36.clear();
        this.map37.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rq(List<ItemStack> stacks, long time) {
    }
}
