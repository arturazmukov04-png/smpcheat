package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class StunWeb extends Module {
    private enum State { IDLE, SWORD_HIT, PLACE_WEB, RESTORE }

    private final ActionLock lock;
    public int knockbackDelayTicks = 2;
    public int webDelayTicks = 2;
    private State state = State.IDLE;
    private LivingEntity target;
    private int timer;

    public StunWeb(ActionLock lock) {
        super("StunWeb", "Пробивает щит, откидывает мечом и ставит паутину под ноги врага");
        this.lock = lock;
    }

    @Override
    public boolean onAttack(MinecraftClient mc, LivingEntity entity) {
        if (state != State.IDLE || !Util.isShielding(mc, entity)) return false;
        int axe = Util.axe(mc);
        if (axe == -1 || Util.sword(mc) == -1 || Util.findHotbar(mc, Items.COBWEB) == -1
                || !lock.acquire(this)) return false;
        Util.selectSlot(mc, axe);
        target = entity;
        state = State.SWORD_HIT;
        timer = knockbackDelayTicks;
        return true;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (state == State.IDLE || timer-- > 0) return;
        if (target.isRemoved() || !target.isAlive()) {
            finish();
            return;
        }
        int sword = Util.sword(mc);
        switch (state) {
            case SWORD_HIT -> {
                if (sword == -1) {
                    finish();
                    return;
                }
                Util.selectSlot(mc, sword);
                if (mc.player.squaredDistanceTo(target) <= 3.5 * 3.5) Util.attack(mc, target);
                state = State.PLACE_WEB;
                timer = webDelayTicks - 1;
            }
            case PLACE_WEB -> {
                placeWeb(mc);
                state = State.RESTORE;
                timer = 0;
            }
            case RESTORE -> {
                Util.selectSlot(mc, sword);
                finish();
            }
            default -> finish();
        }
    }

    private void placeWeb(MinecraftClient mc) {
        BlockPos feet = target.getBlockPos();
        BlockPos below = feet.down();
        int web = Util.findHotbar(mc, Items.COBWEB);
        if (web == -1 || !mc.world.getBlockState(feet).isAir() || mc.world.getBlockState(below).isReplaceable()) return;
        Vec3d hitPos = Vec3d.ofCenter(below).add(0, 0.5, 0);
        Vec3d diff = hitPos.subtract(mc.player.getEyePos());
        if (diff.lengthSquared() > 4.5 * 4.5) return;
        float yaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(diff.y, Math.sqrt(diff.x * diff.x + diff.z * diff.z)));
        Util.selectSlot(mc, web);
        look(mc, yaw, pitch);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(hitPos, Direction.UP, below, false));
        mc.player.swingHand(Hand.MAIN_HAND);
        look(mc, mc.player.getYaw(), mc.player.getPitch());
    }

    private void look(MinecraftClient mc, float yaw, float pitch) {
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                yaw, pitch, mc.player.isOnGround(), mc.player.horizontalCollision));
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
        timer = 0;
    }
}
