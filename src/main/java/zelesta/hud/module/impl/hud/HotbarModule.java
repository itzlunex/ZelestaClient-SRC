package zelesta.hud.module.impl.hud;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.potion.Potions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.HudColors;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
public final class HotbarModule extends HudElement {
    private static final float FLOAT_VALUE = 26.0F;
    private static final float FLOAT_VALUE_2 = 18.0F;
    private static final float FLOAT_VALUE_3 = 2.0F;
    private static final float FLOAT_VALUE_4 = 2.0F;
    private static final float FLOAT_VALUE_5 = 266.0F;
    private static final float FLOAT_VALUE_6 = 306.0F;
    private static final float FLOAT_VALUE_7 = 10.0F;
    private static final float FLOAT_VALUE_8 = 3.5F;
    private static final float FLOAT_VALUE_9 = 13.5F;
    private static final float FLOAT_VALUE_10 = 2.5F;
    private static final float FLOAT_VALUE_11 = 2.5F;
    private static final float FLOAT_VALUE_12 = 2.5F;
    private static final float FLOAT_VALUE_13 = 16.0F;
    private static final float FLOAT_VALUE_14 = 21.0F;
    private static final float FLOAT_VALUE_15 = 55.0F;
    private static final float FLOAT_VALUE_16 = 4.0F;
    private static final float FLOAT_VALUE_17 = 131.0F;
    private static final float FLOAT_VALUE_18 = 11.0F;
    private static final int INT_VALUE = -642131969;
    private final HudBooleanSetting armorBar = this.add(new HudBooleanSetting("armor_bar", true));
    private static final ItemStack[] ITEM_STACKS = new ItemStack[]{
        new ItemStack(Items.DIAMOND_SWORD),
        new ItemStack(Items.DIAMOND_PICKAXE),
        new ItemStack(Items.SHIELD),
        new ItemStack(Items.GOLDEN_APPLE, 12),
        new ItemStack(Items.COOKED_BEEF, 64),
        new ItemStack(Items.ENDER_PEARL, 16),
        priv_xz(Items.SPLASH_POTION, Potions.HEALING, 3),
        new ItemStack(Items.OBSIDIAN, 64),
        priv_xz(Items.POTION, Potions.SWIFTNESS, 2)
    };
    private static final ItemStack ITEM_STACK = new ItemStack(Items.TOTEM_OF_UNDYING);
    private float floatValue = 20.0F;
    private float floatValue2 = 20.0F;
    private float floatValue3 = 20.0F;
    private long longValue = 0L;
    private long longValue2 = 0L;
    private float floatValue4 = 0.0F;
    private float floatValue5 = 0.0F;
    private static final double DOUBLE_VALUE = 0.26;
    private static final double DOUBLE_VALUE_2 = 0.74;
    private static final float FLOAT_VALUE_19 = 0.9F;
    private static final float FLOAT_VALUE_20 = 10.0F;

    public HotbarModule() {
        super("hotbar", false, HudAnchor.BOTTOM, 0.0F, -8.0F);
    }

