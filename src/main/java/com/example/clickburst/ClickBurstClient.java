package com.example.clickburst;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class ClickBurstClient implements ClientModInitializer {
    // Tick = 1/20 s, so 300 CPS = 15 clicks per tick.
    private static final int TARGET_CPS = 300;
    private static final int CLICKS_PER_TICK = TARGET_CPS / 20;

    private static KeyMapping holdKey;

    @Override
    public void onInitializeClient() {
        holdKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.clickburst.hold",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null) {
            return;
        }
        if (!holdKey.isDown()) {
            return;
        }

        for (int i = 0; i < CLICKS_PER_TICK; i++) {
            HitResult hit = client.hitResult;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();
                client.gameMode.attack(client.player, target);
            }
            client.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
