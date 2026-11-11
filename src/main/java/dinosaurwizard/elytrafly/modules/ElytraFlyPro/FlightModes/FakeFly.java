package dinosaurwizard.elytrafly.modules.ElytraFlyPro.FlightModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;
import meteordevelopment.meteorclient.events.world.PlaySoundEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class FakeFly extends ElytraFlightMode {
    private boolean wasJumpPressed = false;

    public FakeFly() {
        super(FlightMode.FakeFly);
    }

    @Override
    public void onActivateChestSwap() {}

    @Override
    public void onDeactivateChestSwap() {}

    @Override
    public void onTick() {
        tickElytraReset();
    }

    @Override
    public void onInstaDrop() {}

    @Override
    public void onTakeoff() {}

    @Override
    public void onElytraDrop() {}

    @Override
    public void onEndElytraDrop() {}
    
    @Override
    public void onPlaySound(PlaySoundEvent event) {
        super.onPlaySound(event);

        if (elytraFly.cancelSwapSounds.get()) {
            for (SoundEvent sound : ARMOR_EQUIP_SOUNDS) {
                if (sound.location().equals(event.sound.getIdentifier())) {
                    event.cancel();
                    break;
                }
            }
        }
    }

    private static final Set<SoundEvent> ARMOR_EQUIP_SOUNDS = Set.of(
        SoundEvents.ARMOR_EQUIP_GENERIC.value(),
        SoundEvents.ARMOR_EQUIP_NETHERITE.value(),
        SoundEvents.ARMOR_EQUIP_ELYTRA.value(),
        SoundEvents.ARMOR_EQUIP_DIAMOND.value(),
        SoundEvents.ARMOR_EQUIP_GOLD.value(),
        SoundEvents.ARMOR_EQUIP_IRON.value(),
        SoundEvents.ARMOR_EQUIP_COPPER.value(),
        SoundEvents.ARMOR_EQUIP_CHAIN.value(),
        SoundEvents.ARMOR_EQUIP_LEATHER.value(),
        SoundEvents.ELYTRA_FLYING
    );

    @Override 
    public boolean canStartFlight() {
        boolean jumpPressed = mc.options.keyJump.isDown();
        boolean jumpJustPressed = jumpPressed && !wasJumpPressed;

        wasJumpPressed = jumpPressed;

        return jumpJustPressed;
    }

    @Override
    public boolean shouldSpoofGliding() {
        return elytraFly.inFlight && !elytraFly.isResettingElytra();
    }

    @Override
    public boolean canEndFlight() {
        return false;
    }
    
    public boolean shouldDoChestSwapExploit() {
        if (!elytraFly.inFlight || elytraFly.isResettingElytra()) return false;

        if (elytraFly.isActuallyGliding() || elytraFly.hasElytraEquipped() || mc.player.onGround()) return false;

        if (!(mc.player.containerMenu instanceof InventoryMenu)) return false; 

        return true;
    }

    // Called remotely in PlayerEntityMixin. Doing this solves kick issues that would otherwise plague FakeFly.
    public void doChestSwapExploit() {
        int slot = getElytraItemSlot();
        if (slot == -1) return;

        Input input = mc.player.input.keyPresses;
        boolean moving = input.forward() || input.backward() || input.left() || input.right() || input.jump() || mc.player.isShiftKeyDown();

        // Set all inputs to false on server
        if (elytraFly.inventoryMoveBypass.get() && moving) {
            Input stop = new Input(false, false, false, false, false, false, false);
            mc.player.input.keyPresses = stop;
            mc.getConnection().send(new ServerboundPlayerInputPacket(stop));
        }

        // Stop sprinting
        if (elytraFly.inventoryMoveBypass.get() && mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
        }

        // Swap to elytra
        clickSlot(slot);
        clickSlot(6);

        // Do fly packets
        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        mc.player.startFallFlying();

        // Swap back to chestplate
        clickSlot(6);
        clickSlot(slot);

        // Return to previous inputs
        if (elytraFly.inventoryMoveBypass.get() && moving) {
            mc.player.input.keyPresses = input;
            mc.getConnection().send(new ServerboundPlayerInputPacket(input));
        }
    }

    private int getElytraItemSlot() {
        for (int i = 36; i >= 0; i--) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (!stack.has(DataComponents.GLIDER)) continue;

            if (elytraFly.replace.get() && stack.getMaxDamage() - stack.getDamageValue() > elytraFly.replaceDurability.get()) continue;

            return i;
        }
        return -1;
    }

    private void clickSlot(int slot) {
        mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, slot, 0, ContainerInput.PICKUP, mc.player);
    }
}
