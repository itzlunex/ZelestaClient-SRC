package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector4d;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.other.UseCooldowns;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Use World Tracker",
    desc = "Player item cooldowns",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class UseWorldTracker extends Module {
    private static final float FLOAT_VALUE_40 = 6.0F;
    private static final float FLOAT_VALUE_41 = 3.5F;
    private static final float FLOAT_VALUE_42 = 4.0F;
    private static final float FLOAT_VALUE_43 = 12.0F;
    public final MultiModeSetting items = new MultiModeSetting(
        this,
        "Items",
        new BooleanSetting(UseCooldowns.Mode_ek.NOTCH.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.GAPPLE.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.HEAL.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.NAUSEA.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.CHORUS.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.KELP.label, false),
        new BooleanSetting(UseCooldowns.Mode_ek.SCRAP.label, false)
    );
    public final BooleanSetting names = new BooleanSetting(this, "Names", true);
    public final BooleanSetting background = new BooleanSetting(this, "Background", true);
    public final BooleanSetting blur = new BooleanSetting(this, "Background blur", true).setVisible(() -> this.background.getValue());
    public final BooleanSetting debug = new BooleanSetting(this, "Detect logs", false).onAction(() -> UseCooldowns.debug = get().debug.getValue());

    public static UseWorldTracker get() {
        return Modules.get(UseWorldTracker.class);
    }

    public void render(DrawContext drawContext, PlayerEntity player, float var3, float var4) {
        if (this.isEnabled()) {
            ArrayList<UseCooldowns.Mode_ek> list = new ArrayList<>();

            for (UseCooldowns.Mode_ek mode : UseCooldowns.of(player.getUuid()).keySet()) {
                if (this.items.getValue(mode.label)) {
                    list.add(mode);
                }
            }

            if (!list.isEmpty()) {
                Font font = FontRegistry.sf_regular;
                ArrayList list2 = new ArrayList();
                ArrayList list3 = new ArrayList();
                float w = 3.0F;

                for (UseCooldowns.Mode_ek mode : list) {
                    String text = this.names.getValue() ? mode.label + " " : "";
                    String text2 = UseCooldowns.format(UseCooldowns.remaining(player.getUuid(), mode));
                    list2.add(text);
                    list3.add(text2);
                    w += font.getWidth(text, 6.0F) + font.getWidth(text2, 6.0F) + 4.0F;
                }

                float x = var3 - w / 2.0F;
                float y = var4 - 12.0F - 2.0F;
                if (this.background.getValue() && this.blur.getValue()) {
                    Unnamed_Ddm.Inner_eb.blur(x, y, w, 12.0F, 1.0F, 4.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.2F));
                } else if (this.background.getValue()) {
                    Unnamed_Ddm.Inner_fn.rect(x, y, w, 12.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.4F), 4.0F);
                }

                Client.get().render2D().flushAll();
                float x2 = x + 3.5F;
                float y2 = y + 6.0F - 3.65F;

                for (int i = 0; i < list.size(); i++) {
                    String text = (String)list2.get(i);
                    String text2 = (String)list3.get(i);
                    if (!text.isEmpty()) {
                        font.draw(text, x2, y2, 6.0F, ColorUtil.getColor(220));
                        x2 += font.getWidth(text, 6.0F);
                    }

                    font.draw(text2, x2, y2, 6.0F, ColorUtil.client());
                    x2 += font.getWidth(text2, 6.0F) + 4.0F;
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        UseCooldowns.clear();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        UseCooldowns.tick(updateEvent);
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.world != null && mc.player != null) {
            float partialTicks = displayEvent.getPartialTicks();

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && player.isAlive() && !UseCooldowns.of(player.getUuid()).isEmpty()) {
                    Vector4d vector4D = MathUtil.getVector4D(player, partialTicks);
                    if (!MathUtil.cantSee(vector4D)) {
                        float f1 = (float)((vector4D.x + vector4D.z) * 0.5);
                        float f2 = (float)vector4D.y - 14.0F;
                        this.render(displayEvent.getDrawContext(), player, f1, f2);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        UseCooldowns.debug = false;
    }

    @Override
    public void onEnable() {
        UseCooldowns.debug = this.debug.getValue();
    }
}
