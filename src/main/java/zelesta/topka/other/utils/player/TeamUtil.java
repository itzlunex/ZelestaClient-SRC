package zelesta.topka.other.utils.player;

import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.scoreboard.Team;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(EnvType.CLIENT)
public final class TeamUtil {
    private static final List<EquipmentSlot> LIST = List.of(EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private TeamUtil() {
    }

    private static Integer priv_trh(PlayerEntity var0) {
        Team team = var0.getScoreboardTeam();
        if (team != null && team.getColor().getColorValue() != null) {
            return team.getColor().getColorValue();
        } else {
            String s = var0.getName().getString();
            return (Integer)var0.getDisplayName()
                .visit(
                    (var1x, var2x) -> var2x.contains(s) && var1x.getColor() != null ? Optional.of(var1x.getColor().getRgb()) : Optional.empty(),
                    Style.EMPTY
                )
                .orElse(null);
        }
    }

    public static boolean isTeammate(PlayerEntity var0, PlayerEntity var1) {
        Integer integer = priv_brh(var0);
        Integer integer1 = priv_brh(var1);
        if (integer != null && integer1 != null) {
            return integer.equals(integer1);
        } else {
            Team team = var0.getScoreboardTeam();
            if (team != null && team == var1.getScoreboardTeam()) {
                return true;
            } else {
                Integer integer2 = priv_trh(var0);
                return integer2 != null && integer2.equals(priv_trh(var1));
            }
        }
    }

    private static Integer priv_brh(PlayerEntity var0) {
        for (EquipmentSlot equipmentslot : LIST) {
            DyedColorComponent dyedcolorcomponent = (DyedColorComponent)var0.getEquippedStack(equipmentslot).get(DataComponentTypes.DYED_COLOR);
            if (dyedcolorcomponent != null) {
                return dyedcolorcomponent.rgb();
            }
        }

        return null;
    }
}
