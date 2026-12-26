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
    private boolean flag122;
    private Perspective firstPerson = Perspective.FIRST_PERSON;

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null) {
            int bind = this.bind.get();
            if (bind >= 0 && this.type.is("Hold")) {
                boolean flagx = mc.currentScreen == null
                    && mc.getWindow() != null
                    && (bind <= 7 ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), bind) == 1 : GLFW.glfwGetKey(mc.getWindow().getHandle(), bind) == 1);
                if (flagx && !this.flag122) {
                    this.enableFreeLook();
                } else if (!flagx && this.flag122) {
                    this.disableFreeLook();
                }
            }

            if (this.flag122) {
                FreeLookComponent.active = true;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        if (this.flag122) {
            this.disableFreeLook();
        }
    }

    private void disableFreeLook() {
        this.flag122 = false;
        FreeLookComponent.forced = false;
        AttackAura attackAura = AttackAura.get();
        if (attackAura == null || !attackAura.isEnabled()) {
            FreeLookComponent.active = false;
        }

        if (mc.options != null) {
            mc.options.setPerspective(this.firstPerson != null ? this.firstPerson : Perspective.FIRST_PERSON);
        }
    }

    private void enableFreeLook() {
        if (mc.player != null) {
            this.flag122 = true;
            if (mc.options != null) {
                this.firstPerson = mc.options.getPerspective();
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            }

            FreeLookComponent.freeYaw = mc.player.getYaw();
            FreeLookComponent.freePitch = mc.player.getPitch();
            FreeLookComponent.forced = true;
            FreeLookComponent.active = true;
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.currentScreen == null && mc.player != null) {
            int bind = this.bind.get();
            if (bind >= 0 && keyEvent.getKey() == bind) {
                if (this.type.is("Toggle")) {
                    if (this.flag122) {
                        this.disableFreeLook();
                    } else {
                        this.enableFreeLook();
                    }
                } else if (!this.flag122) {
                    this.enableFreeLook();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.flag122) {
            this.disableFreeLook();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (this.bind.get() <= 0 || this.type.is("Toggle")) {
            this.enableFreeLook();
        }
    }
}
