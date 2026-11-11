package dinosaurwizard.elytrafly.mixin;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes.Fireworks;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin {
    @Shadow
    private int life;

    @Shadow
    private int lifetime;

    @ModifyConstant(method = "tick", constant = @Constant(doubleValue = 1.5))
    private double modifyFireworkSpeed(double value) {
        Modules modules = Modules.get();
        if (modules != null) {
            ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
            if (elytraFly != null && elytraFly.isActive() && elytraFly.canModifyFireworks()) {
                return elytraFly.fireworkSpeed.get();
            }
        }

        return 1.5;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo info) {
        Modules modules = Modules.get();
        if (modules == null) return;

        ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
        if (elytraFly != null && elytraFly.isActive() && elytraFly.currentMove instanceof Fireworks fireworksFly) {
            FireworkRocketEntity firework = ((FireworkRocketEntity) (Object) this);
            if (fireworksFly.isFirework(firework) && this.life > this.lifetime) {
                firework.discard();
            }
        }
    }
}
