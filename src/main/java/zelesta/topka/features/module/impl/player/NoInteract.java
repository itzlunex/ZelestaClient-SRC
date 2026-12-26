package zelesta.topka.features.module.impl.player;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DaylightDetectorBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.LoomBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.CartographyTableBlock;
import net.minecraft.block.GrindstoneBlock;
import net.minecraft.block.StonecutterBlock;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.AbstractChestBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.CrafterBlock;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;

@ModuleInfo(
    name = "No Interact",
    category = Category.PLAYER,
    desc = "Uses the held item instead of opening blocks"
)
@Environment(EnvType.CLIENT)
public class NoInteract extends Module {
    private final MultiModeSetting blocks = new MultiModeSetting(
        this,
        "Blocks",
        new BooleanSetting("Containers", true),
        new BooleanSetting("Doors", true),
        new BooleanSetting("Redstone", true),
        new BooleanSetting("Workstations", true)
    );
    private final ModeSetting when = new ModeSetting(this, "When", "Holding item", "Aura target", "Always");

    public ActionResult interact(ClientPlayerEntity var1, Hand var2, BlockHitResult var3, Supplier<ActionResult> var4) {
        if (mc.world != null && this.priv_lgr(mc.world.getBlockState(var3.getBlockPos()).getBlock()) && this.priv_pgr(var1)) {
            ItemStack itemstack = var1.getStackInHand(var2);
            if (!itemstack.isEmpty() && !this.priv_wgr(itemstack)) {
                return var1.isSneaking() ? var4.get() : this.priv_fgr(var1, var4);
            } else {
                return ActionResult.PASS;
            }
        } else {
            return var4.get();
        }
    }

    public static NoInteract get() {
        return Modules.get(NoInteract.class);
    }

    private boolean priv_wgr(ItemStack var1) {
        return var1.contains(DataComponentTypes.CONSUMABLE)
            || var1.isOf(Items.ENDER_PEARL)
            || var1.isOf(Items.SPLASH_POTION)
            || var1.isOf(Items.LINGERING_POTION);
    }

    private ActionResult priv_fgr(ClientPlayerEntity var1, Supplier<ActionResult> var2) {
        PlayerInput playerinput = var1.input.playerInput;
        PlayerInput playerinput1 = new PlayerInput(
            playerinput.forward(),
            playerinput.backward(),
            playerinput.left(),
            playerinput.right(),
            playerinput.jump(),
            true,
            playerinput.sprint()
        );
        var1.networkHandler.sendPacket(new PlayerInputC2SPacket(playerinput1));
        var1.input.playerInput = playerinput1;

        ActionResult actionresult;
        try {
            actionresult = var2.get();
        } finally {
            var1.input.playerInput = playerinput;
            var1.networkHandler.sendPacket(new PlayerInputC2SPacket(playerinput));
        }

        return actionresult;
    }

    private boolean priv_lgr(Block var1) {
        if (var1 instanceof AbstractChestBlock
            || var1 instanceof BarrelBlock
            || var1 instanceof ShulkerBoxBlock
            || var1 instanceof HopperBlock
            || var1 instanceof DispenserBlock
            || var1 instanceof AbstractFurnaceBlock
            || var1 instanceof BrewingStandBlock
            || var1 instanceof CrafterBlock) {
            return this.blocks.getValue("Containers");
        } else if (var1 instanceof DoorBlock || var1 instanceof TrapdoorBlock || var1 instanceof FenceGateBlock) {
            return this.blocks.getValue("Doors");
        } else if (!(var1 instanceof ButtonBlock)
            && !(var1 instanceof LeverBlock)
            && !(var1 instanceof RepeaterBlock)
            && !(var1 instanceof ComparatorBlock)
            && !(var1 instanceof NoteBlock)
            && !(var1 instanceof DaylightDetectorBlock)) {
            return !(var1 instanceof CraftingTableBlock)
                    && !(var1 instanceof AnvilBlock)
                    && !(var1 instanceof EnchantingTableBlock)
                    && !(var1 instanceof GrindstoneBlock)
                    && !(var1 instanceof LoomBlock)
                    && !(var1 instanceof CartographyTableBlock)
                    && !(var1 instanceof StonecutterBlock)
                    && !(var1 instanceof BeaconBlock)
                ? false
                : this.blocks.getValue("Workstations");
        } else {
            return this.blocks.getValue("Redstone");
        }
    }

    private boolean priv_pgr(ClientPlayerEntity var1) {
        if (this.when.is("Always")) {
            return true;
        } else {
            return this.when.is("Aura target")
                ? AttackAura.get().isEnabled() && AttackAura.target != null
                : this.priv_wgr(var1.getMainHandStack()) || this.priv_wgr(var1.getOffHandStack());
        }
    }
}
