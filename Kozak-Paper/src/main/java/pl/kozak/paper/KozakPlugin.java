package pl.kozak.paper;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class KozakPlugin extends JavaPlugin implements Listener {
    private NamespacedKey itemKey;
    private static final String TITLE = "§5§lKOZAK // ARMORY";

    @Override public void onEnable() {
        saveDefaultConfig();
        itemKey = new NamespacedKey(this, "kozak_item");
        Bukkit.getPluginManager().registerEvents(this, this);
        registerRecipes();
        getLogger().info("Kozak Armory enabled.");
        if (getConfig().getString("resource-pack-url", "").isBlank()) {
            getLogger().warning("Resource pack URL is empty. Set it in plugins/Kozak/config.yml");
        }
    }

    private void registerRecipes() {
        NamespacedKey pulseRecipe = new NamespacedKey(this, "energy_pulse");
        NamespacedKey cryoRecipe = new NamespacedKey(this, "cryo_orb");
        NamespacedKey pulseAmmoRecipe = new NamespacedKey(this, "pulse_cell");
        NamespacedKey cryoAmmoRecipe = new NamespacedKey(this, "cryo_cell");
        for (NamespacedKey key : List.of(pulseRecipe, cryoRecipe, pulseAmmoRecipe, cryoAmmoRecipe)) {
            Bukkit.removeRecipe(key);
        }

        ShapedRecipe pulse = new ShapedRecipe(pulseRecipe, makeWeapon("pulse"));
        pulse.shape(" A ", "CRC", " R ");
        pulse.setIngredient('A', Material.AMETHYST_SHARD);
        pulse.setIngredient('C', Material.COPPER_INGOT);
        pulse.setIngredient('R', Material.REDSTONE);
        Bukkit.addRecipe(pulse);

        ShapedRecipe cryo = new ShapedRecipe(cryoRecipe, makeWeapon("cryo"));
        cryo.shape(" P ", "IRI", " R ");
        cryo.setIngredient('P', Material.PACKED_ICE);
        cryo.setIngredient('I', Material.PRISMARINE_CRYSTALS);
        cryo.setIngredient('R', Material.REDSTONE);
        Bukkit.addRecipe(cryo);

        ShapedRecipe pulseAmmo = new ShapedRecipe(pulseAmmoRecipe, makeAmmo("pulse", 4));
        pulseAmmo.shape("CRC");
        pulseAmmo.setIngredient('C', Material.COPPER_INGOT);
        pulseAmmo.setIngredient('R', Material.REDSTONE);
        Bukkit.addRecipe(pulseAmmo);

        ShapedRecipe cryoAmmo = new ShapedRecipe(cryoAmmoRecipe, makeAmmo("cryo", 4));
        cryoAmmo.shape("PIP");
        cryoAmmo.setIngredient('P', Material.PACKED_ICE);
        cryoAmmo.setIngredient('I', Material.PRISMARINE_CRYSTALS);
        Bukkit.addRecipe(cryoAmmo);
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        String url = getConfig().getString("resource-pack-url", "").trim();
        if (url.isEmpty()) return;
        boolean required = getConfig().getBoolean("resource-pack-required", true);
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Player player = event.getPlayer();
            if (!player.isOnline()) return;
            player.setResourcePack(url, null, required,
                    Component.text("Kozak — pobierz paczkę zasobów, aby zobaczyć tekstury i interfejs.", NamedTextColor.LIGHT_PURPLE));
        }, 20L);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("give")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command is for players.");
                return true;
            }
            if (!player.hasPermission("kozak.give")) {
                player.sendMessage(Component.text("Nie masz uprawnień do tej komendy.", NamedTextColor.RED));
                return true;
            }
            handleGive(player, args);
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players.");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("crafting")) openCrafting(player);
        else openArmory(player);
        return true;
    }

    private void handleGive(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Użycie: /bronie give <energy_pulse|cryo_orb> [ammo <1-64>]", NamedTextColor.YELLOW));
            return;
        }
        String weapon = args[1].toLowerCase();
        if (!weapon.equals("energy_pulse") && !weapon.equals("cryo_orb")) {
            player.sendMessage(Component.text("Nieznana broń. Dostępne: energy_pulse, cryo_orb.", NamedTextColor.RED));
            return;
        }
        giveIfSpace(player, makeWeapon(weapon.equals("energy_pulse") ? "pulse" : "cryo"));
        if (args.length >= 3) {
            if (!args[2].equalsIgnoreCase("ammo")) {
                player.sendMessage(Component.text("Użycie dodatku: ammo <1-64>", NamedTextColor.YELLOW));
                return;
            }
            int amount = 64;
            if (args.length >= 4) {
                try { amount = Integer.parseInt(args[3]); }
                catch (NumberFormatException ex) {
                    player.sendMessage(Component.text("Ilość musi być liczbą od 1 do 64.", NamedTextColor.RED));
                    return;
                }
            }
            if (amount < 1 || amount > 64) {
                player.sendMessage(Component.text("Ilość amunicji musi wynosić 1-64.", NamedTextColor.RED));
                return;
            }
            giveIfSpace(player, makeAmmo(weapon.equals("energy_pulse") ? "pulse" : "cryo", amount));
        }
    }

    private ItemStack icon(Material material, String name, String id, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(name, NamedTextColor.LIGHT_PURPLE));
        meta.lore(lore.stream().map(line -> Component.text(line, NamedTextColor.GRAY)).toList());
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, id);
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
        stack.setItemMeta(meta);
        return stack;
    }

    private void openArmory(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, Component.text(TITLE));
        gui.setItem(10, icon(Material.AMETHYST_SHARD, "§dENERGY PULSE", "pulse",
                List.of("§7Fikcyjny emiter energii", "§8Kliknij, aby otrzymać")));
        gui.setItem(13, icon(Material.PRISMARINE_CRYSTALS, "§bCRYO ORB", "cryo",
                List.of("§7Fantastyczny pocisk lodowy", "§8Kliknij, aby otrzymać")));
        gui.setItem(16, icon(Material.CRAFTING_TABLE, "§dCRAFTING DATABASE", "crafting",
                List.of("§7Podgląd receptur", "§8Kliknij, aby otworzyć")));
        player.openInventory(gui);
    }

    private void openCrafting(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, Component.text("§5§lKOZAK // BLUEPRINTS"));
        gui.setItem(10, icon(Material.AMETHYST_SHARD, "§dENERGY PULSE", "recipe_pulse",
                List.of("§7Receptura:", "§f1x Amethyst Shard", "§f2x Copper Ingot", "§f2x Redstone")));
        gui.setItem(12, icon(Material.PRISMARINE_CRYSTALS, "§bCRYO ORB", "recipe_cryo",
                List.of("§7Receptura:", "§f2x Prismarine Crystals", "§f1x Packed Ice", "§f1x Redstone")));
        gui.setItem(14, icon(Material.COPPER_INGOT, "§dPULSE CELL x4", "recipe_pulse_ammo",
                List.of("§7Receptura: Copper + Redstone")));
        gui.setItem(16, icon(Material.PACKED_ICE, "§bCRYO CELL x4", "recipe_cryo_ammo",
                List.of("§7Receptura: Packed Ice + Prismarine")));
        player.openInventory(gui);
    }

    @EventHandler public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (!title.contains("KOZAK //")) return;
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        String id = clicked.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
        if (id == null) return;
        switch (id) {
            case "crafting" -> openCrafting(player);
            case "pulse" -> giveIfSpace(player, makeWeapon("pulse"));
            case "cryo" -> giveIfSpace(player, makeWeapon("cryo"));
            case "recipe_pulse", "recipe_cryo", "recipe_pulse_ammo", "recipe_cryo_ammo" ->
                    player.sendMessage(Component.text("Użyj zwykłego stołu rzemieślniczego — receptura jest aktywna.", NamedTextColor.GRAY));
        }
    }

    private ItemStack makeWeapon(String type) {
        boolean pulse = type.equals("pulse");
        ItemStack stack = new ItemStack(pulse ? Material.AMETHYST_SHARD : Material.PRISMARINE_CRYSTALS);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(pulse ? "ENERGY PULSE" : "CRYO ORB", pulse ? NamedTextColor.LIGHT_PURPLE : NamedTextColor.AQUA));
        meta.lore(List.of(Component.text("Fikcyjny przedmiot Kozak", NamedTextColor.GRAY),
                Component.text("Amunicja: " + (pulse ? "Pulse Cell" : "Cryo Cell"), NamedTextColor.DARK_GRAY)));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, type);
        stack.setItemMeta(meta);
        return stack;
    }

    private ItemStack makeAmmo(String type, int amount) {
        boolean pulse = type.equals("pulse");
        ItemStack stack = new ItemStack(pulse ? Material.REDSTONE : Material.PRISMARINE_SHARD, amount);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(pulse ? "PULSE CELL" : "CRYO CELL", pulse ? NamedTextColor.LIGHT_PURPLE : NamedTextColor.AQUA));
        meta.lore(List.of(Component.text("Amunicja do " + (pulse ? "ENERGY PULSE" : "CRYO ORB"), NamedTextColor.GRAY)));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, pulse ? "pulse_cell" : "cryo_cell");
        stack.setItemMeta(meta);
        return stack;
    }

    private void giveIfSpace(Player player, ItemStack stack) {
        var leftovers = player.getInventory().addItem(stack);
        leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        player.sendMessage(Component.text("Dodano przedmiot Kozak.", NamedTextColor.GREEN));
    }
}