    @Override
    public int icon() {
        return 58412;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        boolean flag = clientplayerentity == null || !clientplayerentity.isCreative() && !clientplayerentity.isSpectator();
        boolean flag1 = flag && this.armorBar.isOn();
        float f = flag1 ? 11.0F : 0.0F;
        float f1 = flag ? f + 21.0F : 0.0F;
        boolean flag2 = PieceStyle.isGlass();
        boolean flag3 = PieceStyle.isLiquidGlass();
        boolean flag4 = var1 != null && var1.preview && clientplayerentity == null;
        long i = System.currentTimeMillis();
        long j = System.nanoTime();
        float f2 = this.longValue2 > 0L ? Math.clamp((float)(j - this.longValue2) / 1.0E9F, 0.001F, 0.1F) : 0.016F;
        this.longValue2 = j;
        ItemStack itemstack = clientplayerentity != null ? clientplayerentity.getOffHandStack() : ItemStack.EMPTY;
        boolean flag5 = !itemstack.isEmpty() || flag4;
        float f3 = Math.clamp(var1.animate("hb:offhand", flag5 ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
        float f4 = 0.0F;
        if (flag1) {
            this.priv_oz(var1, clientplayerentity, f4, f2);
        }

        if (flag) {
            this.priv_uz(var1, clientplayerentity, f4, f, f2, i);
            if (!Removals.hides("Experience bar")) {
                this.priv_vz(var1, clientplayerentity, f4, f, f2);
            }
        }

        if (f3 > 0.005F) {
            float f5 = -40.0F * f3;
            float f7 = var1.getAlpha;
            var1.getAlpha = f7 * f3;
            if (flag2) {
                PieceStyle.drawHudGlass(var1, f5, f1, 34.0F, 34.0F, 8.0F);
            }

            if (!flag3) {
                int k = HudColors.fade(PieceStyle.tileFill(), f3);
                PieceStyle.rr(var1.penalizedPathLength, f5, f1, 34.0F, 34.0F, 8.0F, k);
            }

            this.priv_ez(var1, f5 + 4.0F, f1 + 4.0F);
            this.priv_iz(var1, f5 + 4.0F, f1 + 4.0F, flag4 ? ITEM_STACK : itemstack);
            var1.getAlpha = f7;
        }

        if (flag2) {
            PieceStyle.drawHudGlass(var1, f4, f1, 266.0F, 34.0F, 8.0F);
        }

        if (!flag3) {
            PieceStyle.rr(var1.penalizedPathLength, f4, f1, 266.0F, 34.0F, 8.0F, PieceStyle.tileFill());
        }

        int k1 = clientplayerentity != null ? clientplayerentity.getInventory().getSelectedSlot() : 0;
        float f6 = var1.animate("hb:slot", (float)k1, 0.26, 0.74);
        float f12 = (float)var1.spring("hb:slot", (double)k1, 0.26, 0.74).velocity();

        for (int l1 = 0; l1 < 9; l1++) {
            this.priv_ez(var1, f4 + 4.0F + (float)l1 * 29.0F, f1 + 4.0F);
        }

        float f13 = Math.min(Math.abs(f12) * 0.9F, 10.0F);
        float f8 = 26.0F + f13;
        float f9 = 26.0F - f13 * 0.22F;
        float f10 = f4 + 4.0F + f6 * 29.0F - f13 / 2.0F;
        float f11 = f1 + 4.0F + (26.0F - f9) / 2.0F;
        int l = PieceStyle.A();
        int i1 = l & 16777215 | (flag3 ? 587202560 : 939524096);
        PieceStyle.rr(var1.penalizedPathLength, f10, f11, f8, f9, 6.0F, i1);
        PieceStyle.border(var1.penalizedPathLength, f10 + 0.75F, f11 + 0.75F, f8 - 1.5F, f9 - 1.5F, 6.0F, 1.5F, l);

        for (int j1 = 0; j1 < 9; j1++) {
            ItemStack itemstack1 = clientplayerentity != null
                ? clientplayerentity.getInventory().getStack(j1)
                : (flag4 ? ITEM_STACKS[j1] : ItemStack.EMPTY);
            this.priv_iz(var1, f4 + 4.0F + (float)j1 * 29.0F, f1 + 4.0F, itemstack1);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        boolean flag = clientplayerentity == null || !clientplayerentity.isCreative() && !clientplayerentity.isSpectator();
        return new Measure(266.0F, flag ? 55.0F + (this.armorBar.isOn() ? 11.0F : 0.0F) : 34.0F);
    }

    private void priv_uz(HudContext var1, ClientPlayerEntity var2, float var3, float var4, float var5, long var6) {
        float f = 4.0F;
        float f1 = 131.0F;
        float f2 = var2 != null ? var2.getHealth() : 20.0F;
        float f3 = var2 != null ? Math.max(1.0F, var2.getMaxHealth()) : 20.0F;
        float f4 = var2 != null ? var2.getAbsorptionAmount() : 0.0F;
        float f5 = 1.0F - (float)Math.exp((double)(-var5 * 12.0F));
        this.floatValue = this.floatValue + (f2 - this.floatValue) * Math.clamp(f5, 0.01F, 1.0F);
        if (f2 < this.floatValue3) {
            this.floatValue2 = this.floatValue3;
            this.longValue = var6;
        } else if (f2 > this.floatValue3) {
            this.floatValue2 = f2;
        }

        this.floatValue3 = f2;
        if (this.floatValue2 > f2 && var6 - this.longValue > 400L) {
            float f6 = 1.0F - (float)Math.exp((double)(-var5 * 6.0F));
            this.floatValue2 = this.floatValue2 + (f2 - this.floatValue2) * Math.clamp(f6, 0.01F, 1.0F);
            if (Math.abs(this.floatValue2 - f2) < 0.05F) {
                this.floatValue2 = f2;
            }
        }

        int i = var2 != null ? var2.getHungerManager().getFoodLevel() : 20;
        float f7 = Math.clamp((float)i / 20.0F, 0.0F, 1.0F);
        float f8 = var4 + 3.5F;
        if (f4 > 0.0F) {
            float f9 = f1 * Math.clamp(f4 / f3, 0.0F, 1.0F);
            PieceStyle.rr(var1.penalizedPathLength, var3, var4, f9, 2.5F, 1.25F, -10496);
        }

        PieceStyle.rr(var1.penalizedPathLength, var3, f8, f1, 10.0F, 3.0F, PieceStyle.trackFill());
        float f13 = f1 * Math.clamp(this.floatValue2 / f3, 0.0F, 1.0F);
        if (f13 > 0.0F) {
            PieceStyle.rr(var1.penalizedPathLength, var3, f8, f13, 10.0F, 3.0F, -2130728278);
        }

        float f10 = f1 * Math.clamp(this.floatValue / f3, 0.0F, 1.0F);
        if (f10 > 0.0F) {
            PieceStyle.rr(var1.penalizedPathLength, var3, f8, f10, 10.0F, 3.0F, -637586603);
        }

        String s = String.format(Locale.ROOT, "%.0f", f2);
        PieceStyle.txt(var1.penalizedPathLength, var1, s, var3 + f1 / 2.0F, f8 + 5.0F, 8.0F, -1, true, 2);
        float f11 = var3 + f1 + f;
        float f12 = var4 + 3.5F;
        PieceStyle.rr(var1.penalizedPathLength, f11, f12, f1, 10.0F, 3.0F, PieceStyle.trackFill());
        if (f7 > 0.0F) {
            PieceStyle.rr(var1.penalizedPathLength, f11, f12, f1 * f7, 10.0F, 3.0F, -637558744);
        }

        String s1 = String.valueOf(i);
        PieceStyle.txt(var1.penalizedPathLength, var1, s1, f11 + f1 / 2.0F, f12 + 5.0F, 8.0F, -1, true, 2);
    }

    private void priv_vz(HudContext var1, ClientPlayerEntity var2, float var3, float var4, float var5) {
        float f = var2 != null ? var2.experienceProgress : 0.65F;
        float f1 = 1.0F - (float)Math.exp((double)(-var5 * 14.0F));
        this.floatValue4 = this.floatValue4 + (f - this.floatValue4) * Math.clamp(f1, 0.01F, 1.0F);
        float f2 = var4 + 16.0F;
        PieceStyle.rr(var1.penalizedPathLength, var3, f2, 266.0F, 2.5F, 1.25F, PieceStyle.trackFill());
        float f3 = 266.0F * Math.clamp(this.floatValue4, 0.0F, 1.0F);
        if (f3 > 0.0F) {
            PieceStyle.rr(var1.penalizedPathLength, var3, f2, f3, 2.5F, 1.25F, -12394377);
        }
    }

    private void priv_oz(HudContext var1, ClientPlayerEntity var2, float var3, float var4) {
        int i = var2 != null ? var2.getArmor() : 14;
        float f = 1.0F - (float)Math.exp((double)(-var4 * 12.0F));
        this.floatValue5 = this.floatValue5 + ((float)i - this.floatValue5) * Math.clamp(f, 0.01F, 1.0F);
        PieceStyle.rr(var1.penalizedPathLength, var3, 0.0F, 131.0F, 10.0F, 3.0F, PieceStyle.trackFill());
        float f1 = 131.0F * Math.clamp(this.floatValue5 / 20.0F, 0.0F, 1.0F);
        if (f1 > 0.0F) {
            PieceStyle.rr(var1.penalizedPathLength, var3, 0.0F, f1, 10.0F, 3.0F, -642131969);
        }

        PieceStyle.txt(var1.penalizedPathLength, var1, String.valueOf(i), var3 + 65.5F, 5.0F, 8.0F, -1, true, 2);
    }

    private static ItemStack priv_xz(Item var0, RegistryEntry<Potion> var1, int var2) {
        ItemStack itemstack = new ItemStack(var0, var2);
        itemstack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(var1));
        return itemstack;
    }

    private void priv_ez(HudContext var1, float var2, float var3) {
        PieceStyle.rr(var1.penalizedPathLength, var2, var3, 26.0F, 26.0F, 6.0F, PieceStyle.slotFill());
    }

    private void priv_iz(HudContext var1, float var2, float var3, ItemStack var4) {
        if (!var4.isEmpty()) {
            float f = 5.0F;
            var1.clip(var2 + 1.0F, var3 + 1.0F, 24.0F, 24.0F);

            try {
                var1.item(var4, var2 + f, var3 + f, 16.0F);
            } finally {
                var1.unclip();
            }

            if (var4.getCount() > 1) {
                String s = String.valueOf(var4.getCount());
                PieceStyle.txt(var1.penalizedPathLength, var1, s, var2 + 24.0F, var3 + 21.0F, 7.5F, -1, true, 1);
            }

            if (var4.isDamageable()) {
                float f3 = 1.0F - (float)var4.getDamage() / (float)var4.getMaxDamage();
                int i = f3 > 0.5F ? -10497185 : (f3 > 0.25F ? -1653942 : -1547697);
                float f1 = var2 + 4.0F;
                float f2 = var3 + 26.0F - 2.0F - 2.0F;
                PieceStyle.rr(var1.penalizedPathLength, f1, f2, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                PieceStyle.rr(var1.penalizedPathLength, f1, f2, 18.0F * Math.clamp(f3, 0.0F, 1.0F), 2.0F, 1.0F, i);
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
