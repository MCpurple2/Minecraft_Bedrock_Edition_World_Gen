package net.mcpe.worldgen.fabric;

import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.gen.noise.NoiseConfig;
import terrablender.api.RegionType;
import terrablender.worldgen.IExtendedParameterList;

/** A private region tree per PE world. Initializing a registry's shared tree would bind it to the wrong seed. */
final class PeTerraBlenderClimate {
    private final IExtendedParameterList<RegistryEntry<Biome>> regions;
    private final MultiNoiseUtil.MultiNoiseSampler sampler;
    private final it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<RegistryEntry<Biome>> columns =
        new it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<>();

    @SuppressWarnings("unchecked")
    PeTerraBlenderClimate(PeModernInputs inputs, DynamicRegistryManager registries, long seed) {
        var vanilla = inputs.biomeParameters().value().getEntries();
        var entries = new MultiNoiseUtil.Entries<>(vanilla.getEntries());
        regions = (IExtendedParameterList<RegistryEntry<Biome>>)(Object)entries;
        regions.initializeForTerraBlender(registries, RegionType.OVERWORLD, seed);
        sampler = NoiseConfig.create(inputs.overworld().value(), inputs.noises(), seed).getMultiNoiseSampler();
    }

    RegistryEntry<Biome> surface(int x, int z) {
        // Sample the surface layer in quart coordinates for both the world and its preview.
        long key = ((long)x << 32) | Integer.toUnsignedLong(z);
        var biome = columns.getAndMoveToFirst(key);
        if (biome == null) {
            biome = regions.findValuePositional(sampler.sample(x, 16, z), x, 16, z);
            if (columns.size() >= 2048) columns.removeLast();
            columns.putAndMoveToFirst(key, biome);
        }
        return biome;
    }
}
