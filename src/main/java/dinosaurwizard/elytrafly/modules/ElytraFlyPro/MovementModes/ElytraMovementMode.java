package dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;
import meteordevelopment.meteorclient.events.entity.player.InteractItemEvent;
import meteordevelopment.meteorclient.systems.modules.Modules;

import static meteordevelopment.meteorclient.MeteorClient.mc;


public class ElytraMovementMode {
    public double velX, velY, velZ;
    public double inputX, inputY, inputZ;
    protected ElytraFlyPro elytraFly;

    public ElytraMovementMode() {
        this.elytraFly = Modules.get().get(ElytraFlyPro.class);
    }

    public void onActivate() {}

    public void onDeactivate() {}

    public void onTick() {}

    public void handleVelocity() {}

    public void handleAltitude() {}

    public void onInteractItem(InteractItemEvent event) {}

    protected void setMovementInputs() {
        double forwardInput = 0;
        double strafeInput = 0;

        if (mc.options.keyUp.isDown()) forwardInput++;
        if (mc.options.keyDown.isDown()) forwardInput--;
        if (mc.options.keyLeft.isDown()) strafeInput++;
        if (mc.options.keyRight.isDown()) strafeInput--;

        // Normalize diagonal input
        double length = Math.sqrt(forwardInput * forwardInput + strafeInput * strafeInput);
        if (length > 1) {
            forwardInput /= length;
            strafeInput /= length;
        }

        double yaw = Math.toRadians(mc.player.getYRot());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);

        inputX = -sin * forwardInput + cos * strafeInput;
        inputY = 0;
        inputZ = cos * forwardInput + sin * strafeInput;

        if (mc.options.keyJump.isDown()) inputY++;
        if (mc.options.keyShift.isDown()) inputY--;
    }
}
