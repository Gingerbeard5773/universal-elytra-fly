package dinosaurwizard.elytrafly.modules.ElytraFlyPro.MovementModes;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.*;
import meteordevelopment.meteorclient.events.entity.player.InteractItemEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class Fireworks extends ElytraMovementMode {
    public final List<FireworkRocketEntity> fireworks = new ArrayList<>();

    public Fireworks() {
        super();
    }

    @Override
    public void onDeactivate() {
        clearFireworks();
    }

    @Override
    public void onTick() {
        if (!elytraFly.currentMode.isFlying()) {
            clearFireworks();
        }

        fireworks.removeIf(Entity::isRemoved);
    }

    @Override
    public void onInteractItem(InteractItemEvent event) {
        if (!elytraFly.clientFirework.get()) return;

        if (!(mc.player.getItemInHand(event.hand).getItem() instanceof FireworkRocketItem)) return;

        event.toReturn = InteractionResult.PASS;

        if (!elytraFly.inFlight) return;

        ItemStack stack = Items.FIREWORK_ROCKET.getDefaultInstance();
        stack.set(DataComponents.FIREWORKS, new net.minecraft.world.item.component.Fireworks(elytraFly.fireworkDuration.get(), stack.get(DataComponents.FIREWORKS).explosions()));

        FireworkRocketEntity entity = new FireworkRocketEntity(mc.level, stack, mc.player);
        fireworks.add(entity);
        mc.level.addEntity(entity);

        if (elytraFly.fireworkSound.get()) {
            mc.level.playSound(mc.player, entity, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0F, 1.0F);
        }
    }

    private void clearFireworks() {
        for (FireworkRocketEntity firework : fireworks) {
            firework.discard();
        }
        fireworks.clear();
    }

    public boolean isFirework(FireworkRocketEntity firework) {
        return fireworks.contains(firework);
    }
}
