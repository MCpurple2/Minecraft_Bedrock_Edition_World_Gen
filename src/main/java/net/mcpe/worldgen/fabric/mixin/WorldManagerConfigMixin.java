package net.mcpe.worldgen.fabric.mixin;

import net.mcpe.worldgen.fabric.PeChunkGenerator;
import net.mcpe.worldgen.fabric.PeNetherChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** WorldManager keeps generator instances in its preset menu, including the live overworld generator. */
@Pseudo
@Mixin(targets = "me.drex.worldmanager.save.WorldConfig", remap = false)
abstract class WorldManagerConfigMixin {
    @Shadow @Final @Mutable public ChunkGenerator generator;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void bewg$copyGeneratorForWorld(CallbackInfo ci) {
        if (generator instanceof PeChunkGenerator pe) generator = pe.copyForWorld();
        else if (generator instanceof PeNetherChunkGenerator nether) generator = nether.copyForWorld();
    }
}
