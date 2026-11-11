package dinosaurwizard.elytrafly.mixin;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import com.mojang.authlib.GameProfile;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerEntityMixin extends AbstractClientPlayer {

    public LocalPlayerEntityMixin(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }
    @ModifyConstant(method = "sendPosition", constant = @Constant(intValue = 20))
    private int modifyMovementPacketInterval(int original) {
        Modules modules = Modules.get();
        if (modules != null) {
            ElytraFlyPro elytraFly = modules.get(ElytraFlyPro.class);
            if (elytraFly != null && elytraFly.isActive() && elytraFly.shouldModifyPacketInterval()) {
                return elytraFly.packetInterval.get();
            }
        }

        return original;
    }
}
