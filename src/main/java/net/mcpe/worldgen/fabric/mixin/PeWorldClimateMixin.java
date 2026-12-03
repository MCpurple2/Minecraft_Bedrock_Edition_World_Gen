package net.mcpe.worldgen.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.mcpe.worldgen.fabric.PeBiomeSource;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkManager.class)
abstract class PeWorldClimateMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void bewg$bindWorldClimate(CallbackInfo ci, @Local(argsOnly = true) ServerWorld world,
            @Local(argsOnly = true) ChunkGenerator generator) {
        if (generator.getBiomeSource() instanceof PeBiomeSource pe)
            pe.bindClimateRegistries(world.getRegistryManager());
    }
}
