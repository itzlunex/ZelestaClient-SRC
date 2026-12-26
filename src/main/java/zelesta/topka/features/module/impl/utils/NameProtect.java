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
    private volatile Set<String> set22 = Set.of();

    public static String apply(String username) {
        if (username != null && !username.isEmpty()) {
            Module module = Modules.get(NameProtect.class);
            if (module != null && ((NameProtect)module).isEnabled()) {
                TextEvent textEvent = new TextEvent(username);
                ((NameProtect)module).hideServerInfo(textEvent);
                return textEvent.getText();
            }
        }

        return username;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            String username = mc.getSession().getUsername();
            HashSet set = new HashSet();

            for (Object player : mc.world.getPlayers()) {
                if (player != mc.player) {
                    String s1 = ((PlayerEntity)player).getGameProfile().name();
                    if (s1 != null && !s1.isBlank() && !s1.equalsIgnoreCase(username)) {
                        set.add(s1);
                    }
                }
            }

            this.set22 = set;
        } else {
            this.set22 = Set.of();
        }
    }

    @Subscribe
    public void onEvent(TextEvent textEvent) {
        this.hideServerInfo(textEvent);
    }

    public String selfAlias() {
        String customName = this.customName.getValue();
        String customName2;
        if (customName != null && !customName.isBlank()) {
            customName2 = customName;
        } else {
            String customName3 = "zelesta";
            if (customName3 == null) {
                customName2 = customName3;
            } else {
                customName2 = customName3;
            }
        }

        return customName2;
    }

    private void hideServerInfo(TextEvent textEvent) {
        if (this.anarhy.getValue()) {
            textEvent.replaceRegex("(?ui)Анархия-(?:(?:1\\d{3})|(?:[1-9]\\d{0,2})|2000)", "zelesta");
        }

        String username = mc.getSession().getUsername();
        textEvent.replaceName(username, this.selfAlias());
        if (mc.player != null) {
            String username2 = mc.player.getGameProfile().name();
            if (username2 != null && !username2.equalsIgnoreCase(username)) {
                textEvent.replaceName(username2, this.selfAlias());
            }
        }

        if (this.friends.getValue()) {
            Iterator iterator = Client.get().friendManager().getFriends().iterator();

            while (iterator.hasNext()) {
                textEvent.replaceName((String)iterator.next(), "Friend");
            }
        }

        if (this.hideOthers.getValue()) {
            String othersName = this.othersName.getValue();

            for (Object username2 : this.set22) {
                if (!Client.get().friendManager().isFriend((String)username2)) {
                    String selfAlias;
                    if (othersName != null && !othersName.isBlank()) {
                        selfAlias = othersName;
                    } else {
                        selfAlias = "Player";
                    }

                    textEvent.replaceName((String)username2, selfAlias);
                }
            }
        }
    }
}
