package zelesta.topka.features.command.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.command.Command;
import zelesta.topka.features.cosmetic.pet.CatBehavior;
import zelesta.topka.features.module.impl.render.AnimatedPet;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class CatCommand extends Command {
    private static final Map<String, CatBehavior.Mode_nm> MAP = new LinkedHashMap<>();

    public CatCommand() {
        super("kot", ".kot <" + String.join("|", MAP.keySet()) + ">", "AnimatedPet cat control");
    }

    @Override
    public void execute(String[] var1) {
        AnimatedPet animatedpet = AnimatedPet.get();
        if (animatedpet != null && animatedpet.cat()) {
            CatBehavior.Mode_nm catbehavior$mode_nm = var1.length == 0 ? null : MAP.get(var1[0].toLowerCase());
            if (catbehavior$mode_nm == null) {
                String s = String.join(" §8| §7", MAP.keySet());
                ChatUtil.addChatMessage("§7.kot " + s);
            } else {
                animatedpet.triggerCat(catbehavior$mode_nm);
                String s1 = var1[0].toLowerCase();
                ChatUtil.addChatMessage("§7Cat: §f" + s1);
            }
        } else {
            ChatUtil.addChatMessage("§cSwitch AnimatedPet to Cat first");
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return MAP.keySet().stream().filter(var1xx -> var1xx.startsWith(var1.toLowerCase())).collect(Collectors.toList());
    }

    static {
        MAP.put("stretch", CatBehavior.Mode_nm.STRETCH);
        MAP.put("sit", CatBehavior.Mode_nm.SIT);
        MAP.put("groom", CatBehavior.Mode_nm.GROOM);
        MAP.put("sleep", CatBehavior.Mode_nm.SLEEP);
        MAP.put("tail", CatBehavior.Mode_nm.CHASE_TAIL);
        MAP.put("pounce", CatBehavior.Mode_nm.POUNCE);
        MAP.put("meow", CatBehavior.Mode_nm.MEOW);
        MAP.put("zoom", CatBehavior.Mode_nm.ZOOM);
        MAP.put("come", CatBehavior.Mode_nm.FOLLOW);
    }
}
