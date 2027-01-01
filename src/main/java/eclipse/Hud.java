package eclipse;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

public class Hud {
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    private static int hits;
    private static long lastHit;

    static void hit() {
        long now = System.currentTimeMillis();
        hits = now - lastHit > 3000 ? 1 : hits + 1;
        lastHit = now;
    }

    static int count(MinecraftClient mc, net.minecraft.item.Item... items) {
        int n = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            for (net.minecraft.item.Item item : items) if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    static void tick(MinecraftClient mc) {
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !wasDown && mc.currentScreen == null) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
    }

    static void draw(DrawContext ctx, MinecraftClient mc) {
        if (Eclipse.on("Cross Crosshair") && mc.currentScreen == null) {
            int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
            ctx.fill(cx - 6, cy, cx + 7, cy + 1, 0xFF00FFCC);
            ctx.fill(cx, cy - 6, cx + 1, cy + 7, 0xFF00FFCC);
        }
        if (Eclipse.on("Dot Crosshair") && mc.currentScreen == null) {
            int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFB57BFF);
        }
        for (Module m : Eclipse.MODULES) {
            if (!m.on || !m.hud) continue;
            switch (m.name) {
                case "FPS" -> text(ctx, mc, m, "FPS: " + mc.getCurrentFps());
                case "Ping" -> {
                    PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    text(ctx, mc, m, "Ping: " + (e == null ? 0 : e.getLatency()) + " ms");
                }
                case "CPS" -> text(ctx, mc, m, "CPS: " + CLICKS.size());
                case "Coordinates" -> text(ctx, mc, m, "XYZ: " + (int) Math.floor(mc.player.getX()) + " "
                        + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ()));
                case "Totems" -> {
                    int n = 0;
                    for (int i = 0; i < mc.player.getInventory().size(); i++) {
                        ItemStack s = mc.player.getInventory().getStack(i);
                        if (s.isOf(Items.TOTEM_OF_UNDYING)) n += s.getCount();
                    }
                    text(ctx, mc, m, "Totems: " + n);
                }
                case "Keystrokes" -> {
                    m.w = 62; m.h = 62;
                    key(ctx, mc, "W", mc.options.forwardKey.isPressed(), m.x + 21, m.y, 20);
                    key(ctx, mc, "A", mc.options.leftKey.isPressed(), m.x, m.y + 21, 20);
                    key(ctx, mc, "S", mc.options.backKey.isPressed(), m.x + 21, m.y + 21, 20);
                    key(ctx, mc, "D", mc.options.rightKey.isPressed(), m.x + 42, m.y + 21, 20);
                    key(ctx, mc, "SPACE", mc.options.jumpKey.isPressed(), m.x, m.y + 42, 62);
                }
                case "Armor" -> {
                    m.w = 72; m.h = 18;
                    EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                    for (int i = 0; i < 4; i++) {
                        ItemStack s = mc.player.getEquippedStack(slots[i]);
                        ctx.drawItem(s, m.x + i * 18, m.y);
                        ctx.drawStackOverlay(mc.textRenderer, s, m.x + i * 18, m.y);
                    }
                }
                case "Potions" -> {
                    int row = 0;
                    for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                        String t = e.getEffectType().value().getName().getString() + " "
                                + (e.isInfinite() ? "∞" : e.getDuration() / 20 + "s");
                        ctx.drawTextWithShadow(mc.textRenderer, t, m.x, m.y + row++ * 10, 0xFFC9A0FF);
                    }
                    m.w = 90; m.h = Math.max(10, row * 10);
                }
                case "Clock" -> text(ctx, mc, m, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
                case "Day" -> text(ctx, mc, m, "Day: " + mc.world.getTimeOfDay() / 24000);
                case "Memory" -> {
                    Runtime r = Runtime.getRuntime();
                    text(ctx, mc, m, "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB");
                }
                case "Direction" -> text(ctx, mc, m, "Facing: " + mc.player.getHorizontalFacing().asString());
                case "Speed" -> {
                    double x = mc.player.getX() - mc.player.lastX, z = mc.player.getZ() - mc.player.lastZ;
                    text(ctx, mc, m, String.format("%.1f b/s", Math.sqrt(x * x + z * z) * 20));
                }
                case "Biome" -> text(ctx, mc, m, "Biome: " + mc.world.getBiome(mc.player.getBlockPos())
                        .getKey().map(k -> k.getValue().getPath()).orElse("?"));
                case "Server" -> text(ctx, mc, m, mc.getCurrentServerEntry() == null ? "Singleplayer" : mc.getCurrentServerEntry().address);
                case "Durability" -> {
                    ItemStack s = mc.player.getMainHandStack();
                    text(ctx, mc, m, "Item: " + (s.isDamageable() ? String.valueOf(s.getMaxDamage() - s.getDamage()) : "-"));
                }
                case "Gap Count" -> text(ctx, mc, m, "Gaps: " + count(mc, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE));
                case "Crystal Count" -> text(ctx, mc, m, "Crystals: " + count(mc, Items.END_CRYSTAL));
                case "Arrow Count" -> text(ctx, mc, m, "Arrows: " + count(mc, Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW));
                case "Potion Count" -> text(ctx, mc, m, "Pots: " + count(mc, Items.POTION, Items.SPLASH_POTION));
                case "Pearls" -> {
                    float cd = mc.player.getItemCooldownManager().getCooldownProgress(new ItemStack(Items.ENDER_PEARL), 0);
                    text(ctx, mc, m, "Pearls: " + count(mc, Items.ENDER_PEARL) + (cd > 0 ? " (wait)" : ""));
                }
                case "Attack Charge" -> text(ctx, mc, m, "Attack: " + (int) (mc.player.getAttackCooldownProgress(0) * 100) + "%");
                case "Hit Counter" -> text(ctx, mc, m, "Hits: " + (System.currentTimeMillis() - lastHit > 3000 ? 0 : hits));
                default -> {
                    var f = Extra.ALL.get(m.name);
                    if (f != null) text(ctx, mc, m, f.apply(mc));
                }
            }
        }
    }

    private static void text(DrawContext ctx, MinecraftClient mc, Module m, String s) {
        m.w = mc.textRenderer.getWidth(s) + 4;
        m.h = 12;
        ctx.fill(m.x, m.y, m.x + m.w, m.y + m.h, 0x90100818);
        ctx.drawTextWithShadow(mc.textRenderer, s, m.x + 2, m.y + 2, Eclipse.on("Purple HUD Text") ? 0xFFC9A0FF : 0xFFFFFFFF);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, boolean down, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, down ? 0xD09B59FF : 0x90100818);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
