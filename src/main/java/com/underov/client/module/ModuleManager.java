package com.underov.client.module;

import com.underov.client.module.combat.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;

import java.util.List;

public class ModuleManager {
    public final ActionLock lock = new ActionLock();

    private final AutoShieldBreak shieldBreak = new AutoShieldBreak(lock);
    private final AutoAttack autoAttack = new AutoAttack(lock);
    private final TargetLock targetLock = new TargetLock(lock);
    private final ShieldStun shieldStun = new ShieldStun(lock);
    private final StunWeb stunWeb = new StunWeb(lock);
    private final AutoWebEscape webEscape = new AutoWebEscape(lock);
    private final AutoMace autoMace = new AutoMace(lock);
    private final AutoOffhandSwap offhandSwap = new AutoOffhandSwap();
    private final AutoTotem autoTotem = new AutoTotem(offhandSwap);

    /** Порядок в GUI. */
    public final List<Module> modules = List.of(shieldBreak, autoAttack, targetLock, shieldStun,
            stunWeb, webEscape, autoMace, autoTotem, offhandSwap);

    /** Приоритет тика: первым берёт lock выход из паутины. */
    private final List<Module> tickOrder = List.of(webEscape, stunWeb, shieldStun, autoMace, shieldBreak,
            offhandSwap, autoTotem, targetLock, autoAttack);

    /** Приоритет реакции на удар. */
    private final List<Module> attackOrder = List.of(stunWeb, shieldStun, autoMace, shieldBreak);

    public void tick(MinecraftClient mc) {
        if (!mc.player.isAlive()) {
            resetAll();
            return;
        }
        for (Module m : tickOrder) {
            if (m.isEnabled()) m.onTick(mc);
        }
    }

    public void onAttack(MinecraftClient mc, LivingEntity target) {
        if (Util.isInternalAttack() || lock.isLocked()) return;
        for (Module m : attackOrder) {
            if (m.isEnabled() && m.onAttack(mc, target)) return;
        }
    }

    public void pollKeys(MinecraftClient mc, boolean free) {
        for (Module m : modules) {
            boolean down = m.keyBind >= 0 && InputUtil.isKeyPressed(mc.getWindow(), m.keyBind);
            if (free && down && !m.keyWasDown) m.toggle();
            m.keyWasDown = down;
        }
    }

    public void resetAll() {
        for (Module m : modules) {
            m.reset();
            lock.release(m);
        }
    }
}
