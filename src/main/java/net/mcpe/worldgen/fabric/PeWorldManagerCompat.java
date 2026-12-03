package net.mcpe.worldgen.fabric;

import java.util.ArrayList;
import java.util.List;
import me.drex.worldmanager.save.ChunkGenerators;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.mcpe.worldgen.core.PeRelease;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

final class PeWorldManagerCompat {
    static void register() {
        List<ChunkGenerators.Preset> added = new ArrayList<>();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            var presets = server.getRegistryManager().getOrThrow(RegistryKeys.WORLD_PRESET);
            for (boolean finite : new boolean[]{false, true}) {
                for (var release : PeRelease.values()) {
                    if (!release.selectable(finite)) continue;
                    var id = Identifier.of("be_worldgen", release.presetPath(finite));
                    presets.getOptional(RegistryKey.of(RegistryKeys.WORLD_PRESET, id))
                        .flatMap(entry -> entry.value().getOverworld())
                        .ifPresent(dimension -> added.add(new ChunkGenerators.Preset(
                            Text.translatableWithFallback(id.toTranslationKey("generator"),
                                "Pocket Edition Alpha " + release.id() + (finite ? " Finite" : "")),
                            Items.GRASS_BLOCK, dimension.chunkGenerator())));
                }
            }
            ChunkGenerators.PRESETS.addAll(added);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ChunkGenerators.PRESETS.removeAll(added);
            added.clear();
        });
    }
}
