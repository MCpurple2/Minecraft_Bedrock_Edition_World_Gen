package net.mcpe.worldgen.fabric;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.noise.PerlinNoiseSampler;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.biome.Biome;

/** Select land variants within PE climate families. Coordinates are biome cells (four blocks). */
final class PeModdedBiomes {
    private enum Family {
        FOREST("minecraft:is_forest"), TAIGA("minecraft:is_taiga"), JUNGLE("minecraft:is_jungle"),
        SAVANNA("minecraft:is_savanna"), BADLANDS("minecraft:is_badlands"), PLAINS("c:is_plains"),
        DESERT("c:is_desert"), SWAMP("c:is_swamp");

        final TagKey<Biome> tag;
        Family(String id) { tag = TagKey.of(RegistryKeys.BIOME, Identifier.of(id)); }

        static Family of(int id) {
            return switch (id >= 128 ? id - 128 : id) {
                case 1 -> PLAINS;
                case 2, 17 -> DESERT;
                case 4, 18, 27, 28, 29 -> FOREST;
                case 5, 19, 32, 33 -> TAIGA;
                case 6 -> SWAMP;
                case 21, 22, 23 -> JUNGLE;
                case 35, 36 -> SAVANNA;
                case 37, 38, 39 -> BADLANDS;
                default -> null;
            };
        }
    }

    private final RegistryEntryLookup<Biome> biomes;
    private final PeBiomeCompatibility options;
    private final EnumMap<Family,List<RegistryEntry<Biome>>> pools = new EnumMap<>(Family.class);
    private record LocalClimate(Family family, float temperature) {}
    private final java.util.Map<LocalClimate,List<RegistryEntry<Biome>>> temperaturePools = new java.util.HashMap<>();
    private PerlinNoiseSampler coverage, variety;
    private PeTerraBlenderClimate terraBlender;

    void bindClimate(PeModernInputs inputs, net.minecraft.registry.DynamicRegistryManager registries, long seed) {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("terrablender"))
            terraBlender = new PeTerraBlenderClimate(inputs, registries, seed);
    }

    PeModdedBiomes(RegistryEntryLookup<Biome> biomes, PeBiomeCompatibility options) {
        this.biomes = biomes;
        this.options = options;
    }

    void seed(long seed) {
        var random = Random.create(seed ^ 0x42455747L);
        coverage = new PerlinNoiseSampler(random);
        variety = new PerlinNoiseSampler(random);
    }

    private synchronized List<RegistryEntry<Biome>> pool(Family family) {
        return pools.computeIfAbsent(family, f -> biomes.getOptional(f.tag).stream()
            .flatMap(tag -> tag.stream())
            .filter(entry -> options.accepts(entry.getKey().orElseThrow().getValue().getNamespace()))
            .filter(entry -> entry.isIn(net.minecraft.registry.tag.BiomeTags.IS_OVERWORLD))
            .sorted(Comparator.comparing(entry -> entry.getKey().orElseThrow().getValue()))
            .toList());
    }

    Stream<RegistryEntry<Biome>> entries() {
        return Stream.of(Family.values()).flatMap(f -> pool(f).stream()).distinct();
    }

    RegistryEntry<Biome> select(int id, int x, int z, RegistryEntry<Biome> original) {
        var family = Family.of(id);
        if (family == null) return original;
        var choices = pool(family);
        if (terraBlender != null) {
            if (choices.isEmpty()) return original;
            var candidate = terraBlender.surface(x, z);
            return choices.contains(candidate) ? candidate : original;
        }
        if (choices.isEmpty() || coverage.sample(x / 48.0, 0, z / 48.0) < 0.18) return original;
        double value = variety.sample(x / 32.0, 0, z / 32.0);
        // Biome base temperatures are independent of height and stable across preview and generation.
        float temperature = original.value().getTemperature();
        var compatible = temperaturePools.computeIfAbsent(new LocalClimate(family, temperature),
            key -> choices.stream().filter(b -> matchesTemperature(b, key.temperature())).toList());
        if (compatible.isEmpty()) return original;
        int index = Math.clamp((int)((value + 1) * 0.5 * compatible.size()), 0, compatible.size() - 1);
        return compatible.get(index);
    }

    private static boolean matchesTemperature(RegistryEntry<Biome> candidate, float temperature) {
        return Math.abs(candidate.value().getTemperature() - temperature) <= 0.25f;
    }
}
