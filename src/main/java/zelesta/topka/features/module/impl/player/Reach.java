package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.util.Identifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Reach",
    desc = "Extended reach range",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class Reach extends Module {
    private static final Identifier REACH_ENTITY = Identifier.of("zelesta", "reach_block");
    private static final Identifier REACH_ENTITY_2 = Identifier.of("zelesta", "reach_entity");
    private final NumberSetting blockReach = new NumberSetting(this, "Block reach", 4.5F, 4.5F, 8.0F, 0.05F);
    private final NumberSetting entityReach = new NumberSetting(this, "Entity reach", 3.0F, 3.0F, 6.0F, 0.05F);

    public static Reach get() {
        return Modules.get(Reach.class);
    }

    private void removeReachModifier(EntityAttributeInstance attributeInstance, Identifier reachEntity) {
        if (attributeInstance != null) {
            attributeInstance.removeModifier(reachEntity);
        }
    }

    private void applyReachModifier(EntityAttributeInstance attributeInstance, Identifier reachEntity, float var3) {
        if (attributeInstance != null) {
            attributeInstance.removeModifier(reachEntity);
            if (var3 > 0.0F) {
                attributeInstance.addTemporaryModifier(new EntityAttributeModifier(reachEntity, (double)var3, Operation.ADD_VALUE));
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null) {
            float f = Math.max(0.0F, this.blockReach.getValue() - 4.5F);
            float f1 = Math.max(0.0F, this.entityReach.getValue() - 3.0F);
            this.applyReachModifier(mc.player.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE), REACH_ENTITY, f);
            this.applyReachModifier(mc.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE), REACH_ENTITY_2, f1);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            this.removeReachModifier(mc.player.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE), REACH_ENTITY);
            this.removeReachModifier(mc.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE), REACH_ENTITY_2);
        }
    }
}
