package com.underov.client.module.combat;

import com.underov.client.module.Module;
import com.underov.client.module.OffhandMover;
import com.underov.client.module.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

public class AutoTotem extends Module {
    private final Module offhandSwap;
    private final OffhandMover mover = new OffhandMover();
    public boolean alwaysHoldTotem = true;

    public AutoTotem(Module offhandSwap) {
        super("AutoTotem", "Автоматически берёт Тотем бессмертия в левую руку при угрозе");
        this.offhandSwap = offhandSwap;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (offhandSwap.isEnabled()) {
            mover.reset();
            return;
        }
        boolean need = alwaysHoldTotem || Util.health(mc) <= 10.0f
                || mc.player.fallDistance > 5.0 || Util.explosiveNearby(mc);
        mover.tick(mc, need ? Items.TOTEM_OF_UNDYING : null);
    }

    @Override
    public void reset() { mover.reset(); }
}
