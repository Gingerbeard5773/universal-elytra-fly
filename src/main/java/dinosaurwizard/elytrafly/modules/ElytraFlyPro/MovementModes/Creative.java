package dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class Creative extends ElytraMovementMode {
    private double accelX, accelY, accelZ;

    public Creative() {
        super();
    }

    @Override
    public void onActivate() {
        resetAcceleration();
    }

    @Override
    public void onTick() {
        if (!elytraFly.inFlight) {
            resetAcceleration();
        }
    }

    @Override
    public void handleVelocity() {
        setMovementInputs();

        // Horizontal
        if (inputX != 0 || inputZ != 0) {
            accelX += (inputX * elytraFly.horizontalSpeed.get() - accelX) * 0.10;
            accelZ += (inputZ * elytraFly.horizontalSpeed.get() - accelZ) * 0.10;
        } else {
            accelX *= 0.91;
            accelZ *= 0.91;
        }

        // Vertical
        if (inputY != 0) {
            accelY += (inputY * elytraFly.verticalSpeed.get() - accelY) * 0.10;
        } else {
            accelY *= 0.60;
        }

        // Remove negligible residual velocity
        if (Math.abs(accelX) < 1.0E-5) accelX = 0;
        if (Math.abs(accelY) < 1.0E-5) accelY = velY * elytraFly.fallMultiplier.get();
        if (Math.abs(accelZ) < 1.0E-5) accelZ = 0;

        velX = accelX;
        velY = accelY;
        velZ = accelZ;
    }

    @Override
    public void handleAltitude() {
        if (!elytraFly.altitudeControl.get() || accelY != 0) return;

        double heightDifference = mc.player.position().y - elytraFly.cruisingAltitude.get() - 0.5;
        if (Math.abs(heightDifference) <= 0.25) return;

        if (heightDifference > 0) velY -= 0.1;
        else if (heightDifference < 0) velY += 0.1;
    }

    private void resetAcceleration() {
        accelX = 0;
        accelY = 0;
        accelZ = 0;
    }
}
