package leviss;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.EntityHitResult;

public class Scene extends Screen {
    static LivingEntity target, dead;
    static long hitAt, promptUntil, fxAt;
    static PlayerSkin victim;
    private final long start = System.currentTimeMillis();
    Scene() { super(Component.literal("scene")); }

    static void attack(Minecraft mc) {
        if (mc.hitResult instanceof EntityHitResult r && r.getEntity() instanceof LivingEntity e) {
            target = e; hitAt = System.currentTimeMillis();
        }
    }

    static void tick(Minecraft mc) {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        if (target != null && target != dead && target.level() == mc.level && target.isDeadOrDying() && now - hitAt < 4000) {
            dead = target; fxAt = now; Config.coins += 100; Config.save();
            victim = dead instanceof AbstractClientPlayer p ? p.getSkin() : null;
            if (Config.owned) promptUntil = now + 5000;
            if (Config.Mod.KILLFX.on) mc.player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4f, 1.6f);
        }
        long t = now - fxAt;
        if (Config.Mod.KILLFX.on && dead != null && dead.level() == mc.level && t < 1200)
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6 + t / 150.0, r = 0.4 + t / 900.0;
                mc.level.addParticle(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME,
                    dead.getX() + Math.cos(a) * r, dead.getY() + t / 500.0, dead.getZ() + Math.sin(a) * r, 0, 0.05, 0);
            }
        if (now < promptUntil && mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), 257)) {
            promptUntil = 0; mc.setScreen(new Scene());
        }
    }

    static void prompt(GuiGraphics g, Minecraft mc) {
        long left = promptUntil - System.currentTimeMillis();
        if (left <= 0) return;
        int x = g.guiWidth() / 2, y = g.guiHeight() - 70;
        Ui.round(g, x - 100, y, 200, 22, 6, 0xE0101018);
        g.drawCenteredString(mc.font, "Програти анімацію? Натисни ENTER", x, y + 6, 0xFFFFFFFF);
        Ui.rect(g, x - 96, y + 18, (int) (192 * left / 5000), 2, Config.accent(0));
    }

    private void block(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x + w, y - 5, x + w + 6, y + h - 5, Ui.mix(c, 0xFF000000, 0.5f));
        g.fill(x, y - 5, x + w, y, Ui.mix(c, 0xFFFFFFFF, 0.3f));
        g.fill(x, y, x + w, y + h, c);
    }

    private void body(GuiGraphics g, int x, int y, int c) {
        block(g, x - 16, y, 32, 46, c);
        block(g, x - 27, y, 10, 40, Ui.mix(c, 0xFF000000, 0.2f));
        block(g, x + 17, y, 10, 40, Ui.mix(c, 0xFF000000, 0.2f));
        block(g, x - 15, y + 46, 13, 44, 0xFF26263A);
        block(g, x + 2, y + 46, 13, 44, 0xFF26263A);
    }

    private void head(GuiGraphics g, PlayerSkin s, int x, int y) {
        if (s != null) PlayerFaceRenderer.draw(g, s, x - 16, y - 16, 32);
        else block(g, x - 16, y - 16, 32, 32, 0xFF5FA052);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float d) {
        float t = (System.currentTimeMillis() - start) / 1000f;
        if (t > 4.5f) { onClose(); return; }
        int w = width, h = height, cy = h / 2, c = Config.accent(0);
        g.fillGradient(0, 0, w, h, 0xFF05050C, Ui.mix(0xFF05050C, c, 0.35f));
        g.fill(0, cy + 75, w, h, 0xFF0C0C14);
        float dash = Math.max(0, Math.min(1, (t - 1.8f) / 0.18f));
        int enemy = w * 2 / 3, x = (int) (w / 4 + (w * 0.84f - w / 4) * dash);
        body(g, enemy, cy - 15, 0xFF7A3B3B);
        if (t < 2.6f) head(g, victim, enemy, cy - 36);
        body(g, x, cy - 15, c);
        head(g, minecraft.player.getSkin(), x, cy - 36);
        // sword: drawn, raised, then swung through
        float angle = t < 1f ? 2.4f : t < 1.8f ? 2.4f - (t - 1f) * 3.6f : 1.6f;
        g.pose().pushMatrix();
        g.pose().translate(x + 24, cy + 18);
        g.pose().rotate(angle);
        g.fill(-2, -70, 3, 0, 0xFFE8F4FF);
        g.fill(-9, 0, 10, 4, 0xFFFFC83D);
        g.fill(-2, 4, 3, 16, 0xFF5A3A22);
        g.pose().popMatrix();
        if (t > 1.1f && t < 1.8f) for (int i = 0; i < 24; i++) {
            int px = x - 30 + (i * 37 % 60), py = cy + 75 - (int) ((t * 160 + i * 23) % 110);
            g.fill(px, py, px + 2, py + 9, 0xFFFFE14D);
        }
        if (t > 1.8f && t < 2.6f) {
            for (int i = w / 4; i < x; i += 14) {
                int py = cy - 36 + (i / 14 % 2) * 12 - 6;
                g.fill(i, py, i + 16, py + 3, 0xFFFFE14D);
            }
            g.fill(0, cy - 23, w, cy - 21, 0xFFFFFFFF);
        }
        if (t > 1.8f && t < 1.95f) g.fill(0, 0, w, h, 0xC0FFFFFF);
        if (t >= 2.6f) {
            float k = Math.min(1, (t - 2.6f) / 1.1f);
            g.pose().pushMatrix();
            g.pose().translate(enemy + (w / 2f - enemy) * k,
                cy - 36 + (h - 45 - (cy - 36)) * k * k);
            g.pose().scale(1 + 2.5f * k, 1 + 2.5f * k);
            g.pose().rotate(k * 6.28318f + (k == 1 ? 0.25f : 0));
            head(g, victim, 0, 0);
            g.pose().popMatrix();
        }
        g.fill(0, 0, w, h / 10, 0xFF000000);
        g.fill(0, h - h / 10, w, h, 0xFF000000);
        if (t > 3.4f) g.drawCenteredString(font, "Блискавичний розріз", w / 2, h / 10 + 14, c);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.key() != 257 || System.currentTimeMillis() - start > 800) onClose();
        return true;
    }
    @Override
    public boolean isPauseScreen() { return false; }
}
