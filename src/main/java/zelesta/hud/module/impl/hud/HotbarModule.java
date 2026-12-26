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
    private static final float FLOAT_VALUE_16 = 26.0F;
    private static final float FLOAT_VALUE_17 = 18.0F;
    private static final float FLOAT_VALUE_18 = 2.0F;
    private static final float FLOAT_VALUE_19 = 2.0F;
    private static final float FLOAT_VALUE_20 = 266.0F;
    private static final float FLOAT_VALUE_21 = 306.0F;
    private static final float FLOAT_VALUE_22 = 10.0F;
    private static final float FLOAT_VALUE_23 = 3.5F;
    private static final float FLOAT_VALUE_24 = 13.5F;
    private static final float FLOAT_VALUE_25 = 2.5F;
    private static final float FLOAT_VALUE_26 = 2.5F;
    private static final float FLOAT_VALUE_27 = 2.5F;
    private static final float FLOAT_VALUE_28 = 16.0F;
    private static final float FLOAT_VALUE_29 = 21.0F;
    private static final float FLOAT_VALUE_30 = 55.0F;
    private static final float FLOAT_VALUE_31 = 4.0F;
    private static final float FLOAT_VALUE_32 = 131.0F;
    private static final float FLOAT_VALUE_33 = 11.0F;
    private static final int INT_VALUE_3 = -642131969;
    private final HudBooleanSetting armorBar = this.add(new HudBooleanSetting("armor_bar", true));
    private static final ItemStack[] ITEM_STACKS = new ItemStack[]{
        new ItemStack(Items.DIAMOND_SWORD),
        new ItemStack(Items.DIAMOND_PICKAXE),
        new ItemStack(Items.SHIELD),
        new ItemStack(Items.GOLDEN_APPLE, 12),
        new ItemStack(Items.COOKED_BEEF, 64),
        new ItemStack(Items.ENDER_PEARL, 16),
        potionStack(Items.SPLASH_POTION, Potions.HEALING, 3),
        new ItemStack(Items.OBSIDIAN, 64),
        potionStack(Items.POTION, Potions.SWIFTNESS, 2)
    };
    private static final ItemStack ITEM_STACK = new ItemStack(Items.TOTEM_OF_UNDYING);
    private float floatValue4 = 20.0F;
    private float health = 20.0F;
    private float health2 = 20.0F;
    private long lastTime4 = 0L;
    private long lastTime5 = 0L;
    private float floatValue5 = 0.0F;
    private float floatValue6 = 0.0F;
    private static final double DOUBLE_VALUE_2 = 0.26;
    private static final double DOUBLE_VALUE_3 = 0.74;
    private static final float FLOAT_VALUE_34 = 0.9F;
    private static final float FLOAT_VALUE_35 = 10.0F;

    public HotbarModule() {
        super("hotbar", false, HudAnchor.BOTTOM, 0.0F, -8.0F);
    }

    @Override
    public int icon() {
        return 58412;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        boolean flag = player == null || !player.isCreative() && !player.isSpectator();
        boolean flag1 = flag && this.armorBar.isOn();
        float y = flag1 ? 11.0F : 0.0F;
        float y2 = flag ? y + 21.0F : 0.0F;
        boolean isGlass = PieceStyle.isGlass();
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        boolean flag4 = hud != null && hud.preview && player == null;
        long now = System.currentTimeMillis();
        long now2 = System.nanoTime();
        float clamped = this.lastTime5 > 0L ? Math.clamp((float)(now2 - this.lastTime5) / 1.0E9F, 0.001F, 0.1F) : 0.016F;
        this.lastTime5 = now2;
        ItemStack stack = player != null ? player.getOffHandStack() : ItemStack.EMPTY;
        boolean flag5 = !stack.isEmpty() || flag4;
        float clamped2 = Math.clamp(hud.animate("hb:offhand", flag5 ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
        float x = 0.0F;
        if (flag1) {
            this.drawArmor(hud, player, x, clamped);
        }

        if (flag) {
            this.drawHealthAndFood(hud, player, x, y, clamped, now);
            if (!Removals.hides("Experience bar")) {
                this.drawExperience(hud, player, x, y, clamped);
            }
        }

        if (clamped2 > 0.005F) {
            float x2 = -40.0F * clamped2;
            float getAlpha = hud.getAlpha;
            hud.getAlpha = getAlpha * clamped2;
            if (isGlass) {
                PieceStyle.drawHudGlass(hud, x2, y2, 34.0F, 34.0F, 8.0F);
            }

            if (!isLiquidGlass) {
                int color = HudColors.fade(PieceStyle.tileFill(), clamped2);
                PieceStyle.rr(hud.penalizedPathLength, x2, y2, 34.0F, 34.0F, 8.0F, color);
            }

            this.drawSlotBackground(hud, x2 + 4.0F, y2 + 4.0F);
            this.drawStack(hud, x2 + 4.0F, y2 + 4.0F, flag4 ? ITEM_STACK : stack);
            hud.getAlpha = getAlpha;
        }

        if (isGlass) {
            PieceStyle.drawHudGlass(hud, x, y2, 266.0F, 34.0F, 8.0F);
        }

        if (!isLiquidGlass) {
            PieceStyle.rr(hud.penalizedPathLength, x, y2, 266.0F, 34.0F, 8.0F, PieceStyle.tileFill());
        }

        int selectedSlot = player != null ? player.getInventory().getSelectedSlot() : 0;
        float f6 = hud.animate("hb:slot", (float)selectedSlot, 0.26, 0.74);
        float velocity = (float)hud.spring("hb:slot", (double)selectedSlot, 0.26, 0.74).velocity();

        for (int l1 = 0; l1 < 9; l1++) {
            this.drawSlotBackground(hud, x + 4.0F + (float)l1 * 29.0F, y2 + 4.0F);
        }

        float f13 = Math.min(Math.abs(velocity) * 0.9F, 10.0F);
        float width = 26.0F + f13;
        float height = 26.0F - f13 * 0.22F;
        float x2 = x + 4.0F + f6 * 29.0F - f13 / 2.0F;
        float y3 = y2 + 4.0F + (26.0F - height) / 2.0F;
        int color = PieceStyle.A();
        int color2 = color & 16777215 | (isLiquidGlass ? 587202560 : 939524096);
        PieceStyle.rr(hud.penalizedPathLength, x2, y3, width, height, 6.0F, color2);
        PieceStyle.border(hud.penalizedPathLength, x2 + 0.75F, y3 + 0.75F, width - 1.5F, height - 1.5F, 6.0F, 1.5F, color);

        for (int j1 = 0; j1 < 9; j1++) {
            ItemStack empty = player != null
                ? player.getInventory().getStack(j1)
                : (flag4 ? ITEM_STACKS[j1] : ItemStack.EMPTY);
            this.drawStack(hud, x + 4.0F + (float)j1 * 29.0F, y2 + 4.0F, empty);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        boolean flag = player == null || !player.isCreative() && !player.isSpectator();
        return new Measure(266.0F, flag ? 55.0F + (this.armorBar.isOn() ? 11.0F : 0.0F) : 34.0F);
    }

    private void drawHealthAndFood(HudContext hud, ClientPlayerEntity player, float x, float y, float var5, long lastTime) {
        float f = 4.0F;
        float width = 131.0F;
        float health = player != null ? player.getHealth() : 20.0F;
        float maxHealth = player != null ? Math.max(1.0F, player.getMaxHealth()) : 20.0F;
        float absorptionAmount = player != null ? player.getAbsorptionAmount() : 0.0F;
        float f5 = 1.0F - (float)Math.exp((double)(-var5 * 12.0F));
        this.floatValue4 = this.floatValue4 + (health - this.floatValue4) * Math.clamp(f5, 0.01F, 1.0F);
        if (health < this.health2) {
            this.health = this.health2;
            this.lastTime4 = lastTime;
        } else if (health > this.health2) {
            this.health = health;
        }

        this.health2 = health;
        if (this.health > health && lastTime - this.lastTime4 > 400L) {
            float f6 = 1.0F - (float)Math.exp((double)(-var5 * 6.0F));
            this.health = this.health + (health - this.health) * Math.clamp(f6, 0.01F, 1.0F);
            if (Math.abs(this.health - health) < 0.05F) {
                this.health = health;
            }
        }

        int foodLevel = player != null ? player.getHungerManager().getFoodLevel() : 20;
        float clamped = Math.clamp((float)foodLevel / 20.0F, 0.0F, 1.0F);
        float y2 = y + 3.5F;
        if (absorptionAmount > 0.0F) {
            float width2 = width * Math.clamp(absorptionAmount / maxHealth, 0.0F, 1.0F);
            PieceStyle.rr(hud.penalizedPathLength, x, y, width2, 2.5F, 1.25F, -10496);
        }

        PieceStyle.rr(hud.penalizedPathLength, x, y2, width, 10.0F, 3.0F, PieceStyle.trackFill());
        float width2 = width * Math.clamp(this.health / maxHealth, 0.0F, 1.0F);
        if (width2 > 0.0F) {
            PieceStyle.rr(hud.penalizedPathLength, x, y2, width2, 10.0F, 3.0F, -2130728278);
        }

        float width3 = width * Math.clamp(this.floatValue4 / maxHealth, 0.0F, 1.0F);
        if (width3 > 0.0F) {
            PieceStyle.rr(hud.penalizedPathLength, x, y2, width3, 10.0F, 3.0F, -637586603);
        }

        String text = String.format(Locale.ROOT, "%.0f", health);
        PieceStyle.txt(hud.penalizedPathLength, hud, text, x + width / 2.0F, y2 + 5.0F, 8.0F, -1, true, 2);
        float x2 = x + width + f;
        float y3 = y + 3.5F;
        PieceStyle.rr(hud.penalizedPathLength, x2, y3, width, 10.0F, 3.0F, PieceStyle.trackFill());
        if (clamped > 0.0F) {
            PieceStyle.rr(hud.penalizedPathLength, x2, y3, width * clamped, 10.0F, 3.0F, -637558744);
        }

        String text2 = String.valueOf(foodLevel);
        PieceStyle.txt(hud.penalizedPathLength, hud, text2, x2 + width / 2.0F, y3 + 5.0F, 8.0F, -1, true, 2);
    }

    private void drawExperience(HudContext hud, ClientPlayerEntity player, float x, float y, float var5) {
        float experienceProgress = player != null ? player.experienceProgress : 0.65F;
        float f1 = 1.0F - (float)Math.exp((double)(-var5 * 14.0F));
        this.floatValue5 = this.floatValue5 + (experienceProgress - this.floatValue5) * Math.clamp(f1, 0.01F, 1.0F);
        float y2 = y + 16.0F;
        PieceStyle.rr(hud.penalizedPathLength, x, y2, 266.0F, 2.5F, 1.25F, PieceStyle.trackFill());
        float width = 266.0F * Math.clamp(this.floatValue5, 0.0F, 1.0F);
        if (width > 0.0F) {
            PieceStyle.rr(hud.penalizedPathLength, x, y2, width, 2.5F, 1.25F, -12394377);
        }
    }

    private void drawArmor(HudContext hud, ClientPlayerEntity player, float x, float var4) {
        int armor = player != null ? player.getArmor() : 14;
        float f = 1.0F - (float)Math.exp((double)(-var4 * 12.0F));
        this.floatValue6 = this.floatValue6 + ((float)armor - this.floatValue6) * Math.clamp(f, 0.01F, 1.0F);
        PieceStyle.rr(hud.penalizedPathLength, x, 0.0F, 131.0F, 10.0F, 3.0F, PieceStyle.trackFill());
        float width = 131.0F * Math.clamp(this.floatValue6 / 20.0F, 0.0F, 1.0F);
        if (width > 0.0F) {
            PieceStyle.rr(hud.penalizedPathLength, x, 0.0F, width, 10.0F, 3.0F, -642131969);
        }

        PieceStyle.txt(hud.penalizedPathLength, hud, String.valueOf(armor), x + 65.5F, 5.0F, 8.0F, -1, true, 2);
    }

    private static ItemStack potionStack(Item splashPotion, RegistryEntry<Potion> swiftness, int var2) {
        ItemStack stack = new ItemStack(splashPotion, var2);
        stack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(swiftness));
        return stack;
    }

    private void drawSlotBackground(HudContext hud, float x, float y) {
        PieceStyle.rr(hud.penalizedPathLength, x, y, 26.0F, 26.0F, 6.0F, PieceStyle.slotFill());
    }

    private void drawStack(HudContext hud, float var2, float var3, ItemStack empty) {
        if (!empty.isEmpty()) {
            float f = 5.0F;
            hud.clip(var2 + 1.0F, var3 + 1.0F, 24.0F, 24.0F);

            try {
                hud.item(empty, var2 + f, var3 + f, 16.0F);
            } finally {
                hud.unclip();
            }

            if (empty.getCount() > 1) {
                String text = String.valueOf(empty.getCount());
                PieceStyle.txt(hud.penalizedPathLength, hud, text, var2 + 24.0F, var3 + 21.0F, 7.5F, -1, true, 1);
            }

            if (empty.isDamageable()) {
                float f3 = 1.0F - (float)empty.getDamage() / (float)empty.getMaxDamage();
                int color = f3 > 0.5F ? -10497185 : (f3 > 0.25F ? -1653942 : -1547697);
                float x = var2 + 4.0F;
                float y = var3 + 26.0F - 2.0F - 2.0F;
                PieceStyle.rr(hud.penalizedPathLength, x, y, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                PieceStyle.rr(hud.penalizedPathLength, x, y, 18.0F * Math.clamp(f3, 0.0F, 1.0F), 2.0F, 1.0F, color);
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
