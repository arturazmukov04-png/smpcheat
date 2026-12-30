package com.underov.client.gui;

import com.underov.client.UnderovClient;
import com.underov.client.module.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class UnderovClickGui extends Screen {
    private static final int W = 240, HEADER = 24, ROW = 18;

    private final long openedAt = Util.getMeasuringTimeMs();
    private long lastFrame = openedAt;
    private Module binding;

    public UnderovClickGui() {
        super(Text.literal("Underov Client"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // свой фон рисуется в render()
    }

    private int left() { return (width - W) / 2; }

    private int top() {
        return (height - HEADER - ROW * UnderovClient.MODULES.modules.size() - 6) / 2;
    }

    private Module moduleAt(double x, double y) {
        int i = (int) Math.floor((y - top() - HEADER - 3) / ROW);
        if (x < left() || x >= left() + W || i < 0 || i >= UnderovClient.MODULES.modules.size()) return null;
        return UnderovClient.MODULES.modules.get(i);
    }

    private static int fade(int argb, float a) {
        int alpha = (int) ((argb >>> 24) * a);
        return (alpha << 24) | (argb & 0xFFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = Util.getMeasuringTimeMs();
        float step = Math.min(1f, (now - lastFrame) / 120f);
        lastFrame = now;
        float t = MathHelper.clamp((now - openedAt) / 220f, 0f, 1f);
        float a = 1f - (1f - t) * (1f - t) * (1f - t);

        ctx.fill(0, 0, width, height, fade(0x8808080C, a));
        int x = left();
        int y = top() + (int) ((1f - a) * 16);
        int h = HEADER + ROW * UnderovClient.MODULES.modules.size() + 6;

        ctx.fill(x - 1, y - 1, x + W + 1, y + h + 1, fade(0xFF7B5CFF, a));
        ctx.fill(x, y, x + W, y + h, fade(0xE612131A, a));
        ctx.fillGradient(x, y, x + W, y + HEADER, fade(0xFF5A3EE8, a), fade(0xFF8C52FF, a));
        if (a > 0.05f) {
            ctx.drawCenteredTextWithShadow(textRenderer, "UNDEROV CLIENT // COMBAT", x + W / 2, y + 8, fade(0xFFFFFFFF, a));
        }

        Module hovered = t >= 1f ? moduleAt(mouseX, mouseY) : null;
        int rowY = y + HEADER + 3;
        for (Module m : UnderovClient.MODULES.modules) {
            float goal = m == hovered ? 1f : 0f;
            m.hoverAnimationProgress += MathHelper.clamp(goal - m.hoverAnimationProgress, -step, step);
            int glow = (int) (m.hoverAnimationProgress * 0x40);
            ctx.fill(x + 3, rowY, x + W - 3, rowY + ROW - 2, fade((glow << 24) | 0x8C52FF, a));
            if (m.isEnabled()) ctx.fill(x + 3, rowY, x + 5, rowY + ROW - 2, fade(0xFF8C52FF, a));

            String badge = binding == m ? "[Press key...]" : "[" + keyName(m.keyBind) + "]";
            int bw = textRenderer.getWidth(badge);
            ctx.fill(x + W - bw - 12, rowY + 2, x + W - 6, rowY + ROW - 4, fade(0x66000000, a));
            if (a > 0.05f) {
                ctx.drawTextWithShadow(textRenderer, m.name, x + 11, rowY + 4, fade(m.isEnabled() ? 0xFFFFFFFF : 0xFF9A9AAE, a));
                ctx.drawTextWithShadow(textRenderer, badge, x + W - bw - 9, rowY + 4, fade(0xFFB9A6FF, a));
            }
            rowY += ROW;
        }

        if (hovered != null) drawTooltip(ctx, hovered.description, mouseX, mouseY);
    }

    private void drawTooltip(DrawContext ctx, String text, int mouseX, int mouseY) {
        var lines = textRenderer.wrapLines(Text.literal(text), 180);
        int w = 0;
        for (var line : lines) w = Math.max(w, textRenderer.getWidth(line));
        int h = lines.size() * 10 + 8;
        int x = Math.max(2, Math.min(mouseX + 12, width - w - 12));
        int y = Math.max(2, Math.min(mouseY + 12, height - h - 2));
        ctx.fill(x - 1, y - 1, x + w + 11, y + h + 1, 0xFF7B5CFF);
        ctx.fill(x, y, x + w + 10, y + h, 0xF012131A);
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(textRenderer, lines.get(i), x + 5, y + 5 + i * 10, 0xFFE4E4F0);
        }
    }

    public static String keyName(int key) {
        if (key < 0) return "NONE";
        return InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString().toUpperCase();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        Module m = moduleAt(click.x(), click.y());
        if (m == null) return super.mouseClicked(click, doubled);
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE
                || (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && click.hasShift())) {
            binding = m;
        } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            m.toggle();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            binding.keyBind = input.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : input.key();
            binding = null;
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }
}
