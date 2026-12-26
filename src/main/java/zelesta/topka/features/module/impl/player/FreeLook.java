package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.FreeLookComponent;

@ModuleInfo(
    name = "Free Look",
    desc = "Free camera rotation",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class FreeLook extends Module {
    public final ModeSetting type = new ModeSetting(this, "Mode", "Toggle", "Hold");
    public final BindSetting bind = new BindSetting(this, "Key", -1);
    private boolean flag;
    private Perspective perspective = Perspective.FIRST_PERSON;

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null) {
            int i = this.bind.get();
            if (i >= 0 && this.type.is("Hold")) {
                boolean flagx = mc.currentScreen == null
                    && mc.getWindow() != null
                    && (i <= 7 ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), i) == 1 : GLFW.glfwGetKey(mc.getWindow().getHandle(), i) == 1);
                if (flagx && !this.flag) {
                    this.priv_qgq();
                } else if (!flagx && this.flag) {
                    this.priv_rgq();
                }
            }

            if (this.flag) {
                FreeLookComponent.active = true;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        if (this.flag) {
            this.priv_rgq();
        }
    }

    private void priv_rgq() {
        this.flag = false;
        FreeLookComponent.forced = false;
        AttackAura attackaura = AttackAura.get();
        if (attackaura == null || !attackaura.isEnabled()) {
            FreeLookComponent.active = false;
        }

        if (mc.options != null) {
            mc.options.setPerspective(this.perspective != null ? this.perspective : Perspective.FIRST_PERSON);
        }
    }

    private void priv_qgq() {
        if (mc.player != null) {
            this.flag = true;
            if (mc.options != null) {
                this.perspective = mc.options.getPerspective();
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            }

            FreeLookComponent.freeYaw = mc.player.getYaw();
            FreeLookComponent.freePitch = mc.player.getPitch();
            FreeLookComponent.forced = true;
            FreeLookComponent.active = true;
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.currentScreen == null && mc.player != null) {
            int i = this.bind.get();
            if (i >= 0 && var1.getKey() == i) {
                if (this.type.is("Toggle")) {
                    if (this.flag) {
                        this.priv_rgq();
                    } else {
                        this.priv_qgq();
                    }
                } else if (!this.flag) {
                    this.priv_qgq();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.flag) {
            this.priv_rgq();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (this.bind.get() <= 0 || this.type.is("Toggle")) {
            this.priv_qgq();
        }
    }
}
