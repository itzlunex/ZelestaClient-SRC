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
    public Animation animation = new DecelerateAnimation(300, 1.0);
    public Animation animation1 = new DecelerateAnimation(300, 1.0);
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    public Animation animation3 = new DecelerateAnimation(300, 1.0);
    public Animation animation12 = new DecelerateAnimation(300, 1.0);
    public Animation animation14 = new DecelerateAnimation(300, 1.0);
    public Animation animation15 = new DecelerateAnimation(300, 1.0);
    public Animation animation16 = new DecelerateAnimation(300, 1.0);
    private boolean expanded;

    public void setKey(int var1) {
        this.key = var1;
    }

    public String getName() {
        return this.name;
    }

    public Module() {
        Class<?> oclass = this.getClass();
        ModuleInfo moduleinfo = oclass.getAnnotation(ModuleInfo.class);
        if (moduleinfo == null) {
            String s = oclass.getSimpleName();
            throw new NotImplementedException("@ModuleInfo annotation not found on " + s);
        } else {
            this.moduleInfo = moduleinfo;
            this.name = moduleinfo.name().trim().replaceAll(" ", "");
            this.bigName = moduleinfo.name();
            this.desc = moduleinfo.desc();
            this.category = moduleinfo.category();
            this.autoEnabled = moduleinfo.autoEnabled();
            this.allowDisable = moduleinfo.allowDisable();
            this.hidden = moduleinfo.hidden();
            this.key = moduleinfo.key();
            this.setup();
        }
    }

    @Override
    public final boolean equals(Object var1) {
        return this == var1;
    }

    @Override
    public String toString() {
        String s21 = String.valueOf(this.getSettings());
        String s22 = String.valueOf(this.getModuleInfo());
        String s23 = this.getName();
        String s24 = this.getBigName();
        String s25 = this.getDesc();
        String s26 = String.valueOf(this.getCategory());
        boolean flag6 = this.isEnabled();
        boolean flag7 = this.isSuppressed();
        boolean flag8 = this.isAutoEnabled();
        boolean flag9 = this.isAllowDisable();
        boolean flag10 = this.isHidden();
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
        boolean flag5 = this.isExpanded();
        return "Module(settings="
            + s21
            + ", moduleInfo="
            + s22
            + ", name="
            + s23
            + ", bigName="
            + s24
            + ", desc="
            + s25
            + ", category="
            + s26
            + ", enabled="
            + flag6
            + ", suppressed="
            + flag7
            + ", autoEnabled="
            + flag8
            + ", allowDisable="
            + flag9
            + ", hidden="
            + flag10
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
            + flag5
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

    public void setName(String var1) {
        this.name = var1;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setEnabled(boolean var1) {
        this.setEnabled(var1, true);
    }

    public void setEnabled(boolean var1, boolean var2) {
        if (this.toggled != var1 && (this.allowDisable || var1)) {
            this.toggled = var1;
            NotificationsHudModule.push(this.name, var1, ModuleIconCells.cell(this.getBigName()));
            if (var1) {
                this.priv_ccg();
                if (mc.player != null && var2) {
                    UiSounds.play(UiSounds.Mode_b.TOGGLE_ON);
                    VoiceAssistant.moduleToggled(true);
                }
            } else {
                this.priv_jcg();
                if (mc.player != null && var2) {
                    UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                    VoiceAssistant.moduleToggled(false);
                }
            }
        }
    }

    public void setDesc(String var1) {
        this.desc = var1;
    }

    public void setCategory(Category var1) {
        this.category = var1;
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
        return this.animation;
    }

    public void setAutoEnabled(boolean var1) {
        this.autoEnabled = var1;
    }

    public void setAllowDisable(boolean var1) {
        this.allowDisable = var1;
    }

    public EasedAnimation getAnimtoP7() {
        return this.animtoP7;
    }

    public Animation getAnimation14() {
        return this.animation14;
    }

    public void setAnimation(Animation var1) {
        this.animation = var1;
    }

    public EasedAnimation getAnimtoP8() {
        return this.animtoP8;
    }

    public void setAnimation1(Animation var1) {
        this.animation1 = var1;
    }

    public void setAnimation2(Animation var1) {
        this.animation2 = var1;
    }

    public void setSuppressed(boolean var1) {
        if (this.suppressed != var1) {
            this.suppressed = var1;
            if (this.toggled) {
                if (var1) {
                    this.priv_tcg();
                } else {
                    this.priv_bcg();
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

    public void setAnimation3(Animation var1) {
        this.animation3 = var1;
    }

    public void setAnimation12(Animation var1) {
        this.animation12 = var1;
    }

    public void setAnimation14(Animation var1) {
        this.animation14 = var1;
    }

    public boolean isAllowDisable() {
        return this.allowDisable;
    }

    public boolean isAutoEnabled() {
        return this.autoEnabled;
    }

    public void setExpanded(boolean var1) {
        this.expanded = var1;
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
        return this.animation2;
    }

    public Animation getAnimation3() {
        return this.animation3;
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

    public void setModuleInfo(ModuleInfo var1) {
        this.moduleInfo = var1;
    }

    public void setAnimation15(Animation var1) {
        this.animation15 = var1;
    }

    public void setAnimation16(Animation var1) {
        this.animation16 = var1;
    }

    public void toggle() {
        this.setEnabled(!this.toggled);
    }

    public void setBigName(String var1) {
        this.bigName = var1;
    }

    public void onDisable() {
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    private void priv_bcg() {
        if (!this.suppressed) {
            Client.eventHandler().subscribe(this);
        }
    }

    private void priv_ccg() {
        if (mc.player != null) {
            this.onEnable();
        }

        this.priv_bcg();
    }

    public String getBigName() {
        return this.bigName;
    }

    private void priv_jcg() {
        if (mc.player != null) {
            this.onDisable();
        }

        this.priv_tcg();
    }

    public void onEnable() {
    }

    private void priv_tcg() {
        Client.eventHandler().unsubscribe(this);
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public void setHidden(boolean var1) {
        this.hidden = var1;
    }
}
