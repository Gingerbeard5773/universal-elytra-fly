package dinosaurwizard.elytrafly.mixin;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static meteordevelopment.meteorclient.MeteorClient.mc;

@Mixin(value = LivingEntity.class, priority = 1100)
public abstract class LivingEntityMixin extends Entity {
    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @ModifyReturnValue(method = "isFallFlying", at = @At("RETURN"))
    private boolean elytrafly$isGlidingHook(boolean original) {
        if ((Object) this != mc.player) return original;

        Modules modules = Modules.get();
        if (modules == null) return original;

        ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
        if (elytraFly != null && elytraFly.isActive() && elytraFly.shouldSpoofGliding()) {
            return true;
        }

        return original;
    }

    @ModifyReturnValue(method = "updateFallFlyingMovement", at = @At("RETURN"))
    private Vec3 elytrafly$capGlidingVelocity(Vec3 velocity) {
        if ((Object) this != mc.player) return velocity;

        Modules modules = Modules.get();
        if (modules == null) return velocity;

        ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
        if (elytraFly != null && elytraFly.isActive() && elytraFly.canModifyFireworks()) {
            double speed = velocity.length();
            double maxSpeed = elytraFly.fireworkMaximumSpeed.get();
            if (speed > maxSpeed) {
                return velocity.scale(maxSpeed / speed);
            }
        }

        return velocity;
    }
}
