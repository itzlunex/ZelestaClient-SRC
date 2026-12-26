package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class InputEvent extends CancellableEvent {
    private PlayerInput input;

    public void setJumping(boolean jumping) {
        this.input = new PlayerInput(
            this.input.forward(),
            this.input.backward(),
            this.input.left(),
            this.input.right(),
            jumping,
            this.input.sneak(),
            this.input.sprint()
        );
    }

    public void setDirectional(boolean var1, boolean var2, boolean var3, boolean var4) {
        this.input = new PlayerInput(var1, var2, var3, var4, this.input.jump(), this.input.sneak(), this.input.sprint());
    }

    public void setSneaking(boolean sneaking) {
        this.input = new PlayerInput(
            this.input.forward(),
            this.input.backward(),
            this.input.left(),
            this.input.right(),
            this.input.jump(),
            sneaking,
            this.input.sprint()
        );
    }

    public void inputNone() {
        this.input = new PlayerInput(false, false, false, false, false, false, false);
    }

    public int forward() {
        return this.input.forward() ? 1 : (this.input.backward() ? -1 : 0);
    }

    public float sideways() {
        return this.input.left() ? 1.0F : (this.input.right() ? -1.0F : 0.0F);
    }

    public PlayerInput getInput() {
        return this.input;
    }

    public void setInput(PlayerInput input) {
        this.input = input;
    }

    public InputEvent(PlayerInput input) {
        this.input = input;
    }
}
