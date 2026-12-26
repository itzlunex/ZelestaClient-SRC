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
    private static final List<String> LIST_3 = List.of("aport", "bark", "lay", "dig", "sniff", "bow", "shake", "come");

    public DogCommand() {
        super("saug", ".saug <aport|bark|lay|dig|sniff|bow|shake|come>", "AnimatedPet dog control");
    }

    @Override
    public void execute(String[] texts) {
        AnimatedPet animatedPet = AnimatedPet.get();
        if (animatedPet == null || !animatedPet.dog()) {
            ChatUtil.addChatMessage("§cSwitch AnimatedPet to Dog first");
        } else if (texts.length == 0) {
            this.sendUsage();
        } else {
            String s = texts[0].toLowerCase();
            switch (s) {
                case "aport":
                    ChatUtil.addChatMessage(animatedPet.startFetch() ? "§7Piesek runs for the bone §8(§faport§8)" : "§cPiesek is busy right now");
                    break;
                case "bark":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.BARK, "§7Piesek barks");
                    break;
                case "lay":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.LAY, "§7Piesek lies down");
                    break;
                case "dig":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.DIG, "§7Piesek digs the ground");
                    break;
                case "sniff":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.SNIFF, "§7Piesek sniffs around");
                    break;
                case "bow":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.BOW, "§7Piesek wants to play");
                    break;
                case "shake":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.SHAKE, "§7Piesek shakes itself off");
                    break;
                case "come":
                    this.triggerDogState(animatedPet, PiesekBrain.PiesekState.FOLLOW, "§7Piesek comes back to you");
                    break;
                default:
                    this.sendUsage();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return LIST_3.stream().filter(text2 -> text2.startsWith(text.toLowerCase())).collect(Collectors.toList());
    }

    private void sendUsage() {
        ChatUtil.addChatMessage("§7.saug aport §8| §7bark §8| §7lay §8| §7dig §8| §7sniff §8| §7bow §8| §7shake §8| §7come");
    }

    private void triggerDogState(AnimatedPet animatedPet, PiesekBrain.PiesekState piesekState, String text) {
        animatedPet.triggerDog(piesekState);
        ChatUtil.addChatMessage(text);
    }
}
