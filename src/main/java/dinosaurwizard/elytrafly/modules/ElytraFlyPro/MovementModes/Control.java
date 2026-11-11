package dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class Control extends ElytraMovementMode {
    private double acceleration;

    public Control() {
        super();
    }

    @Override
    public void onActivate() {
        acceleration = 0;
    }

    @Override
    public void handleVelocity() {
        velX = 0;
        velZ = 0;

        setMovementInputs();

        // Acceleration
        if (elytraFly.accelerate.get()) {
            if (inputX == 0 && inputZ == 0) acceleration = 0;

            acceleration = Math.min(acceleration + elytraFly.accelerationMin.get() + elytraFly.accelerationStep.get() * 0.1, elytraFly.horizontalSpeed.get());
        } else {
            acceleration = 0;
        }

        // Handle fall multiplier
        if (velY < 0) velY *= elytraFly.fallMultiplier.get();
        else if (velY > 0) velY = 0;

        // Horizontal
        if (inputX != 0 || inputZ != 0) {
            double speed = elytraFly.accelerate.get() ? acceleration : elytraFly.horizontalSpeed.get();
            velX = inputX * speed;
            velZ = inputZ * speed;
        }

        // Vertical
        if (inputY != 0) {
            velY = inputY * elytraFly.verticalSpeed.get();
        }
    }

    @Override
    public void handleAltitude() {
        if (!elytraFly.altitudeControl.get() || inputY != 0) return;

        double heightDifference = mc.player.position().y - elytraFly.cruisingAltitude.get() - 0.5;
        if (Math.abs(heightDifference) <= 0.25) return;

        if (heightDifference > 0) velY -= 0.1;
        else if (heightDifference < 0) velY += 0.1;
    }
}
