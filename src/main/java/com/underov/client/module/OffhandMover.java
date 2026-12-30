package com.underov.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.screen.slot.SlotActionType;

/** Перенос предмета в левую руку (слот 45), по одному клику с задержкой в 1 тик. */
public class OffhandMover {
    private static final int OFFHAND = 45;
    private int step;
    private int source = -1;
    private int delay;

    public void reset() {
        step = 0;
        source = -1;
        delay = 0;
    }

    public void tick(MinecraftClient mc, Item wanted) {
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            reset();
            return;
        }
        if (delay > 0) {
            delay--;
            return;
        }
        if (step == 0) {
            if (wanted == null || mc.player.getOffHandStack().isOf(wanted)) return;
            if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) return;
            source = find(mc, wanted);
            if (source == -1) return;
            click(mc, source);
            step = 1;
        } else if (step == 1) {
            click(mc, OFFHAND);
            step = 2;
        } else {
            if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) click(mc, source);
            step = 0;
        }
        delay = 1;
    }

    /** Сначала инвентарь 9–35, затем хотбар (слоты экрана 36–44). */
    private int find(MinecraftClient mc, Item item) {
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        }
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) return 36 + i;
        }
        return -1;
    }

    private void click(MinecraftClient mc, int slot) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.PICKUP, mc.player);
    }
}
