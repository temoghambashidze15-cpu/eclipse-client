package eclipse;
public class Module {
    public final String name;
    public final boolean hud;
    public boolean on = true;
    public int x, y, w = 60, h = 10;
    Module(String name, boolean hud, int x, int y) { this.name = name; this.hud = hud; this.x = x; this.y = y; }
}
