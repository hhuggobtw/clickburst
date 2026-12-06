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
    // 20 ticks per second. 450 / 20 = 22.5, so we alternate 22 and 23 clicks per tick.
    private static final int TARGET_CPS = 450;

    private static KeyMapping holdKey;
    private static int carry = 0;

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
            carry = 0;
            return;
        }
        if (!holdKey.isDown()) {
            carry = 0;
            return;
        }

        carry += TARGET_CPS;
        int clicks = carry / 20;
        carry %= 20;

        for (int i = 0; i < clicks; i++) {
            HitResult hit = client.hitResult;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();
                client.gameMode.attack(client.player, target);
            }
            client.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
