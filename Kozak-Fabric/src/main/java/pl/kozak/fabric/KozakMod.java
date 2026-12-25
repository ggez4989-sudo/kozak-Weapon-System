package pl.kozak.fabric;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class KozakMod implements ModInitializer {
    public static final String MOD_ID = "kozak";

    public static final Item ENERGY_PULSE = register("energy_pulse", new Item.Settings().maxCount(1));
    public static final Item CRYO_ORB = register("cryo_orb", new Item.Settings().maxCount(16));
    public static final Item PULSE_CELL = register("pulse_cell", new Item.Settings());
    public static final Item CRYO_CELL = register("cryo_cell", new Item.Settings());

    private static Item register(String name, Item.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, key, new Item(settings.registryKey(key)));
    }

    @Override
    public void onInitialize() {
    }
}
