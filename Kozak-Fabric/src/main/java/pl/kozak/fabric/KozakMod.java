package pl.kozak.fabric;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class KozakMod implements ModInitializer {
    public static final String MOD_ID = "kozak";

    public static final Item ENERGY_PULSE = register("energy_pulse", new Item.Settings().maxCount(1));
    public static final Item CRYO_ORB = register("cryo_orb", new Item.Settings().maxCount(1));
    public static final Item PULSE_CELL = register("pulse_cell", new Item.Settings());
    public static final Item CRYO_CELL = register("cryo_cell", new Item.Settings());

    private static Item register(String name, Item.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, key, new Item(settings.registryKey(key)));
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(literal("bronie")
                        .then(literal("give")
                                .then(argument("weapon", StringArgumentType.word())
                                        .suggests((context, builder) -> net.minecraft.command.CommandSource.suggestMatching(
                                                new String[]{"energy_pulse", "cryo_orb"}, builder))
                                        .executes(context -> give(context.getSource(),
                                                StringArgumentType.getString(context, "weapon"), 0))
                                        .then(literal("ammo")
                                                .then(argument("amount", IntegerArgumentType.integer(1, 64))
                                                        .executes(context -> give(context.getSource(),
                                                                StringArgumentType.getString(context, "weapon"),
                                                                IntegerArgumentType.getInteger(context, "amount")))))))));
    }

    private int give(ServerCommandSource source, String weapon, int ammoAmount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        boolean pulse = weapon.equals("energy_pulse");
        if (!pulse && !weapon.equals("cryo_orb")) {
            source.sendError(Text.literal("Nieznany przedmiot. Użyj: energy_pulse lub cryo_orb."));
            return 0;
        }
        var player = source.getPlayerOrThrow();
        player.giveItemStack(new ItemStack(pulse ? ENERGY_PULSE : CRYO_ORB));
        if (ammoAmount > 0) {
            player.giveItemStack(new ItemStack(pulse ? PULSE_CELL : CRYO_CELL, ammoAmount));
        }
        source.sendFeedback(() -> Text.literal("§dKozak: dodano " + weapon
                + (ammoAmount > 0 ? " oraz " + ammoAmount + " amunicji." : ".")), false);
        return 1;
    }
}
