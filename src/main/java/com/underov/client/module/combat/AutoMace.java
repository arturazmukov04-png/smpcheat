package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoMace extends Module {
    private final ActionLock lock;
    private int previousSlot = -1;
    private int timer;

    public AutoMace(ActionLock lock) {
        super("AutoMace", "Переключается на булаву при ударе в падении от 1.5 блоков");
        this.lock = lock;
    }

    @Override
    public boolean onAttack(MinecraftClient mc, LivingEntity target) {
        if (mc.player.isOnGround() || mc.player.fallDistance < 1.5) return false;
        int mace = Util.findHotbar(mc, Items.MACE);
        if (mace == -1) return false;
        ItemStack stack = mc.player.getInventory().getStack(mace);
        boolean breach = stack.getEnchantments().getEnchantments().stream()
                .anyMatch(e -> e.matchesKey(Enchantments.BREACH));
        if (Util.isShielding(mc, target) && !breach) return false;
        if (mace == mc.player.getInventory().getSelectedSlot()) return true;
        if (!lock.acquire(this)) return false;
        previousSlot = mc.player.getInventory().getSelectedSlot();
        Util.selectSlot(mc, mace);
        timer = 1;
        return true;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (previousSlot == -1 || timer-- > 0) return;
        Util.selectSlot(mc, previousSlot);
        reset();
        lock.release(this);
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.player != null) Util.selectSlot(mc, previousSlot);
        reset();
        lock.release(this);
    }

    @Override
    public void reset() {
        previousSlot = -1;
        timer = 0;
    }
}
