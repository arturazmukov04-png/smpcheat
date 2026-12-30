package com.underov.client;

import com.underov.client.gui.UnderovClickGui;
import com.underov.client.gui.UnderovHudRenderer;
import com.underov.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class UnderovClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    public static boolean showHud = true;

    private boolean shiftWasDown;
    private boolean hWasDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient() && player == mc.player && entity instanceof LivingEntity target) {
                MODULES.onAttack(mc, target);
            }
            return ActionResult.PASS;
        });
        HudElementRegistry.addLast(Identifier.of("underovclient", "hud"), new UnderovHudRenderer());
    }

    private void onTick(MinecraftClient mc) {
        boolean free = mc.player != null && mc.currentScreen == null;
        boolean shift = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean h = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_H);

        MODULES.pollKeys(mc, free);
        if (free && h && !hWasDown) showHud = !showHud;
        if (free && shift && !shiftWasDown) mc.setScreen(new UnderovClickGui());
        shiftWasDown = shift;
        hWasDown = h;

        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            MODULES.resetAll();
            return;
        }
        MODULES.tick(mc);
    }
}
