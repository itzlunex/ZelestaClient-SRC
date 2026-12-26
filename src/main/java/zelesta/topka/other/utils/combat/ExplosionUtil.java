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

    public static boolean inRange(Vec3d var0, float var1, LivingEntity var2) {
        double d0 = var2.squaredDistanceTo(var0);
        boolean flag;
        if (!(d0 > ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1)
            && (
                d0 == ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1
                    || ((double)var1 + (double)var1) * (double)var1 + ((double)var1 + (double)var1) * (double)var1 > d0
            )) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    public static float calcExplosionImpact(float var0, double var1, float var3) {
        double d = (1.0 - var1 / ((double)var3 * 2.0)) * (double)var0;
        return d <= 0.0 ? 0.0F : (float)Math.floor((d * d + d) / 2.0 * 7.0 * (double)(var3 * 2.0F) + 1.0);
    }

    private static float priv_krg(float var0) {
        return switch (mc.world.getDifficulty()) {
            case PEACEFUL -> 0.0F;
            case EASY -> Math.min(var0 * 0.5F + 1.0F, var0);
            case NORMAL -> var0;
            case HARD -> var0 * 1.5F;
            default -> throw new MatchException(null, null);
        };
    }

    public static boolean reaches(Vec3d var0, Vec3d var1, BlockPos var2, Entity var3) {
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var0, var1, ShapeType.COLLIDER, FluidHandling.NONE, var3));
        boolean flag;
        if (blockhitresult.getType() != Type.MISS && !blockhitresult.getBlockPos().equals(var2)) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    public static float damage(Vec3d var0, float var1, LivingEntity var2, float var3) {
        float f = calcExplosionImpact(var3, Math.sqrt(var2.squaredDistanceTo(var0)), var1);
        if (!(f > 0.0F)) {
            if (f == 0.0F) {
                return 0.0F;
            }

            if (0.0F > f) {
                return 0.0F;
            }
        }

        float f1;
        if (!(var2 instanceof PlayerEntity)) {
            f1 = f;
        } else {
            f1 = priv_krg(f);
        }

        float f2 = DamageUtil.getDamageLeft(
            var2, f1, mc.world.getDamageSources().badRespawnPoint(var0), (float)var2.getArmor(), (float)var2.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS)
        );
        StatusEffectInstance statuseffectinstance = var2.getStatusEffect(StatusEffects.RESISTANCE);
        float f3;
        if (statuseffectinstance == null) {
            f3 = f2;
        } else {
            int i = statuseffectinstance.getAmplifier();
            f3 = Math.max((float)(25 - (i + 1 + (i + 1) * 4)) * f2 / 25.0F, 0.0F);
        }

        return DamageUtil.getInflictedDamage(f3, priv_drg(var2));
    }

    public static float damage(Vec3d var0, float var1, LivingEntity var2, BlockPos var3) {
        float f;
        if (inRange(var0, var1, var2)) {
            f = damage(var0, var1, var2, exposure(var0, var2, var3));
        } else {
            f = 0.0F;
        }

        return f;
    }

    private static float priv_drg(LivingEntity var0) {
        EquipmentSlot[] aequipmentslot = EQUIPMENT_SLOTS;
        int i = aequipmentslot.length;
        int j = 0;
        int k = 0;

        while (k < i) {
            Iterator iterator = var0.getEquippedStack(aequipmentslot[k]).getEnchantments().getEnchantmentEntries().iterator();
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

    public static boolean survives(LivingEntity var0, float var1) {
        float f = var0.getHealth();
        float f1 = var0.getAbsorptionAmount();
        boolean flag;
        if (!(var1 > f1 + f) && var1 != f1 + f && f1 + f > var1) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    public static List<Vec3d> samplePoints(Entity var0) {
        Box box = var0.getBoundingBox();
        double d0 = box.maxX;
        double d1 = box.minX;
        double d2 = box.maxY;
        double d3 = box.minY;
        double d4 = box.maxZ;
        double d5 = box.minZ;
        double d6 = Math.floor(1.0 / (1.0 / (d0 - d1 + (d0 - d1) + 1.0)));
        double d7 = Math.floor(1.0 / (1.0 / (d4 - d5 + (d4 - d5) + 1.0)));
        ArrayList arraylist = new ArrayList();

        for (double d8 = 0.0; !(d8 > 1.0) && (d8 == 1.0 || 1.0 > d8); d8 += 1.0 / (d0 - d1 + (d0 - d1) + 1.0)) {
            for (double d9 = 0.0; !(d9 > 1.0) && (d9 == 1.0 || 1.0 > d9); d9 += 1.0 / (d2 - d3 + (d2 - d3) + 1.0)) {
                for (double d10 = 0.0; !(d10 > 1.0) && (d10 == 1.0 || 1.0 > d10); d10 += 1.0 / (d4 - d5 + (d4 - d5) + 1.0)) {
                    arraylist.add(
                        new Vec3d(
                            MathHelper.lerp(d8, box.minX, box.maxX) + (1.0 - d6 * (1.0 / (d0 - d1 + (d0 - d1) + 1.0))) * 0.5,
                            MathHelper.lerp(d9, box.minY, box.maxY),
                            MathHelper.lerp(d10, box.minZ, box.maxZ) + (1.0 - d7 * (1.0 / (d4 - d5 + (d4 - d5) + 1.0))) * 0.5
                        )
                    );
                }
            }
        }

        return arraylist;
    }

    public static boolean anchorsExplode(BlockPos var0) {
        boolean flag;
        if (Boolean.TRUE.equals(mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, var0))) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    public static float exposure(Vec3d var0, Entity var1, BlockPos var2) {
        List list = samplePoints(var1);
        Iterator iterator = list.iterator();
        int i = 0;

        while (iterator.hasNext()) {
            i = reaches((Vec3d)iterator.next(), var0, var2, var1) ? i + 1 : i;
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
