package pl.kozak.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class KozakClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("bronie").executes(context -> {
                context.getSource().sendFeedback(Text.literal("§5§lKOZAK // ARMORY §7— użyj katalogu przedmiotów w creative."));
                return 1;
            }).then(literal("crafting").executes(context -> {
                context.getSource().sendFeedback(Text.literal("§5§lKOZAK // BLUEPRINTS"));
                context.getSource().sendFeedback(Text.literal("§dENERGY PULSE §7: 2x Amethyst Shard + Copper Ingot + Redstone"));
                context.getSource().sendFeedback(Text.literal("§bCRYO ORB §7: 2x Prismarine Crystals + Packed Ice + Redstone"));
                return 1;
            })));
        });
    }
}
