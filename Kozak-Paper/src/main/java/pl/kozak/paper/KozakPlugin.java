package pl.kozak.paper;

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
        getLogger().info("Kozak Armory enabled.");
        if (getConfig().getString("resource-pack-url", "").isBlank()) {
            getLogger().warning("Resource pack URL is empty. Set it in plugins/Kozak/config.yml");
        }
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
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players.");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("crafting")) openCrafting(player);
        else openArmory(player);
        return true;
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
        gui.setItem(11, icon(Material.AMETHYST_SHARD, "§dENERGY PULSE", "recipe_pulse",
                List.of("§7Receptura:", "§f2x Amethyst Shard", "§f1x Copper Ingot", "§f1x Redstone")));
        gui.setItem(15, icon(Material.PRISMARINE_CRYSTALS, "§bCRYO ORB", "recipe_cryo",
                List.of("§7Receptura:", "§f2x Prismarine Crystals", "§f1x Packed Ice", "§f1x Redstone")));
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
            case "recipe_pulse", "recipe_cryo" -> player.sendMessage(Component.text("Receptura jest pokazana w opisie przedmiotu.", NamedTextColor.GRAY));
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

    private void giveIfSpace(Player player, ItemStack stack) {
        if (player.getInventory().firstEmpty() == -1) player.sendMessage(Component.text("Ekwipunek jest pełny.", NamedTextColor.RED));
        else {
            player.getInventory().addItem(stack);
            player.sendMessage(Component.text("Dodano przedmiot Kozak.", NamedTextColor.GREEN));
        }
    }
}
