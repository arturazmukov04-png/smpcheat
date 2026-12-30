package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.MathHelper;

public class TargetLock extends Module {
    private final ActionLock lock;
    public double aimRange = 4.5;
    public float aimFov = 90.0f;
    public float aimSpeed = 0.2f;

    public TargetLock(ActionLock lock) {
        super("TargetLock", "Мягко доводит камеру на ближайшего противника в радиусе атаки");
        this.lock = lock;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (lock.isLocked() || mc.currentScreen != null) return;
        float bestYaw = 0, bestPitch = 0;
        double best = aimRange * aimRange;
        boolean found = false;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity t) || t == mc.player || t instanceof ArmorStandEntity
                    || !t.isAlive() || t.isSpectator() || t.isInvisible()) continue;
            double dist = mc.player.squaredDistanceTo(t);
            if (dist > best || !mc.player.canSee(t)) continue;
            double dx = t.getX() - mc.player.getX();
            double dz = t.getZ() - mc.player.getZ();
            double dy = t.getY() + t.getHeight() * 0.6 - mc.player.getEyeY();
            float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            // aimFov — полный угол конуса
            if (Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw())) > aimFov / 2) continue;
            best = dist;
            bestYaw = yaw;
            bestPitch = pitch;
            found = true;
        }
        if (!found) return;
        mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(bestYaw - mc.player.getYaw()) * aimSpeed);
        float pitch = mc.player.getPitch() + MathHelper.wrapDegrees(bestPitch - mc.player.getPitch()) * aimSpeed;
        mc.player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }
}
