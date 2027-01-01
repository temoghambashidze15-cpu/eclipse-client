package eclipse;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class Extra {
    static final Map<String, Function<MinecraftClient, String>> ALL = new LinkedHashMap<>();
    private static final long START = System.currentTimeMillis();

    private static void add(String name, Function<MinecraftClient, String> f) { ALL.put(name, f); }

    private static void count(String name, Item item) {
        add(name, mc -> name + ": " + Hud.count(mc, item));
    }

    static {
        add("Chunk", mc -> "Chunk: " + (mc.player.getBlockX() >> 4) + " " + (mc.player.getBlockZ() >> 4));
        add("Region", mc -> "Region: " + (mc.player.getBlockX() >> 9) + " " + (mc.player.getBlockZ() >> 9));
        add("Dimension", mc -> "Dim: " + mc.world.getRegistryKey().getValue().getPath());
        add("Nether Coords", mc -> {
            double k = mc.world.getRegistryKey().getValue().getPath().equals("the_nether") ? 8 : 0.125;
            return "Portal: " + (int) Math.floor(mc.player.getX() * k) + " " + (int) Math.floor(mc.player.getZ() * k);
        });
        add("Yaw", mc -> String.format("Yaw: %.1f", net.minecraft.util.math.MathHelper.wrapDegrees(mc.player.getYaw())));
        add("Pitch", mc -> String.format("Pitch: %.1f", mc.player.getPitch()));
        add("Light", mc -> "Light: " + mc.world.getLightLevel(mc.player.getBlockPos()));
        add("Health", mc -> String.format("HP: %.1f", mc.player.getHealth()));
        add("Absorption", mc -> String.format("Absorb: %.1f", mc.player.getAbsorptionAmount()));
        add("Hunger", mc -> "Food: " + mc.player.getHungerManager().getFoodLevel());
        add("Saturation", mc -> String.format("Sat: %.1f", mc.player.getHungerManager().getSaturationLevel()));
        add("XP Level", mc -> "Level: " + mc.player.experienceLevel);
        add("Armor Points", mc -> "Armor: " + mc.player.getArmor());
        add("Air", mc -> "Air: " + Math.max(0, mc.player.getAir() / 20) + "s");
        add("Low HP Alert", mc -> mc.player.getHealth() <= 8 ? "LOW HEALTH!" : "HP OK");
        add("Date", mc -> LocalDate.now().toString());
        add("Session", mc -> "Played: " + (System.currentTimeMillis() - START) / 60000 + " min");
        add("World Time", mc -> {
            long t = (mc.world.getTimeOfDay() + 6000) % 24000;
            return String.format("World: %02d:%02d", t / 1000, t % 1000 * 60 / 1000);
        });
        add("Weather", mc -> mc.world.isThundering() ? "Thunder" : mc.world.isRaining() ? "Rain" : "Clear");
        add("Players", mc -> "Online: " + mc.getNetworkHandler().getPlayerList().size());
        add("Held Item", mc -> mc.player.getMainHandStack().getName().getString());
        add("Free Slots", mc -> {
            int n = 0;
            for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isEmpty()) n++;
            return "Free slots: " + n;
        });
        add("Target Block", mc -> mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK
                ? mc.world.getBlockState(b.getBlockPos()).getBlock().getName().getString() : "No block");
        add("Target Entity", mc -> mc.targetedEntity == null ? "No target" : mc.targetedEntity.getName().getString());
        count("XP Bottles", Items.EXPERIENCE_BOTTLE);
        count("Obsidian", Items.OBSIDIAN);
        count("Anchors", Items.RESPAWN_ANCHOR);
        count("Glowstone", Items.GLOWSTONE);
        count("Cobwebs", Items.COBWEB);
        count("Wind Charges", Items.WIND_CHARGE);
        count("Diamond", Items.DIAMOND);
        count("Emerald", Items.EMERALD);
        count("Gold Ingot", Items.GOLD_INGOT);
        count("Iron Ingot", Items.IRON_INGOT);
        count("Coal", Items.COAL);
        count("Redstone", Items.REDSTONE);
        count("Lapis Lazuli", Items.LAPIS_LAZULI);
        count("Netherite Ingot", Items.NETHERITE_INGOT);
        count("Netherite Scrap", Items.NETHERITE_SCRAP);
        count("Ancient Debris", Items.ANCIENT_DEBRIS);
        count("Cooked Beef", Items.COOKED_BEEF);
        count("Golden Carrot", Items.GOLDEN_CARROT);
        count("Bread", Items.BREAD);
        count("Tnt", Items.TNT);
        count("Water Bucket", Items.WATER_BUCKET);
        count("Lava Bucket", Items.LAVA_BUCKET);
        count("Snowball", Items.SNOWBALL);
        count("Egg", Items.EGG);
        count("Firework Rocket", Items.FIREWORK_ROCKET);
        count("Elytra", Items.ELYTRA);
        count("Shield", Items.SHIELD);
        count("Chorus Fruit", Items.CHORUS_FRUIT);
        count("String", Items.STRING);
        count("Stick", Items.STICK);
        count("Torch", Items.TORCH);
        count("Ladder", Items.LADDER);
        count("Scaffolding", Items.SCAFFOLDING);
        count("Oak Planks", Items.OAK_PLANKS);
        count("Cobblestone", Items.COBBLESTONE);
        count("End Stone", Items.END_STONE);
    }
}
