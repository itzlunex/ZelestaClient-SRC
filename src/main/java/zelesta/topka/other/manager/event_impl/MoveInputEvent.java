package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class MoveInputEvent extends CancellableEvent {
    private PlayerInput input;
    private float forward;
    private float strafe;
    private boolean fixed;
    private boolean jumpManaged;

    public MoveInputEvent(PlayerInput input, float forward, float strafe) {
        this.input = input;
        this.forward = forward;
        this.strafe = strafe;
    }

    public void setDirectionalLow(boolean var1, boolean var2, boolean var3, boolean var4) {
        this.input = new PlayerInput(var1, var2, var3, var4, this.input.jump(), this.input.sneak(), this.input.sprint());
    }

    public PlayerInput getInput() {
        return this.input;
    }

    public float getForward() {
        return this.forward;
    }

    public float getStrafe() {
        return this.strafe;
    }

    public boolean isFixed() {
        return this.fixed;
    }

    public boolean isJumpManaged() {
        return this.jumpManaged;
    }

    public void setInput(PlayerInput input) {
        this.input = input;
    }

    public void setForward(float forward) {
        this.forward = forward;
    }

    public void setStrafe(float strafe) {
        this.strafe = strafe;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    public void setJumpManaged(boolean jumpManaged) {
        this.jumpManaged = jumpManaged;
    }
}
