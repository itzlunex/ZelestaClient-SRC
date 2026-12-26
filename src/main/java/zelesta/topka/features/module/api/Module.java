package zelesta.topka.features.module.api;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.NotImplementedException;
import zelesta.engine.Client;
import zelesta.hud.gui.UiSounds;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.features.module.impl.utils.VoiceAssistant;
import zelesta.topka.other.screen.clickgui.ModuleIconCells;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public abstract class Module implements IMinecraft {
    private final List<Setting<?>> settings = new ObjectArrayList();
    private ModuleInfo moduleInfo;
    private String name;
    private String bigName;
    private String desc;
    private Category category;
    private boolean toggled;
    private boolean suppressed;
    private boolean autoEnabled;
    private boolean allowDisable;
    private boolean hidden;
    private int key;
    public final EasedAnimation animation_new = new EasedAnimation();
    public final EasedAnimation animation_new_1 = new EasedAnimation();
    public final EasedAnimation toggleAnimation = new EasedAnimation();
    public final EasedAnimation hoverModule = new EasedAnimation();
    public final EasedAnimation expandedAnimation = new EasedAnimation();
    public final EasedAnimation animtoP7 = new EasedAnimation();
    public final EasedAnimation animtoP8 = new EasedAnimation();
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    public Animation animation1 = new DecelerateAnimation(300, 1.0);
    public Animation animation3 = new DecelerateAnimation(300, 1.0);
    public Animation animation4 = new DecelerateAnimation(300, 1.0);
    public Animation animation12 = new DecelerateAnimation(300, 1.0);
    public Animation animation14 = new DecelerateAnimation(300, 1.0);
    public Animation animation15 = new DecelerateAnimation(300, 1.0);
    public Animation animation16 = new DecelerateAnimation(300, 1.0);
    private boolean expanded;

    public void setKey(int boardKey) {
        this.key = boardKey;
    }

    public String getName() {
        return this.name;
    }

    public Module() {
        Class<?> oclass = this.getClass();
        ModuleInfo annotation = oclass.getAnnotation(ModuleInfo.class);
        if (annotation == null) {
            String simpleName = oclass.getSimpleName();
            throw new NotImplementedException("@ModuleInfo annotation not found on " + simpleName);
        } else {
            this.moduleInfo = annotation;
            this.name = annotation.name().trim().replaceAll(" ", "");
            this.bigName = annotation.name();
            this.desc = annotation.desc();
            this.category = annotation.category();
            this.autoEnabled = annotation.autoEnabled();
            this.allowDisable = annotation.allowDisable();
            this.hidden = annotation.hidden();
            this.key = annotation.key();
            this.setup();
        }
    }

    @Override
    public final boolean equals(Object object) {
        return this == object;
    }

    @Override
    public String toString() {
        String s21 = String.valueOf(this.getSettings());
        String s22 = String.valueOf(this.getModuleInfo());
        String name = this.getName();
        String bigName = this.getBigName();
        String desc = this.getDesc();
        String s26 = String.valueOf(this.getCategory());
        boolean isEnabled = this.isEnabled();
        boolean isSuppressed = this.isSuppressed();
        boolean isAutoEnabled = this.isAutoEnabled();
        boolean isAllowDisable = this.isAllowDisable();
        boolean isHidden = this.isHidden();
        int j = this.getKey();
        String s27 = String.valueOf(this.getAnimation_new());
        String s28 = String.valueOf(this.getAnimation_new_1());
        String s29 = String.valueOf(this.getToggleAnimation());
        String s30 = String.valueOf(this.getHoverModule());
        String s31 = String.valueOf(this.getExpandedAnimation());
        String s32 = String.valueOf(this.getAnimtoP7());
        String s33 = String.valueOf(this.getAnimtoP8());
        String s34 = String.valueOf(this.getAnimation());
        String s35 = String.valueOf(this.getAnimation1());
        String s36 = String.valueOf(this.getAnimation2());
        String s37 = String.valueOf(this.getAnimation3());
        String s38 = String.valueOf(this.getAnimation12());
        String s39 = String.valueOf(this.getAnimation14());
        String s40 = String.valueOf(this.getAnimation15());
        String s41 = String.valueOf(this.getAnimation16());
        boolean isExpanded = this.isExpanded();
        return "Module(settings="
            + s21
            + ", moduleInfo="
            + s22
            + ", name="
            + name
            + ", bigName="
            + bigName
            + ", desc="
            + desc
            + ", category="
            + s26
            + ", enabled="
            + isEnabled
            + ", suppressed="
            + isSuppressed
            + ", autoEnabled="
            + isAutoEnabled
            + ", allowDisable="
            + isAllowDisable
            + ", hidden="
            + isHidden
            + ", key="
            + j
            + ", animation_new="
            + s27
            + ", animation_new_1="
            + s28
            + ", toggleAnimation="
            + s29
            + ", hoverModule="
            + s30
            + ", expandedAnimation="
            + s31
            + ", animtoP7="
            + s32
            + ", animtoP8="
            + s33
            + ", animation="
            + s34
            + ", animation1="
            + s35
            + ", animation2="
            + s36
            + ", animation3="
            + s37
            + ", animation12="
            + s38
            + ", animation14="
            + s39
            + ", animation15="
            + s40
            + ", animation16="
            + s41
            + ", expanded="
            + isExpanded
            + ")";
    }

    @Override
    public final int hashCode() {
        return System.identityHashCode(this);
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public boolean isEnabled() {
        return this.toggled && !this.suppressed;
    }

    public int getKey() {
        return this.key;
    }

    public void setup() {
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setEnabled(boolean enabled) {
        this.setEnabled(enabled, true);
    }

    public void setEnabled(boolean enabled, boolean var2) {
        if (this.toggled != enabled && (this.allowDisable || enabled)) {
            this.toggled = enabled;
            NotificationsHudModule.push(this.name, enabled, ModuleIconCells.cell(this.getBigName()));
            if (enabled) {
                this.enableNow();
                if (mc.player != null && var2) {
                    UiSounds.play(UiSounds.Mode_b.TOGGLE_ON);
                    VoiceAssistant.moduleToggled(true);
                }
            } else {
                this.disableNow();
                if (mc.player != null && var2) {
                    UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                    VoiceAssistant.moduleToggled(false);
                }
            }
        }
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Category getCategory() {
        return this.category;
    }

    public List<Setting<?>> getSettings() {
        return this.settings;
    }

    public Animation getAnimation1() {
        return this.animation1;
    }

    public EasedAnimation getExpandedAnimation() {
        return this.expandedAnimation;
    }

    public Animation getAnimation() {
        return this.animation2;
    }

    public void setAutoEnabled(boolean autoEnabled) {
        this.autoEnabled = autoEnabled;
    }

    public void setAllowDisable(boolean allowDisable) {
        this.allowDisable = allowDisable;
    }

    public EasedAnimation getAnimtoP7() {
        return this.animtoP7;
    }

    public Animation getAnimation14() {
        return this.animation14;
    }

    public void setAnimation(Animation animation) {
        this.animation2 = animation;
    }

    public EasedAnimation getAnimtoP8() {
        return this.animtoP8;
    }

    public void setAnimation1(Animation animation1) {
        this.animation1 = animation1;
    }

    public void setAnimation2(Animation animation2) {
        this.animation3 = animation2;
    }

    public void setSuppressed(boolean suppressed) {
        if (this.suppressed != suppressed) {
            this.suppressed = suppressed;
            if (this.toggled) {
                if (suppressed) {
                    this.unsubscribe();
                } else {
                    this.subscribe();
                }
            }
        }
    }

    public EasedAnimation getAnimation_new_1() {
        return this.animation_new_1;
    }

    public EasedAnimation getHoverModule() {
        return this.hoverModule;
    }

    public void setAnimation3(Animation animation3) {
        this.animation4 = animation3;
    }

    public void setAnimation12(Animation animation12) {
        this.animation12 = animation12;
    }

    public void setAnimation14(Animation animation14) {
        this.animation14 = animation14;
    }

    public boolean isAllowDisable() {
        return this.allowDisable;
    }

    public boolean isAutoEnabled() {
        return this.autoEnabled;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public ModuleInfo getModuleInfo() {
        return this.moduleInfo;
    }

    public EasedAnimation getAnimation_new() {
        return this.animation_new;
    }

    public EasedAnimation getToggleAnimation() {
        return this.toggleAnimation;
    }

    public Animation getAnimation2() {
        return this.animation3;
    }

    public Animation getAnimation3() {
        return this.animation4;
    }

    public boolean isSuppressed() {
        return this.suppressed;
    }

    public Animation getAnimation12() {
        return this.animation12;
    }

    public Animation getAnimation15() {
        return this.animation15;
    }

    public Animation getAnimation16() {
        return this.animation16;
    }

    public void setModuleInfo(ModuleInfo moduleInfo) {
        this.moduleInfo = moduleInfo;
    }

    public void setAnimation15(Animation animation15) {
        this.animation15 = animation15;
    }

    public void setAnimation16(Animation animation16) {
        this.animation16 = animation16;
    }

    public void toggle() {
        this.setEnabled(!this.toggled);
    }

    public void setBigName(String bigName) {
        this.bigName = bigName;
    }

    public void onDisable() {
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    private void subscribe() {
        if (!this.suppressed) {
            Client.eventHandler().subscribe(this);
        }
    }

    private void enableNow() {
        if (mc.player != null) {
            this.onEnable();
        }

        this.subscribe();
    }

    public String getBigName() {
        return this.bigName;
    }

    private void disableNow() {
        if (mc.player != null) {
            this.onDisable();
        }

        this.unsubscribe();
    }

    public void onEnable() {
    }

    private void unsubscribe() {
        Client.eventHandler().unsubscribe(this);
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }
}
