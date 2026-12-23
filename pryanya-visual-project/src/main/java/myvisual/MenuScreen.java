package myvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import static myvisual.Module.*;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Визуалы", "Косметика", "HUD", "Скины", "Прочее"};
    private static final Module[][] PAGES = {
            {FULLBRIGHT, FOG, CROSSHAIR, HIT, ESP, AMBIENT, HAND, SWING},
            {HAT, HALO, WINGS, EARS, HORNS, CAPE, CIRCLE, TRAIL},
            {HUD, COORDS, LIST, ARMOR, TARGET},
            {},
            {AUTO_SPRINT, AUTO_JUMP}};
    private static int tab = 0;
    private static Module selected = Module.ESP;
    private Opt dragged;
    private int x, y, w, h, side;

    public MenuScreen() {
        super(Text.literal("Пряня Визуал"));
    }

    // без фото пряни за меню
    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
    }

    private void layout() {
        side = 110;
        w = Math.min(340, width - side - 14);
        h = 190;
        x = (width - w - side - 6) / 2;
        y = Math.max(24, (height - h - 30) / 2);
    }

    private void box(DrawContext c, int bx, int by, int bw, int bh, int color) {
        c.fill(bx + 2, by, bx + bw - 2, by + bh, color);
        c.fill(bx, by + 2, bx + 2, by + bh - 2, color);
        c.fill(bx + bw - 2, by + 2, bx + bw, by + bh - 2, color);
    }

    private void label(DrawContext c, String s, int cx, int ty, int color) {
        c.drawCenteredTextWithShadow(textRenderer, s, cx, ty, color);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        layout();
        int accent = 0xFF000000 | color();
        long t = System.currentTimeMillis() / 30;
        for (int i = 0; i < 30; i++) {
            label(c, "❄", (i * 97 + 13) % width, (int) ((t + i * 53) % height), 0xFF99DDFF);
        }
        label(c, "Пряня Визуал", x + w / 2, y - 16, accent);
        box(c, x, y, w, h, 0xF0121220);
        c.drawTextWithShadow(textRenderer, TABS[tab], x + 10, y + 9, 0xFFFFFFFF);
        int cw = (w - 22) / 2;
        for (int i = 0; i < PAGES[tab].length; i++) {
            Module m = PAGES[tab][i];
            int bx = x + 8 + (i % 2) * (cw + 6), by = y + 26 + (i / 2) * 30;
            box(c, bx, by, cw, 25, 0xFF1C1C2C);
            c.drawTextWithShadow(textRenderer, m.title, bx + 7, by + 9, 0xFFEEEEEE);
            box(c, bx + cw - 26, by + 7, 20, 11, m.on ? accent : 0xFF3A3A4C);
            box(c, bx + cw - (m.on ? 15 : 25), by + 8, 9, 9, 0xFFFFFFFF);
        }
        if (tab == 3) {
            for (int i = 0; i < Skins.NAMES.length; i++) {
                int bx = x + 8 + (i % 2) * (cw + 6), by = y + 26 + (i / 2) * 30;
                box(c, bx, by, cw, 25, i == Skins.index ? accent : 0xFF1C1C2C);
                label(c, Skins.NAMES[i], bx + cw / 2, by + 9, 0xFFFFFFFF);
            }
        }
        int bw = w / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            box(c, x + i * bw, y + h + 6, bw - 3, 20, i == tab ? accent : 0xF01C1C2C);
            label(c, TABS[i], x + i * bw + bw / 2 - 1, y + h + 12, 0xFFFFFFFF);
        }
        int sx = x + w + 6;
        box(c, sx, y, side, h, 0xF0121220);
        label(c, "Настройки", sx + side / 2, y + 9, 0xFFFFFFFF);
        int oy = y + 24;
        label(c, selected.title, sx + side / 2, oy, accent);
        oy += 14;
        for (Opt o : Opt.ALL) {
            if (o.owner != selected) continue;
            if (o.names.length > 0) {
                box(c, sx + 6, oy, side - 12, 22, 0xFF2A2A40);
                label(c, o.names[(int) o.val], sx + side / 2, oy + 7, 0xFFFFFFFF);
            } else {
                c.drawTextWithShadow(textRenderer, o.name + ": " + String.format("%.1f", o.val), sx + 8, oy + 1, 0xFFCCCCDD);
                int k = sx + 8 + (int) ((o.val - o.min) / (o.max - o.min) * 90);
                c.fill(sx + 8, oy + 15, sx + 102, oy + 17, 0xFF33334A);
                c.fill(sx + 8, oy + 15, k, oy + 17, accent);
                box(c, k, oy + 12, 5, 8, 0xFFFFFFFF);
            }
            oy += 26;
        }
        box(c, sx + 6, y + h - 24, side - 12, 18, accent);
        label(c, "Цвет меню", sx + side / 2, y + h - 19, 0xFFFFFFFF);
        label(c, "ПКМ - настройки, T - HUD", x + w / 2, y + h + 30, 0xFFAAAAAA);
    }

    private boolean in(double mx, double my, int bx, int by, int bw, int bh) {
        return mx >= bx && mx < bx + bw && my >= by && my < by + bh;
    }

    private void slide(double mx) {
        if (dragged == null) return;
        float p = (float) Math.max(0, Math.min(1, (mx - (x + w + 14)) / 90));
        dragged.val = dragged.min + p * (dragged.max - dragged.min);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button > 1) return false;
        layout();
        int cw = (w - 22) / 2, bw = w / TABS.length;
        int count = tab == 3 ? Skins.NAMES.length : PAGES[tab].length;
        for (int i = 0; i < count; i++) {
            if (in(mx, my, x + 8 + (i % 2) * (cw + 6), y + 26 + (i / 2) * 30, cw, 25)) {
                if (tab == 3) Skins.index = i;
                else if (button == 1) selected = PAGES[tab][i];
                else PAGES[tab][i].on = !PAGES[tab][i].on;
                return true;
            }
        }
        for (int i = 0; i < TABS.length; i++) {
            if (in(mx, my, x + i * bw, y + h + 6, bw - 3, 20)) tab = i;
        }
        dragged = null;
        int oy = y + 38;
        for (Opt o : Opt.ALL) {
            if (o.owner != selected) continue;
            if (in(mx, my, x + w + 12, oy, 98, 22)) {
                if (o.names.length > 0) o.val = ((int) o.val + 1) % o.names.length;
                else dragged = o;
            }
            oy += 26;
        }
        slide(mx);
        if (in(mx, my, x + w + 12, y + h - 24, 98, 18)) colorIndex = (colorIndex + 1) % COLORS.length;
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        slide(mx);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (key == GLFW.GLFW_KEY_T) { client.setScreen(new HudEditScreen()); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
