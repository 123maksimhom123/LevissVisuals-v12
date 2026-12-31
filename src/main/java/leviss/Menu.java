package leviss;

import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class Menu extends Screen {
    private static Config.Cat cat = Config.Cat.HUD;
    private static final int SIDE = 110, ROW = 46, TOP = 44;
    private String search = "", code;
    private boolean admin;
    private float scroll, open;
    private Config.Mod binding;

    public Menu() { super(Component.literal("LevissVisuals")); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private List<Config.Mod> visible() {
        String q = search.toLowerCase(Locale.ROOT);
        return Arrays.stream(Config.Mod.values())
            .filter(m -> m.cat != Config.Cat.FUN && (q.isEmpty() ? m.cat == cat : m.title.toLowerCase(Locale.ROOT).contains(q)))
            .toList();
    }
    private List<Config.Cat> cats() {
        return Arrays.stream(Config.Cat.values()).filter(c -> c != Config.Cat.FUN).toList();
    }
    private int cols() { return Math.max(1, (width - SIDE - 8) / 160); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}

    private void button(GuiGraphics g, int x, int y, int w, String label, boolean hot) {
        Ui.round(g, x, y, w, 18, 5, hot ? Ui.a(Config.accent(0), 0.6f) : 0xFF23232F);
        g.drawCenteredString(font, font.plainSubstrByWidth(label, w - 4), x + w / 2, y + 5, Ui.fade(0xFFFFFFFF));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        open = Math.min(1, open + 0.08f);
        Ui.alpha = open;
        int c = Config.accent(0);
        Ui.rect(g, 0, 0, width, height, 0xF50B0B12);
        Ui.rect(g, 0, 0, width, TOP - 8, 0xFF13131D);
        Ui.bar(g, 0, TOP - 8, width, 1);
        g.drawString(font, "LevissVisuals", 12, 14, Ui.fade(c), true);
        Ui.round(g, SIDE, 9, Math.max(60, width - SIDE - 110), 18, 6, 0xFF1D1D2A);
        g.drawString(font, search.isEmpty() ? "Пошук..." : search + "_", SIDE + 7, 14, Ui.fade(0xFFB0B0C4), false);
        g.drawString(font, "Монети: " + Config.coins, width - 100, 14, Ui.fade(0xFFFFD24A), true);
        int y = TOP;
        for (Config.Cat k : cats()) {
            button(g, 8, y, SIDE - 16, k == Config.Cat.LEGAL ? "Helpers" : k.title, k == cat && search.isEmpty());
            y += 20;
        }
        int cols = cols(), cw = (width - SIDE - 8) / cols - 8;
        List<Config.Mod> list = visible();
        g.enableScissor(SIDE, TOP, width, height - 56);
        for (int i = 0; i < list.size(); i++) {
            Config.Mod m = list.get(i);
            int x = SIDE + i % cols * (cw + 8), by = TOP + i / cols * ROW - (int) scroll;
            boolean h = in(mx, my, x, by, cw, ROW - 6);
            m.anim = Ui.ease(m.anim, m.on ? 1 : 0, 0.016f, 14);
            Ui.round(g, x, by, cw, ROW - 6, 7, Ui.mix(h ? 0xFF252536 : 0xFF181824, 0xFF000000 | c, m.anim * 0.2f));
            String extra = binding == m ? " [...]" : m.levels.length > 0 ? " · " + m.levels[m.level] : "";
            g.drawString(font, font.plainSubstrByWidth(m.title + extra, cw - 36), x + 8, by + 8, Ui.fade(0xFFFFFFFF), false);
            g.drawString(font, font.plainSubstrByWidth(m.desc, cw - 14), x + 8, by + 24, Ui.fade(0xFF8A8AA0), false);
            Ui.round(g, x + cw - 25, by + 7, 19, 10, 5, Ui.mix(0xFF3A3A4C, c, m.anim));
            Ui.round(g, x + cw - 24 + (int) (m.anim * 9), by + 8, 8, 8, 4, 0xFFFFFFFF);
        }
        g.disableScissor();
        int b = height - 48, w3 = (width - SIDE - 8) / 3 - 6;
        button(g, SIDE, b, w3, "Тема: " + Config.THEMES[Config.theme], false);
        button(g, SIDE + w3 + 6, b, w3, "Редактор HUD", false);
        button(g, SIDE + (w3 + 6) * 2, b, w3, Config.owned ? "Розріз: куплено ▶" : "Розріз: 1500 монет", Config.owned);
        if (admin) {
            button(g, SIDE, b + 22, w3, "+1000 монет", false);
            button(g, SIDE + w3 + 6, b + 22, w3, "Відкрити анімацію", false);
        } else if (cat == Config.Cat.MISC)
            button(g, SIDE, b + 22, w3, code == null ? "Адмін" : "Код: " + "*".repeat(code.length()), code != null);
        g.drawString(font, "ЛКМ вкл · ПКМ режим · колесо клавіша", 8, height - 12, Ui.fade(0xFF55556A), false);
        Ui.alpha = 1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        int y = TOP;
        for (Config.Cat k : cats()) {
            if (in(mx, my, 8, y, SIDE - 16, 18)) { cat = k; search = ""; scroll = 0; code = null; }
            y += 20;
        }
        int cols = cols(), cw = (width - SIDE - 8) / cols - 8;
        List<Config.Mod> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Config.Mod m = list.get(i);
            int x = SIDE + i % cols * (cw + 8), by = TOP + i / cols * ROW - (int) scroll;
            if (!in(mx, my, x, by, cw, ROW - 6) || my < TOP || my >= height - 56) continue;
            if (e.button() == 2) binding = m;
            else if (e.button() == 1) {
                if (m == Config.Mod.VIEWMODEL) { minecraft.setScreen(new ViewScreen()); return true; }
                if (m.levels.length > 0) m.level = (m.level + 1) % m.levels.length;
            } else { m.on = !m.on; Hud.notify(m); }
        }
        int b = height - 48, w3 = (width - SIDE - 8) / 3 - 6;
        if (in(mx, my, SIDE, b, w3, 18)) Config.theme = (Config.theme + 1) % Config.THEMES.length;
        if (in(mx, my, SIDE + w3 + 6, b, w3, 18)) { minecraft.setScreen(new HudEditor()); return true; }
        if (in(mx, my, SIDE + (w3 + 6) * 2, b, w3, 18)) {
            if (Config.owned) { Scene.victim = null; minecraft.setScreen(new Scene()); return true; }
            if (Config.coins >= 1500) { Config.coins -= 1500; Config.owned = true; }
        }
        if (admin && in(mx, my, SIDE, b + 22, w3, 18)) Config.coins += 1000;
        else if (admin && in(mx, my, SIDE + w3 + 6, b + 22, w3, 18)) Config.owned = true;
        else if (!admin && cat == Config.Cat.MISC && in(mx, my, SIDE, b + 22, w3, 18)) code = "";
        Config.save();
        return true;
    }

    private static boolean check(String s) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] h = s.getBytes();
            for (int i = 0; i < 100000; i++) { md.update("lv#".getBytes()); h = md.digest(h); }
            return java.util.HexFormat.of().formatHex(h).equals("df5f10afcfc8334a753b95db7c6882913cb4741b0fcf592f4321c795561b265a");
        } catch (Exception e) { return false; }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, (visible().size() + cols() - 1) / cols() * ROW - (height - 56 - TOP));
        scroll = Math.max(0, Math.min(max, scroll - (float) sy * 24));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (binding != null) {
            if (e.key() == GLFW.GLFW_KEY_DELETE) binding.key = 0;
            else if (e.key() != GLFW.GLFW_KEY_ESCAPE && e.key() != GLFW.GLFW_KEY_RIGHT_SHIFT) binding.key = e.key();
            binding.keyHeld = true;
            binding = null;
        } else if (e.key() == GLFW.GLFW_KEY_ESCAPE || e.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) onClose();
        else if (e.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        String ch = Character.toString(e.codepoint());
        if (code != null) {
            code += ch;
            if (code.length() == 6) { admin = check(code); code = null; }
        } else if (search.length() < 20) { search += ch; scroll = 0; }
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
