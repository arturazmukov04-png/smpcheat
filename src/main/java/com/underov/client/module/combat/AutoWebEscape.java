package com.underov.client.module.combat;

import com.underov.client.module.ActionLock;
import com.underov.client.module.Module;
import com.underov.client.module.Util;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public class AutoWebEscape extends Module {
    private enum State { IDLE, WAIT, RESTORE }

    private final ActionLock lock;
    public int maxWaitTicks = 15;
    private State state = State.IDLE;
    private int previousSlot = -1;
    private int bucketSlot = -1;
    private BlockPos webPos;
    private int ticks;
    private int cooldown;

    public AutoWebEscape(ActionLock lock) {
        super("AutoWebEscape", "Автоматически разливает воду в паутину и собирает её после смыва");
        this.lock = lock;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        switch (state) {
            case IDLE -> start(mc);
            case WAIT -> {
                ticks++;
                boolean cleared = !mc.world.getBlockState(webPos).isOf(Blocks.COBWEB);
                if (!cleared && ticks < maxWaitTicks) return;
                // даже при таймауте пробуем забрать воду
                Util.selectSlot(mc, bucketSlot);
                if (mc.player.getMainHandStack().isOf(Items.BUCKET)) useDown(mc);
                state = State.RESTORE;
            }
            case RESTORE -> {
                Util.selectSlot(mc, previousSlot);
                cooldown = 10;
                finish();
            }
        }
    }

    private void start(MinecraftClient mc) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (mc.currentScreen != null) return;
        BlockPos feet = mc.player.getBlockPos();
        BlockPos pos;
        if (mc.world.getBlockState(feet).isOf(Blocks.COBWEB)) pos = feet;
        else if (mc.world.getBlockState(feet.up()).isOf(Blocks.COBWEB)) pos = feet.up();
        else return;
        int water = Util.findHotbar(mc, Items.WATER_BUCKET);
        if (water == -1 || !lock.acquire(this)) return;
        previousSlot = mc.player.getInventory().getSelectedSlot();
        bucketSlot = water;
        webPos = pos.toImmutable();
        ticks = 0;
        Util.selectSlot(mc, water);
        useDown(mc);
        state = State.WAIT;
    }

    /** interactItem берёт поворот игрока, поэтому меняем pitch только на время вызова. */
    private void useDown(MinecraftClient mc) {
        float pitch = mc.player.getPitch();
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                mc.player.getYaw(), 90.0f, mc.player.isOnGround(), mc.player.horizontalCollision));
        mc.player.setPitch(90.0f);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.setPitch(pitch);
    }

    private void finish() {
        state = State.IDLE;
        previousSlot = -1;
        bucketSlot = -1;
        webPos = null;
        lock.release(this);
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.player != null) Util.selectSlot(mc, previousSlot);
        finish();
    }

    @Override
    public void reset() {
        state = State.IDLE;
        previousSlot = -1;
        webPos = null;
        cooldown = 0;
    }
}
