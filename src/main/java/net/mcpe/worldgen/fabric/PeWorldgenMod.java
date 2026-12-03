package net.mcpe.worldgen.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class PeWorldgenMod implements ModInitializer {
    private static final Identifier ROSE_ID = Identifier.of("be_worldgen", "cyan_rose");
    private static final RegistryKey<Block> ROSE_KEY = RegistryKey.of(RegistryKeys.BLOCK, ROSE_ID);
    public static final FlowerBlock CYAN_ROSE = new FlowerBlock(((FlowerBlock) Blocks.POPPY).getStewEffects(),
            AbstractBlock.Settings.copy(Blocks.POPPY).registryKey(ROSE_KEY));

    @Override
    public void onInitialize() {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("worldmanager")) {
            PeWorldManagerCompat.register();
        }
        Registry.register(Registries.BLOCK, ROSE_KEY, CYAN_ROSE);
        var itemKey = RegistryKey.of(RegistryKeys.ITEM, ROSE_ID);
        Registry.register(Registries.ITEM, itemKey, new BlockItem(CYAN_ROSE,
                new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
        Registries.BLOCK.addAlias(Identifier.of("pe_worldgen", "cyan_rose"), ROSE_ID);
        Registries.ITEM.addAlias(Identifier.of("pe_worldgen", "cyan_rose"), ROSE_ID);
        PayloadTypeRegistry.playS2C().register(PeFiniteBounds.ID, PeFiniteBounds.CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.getWorlds().forEach(PeWorldgenMod::installBorder));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.LOAD.register((server, world) -> {
            // Runtime dimensions can open after SERVER_STARTED.
            if (world.getChunkManager().getChunkGenerator() instanceof PeChunkGenerator
                    && !world.getRegistryKey().equals(net.minecraft.world.World.OVERWORLD)) installBorder(world);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendBounds(handler.player));
        net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
            (player, origin, destination) -> sendBounds(player));
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("be_worldgen", "pe_0111"), PeChunkGenerator.CODEC);
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("be_worldgen", "pe_012_nether"), PeNetherChunkGenerator.CODEC);
        Registry.register(Registries.BIOME_SOURCE, Identifier.of("be_worldgen", "pe_0111"), PeBiomeSource.CODEC);
        Registries.CHUNK_GENERATOR.addAlias(Identifier.of("pe_worldgen", "pe_0111"),
            Identifier.of("be_worldgen", "pe_0111"));
        Registries.CHUNK_GENERATOR.addAlias(Identifier.of("pe_worldgen", "pe_012_nether"),
            Identifier.of("be_worldgen", "pe_012_nether"));
        Registries.BIOME_SOURCE.addAlias(Identifier.of("pe_worldgen", "pe_0111"),
            Identifier.of("be_worldgen", "pe_0111"));
    }

    private static void installBorder(net.minecraft.server.world.ServerWorld world) {
        PeOldWorldBorder.install(world);
        if (world.getBiomeAccess() instanceof PeBorderBiomeAccess access)
            access.setBounds(PeFiniteBounds.from(world));
    }

    private static void sendBounds(net.minecraft.server.network.ServerPlayerEntity player) {
        if (ServerPlayNetworking.canSend(player, PeFiniteBounds.ID))
            ServerPlayNetworking.send(player, PeFiniteBounds.from(player.getEntityWorld()));
    }
}
