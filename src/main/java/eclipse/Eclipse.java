package eclipse;

import java.io.*;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Eclipse implements ClientModInitializer {
    public static final List<Module> MODULES = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("eclipseclient.properties");
    private boolean shiftWasDown;
    private int oldFov;

    @Override
    public void onInitializeClient() {
        String[] names = {"FPS", "Ping", "CPS", "Coordinates", "Keystrokes", "Armor", "Potions", "Totems"};
        for (int i = 0; i < names.length; i++) MODULES.add(new Module(names[i], true, 4, 4 + i * 14));
        MODULES.get(4).y = 120;
        Module sprint = new Module("Toggle Sprint", false, 0, 0);
        sprint.on = false;
        MODULES.add(sprint);
        String[] more = {"Clock", "Day", "Memory", "Direction", "Speed", "Biome", "Server", "Durability"};
        for (int i = 0; i < more.length; i++) MODULES.add(new Module(more[i], true, 110, 4 + i * 14));
        for (String n : new String[] {"Toggle Sneak", "Zoom (C)", "Dot Crosshair"}) {
            Module m = new Module(n, false, 0, 0);
            m.on = n.startsWith("Zoom");
            MODULES.add(m);
        }
        String[] pvp = {"Gap Count", "Crystal Count", "Arrow Count", "Potion Count", "Pearls", "Attack Charge", "Hit Counter"};
        for (int i = 0; i < pvp.length; i++) MODULES.add(new Module(pvp[i], true, 220, 4 + i * 14));
        for (String n : new String[] {"Cross Crosshair", "Chat Timestamps", "Purple HUD Text"}) {
            Module m = new Module(n, false, 0, 0);
            m.on = false;
            MODULES.add(m);
        }
        int n = 0;
        for (String name : Extra.ALL.keySet()) {
            Module m = new Module(name, true, 110 + (n / 15 % 3) * 100, 118 + (n % 15) * 13);
            m.on = false;
            MODULES.add(m);
            n++;
        }
        load();
        ClientReceiveMessageEvents.MODIFY_GAME.register((msg, overlay) -> overlay || !on("Chat Timestamps") ? msg
                : Text.literal("[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "] ").append(msg));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) Hud.hit();
            return ActionResult.PASS;
        });
        HudElementRegistry.addLast(Identifier.of("eclipseclient", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && !(mc.currentScreen instanceof MenuScreen)) Hud.draw(ctx, mc);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Hud.tick(mc);
            boolean down = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (down && !shiftWasDown && mc.currentScreen == null) mc.setScreen(new MenuScreen());
            shiftWasDown = down;
            if (sprint.on && mc.player != null && mc.currentScreen == null) mc.options.sprintKey.setPressed(true);
            if (on("Toggle Sneak") && mc.player != null && mc.currentScreen == null) mc.options.sneakKey.setPressed(true);
            boolean zoom = on("Zoom (C)") && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_C);
            if (zoom && oldFov == 0) {
                oldFov = mc.options.getFov().getValue();
                mc.options.getFov().setValue(30);
            } else if (!zoom && oldFov != 0) {
                mc.options.getFov().setValue(oldFov);
                oldFov = 0;
            }
        });
    }

    static boolean on(String name) {
        for (Module m : MODULES) if (m.name.equals(name)) return m.on;
        return false;
    }

    static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) { p.load(r); } catch (IOException e) { return; }
        for (Module m : MODULES) {
            String[] v = p.getProperty(m.name, "").split(",");
            if (v.length != 3) continue;
            try {
                m.on = Boolean.parseBoolean(v[0]);
                m.x = Integer.parseInt(v[1]);
                m.y = Integer.parseInt(v[2]);
            } catch (NumberFormatException ignored) { }
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.on + "," + m.x + "," + m.y);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Eclipse Client"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
