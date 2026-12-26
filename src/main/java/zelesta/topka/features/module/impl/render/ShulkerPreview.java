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
    private static final int INT_VALUE = 27;
    private static final int INT_VALUE_2 = 18;
    private static final int INT_VALUE_3 = 256;
    private static final double DOUBLE_VALUE = 64.0;
    private static final long LONG_VALUE = 3000L;
    private static final long LONG_VALUE_2 = 5000L;
    public final BooleanSetting onGround = new BooleanSetting(this, "On ground", true);
    public final BooleanSetting onHover = new BooleanSetting(this, "On hover", true);
    private final TintSettings borderColor = new TintSettings(this, "Border color", "Custom border color", -2542593).defaultTo("Custom");
    private final Map<Integer, ShulkerPreview.Data_rq> map = new HashMap<>();
    private final Map<Integer, ShulkerPreview.Data_rq> map2 = new HashMap<>();

    public static ShulkerPreview get() {
        return Modules.get(ShulkerPreview.class);
    }

    public void renderHover(DrawContext var1, Slot var2, int var3, int var4) {
        if (this.isEnabled() && this.onHover.getValue() && mc.player != null && var2 != null && var2.hasStack()) {
            ItemStack itemstack = var2.getStack();
            if (this.priv_njl(itemstack)) {
                List list = this.priv_yjl(itemstack);
                if (!list.isEmpty()) {
                    this.priv_aajl(var1, (float)var3, (float)var4 - 6.0F, 0.75F, list);
                }
            }
        }
    }

    private List<ItemStack> priv_ljl(ItemStack var1, Entity var2, double var3) {
        List list = this.priv_yjl(var1);
        if (!list.isEmpty()) {
            return list;
        } else {
            ShulkerPreview.Data_rq shulkerpreview$data_rq = this.map.get(var2.getId());
            if (shulkerpreview$data_rq != null && System.currentTimeMillis() - shulkerpreview$data_rq.time() <= 3000L) {
                return shulkerpreview$data_rq.stacks();
            } else {
                ShulkerPreview.Data_rq shulkerpreview$data_rq1 = this.priv_mjl(var2);
                return shulkerpreview$data_rq1 != null ? shulkerpreview$data_rq1.stacks() : List.of();
            }
        }
    }

    private void priv_aajl(DrawContext var1, float var2, float var3, float var4, List<ItemStack> var5) {
        int i = Math.min(var5.size(), 27);
        int j = Math.max(2, (int)Math.ceil(Math.sqrt((double)i + 1.0)));
        int k = (int)Math.ceil((double)i / (double)j);
        int l = j * 18 + 8;
        int i1 = k * 18 + 8;
        int j1 = this.borderColor.get();
        int k1 = ColorUtil.getColor(0, 0, 0, 190);
        int l1 = ColorUtil.getColor(255, 255, 255, 40);
        TextRenderer textrenderer = mc.textRenderer;
        Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var2, var3);
        matrix3x2fstack.scale(var4, var4);
        var1.fill(-l / 2 - 1, -i1 - 1, l / 2 + 1, 1, j1);
        var1.fill(-l / 2, -i1, l / 2, 0, k1);

        for (int i2 = 0; i2 < i; i2++) {
            int j2 = -l / 2 + 4 + i2 % j * 18;
            int k2 = -i1 + 4 + i2 / j * 18;
            var1.fill(j2, k2, j2 + 18, k2 + 18, l1);
            var1.drawItem(var5.get(i2), j2 + 1, k2 + 1);
            var1.drawStackOverlay(textrenderer, var5.get(i2), j2 + 1, k2 + 1);
        }

        matrix3x2fstack.popMatrix();
    }

    private boolean priv_njl(ItemStack var1) {
        if (var1 != null && !var1.isEmpty()) {
            boolean var10000;
            if (var1.getItem() instanceof BundleItem) {
                var10000 = true;
            } else {
                if (var1.getItem() instanceof BlockItem blockitem && blockitem.getBlock() instanceof ShulkerBoxBlock) {
                    return true;
                }

                var10000 = false;
            }

            return var10000;
        } else {
            return false;
        }
    }

    private List<ItemStack> priv_yjl(ItemStack var1) {
        ArrayList arraylist = new ArrayList();
        ContainerComponent containercomponent = (ContainerComponent)var1.get(DataComponentTypes.CONTAINER);
        if (containercomponent != null) {
            DefaultedList<ItemStack> defaultedlist = DefaultedList.ofSize(27, ItemStack.EMPTY);
            containercomponent.copyTo(defaultedlist);

            for (ItemStack itemstack : defaultedlist) {
                if (!itemstack.isEmpty()) {
                    arraylist.add(itemstack);
                }
            }

            return arraylist;
        } else {
            BundleContentsComponent bundlecontentscomponent = (BundleContentsComponent)var1.get(DataComponentTypes.BUNDLE_CONTENTS);
            if (bundlecontentscomponent != null) {
                bundlecontentscomponent.iterateCopy().forEach(arraylist::add);
            }

            return arraylist;
        }
    }

    private ShulkerPreview.Data_rq priv_mjl(Entity var1) {
        long i = System.currentTimeMillis();
        this.map2.values().removeIf(var2x -> i - var2x.time() > 5000L);
        if (!this.map2.isEmpty() && mc.world != null) {
            ShulkerPreview.Data_rq shulkerpreview$data_rq = null;
            double d0 = 64.0;

            for (Entry entry : this.map2.entrySet()) {
                Entity entity = mc.world.getEntityById((Integer)entry.getKey() / 2);
                if (entity instanceof LivingEntity) {
                    double d1 = (double)entity.distanceTo(var1);
                    if (d1 < d0) {
                        d0 = d1;
                        shulkerpreview$data_rq = (ShulkerPreview.Data_rq)entry.getValue();
                    }
                }
            }

            return shulkerpreview$data_rq;
        } else {
            return null;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && mc.player != null) {
            Packet packet = var1.getPacket();
            if (packet instanceof EntityTrackerUpdateS2CPacket entitytrackerupdates2cpacket) {
                for (SerializedEntry serializedentry : entitytrackerupdates2cpacket.trackedValues()) {
                    Object val = serializedentry.value();
                    if (val instanceof ItemStack itemstack) {
                        if (this.priv_njl(itemstack)) {
                            List list = this.priv_yjl(itemstack);
                            if (!list.isEmpty()) {
                                if (this.map.size() >= 256) {
                                    this.map.clear();
                                }

                                this.map.put(entitytrackerupdates2cpacket.id(), new ShulkerPreview.Data_rq(list, System.currentTimeMillis()));
                            }
                        }
                    }
                }
            } else if (packet instanceof EntityEquipmentUpdateS2CPacket entityequipmentupdates2cpacket) {
                for (Pair pair : entityequipmentupdates2cpacket.getEquipmentList()) {
                    if (pair.getFirst() == EquipmentSlot.MAINHAND || pair.getFirst() == EquipmentSlot.OFFHAND) {
                        int i = entityequipmentupdates2cpacket.getEntityId() * 2 + (pair.getFirst() == EquipmentSlot.OFFHAND ? 1 : 0);
                        if (this.priv_njl((ItemStack)pair.getSecond())) {
                            List list1 = this.priv_yjl((ItemStack)pair.getSecond());
                            if (!list1.isEmpty()) {
                                if (this.map2.size() >= 256) {
                                    this.map2.clear();
                                }

                                this.map2.put(i, new ShulkerPreview.Data_rq(list1, System.currentTimeMillis()));
                            }
                        } else {
                            this.map2.remove(i);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.map.clear();
        this.map2.clear();
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.onGround.getValue() && mc.player != null && mc.world != null && mc.currentScreen == null) {
            long i = System.currentTimeMillis();
            this.map.values().removeIf(var2x -> i - var2x.time() > 3000L);

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof ItemEntity) {
                    ItemEntity itementity = (ItemEntity)entity;
                    if (itementity.isAlive()) {
                        ItemStack itemstack = itementity.getStack();
                        if (this.priv_njl(itemstack)) {
                            double d0 = (double)mc.player.distanceTo(itementity);
                            if (!(d0 > 64.0)) {
                                List list = this.priv_ljl(itemstack, itementity, d0);
                                if (!list.isEmpty()) {
                                    Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(
                                        itementity.getEntityPos().add(0.0, (double)itementity.getHeight() + 0.25, 0.0)
                                    );
                                    if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                                        float f = Math.max(0.5F, 1.1F - (float)d0 * 0.006F);
                                        this.priv_aajl(var1.getDrawContext(), (float)vec3d.x, (float)vec3d.y, f, list);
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
        this.map.clear();
        this.map2.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rq(List<ItemStack> stacks, long time) {
    }
}
