package dinosaurwizard.elytrafly.modules.ElytraFlyPro.FlightModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;
import meteordevelopment.meteorclient.events.entity.player.PlayerMoveEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.PlaySoundEvent;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.player.ChestSwap;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class ElytraFlightMode {
    public final FlightMode type;
    protected ElytraFlyPro elytraFly;
    public int noElytraTimer;
    public int jumpTimer;

    private final StaticGroundListener staticGroundListener = new StaticGroundListener();

    public ElytraFlightMode(FlightMode type) {
        this.type = type;
        this.elytraFly = Modules.get().get(ElytraFlyPro.class);
    }

    public void onActivate() {
        elytraFly.expectedPosition = null;
        jumpTimer = 0;
    }

    public void onDeactivate() {
        elytraFly.expectedPosition = null;

        if (elytraFly.isResettingElytra()) {
            noElytraTimer = 0;
            onEndElytraDrop();
        }

        disableGroundListener();
    }

    public void onTick() {
        tickElytraReplace();
        tickElytraReset();
    }

    public void tickElytraReplace() {
        if (!elytraFly.replace.get()) return;

        ItemStack chestStack = mc.player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chestStack.has(DataComponents.GLIDER)) return;

        if (chestStack.getMaxDamage() - chestStack.getDamageValue() <= elytraFly.replaceDurability.get()) {
            FindItemResult elytra = InvUtils.find(stack -> stack.getMaxDamage() - stack.getDamageValue() > elytraFly.replaceDurability.get() && stack.has(DataComponents.GLIDER));

            InvUtils.move().from(elytra.slot()).toArmor(2);
        }
    }

    public void tickElytraReset() {
        // Tick elytra drop state
        if (elytraFly.isResettingElytra()) {
            noElytraTimer--;
            if (noElytraTimer == elytraFly.resetElytraBufferTime.get()) {
                onEndElytraDrop();
            }
        }
    }

    public void onPacketSend(PacketEvent.Send event) {}

    public void onActivateChestSwap() {
        if ((elytraFly.chestSwap.get() == ChestSwapMode.Always || elytraFly.chestSwap.get() == ChestSwapMode.WaitForGround) && !elytraFly.hasElytraEquipped()) {
            Modules.get().get(ChestSwap.class).swap();
        }
    }

    public void onDeactivateChestSwap() {
        if (elytraFly.chestSwap.get() == ChestSwapMode.Always && elytraFly.hasElytraEquipped()) {
            Modules.get().get(ChestSwap.class).swap();
        } else if (elytraFly.chestSwap.get() == ChestSwapMode.WaitForGround) {
            enableGroundListener();
        }
    }

    public void onInstaDrop() {
        stopFlying();
    }

    public void onElytraDrop() {
        stopFlying();
    }

    public void onEndElytraDrop() {
        if (!mc.player.onGround()) {
            startFlying();
        }
    }

    public void onPlaySound(PlaySoundEvent event) {
        if (!elytraFly.inFlight) return;

        if (elytraFly.cancelSpeedLimitSound.get() && event.sound.getIdentifier().equals(SoundEvents.EXPERIENCE_ORB_PICKUP.location())) {
            event.cancel();
        }
    }

    public void autoTakeoff() {
        if (!elytraFly.autoTakeOff.get() || elytraFly.inFlight) return;

        if (mc.options.keyJump.isDown() && !mc.player.onGround()) {
            if (jumpTimer++ >= elytraFly.autoTakeOffTime.get()) {
                jumpTimer = 0;

                elytraFly.inFlight = true;
            }
        } else {
            jumpTimer = 0;
        }
    }

    public void onTakeoff() {
        startFlying();
    }

    public void startFlying() {
        if (!elytraFly.isActuallyGliding()) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            mc.player.startFallFlying();
        }
    }

    public void stopFlying() {
        if (elytraFly.isActuallyGliding()) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            mc.player.stopFallFlying();
        }
    }

    public boolean shouldSpoofGliding() {
        return false;
    }

    public boolean isFlying() {
        return elytraFly.isActuallyGliding() && !elytraFly.isResettingElytra();
    }

    public boolean canStartFlight() {
        return false;
    }

    public boolean canEndFlight() {
        return !elytraFly.hasElytraEquipped();
    }

    public String getHudString() {
        return type.name();
    }

    private class StaticGroundListener {
        @EventHandler
        private void chestSwapGroundListener(PlayerMoveEvent event) {
            if (mc.player != null && mc.player.onGround() && elytraFly.hasElytraEquipped()) {
                Modules.get().get(ChestSwap.class).swap();
                disableGroundListener();
            }
        }
    }

    public void enableGroundListener() {
        MeteorClient.EVENT_BUS.subscribe(staticGroundListener);
    }

    public void disableGroundListener() {
        MeteorClient.EVENT_BUS.unsubscribe(staticGroundListener);
    }
}
