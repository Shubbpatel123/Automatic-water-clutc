package dev.example.autowaterclutch;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoWaterClutchClient implements ClientModInitializer {
    private static final double MIN_FALL_SPEED = -0.65;
    private static final float MIN_FALL_DISTANCE = 3.0F;
    private static final int RETRY_COOLDOWN_TICKS = 8;

    private static KeyMapping toggleKey;
    private static boolean enabled = true;
    private static int cooldown = 0;
    private static boolean attemptedThisFall = false;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autowaterclutch", "controls")
        );

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autowaterclutch.toggle",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_V,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(AutoWaterClutchClient::onClientTick);
    }

    private static void onClientTick(Minecraft client) {
        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            if (client.player != null) {
                client.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "Auto Water Clutch: " + (enabled ? "ON" : "OFF")
                        ),
                        true
                );
            }
        }

        if (client.player == null || client.level == null || client.gameMode == null) {
            return;
        }

        if (cooldown > 0) cooldown--;

        var player = client.player;

        if (player.onGround() || player.isInWater()) {
            attemptedThisFall = false;
        }

        if (!enabled || cooldown > 0 || attemptedThisFall || player.isSpectator()) {
            return;
        }

        // Wait until the player is clearly falling and has accumulated some fall distance.
        if (player.getDeltaMovement().y >= MIN_FALL_SPEED
                || player.fallDistance < MIN_FALL_DISTANCE) {
            return;
        }

        int waterSlot = findWaterBucket(player.getInventory());
        if (waterSlot < 0) {
            return;
        }

        // Raycast down from the player's eyes. The bucket can only be placed if a
        // reachable block is actually hit; this avoids sending a blind air-use.
        var eye = player.getEyePosition();
        var down = eye.add(0.0, -4.5, 0.0);
        HitResult result = client.level.clip(new ClipContext(
                eye, down, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
        ));

        if (!(result instanceof BlockHitResult blockHit)
                || result.getType() != HitResult.Type.BLOCK) {
            return;
        }

        player.getInventory().selected = waterSlot;
        client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, blockHit);

        attemptedThisFall = true;
        cooldown = RETRY_COOLDOWN_TICKS;
    }

    private static int findWaterBucket(net.minecraft.world.entity.player.Inventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.WATER_BUCKET)) {
                return slot;
            }
        }
        return -1;
    }
}
