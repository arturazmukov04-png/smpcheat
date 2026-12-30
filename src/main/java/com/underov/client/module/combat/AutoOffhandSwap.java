package com.underov.client.module.combat;

import com.underov.client.module.Module;
import com.underov.client.module.OffhandMover;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

public class AutoOffhandSwap extends Module {
    private final OffhandMover mover = new OffhandMover();

    public AutoOffhandSwap() {
        super("AutoOffhandSwap", "Держит щит в бою и мгновенно меняет его на тотем при низком HP или сбитии");
    }

    @Override
    public void onTick(MinecraftClient mc) {
        boolean danger = Util.health(mc) <= 12.0f
                || mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD.getDefaultStack())
                || mc.player.fallDistance > 4.5
                || Util.explosiveNearby(mc);
        mover.tick(mc, danger ? Items.TOTEM_OF_UNDYING : Items.SHIELD);
    }

    @Override
    public void reset() { mover.reset(); }
}
