package dinosaurwizard.elytrafly.mixin;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static meteordevelopment.meteorclient.MeteorClient.mc;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getPose", at = @At("HEAD"), cancellable = true)
    private void getPoseHook(CallbackInfoReturnable<Pose> info) {
        if ((Object) this != mc.player) return;

        Modules modules = Modules.get();
        if (modules == null) return;

        ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
        if (elytraFly != null && elytraFly.isActive() && elytraFly.shouldSpoofPose()) {
            info.setReturnValue(Pose.STANDING);
        }
    }
}
