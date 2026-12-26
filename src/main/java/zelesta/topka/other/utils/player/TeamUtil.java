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

    private static Integer teamColor(PlayerEntity target) {
        Team scoreboardTeam = target.getScoreboardTeam();
        if (scoreboardTeam != null && scoreboardTeam.getColor().getColorValue() != null) {
            return scoreboardTeam.getColor().getColorValue();
        } else {
            String s = target.getName().getString();
            return (Integer)target.getDisplayName()
                .visit(
                    (style, text) -> text.contains(s) && style.getColor() != null ? Optional.of(style.getColor().getRgb()) : Optional.empty(),
                    Style.EMPTY
                )
                .orElse(null);
        }
    }

    public static boolean isTeammate(PlayerEntity player, PlayerEntity player2) {
        Integer integer = armorColor(player);
        Integer integer1 = armorColor(player2);
        if (integer != null && integer1 != null) {
            return integer.equals(integer1);
        } else {
            Team scoreboardTeam = player.getScoreboardTeam();
            if (scoreboardTeam != null && scoreboardTeam == player2.getScoreboardTeam()) {
                return true;
            } else {
                Integer integer2 = teamColor(player);
                return integer2 != null && integer2.equals(teamColor(player2));
            }
        }
    }

    private static Integer armorColor(PlayerEntity target) {
        for (EquipmentSlot equipmentSlot : LIST) {
            DyedColorComponent dyedColorComponent = (DyedColorComponent)target.getEquippedStack(equipmentSlot).get(DataComponentTypes.DYED_COLOR);
            if (dyedColorComponent != null) {
                return dyedColorComponent.rgb();
            }
        }

        return null;
    }
}
