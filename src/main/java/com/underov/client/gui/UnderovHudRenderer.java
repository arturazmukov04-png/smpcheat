package com.underov.client.gui;

import com.underov.client.UnderovClient;
import com.underov.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.Comparator;
import java.util.List;

public class UnderovHudRenderer implements HudElement {
    @Override
    public void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!UnderovClient.showHud || mc.player == null || mc.options.hudHidden) return;
        TextRenderer font = mc.textRenderer;

        String title = "UNDEROV CLIENT";
        String version = "1.21.11";
        int tw = font.getWidth(title);
        int total = tw + 6 + font.getWidth(version);
        ctx.fill(4, 4, total + 16, 20, 0xB012131A);
        ctx.fillGradient(4, 4, 6, 20, 0xFF5A3EE8, 0xFF8C52FF);
        ctx.drawTextWithShadow(font, title, 10, 8, 0xFFA884FF);
        ctx.drawTextWithShadow(font, version, 16 + tw, 8, 0xFF9A9AAE);

        List<Module> active = UnderovClient.MODULES.modules.stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> font.getWidth(m.name)).reversed())
                .toList();
        int right = ctx.getScaledWindowWidth();
        int y = 4;
        for (Module m : active) {
            int w = font.getWidth(m.name);
            ctx.fill(right - w - 10, y, right - 2, y + 12, 0x9012131A);
            ctx.fill(right - 2, y, right, y + 12, 0xFF8C52FF);
            ctx.drawTextWithShadow(font, m.name, right - w - 6, y + 2, 0xFFFFFFFF);
            y += 12;
        }
    }
}
