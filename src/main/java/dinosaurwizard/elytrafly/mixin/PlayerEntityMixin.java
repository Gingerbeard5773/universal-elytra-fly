package dinosaurwizard.elytrafly.mixin;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import dinosaurwizard.elytrafly.modules.ElytraFlyPro.FlightModes.FakeFly;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static meteordevelopment.meteorclient.MeteorClient.mc;

@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity {
    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void onTravel(CallbackInfo ci) {
        if ((Object) this != mc.player) return;

        Modules modules = Modules.get();
        if (modules == null) return;

        ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
        if (elytraFly != null && elytraFly.isActive() && elytraFly.currentMode instanceof FakeFly fakeFly) {
            if (fakeFly.shouldDoChestSwapExploit()) {
                fakeFly.doChestSwapExploit();
            }
        }
    }
}
