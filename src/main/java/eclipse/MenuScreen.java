package eclipse;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private Module dragging;
    private int dx, dy;
    private int scroll;

    MenuScreen() { super(Text.literal("Eclipse Client")); }

    private int left() { return width / 2 - 206; }
    private int top() { return Math.max(20, height / 2 - (Eclipse.MODULES.size() + 3) / 4 * 15 / 2); }
    private int maxScroll() { return Math.max(0, top() + (Eclipse.MODULES.size() + 3) / 4 * 15 + 8 - height); }
    private int colX(int i) { return left() + (i % 4) * 104; }
    private int rowY(int i) { return top() + (i / 4) * 15 - scroll; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (client.player != null) Hud.draw(ctx, client);
        ctx.fill(left() - 6, top() - 18 - scroll, left() + 418, rowY(Eclipse.MODULES.size() + 3) + 4, 0xE0140A22);
        ctx.drawCenteredTextWithShadow(textRenderer, "ECLIPSE CLIENT", width / 2, top() - 12 - scroll, 0xFFB57BFF);
        for (int i = 0; i < Eclipse.MODULES.size(); i++) {
            Module m = Eclipse.MODULES.get(i);
            int x = colX(i), y = rowY(i);
            ctx.fill(x, y, x + 100, y + 13, m.on ? 0xFF6D28D9 : 0xFF2A2035);
            ctx.drawCenteredTextWithShadow(textRenderer, m.name, x + 50, y + 3, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (vertical * 15)));
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) click.x(), my = (int) click.y();
        for (int i = 0; i < Eclipse.MODULES.size(); i++) {
            int x = colX(i), y = rowY(i);
            if (mx >= x && mx < x + 100 && my >= y && my < y + 13) {
                Module m = Eclipse.MODULES.get(i);
                m.on = !m.on;
                return true;
            }
        }
        for (Module m : Eclipse.MODULES) {
            if (m.on && m.hud && mx >= m.x && mx < m.x + m.w && my >= m.y && my < m.y + m.h) {
                dragging = m; dx = mx - m.x; dy = my - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, Math.min(width - dragging.w, (int) click.x() - dx));
        dragging.y = Math.max(0, Math.min(height - dragging.h, (int) click.y() - dy));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { dragging = null; return true; }

    @Override
    public void removed() { Eclipse.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
