/**

    Universal Elytra Fly by dinosaurwizard

**/

package dinosaurwizard.elytrafly.modules.ElytraFlyPro;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.FlightModes.*;
import dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes.*;
import dinosaurwizard.elytrafly.mixin.EntityAccessor;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.entity.player.InteractItemEvent;
import meteordevelopment.meteorclient.events.entity.player.PlayerMoveEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.events.world.PlaySoundEvent;
import meteordevelopment.meteorclient.mixininterface.IVec3;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ElytraFlyPro extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgMovement = settings.createGroup("Movement");
    private final SettingGroup sgSound = settings.createGroup("Sound");
    private final SettingGroup sgReset = settings.createGroup("Reset");
    private final SettingGroup sgSafety = settings.createGroup("Safety");
    private final SettingGroup sgInventory = settings.createGroup("Inventory");

    // General

    public final Setting<FlightMode> flightMode = sgGeneral.add(new EnumSetting.Builder<FlightMode>()
        .name("flight-mode")
        .description("The mode of flying.")
        .defaultValue(FlightMode.Vanilla)
        .onModuleActivated(mode -> onModeChanged(mode.get()))
        .onChanged(this::onModeChanged)
        .build()
    );

    public final Setting<MovementMode> movementMode = sgGeneral.add(new EnumSetting.Builder<MovementMode>()
        .name("movement-mode")
        .description("The mode of movement.")
        .defaultValue(MovementMode.Control)
        .onModuleActivated(mode -> onModeChanged(mode.get()))
        .onChanged(this::onModeChanged)
        .build()
    );

    public final Setting<Boolean> autoTakeOff = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-take-off")
        .description("Automatically takes off when you hold jump without needing to double jump.")
        .defaultValue(false)
        .build()
    );

    public final Setting<Integer> autoTakeOffTime = sgGeneral.add(new IntSetting.Builder()
        .name("auto-take-off-time")
        .description("Time in ticks required to auto takeoff.")
        .defaultValue(6)
        .min(0)
        .sliderMax(10)
        .visible(() -> autoTakeOff.get())
        .build()
    );

    public final Setting<Boolean> instaDrop = sgGeneral.add(new BoolSetting.Builder()
        .name("insta-drop")
        .description("Makes you drop out of flight instantly.")
        .defaultValue(true)
        .build()
    );

    public final Setting<Boolean> spoofPose = sgGeneral.add(new BoolSetting.Builder()
        .name("spoof-pose")
        .description("Sets you to be standing when in flight.")
        .defaultValue(true)
        .visible(() -> canSpoofPose())
        .build()
    );

    public final Setting<Boolean> spoofGliding = sgGeneral.add(new BoolSetting.Builder()
        .name("spoof-gliding")
        .description("Sets you to be gliding when in flight.")
        .defaultValue(true)
        .visible(() -> canSpoofGliding())
        .build()
    );

    public final Setting<Boolean> inventoryMoveBypass = sgGeneral.add(new BoolSetting.Builder()
        .name("inventory-move-bypass")
        .description("Sends extra packets to bypass Grims inventory click patch for FakeFly. Relevant 1.21.2+.")
        .defaultValue(false)
        .visible(() -> isMode(FlightMode.FakeFly))
        .build()
    );

    // Movement

    public final Setting<Double> horizontalSpeed = sgMovement.add(new DoubleSetting.Builder()
        .name("horizontal-speed")
        .description("How fast you go forward and backward.")
        .defaultValue(1)
        .min(0)
        .visible(() -> isMode(MovementMode.Control) || isMode(MovementMode.Creative))
        .build()
    );

    public final Setting<Double> verticalSpeed = sgMovement.add(new DoubleSetting.Builder()
        .name("vertical-speed")
        .description("How fast you go up and down.")
        .defaultValue(0.7)
        .min(0)
        .visible(() -> isMode(MovementMode.Control) || isMode(MovementMode.Creative))
        .build()
    );

    public final Setting<Double> fallMultiplier = sgMovement.add(new DoubleSetting.Builder()
        .name("fall-multiplier")
        .description("Controls how fast will you go down naturally. 0.0 Can result in dura loss if standing still.")
        .defaultValue(0.001)
        .min(0)
        .visible(() -> isMode(MovementMode.Control) || isMode(MovementMode.Creative))
        .build()
    );

    public final Setting<Integer> packetInterval = sgMovement.add(new IntSetting.Builder()
        .name("packet-interval")
        .description("Minimum delay before sending packets when flying at a stand-still. 20 is vanilla and will result in durability loss.")
        .defaultValue(15)
        .min(0)
        .sliderMax(20)
        .visible(() -> canModifyPacketInterval())
        .build()
    );

    public final Setting<Boolean> accelerate = sgMovement.add(new BoolSetting.Builder()
        .name("acceleration")
        .defaultValue(false)
        .visible(() -> isMode(MovementMode.Control))
        .build()
    );

    public final Setting<Double> accelerationStep = sgMovement.add(new DoubleSetting.Builder()
        .name("acceleration-step")
        .min(0.1)
        .max(5)
        .defaultValue(1)
        .visible(() -> accelerate.get() && isMode(MovementMode.Control))
        .build()
    );

    public final Setting<Double> accelerationMin = sgMovement.add(new DoubleSetting.Builder()
        .name("acceleration-start")
        .min(0.1)
        .defaultValue(0)
        .visible(() -> accelerate.get() && isMode(MovementMode.Control))
        .build()
    );

    public final Setting<Boolean> altitudeControl = sgMovement.add(new BoolSetting.Builder()
        .name("altitude-control")
        .description("Automatically goes up or down to cruise at a certain Y level. Useful to deal with elytra reset on long AFK trips.")
        .defaultValue(false)
        .visible(() -> isMode(MovementMode.Control) || isMode(MovementMode.Creative))
        .build()
    );

    public final Setting<Integer> cruisingAltitude = sgMovement.add(new IntSetting.Builder()
        .name("cruising-altitude")
        .description("The Y Level for altitude control.")
        .defaultValue(330)
        .min(-100)
        .sliderMax(500)
        .visible(() -> altitudeControl.get() && (isMode(MovementMode.Control) || isMode(MovementMode.Creative)))
        .build()
    );

    public final Setting<Double> fireworkSpeed = sgMovement.add(new DoubleSetting.Builder()
        .name("firework-speed")
        .description("Velocity to use when using fireworks to fly. 1.5 for vanilla speed.")
        .min(0.0)
        .defaultValue(1.5)
        .visible(() -> canModifyFireworks())
        .build()
    );

    public final Setting<Double> fireworkMaximumSpeed = sgMovement.add(new DoubleSetting.Builder()
        .name("firework-maximum-speed")
        .description("Maximum velocity to allow.")
        .min(0.0)
        .defaultValue(2.99)
        .visible(() -> canModifyFireworks())
        .build()
    );

    public final Setting<Boolean> clientFirework = sgMovement.add(new BoolSetting.Builder()
        .name("client-firework")
        .description("Creates a client-side firework that boosts you. Stops firework consumption.")
        .defaultValue(true)
        .visible(() -> canModifyFireworks())
        .build()
    );

    public final Setting<Integer> fireworkDuration = sgMovement.add(new IntSetting.Builder()
        .name("firework-duration")
        .description("The duration of the client-side firework.")
        .defaultValue(0)
        .range(0, 255)
        .sliderMax(255)
        .visible(() -> canModifyFireworks() && clientFirework.get())
        .build()
    );

    // Sound

    public final Setting<Boolean> cancelSpeedLimitSound = sgSound.add(new BoolSetting.Builder()
        .name("cancel-speed-limit-sound")
        .description("Cancels the sound when the server rubberbands you.")
        .defaultValue(true)
        .build()
    );

    public final Setting<Boolean> cancelSwapSounds = sgSound.add(new BoolSetting.Builder()
        .name("cancel-swap-sounds")
        .description("Cancels the sounds caused by the chest swap exploit.")
        .defaultValue(true)
        .visible(() -> isMode(FlightMode.FakeFly))
        .build()
    );

    public final Setting<Boolean> fireworkSound = sgSound.add(new BoolSetting.Builder()
        .name("firework-sound")
        .description("Plays the firework sound when a client firework is used.")
        .defaultValue(true)
        .visible(() -> canModifyFireworks() && clientFirework.get())
        .build()
    );

    // Reset

    public final Setting<Boolean> resetElytra = sgReset.add(new BoolSetting.Builder()
        .name("reset-elytra")
        .description("Resets your elytra when the server forcefully sets you flying downwards.")
        .defaultValue(false)
        .build()
    );

    public final Setting<Integer> resetElytraTime = sgReset.add(new IntSetting.Builder()
        .name("reset-elytra-time")
        .description("Time in ticks it will take to reset your elytra.")
        .defaultValue(10)
        .min(1)
        .sliderMax(10)
        .visible(() -> resetElytra.get())
        .build()
    );

    public final Setting<Integer> resetElytraBufferTime = sgReset.add(new IntSetting.Builder()
        .name("reset-elytra-buffer-time")
        .description("Time in ticks it will take to retry a reset if it failed the first time.")
        .defaultValue(5)
        .min(0)
        .sliderMax(10)
        .visible(() -> resetElytra.get())
        .build()
    );

    public final Setting<Boolean> logResetToChat = sgReset.add(new BoolSetting.Builder()
        .name("log-reset-to-chat")
        .description("Logs in chat when your elytra gets reset. Primarily for dev purposes.")
        .defaultValue(false)
        .visible(() -> resetElytra.get())
        .build()
    );

    // Safety

    public final Setting<Boolean> stopInWater = sgSafety.add(new BoolSetting.Builder()
        .name("stop-in-water")
        .description("Stops flying in water.")
        .defaultValue(false)
        .build()
    );

    public final Setting<Boolean> noCrash = sgSafety.add(new BoolSetting.Builder()
        .name("no-crash")
        .description("Stops you from going into walls.")
        .defaultValue(false)
        .build()
    );

    public final Setting<Integer> crashLookAhead = sgSafety.add(new IntSetting.Builder()
        .name("crash-look-ahead")
        .description("Distance in blocks to look ahead when flying.")
        .defaultValue(1)
        .min(1)
        .sliderMax(15)
        .visible(() -> noCrash.get())
        .build()
    );

    public final Setting<Boolean> dontGoIntoUnloadedChunks = sgSafety.add(new BoolSetting.Builder()
        .name("no-unloaded-chunks")
        .description("Stops you from going into unloaded chunks.")
        .defaultValue(true)
        .build()
    );

    public final Setting<Integer> chunkLookAhead = sgSafety.add(new IntSetting.Builder()
        .name("unloaded-chunks-look-ahead")
        .description("Distance in blocks to look ahead for unloaded chunks when flying.")
        .defaultValue(8)
        .min(1)
        .sliderMax(32)
        .visible(() -> dontGoIntoUnloadedChunks.get())
        .build()
    );

    // Inventory

    public final Setting<Boolean> replace = sgInventory.add(new BoolSetting.Builder()
        .name("elytra-replace")
        .description("Replaces broken elytra with a new elytra.")
        .defaultValue(false)
        .build()
    );

    public final Setting<Integer> replaceDurability = sgInventory.add(new IntSetting.Builder()
        .name("replace-durability")
        .description("The durability threshold your elytra will be replaced at.")
        .defaultValue(2)
        .range(1, 431)
        .sliderRange(1, 431)
        .visible(replace::get)
        .build()
    );

    public final Setting<ChestSwapMode> chestSwap = sgInventory.add(new EnumSetting.Builder<ChestSwapMode>()
        .name("chest-swap")
        .description("Enables ChestSwap when toggling this module.")
        .defaultValue(ChestSwapMode.Never)
        .build()
    );

    public ElytraFlightMode currentMode = new Vanilla();
    public ElytraMovementMode currentMove = new Control();
    public boolean inFlight = false;
    public Vec3 expectedPosition = null;

    public ElytraFlyPro() {
        super(Categories.Movement, "elytra-fly-pro", "Allows for maximum control of your elytra.");
    }

    @Override
    public void onActivate() {
        if (mc.player != null && mc.player.onGround()) {
            inFlight = false;
        }

        if (isActive()) {
            currentMove.onActivate();

            currentMode.onActivate();
            currentMode.onActivateChestSwap();
        }
    }

    @Override
    public void onDeactivate() {
        currentMove.onDeactivate();

        currentMode.onDeactivate();
        currentMode.onDeactivateChestSwap();
        if (instaDrop.get()) {
            currentMode.onInstaDrop();
        }
    }

    @EventHandler
    private void onPlayerMove(PlayerMoveEvent event) {
        expectedPosition = null;

        boolean wasInFlight = inFlight;

        if (currentMode.canStartFlight() || isActuallyGliding()) {
            inFlight = true;
        }

        boolean inWater = stopInWater.get() && mc.player.isInWater();
        if (mc.player.onGround() || mc.player.isPassenger() || inWater || currentMode.canEndFlight()) {
            inFlight = false;
            return;
        }

        currentMode.autoTakeoff();

        if (!wasInFlight && inFlight && !isActuallyGliding()) {
            currentMode.onTakeoff();
        }

        if (currentMode.isFlying()) {
            currentMove.velX = event.movement.x;
            currentMove.velY = event.movement.y;
            currentMove.velZ = event.movement.z;

            currentMove.handleVelocity();
            currentMove.handleAltitude();

            ((IVec3) event.movement).meteor$set(currentMove.velX, currentMove.velY, currentMove.velZ);

            if (!isMode(MovementMode.None)) {
                handleNoUnloadedChunks(event);
                handleNoCrash(event);
            }

            expectedPosition = mc.player.position().add(event.movement);
        }
    }

    private void handleNoUnloadedChunks(PlayerMoveEvent event) {
        if (!dontGoIntoUnloadedChunks.get()) return;

        Vec3 movement = new Vec3(currentMove.velX, 0, currentMove.velZ);
        if (movement == Vec3.ZERO) return;

        Vec3 lookAheadPos = mc.player.position().add(movement.normalize().scale(chunkLookAhead.get()));
        int chunkX = Math.floorDiv((int) Math.floor(lookAheadPos.x()), 16);
        int chunkZ = Math.floorDiv((int) Math.floor(lookAheadPos.z()), 16);

        if (!mc.level.getChunkSource().hasChunk(chunkX, chunkZ)) {
            ((IVec3) event.movement).meteor$set(0, currentMove.velY, 0);
        }
    }

    private void handleNoCrash(PlayerMoveEvent event) {
        if (!noCrash.get()) return;

        Vec3 lookAheadPos = mc.player.position().add(mc.player.getDeltaMovement().normalize().scale(crashLookAhead.get()));
        ClipContext raycastContext = new ClipContext(mc.player.position(), new Vec3(lookAheadPos.x(), mc.player.getY(), lookAheadPos.z()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player);
        BlockHitResult hitResult = mc.level.clip(raycastContext);
        if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            ((IVec3) event.movement).meteor$set(0, currentMove.velY, 0);
        }
    }

    @EventHandler
    private void onPlaySound(PlaySoundEvent event) {
        if (mc.player == null) return;

        currentMode.onPlaySound(event);
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        currentMove.onTick();
        currentMode.onTick();
    }

    @EventHandler
    private void onInteractItem(InteractItemEvent event) {
        currentMove.onInteractItem(event);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        currentMode.onPacketSend(event);
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        detectElytraDrop(event);
    }

    private void detectElytraDrop(PacketEvent.Receive event) {
        if (!resetElytra.get()) return;

        if (!(event.packet instanceof ClientboundPlayerPositionPacket packet)) return;

        if (!inFlight || mc.player.onGround() || isResettingElytra()) return;

        if (expectedPosition == null) return;

        // Seperate speed limit (ding ding) from force drop (only applies to vanilla flight)
        double distanceY = Math.abs(expectedPosition.y - packet.change().position().y);
        if (isMode(FlightMode.Vanilla) && distanceY <= 0.025) return;

        double distanceToExpected = expectedPosition.distanceToSqr(packet.change().position());
        if (distanceToExpected > 0.15) {
            if (logResetToChat.get()) {
                error("Force drop detected- resetting elytra.");
            }
            expectedPosition = null;
            currentMode.noElytraTimer = resetElytraBufferTime.get() + resetElytraTime.get();
            currentMode.onElytraDrop();
        }
    }

    public boolean canSpoofPose() {
        return isMode(FlightMode.FakeFly) || isMode(FlightMode.Packet);
    }

    public boolean canSpoofGliding() {
        return isMode(FlightMode.FakeFly) || isMode(FlightMode.Packet);
    }

    public boolean shouldSpoofPose() {
        return spoofPose.get() && canSpoofPose() && inFlight;
    }

    public boolean shouldSpoofGliding() {
        return spoofGliding.get() && currentMode.shouldSpoofGliding();
    }

    public boolean canModifyPacketInterval() {
        if (!isMode(FlightMode.Packet) || fallMultiplier.get() != 0.0) return false;

        if (!isMode(MovementMode.Control) && !isMode(MovementMode.Creative)) return false;

        return true;
    }

    public boolean shouldModifyPacketInterval() {
        return canModifyPacketInterval() && inFlight;
    }

    public boolean canModifyFireworks() {
        return isMode(MovementMode.Fireworks);
    }

    public boolean hasElytraEquipped() {
        return mc.player.getItemBySlot(EquipmentSlot.CHEST).has(DataComponents.GLIDER);
    }

    public boolean isResettingElytra() {
        return currentMode.noElytraTimer > 0;
    }

    public boolean isActuallyGliding() {
        return ((EntityAccessor) mc.player).elytrafly$getFlag(7);
    }

    public boolean isMode(FlightMode mode) {
        return flightMode.get() == mode;
    }

    public boolean isMode(MovementMode mode) {
        return movementMode.get() == mode;
    }

    private void onModeChanged(FlightMode mode) {
        if (mc.player != null && isActive()) {
            currentMove.onDeactivate();
            currentMode.onDeactivate();
        }

        switch (mode) {
            case Vanilla -> currentMode = new Vanilla();
            case FakeFly -> currentMode = new FakeFly();
            case Packet -> currentMode = new Packet();
        }

        if (mc.player != null && isActive()) {
            currentMove.onActivate();
            currentMode.onActivate();
        }
    }

    private void onModeChanged(MovementMode mode) {
        if (mc.player != null && isActive()) {
            currentMove.onDeactivate();
            currentMode.onDeactivate();
        }

        switch (mode) {
            case Control -> currentMove = new Control();
            case Creative -> currentMove = new Creative();
            case Fireworks -> currentMove = new Fireworks();
            case None -> currentMove = new None();
        }

        if (mc.player != null && isActive()) {
            currentMove.onActivate();
            currentMode.onActivate();
        }
    }

    @Override
    public String getInfoString() {
        return currentMode.getHudString();
    }
}
