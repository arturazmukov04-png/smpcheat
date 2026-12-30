package com.underov.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.function.Predicate;

public final class Util {
    private static boolean internalAttack;

    private Util() {}

    public static boolean isInternalAttack() { return internalAttack; }

    public static int findHotbar(MinecraftClient mc, Predicate<ItemStack> test) {
        for (int i = 0; i < 9; i++) {
            if (test.test(mc.player.getInventory().getStack(i))) return i;
        }
        return -1;
    }

    public static int findHotbar(MinecraftClient mc, Item item) {
        return findHotbar(mc, s -> s.isOf(item));
    }

    public static int axe(MinecraftClient mc) { return findHotbar(mc, s -> s.isIn(ItemTags.AXES)); }

    public static int sword(MinecraftClient mc) { return findHotbar(mc, s -> s.isIn(ItemTags.SWORDS)); }

    public static void selectSlot(MinecraftClient mc, int slot) {
        if (slot < 0 || slot > 8 || mc.player.getInventory().getSelectedSlot() == slot) return;
        mc.player.getInventory().setSelectedSlot(slot);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    /** Удар из комбо: не должен заново запускать боевые модули. */
    public static void attack(MinecraftClient mc, LivingEntity target) {
        internalAttack = true;
        try {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        } finally {
            internalAttack = false;
        }
    }

    /** Цель блокирует щитом и повернута лицом к игроку. */
    public static boolean isShielding(MinecraftClient mc, LivingEntity target) {
        if (!target.isBlocking()) return false;
        Vec3d look = target.getRotationVec(1.0f);
        double dx = mc.player.getX() - target.getX();
        double dz = mc.player.getZ() - target.getZ();
        return look.x * dx + look.z * dz > 0;
    }

    public static float health(MinecraftClient mc) {
        return mc.player.getHealth() + mc.player.getAbsorptionAmount();
    }

    public static boolean explosiveNearby(MinecraftClient mc) {
        return !mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(6.0),
                e -> (e instanceof EndCrystalEntity || e instanceof TntEntity)
                        && e.squaredDistanceTo(mc.player) <= 36.0).isEmpty();
    }
}
