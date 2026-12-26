package zelesta.topka.features.command.impl;

import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.command.Command;
import zelesta.topka.features.module.impl.render.AnimatedPet;
import zelesta.topka.features.module.impl.render.piesek.PiesekBrain;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class DogCommand extends Command {
    private static final List<String> LIST = List.of("aport", "bark", "lay", "dig", "sniff", "bow", "shake", "come");

    public DogCommand() {
        super("saug", ".saug <aport|bark|lay|dig|sniff|bow|shake|come>", "AnimatedPet dog control");
    }

    @Override
    public void execute(String[] var1) {
        AnimatedPet animatedpet = AnimatedPet.get();
        if (animatedpet == null || !animatedpet.dog()) {
            ChatUtil.addChatMessage("§cSwitch AnimatedPet to Dog first");
        } else if (var1.length == 0) {
            this.priv_bbh();
        } else {
            String s = var1[0].toLowerCase();
            switch (s) {
                case "aport":
                    ChatUtil.addChatMessage(animatedpet.startFetch() ? "§7Piesek runs for the bone §8(§faport§8)" : "§cPiesek is busy right now");
                    break;
                case "bark":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.BARK, "§7Piesek barks");
                    break;
                case "lay":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.LAY, "§7Piesek lies down");
                    break;
                case "dig":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.DIG, "§7Piesek digs the ground");
                    break;
                case "sniff":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.SNIFF, "§7Piesek sniffs around");
                    break;
                case "bow":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.BOW, "§7Piesek wants to play");
                    break;
                case "shake":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.SHAKE, "§7Piesek shakes itself off");
                    break;
                case "come":
                    this.priv_abh(animatedpet, PiesekBrain.PiesekState.FOLLOW, "§7Piesek comes back to you");
                    break;
                default:
                    this.priv_bbh();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return LIST.stream().filter(var1xx -> var1xx.startsWith(var1.toLowerCase())).collect(Collectors.toList());
    }

    private void priv_bbh() {
        ChatUtil.addChatMessage("§7.saug aport §8| §7bark §8| §7lay §8| §7dig §8| §7sniff §8| §7bow §8| §7shake §8| §7come");
    }

    private void priv_abh(AnimatedPet var1, PiesekBrain.PiesekState var2, String var3) {
        var1.triggerDog(var2);
        ChatUtil.addChatMessage(var3);
    }
}
