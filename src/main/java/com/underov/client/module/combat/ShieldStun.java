package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

public class ShieldStun extends Module {
    private enum State { IDLE, SWAP_SWORD, FOLLOW_UP }

    private final ActionLock lock;
    public float followUpCooldown = 0.85f;
    public boolean stunSlamCritOnly = false;
    private State state = State.IDLE;
    private LivingEntity target;
    private int ticks;

    public ShieldStun(ActionLock lock) {
        super("ShieldStun", "Сбивает щит топором, мгновенно достаёт меч и наносит добивающий удар");
        this.lock = lock;
    }

    @Override
    public boolean onAttack(MinecraftClient mc, LivingEntity entity) {
        if (state != State.IDLE || !Util.isShielding(mc, entity)) return false;
        int axe = Util.axe(mc);
        if (axe == -1 || Util.sword(mc) == -1 || !lock.acquire(this)) return false;
        Util.selectSlot(mc, axe);
        target = entity;
        state = State.SWAP_SWORD;
        ticks = 0;
        return true;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (state == State.IDLE) return;
        ticks++;
        // END_CLIENT_TICK того же тика, что и удар топором, пропускаем
        if (ticks < 2) return;
        if (!target.isAlive() || target.isRemoved() || ticks > 30) {
            finish();
            return;
        }
        if (state == State.SWAP_SWORD) {
            int sword = Util.sword(mc);
            if (sword == -1) {
                finish();
                return;
            }
            Util.selectSlot(mc, sword);
            state = State.FOLLOW_UP;
            return;
        }
        boolean ready = mc.player.getAttackCooldownProgress(0.5f) >= followUpCooldown;
        boolean falling = !mc.player.isOnGround() && mc.player.fallDistance > 0;
        if (stunSlamCritOnly ? (ready && falling) : (ready || falling)) {
            if (mc.player.squaredDistanceTo(target) <= 3.5 * 3.5) Util.attack(mc, target);
            finish();
        }
    }

    private void finish() {
        reset();
        lock.release(this);
    }

    @Override
    public void onDisable(MinecraftClient mc) { finish(); }

    @Override
    public void reset() {
        state = State.IDLE;
        target = null;
        ticks = 0;
    }
}
