package zelesta.topka.other.utils.combat;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class ExplosionUtil implements IMinecraft {
    public static final float CRYSTAL_POWER = 6.0F;
    public static final float ANCHOR_POWER = 5.0F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private ExplosionUtil() {
    }

    public static boolean inRange(Vec3d entityPos, float var1, LivingEntity player) {
        double squaredDistance = player.squaredDistanceTo(entityPos);
        boolean flag;
        if (!(squaredDistance > ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1)
            && (
                squaredDistance == ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1
                    || ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1 > squaredDistance
            )) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    public static float calcExplosionImpact(float var0, double length, float var3) {
        double d = (1.0 - length / ((double)var3 * 2.0)) * (double)var0;
        return d <= 0.0 ? 0.0F : (float)Math.floor((d * d + d) / 2.0 * 7.0 * (double)(var3 * 2.0F) + 1.0);
    }

    private static float scaleForDifficulty(float var0) {
        return switch (mc.world.getDifficulty()) {
            case PEACEFUL -> 0.0F;
            case EASY -> Math.min(var0 * 0.5F + 1.0F, var0);
            case NORMAL -> var0;
            case HARD -> var0 * 1.5F;
            default -> throw new MatchException(null, null);
        };
    }

    public static boolean reaches(Vec3d vec, Vec3d entityPos, BlockPos blockPos, Entity player) {
        BlockHitResult hit = mc.world.raycast(new RaycastContext(vec, entityPos, ShapeType.COLLIDER, FluidHandling.NONE, player));
        boolean flag;
        if (hit.getType() != Type.MISS && !hit.getBlockPos().equals(blockPos)) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    public static float damage(Vec3d entityPos, float var1, LivingEntity player, float var3) {
        float f = calcExplosionImpact(var3, Math.sqrt(player.squaredDistanceTo(entityPos)), var1);
        if (!(f > 0.0F)) {
            if (f == 0.0F) {
                return 0.0F;
            }

            if (0.0F > f) {
                return 0.0F;
            }
        }

        float f1;
        if (!(player instanceof PlayerEntity)) {
            f1 = f;
        } else {
            f1 = scaleForDifficulty(f);
        }

        float damageLeft = DamageUtil.getDamageLeft(
            player, f1, mc.world.getDamageSources().badRespawnPoint(entityPos), (float)player.getArmor(), (float)player.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS)
        );
        StatusEffectInstance statusEffect = player.getStatusEffect(StatusEffects.RESISTANCE);
        float damageLeft2;
        if (statusEffect == null) {
            damageLeft2 = damageLeft;
        } else {
            int amplifier = statusEffect.getAmplifier();
            damageLeft2 = Math.max((float)(25 - (amplifier + 1 + (amplifier + 1) * 4)) * damageLeft / 25.0F, 0.0F);
        }

        return DamageUtil.getInflictedDamage(damageLeft2, protectionPoints(player));
    }

    public static float damage(Vec3d entityPos, float var1, LivingEntity player, BlockPos pos) {
        float f;
        if (inRange(entityPos, var1, player)) {
            f = damage(entityPos, var1, player, exposure(entityPos, player, pos));
        } else {
            f = 0.0F;
        }

        return f;
    }

    private static float protectionPoints(LivingEntity player) {
        EquipmentSlot[] equipmentSlots = EQUIPMENT_SLOTS;
        int equipmentSlotCount = equipmentSlots.length;
        int j = 0;
        int k = 0;

        while (k < equipmentSlotCount) {
            Iterator iterator = player.getEquippedStack(equipmentSlots[k]).getEnchantments().getEnchantmentEntries().iterator();
            int l = j;

            while (iterator.hasNext()) {
                Object object = iterator.next();
                int i1;
                if (!((RegistryEntry)((Entry)object).getKey()).matchesKey(Enchantments.PROTECTION)) {
                    if (!((RegistryEntry)((Entry)object).getKey()).matchesKey(Enchantments.BLAST_PROTECTION)) {
                        i1 = l;
                    } else {
                        i1 = l + ((Entry)object).getIntValue() * 2;
                    }
                } else {
                    i1 = l + ((Entry)object).getIntValue();
                }

                l = i1;
            }

            int j1 = k + 1;
            j = l;
            k = j1;
        }

        return (float)j;
    }

    public static boolean survives(LivingEntity living, float var1) {
        float health = living.getHealth();
        float absorptionAmount = living.getAbsorptionAmount();
        boolean flag;
        if (!(var1 > absorptionAmount + health) && var1 != absorptionAmount + health && absorptionAmount + health > var1) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    public static List<Vec3d> samplePoints(Entity player) {
        Box box = player.getBoundingBox();
        double maxX = box.maxX;
        double minX = box.minX;
        double maxY = box.maxY;
        double minY = box.minY;
        double maxZ = box.maxZ;
        double minZ = box.minZ;
        double d6 = Math.floor(1.0 / (1.0 / (maxX - minX + (maxX - minX) + 1.0)));
        double d7 = Math.floor(1.0 / (1.0 / (maxZ - minZ + (maxZ - minZ) + 1.0)));
        ArrayList list = new ArrayList();

        for (double d8 = 0.0; !(d8 > 1.0) && (d8 == 1.0 || 1.0 > d8); d8 += 1.0 / (maxX - minX + (maxX - minX) + 1.0)) {
            for (double d9 = 0.0; !(d9 > 1.0) && (d9 == 1.0 || 1.0 > d9); d9 += 1.0 / (maxY - minY + (maxY - minY) + 1.0)) {
                for (double d10 = 0.0; !(d10 > 1.0) && (d10 == 1.0 || 1.0 > d10); d10 += 1.0 / (maxZ - minZ + (maxZ - minZ) + 1.0)) {
                    list.add(
                        new Vec3d(
                            MathHelper.lerp(d8, box.minX, box.maxX) + (1.0 - d6 * (1.0 / (maxX - minX + (maxX - minX) + 1.0))) * 0.5,
                            MathHelper.lerp(d9, box.minY, box.maxY),
                            MathHelper.lerp(d10, box.minZ, box.maxZ) + (1.0 - d7 * (1.0 / (maxZ - minZ + (maxZ - minZ) + 1.0))) * 0.5
                        )
                    );
                }
            }
        }

        return list;
    }

    public static boolean anchorsExplode(BlockPos blockPos) {
        boolean flag;
        if (Boolean.TRUE.equals(mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, blockPos))) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    public static float exposure(Vec3d entityPos, Entity player, BlockPos pos) {
        List list = samplePoints(player);
        Iterator iterator = list.iterator();
        int i = 0;

        while (iterator.hasNext()) {
            i = reaches((Vec3d)iterator.next(), entityPos, pos, player) ? i + 1 : i;
        }

        float f;
        if (!list.isEmpty()) {
            f = (float)i / (float)list.size();
        } else {
            f = 0.0F;
        }

        return f;
    }
}
