package zelesta.topka.features.module.impl.utils;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TextEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Name Protect",
    category = Category.OTHER,
    desc = "Hides your nickname"
)
@Environment(EnvType.CLIENT)
public class NameProtect extends Module {
    public BooleanSetting friends = new BooleanSetting(this, "Hide friends", true);
    public BooleanSetting anarhy = new BooleanSetting(this, "Anarchy", false);
    public BooleanSetting hideOthers = new BooleanSetting(this, "Hide other players", false);
    public StringSetting customName = new StringSetting(this, "Custom name", "");
    public StringSetting othersName = new StringSetting(this, "Others name", "Player").setVisible(this.hideOthers::getValue);
    private volatile Set<String> set = Set.of();

    public static String apply(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            Module module = Modules.get(NameProtect.class);
            if (module != null && ((NameProtect)module).isEnabled()) {
                TextEvent textevent = new TextEvent(var0);
                ((NameProtect)module).priv_amw(textevent);
                return textevent.getText();
            }
        }

        return var0;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            String s = mc.getSession().getUsername();
            HashSet hashset = new HashSet();

            for (Object object : mc.world.getPlayers()) {
                if (object != mc.player) {
                    String s1 = ((PlayerEntity)object).getGameProfile().name();
                    if (s1 != null && !s1.isBlank() && !s1.equalsIgnoreCase(s)) {
                        hashset.add(s1);
                    }
                }
            }

            this.set = hashset;
        } else {
            this.set = Set.of();
        }
    }

    @Subscribe
    public void onEvent(TextEvent var1) {
        this.priv_amw(var1);
    }

    public String selfAlias() {
        String s = this.customName.getValue();
        String s1;
        if (s != null && !s.isBlank()) {
            s1 = s;
        } else {
            String s2 = "zelesta";
            if (s2 == null) {
                s1 = s2;
            } else {
                s1 = s2;
            }
        }

        return s1;
    }

    private void priv_amw(TextEvent var1) {
        if (this.anarhy.getValue()) {
            var1.replaceRegex("(?ui)Анархия-(?:(?:1\\d{3})|(?:[1-9]\\d{0,2})|2000)", "zelesta");
        }

        String s = mc.getSession().getUsername();
        var1.replaceName(s, this.selfAlias());
        if (mc.player != null) {
            String s1 = mc.player.getGameProfile().name();
            if (s1 != null && !s1.equalsIgnoreCase(s)) {
                var1.replaceName(s1, this.selfAlias());
            }
        }

        if (this.friends.getValue()) {
            Iterator iterator = Client.get().friendManager().getFriends().iterator();

            while (iterator.hasNext()) {
                var1.replaceName((String)iterator.next(), "Friend");
            }
        }

        if (this.hideOthers.getValue()) {
            String s2 = this.othersName.getValue();

            for (Object object : this.set) {
                if (!Client.get().friendManager().isFriend((String)object)) {
                    String s3;
                    if (s2 != null && !s2.isBlank()) {
                        s3 = s2;
                    } else {
                        s3 = "Player";
                    }

                    var1.replaceName((String)object, s3);
                }
            }
        }
    }
}
