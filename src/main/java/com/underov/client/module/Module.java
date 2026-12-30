package com.underov.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;

public abstract class Module {
    public enum Category { COMBAT }

    public final String name;
    public final String description;
    public final Category category = Category.COMBAT;
    private boolean enabled;
    public int keyBind = -1; // -1 = NONE
    public float hoverAnimationProgress;
    boolean keyWasDown;

    protected Module(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public boolean isEnabled() { return enabled; }

    public void toggle() {
        enabled = !enabled;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled) onDisable(mc);
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§d[Underov] §f" + name + ": " + (enabled ? "§aON" : "§cOFF")), true);
        }
    }

    public void onTick(MinecraftClient mc) {}

    /** true — модуль обработал удар, остальные пропускаются. */
    public boolean onAttack(MinecraftClient mc, LivingEntity target) { return false; }

    public void onDisable(MinecraftClient mc) { reset(); }

    /** Сброс состояния (выход из мира, смерть). */
    public void reset() {}
}
