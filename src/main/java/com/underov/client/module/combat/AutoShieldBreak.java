package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

public class AutoShieldBreak extends Module {
    private final ActionLock lock;
    private int previousSlot = -1;
    private int timer;

    public AutoShieldBreak(ActionLock lock) {
        super("AutoShieldBreak", "Автоматически достаёт топор и пробивает щит врага при ударе");
        this.lock = lock;
    }

    @Override
    public boolean onAttack(MinecraftClient mc, LivingEntity target) {
        if (!Util.isShielding(mc, target)) return false;
        int axe = Util.axe(mc);
        if (axe == -1 || axe == mc.player.getInventory().getSelectedSlot() || !lock.acquire(this)) return false;
        previousSlot = mc.player.getInventory().getSelectedSlot();
        Util.selectSlot(mc, axe);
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
