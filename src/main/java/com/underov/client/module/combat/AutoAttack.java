package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class AutoAttack extends Module {
    private final ActionLock lock;
    public boolean attackPlayers = true;
    public boolean attackMobs = true;
    public boolean onlyCrits = false;

    public AutoAttack(ActionLock lock) {
        super("AutoAttack", "Автоматически атакует цель при наведении прицела с учётом кулдауна");
        this.lock = lock;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (lock.isLocked() || mc.currentScreen != null || mc.player.isUsingItem()) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || target == mc.player || !target.isAlive()) return;
        boolean isPlayer = target instanceof PlayerEntity;
        if (isPlayer ? !attackPlayers : !attackMobs) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 0.95f) return;
        if (onlyCrits && (mc.player.isOnGround() || mc.player.fallDistance <= 0
                || mc.player.isTouchingWater() || mc.player.isClimbing())) return;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
