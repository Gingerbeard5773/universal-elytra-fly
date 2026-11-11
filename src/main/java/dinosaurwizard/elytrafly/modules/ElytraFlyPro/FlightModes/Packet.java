package dinosaurwizard.elytrafly.modules.ElytraFlyPro.FlightModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.syncher.SynchedEntityData;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class Packet extends ElytraFlightMode {
    private final StaticInstaDropListener staticInstadropListener = new StaticInstaDropListener();

    public Packet() {
        super(FlightMode.Packet);
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        disableInstaDropListener();
    }

    @Override
    public void onInstaDrop() {
        enableInstaDropListener();
    }

    @Override
    public void onPacketSend(PacketEvent.Send event) {
        if (event.packet instanceof ServerboundMovePlayerPacket && isFlying()) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
    }

    @Override
    public boolean shouldSpoofGliding() {
        return isFlying();
    }

    @Override
    public boolean isFlying() {
        return elytraFly.inFlight && elytraFly.hasElytraEquipped() && !elytraFly.isResettingElytra();
    }

    private class StaticInstaDropListener {
        private int instaDropTicks = 0;
        private int pendingGlideTicks = -1;

        @EventHandler
        private void onInstaDropPacketReceive(PacketEvent.Receive event) {
            if (!(event.packet instanceof ClientboundSetEntityDataPacket packet)) return;
            if (mc.player == null || packet.id() != mc.player.getId()) return;

            for (SynchedEntityData.DataValue<?> entry : packet.packedItems()) {
                if (entry.id() != 0) continue;
                if (!(entry.value() instanceof Byte flags)) break;

                boolean isGliding = (flags & (1 << 7)) != 0;
                if (isGliding) {
                    pendingGlideTicks = 2;
                }

                break;
            }
        }

        @EventHandler
        private void onInstaDropTick(TickEvent.Post event) {
            if (elytraFly.isActive() || instaDropTicks++ > 20) {
                instaDropTicks = 0;
                pendingGlideTicks = -1;
                disableInstaDropListener();
                return;
            }

            if (pendingGlideTicks >= 0 && pendingGlideTicks-- == 0) {
                pendingGlideTicks = -1;

                if (mc.player != null && elytraFly.isActuallyGliding()) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
                }
            }
        }
    }

    private void enableInstaDropListener() {
        MeteorClient.EVENT_BUS.subscribe(staticInstadropListener);
    }

    private void disableInstaDropListener() {
        MeteorClient.EVENT_BUS.unsubscribe(staticInstadropListener);
    }
}
