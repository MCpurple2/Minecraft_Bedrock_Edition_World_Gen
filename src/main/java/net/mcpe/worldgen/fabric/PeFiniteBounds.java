package net.mcpe.worldgen.fabric;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.mcpe.worldgen.core.PeWorldBorderLocation;

public record PeFiniteBounds(Identifier dimension, int centerX, int centerZ, int width) implements CustomPayload {
    public static final Id<PeFiniteBounds> ID = new Id<>(Identifier.of("be_worldgen", "finite_bounds_v3"));
    public static final PacketCodec<RegistryByteBuf, PeFiniteBounds> CODEC = PacketCodec.tuple(
        Identifier.PACKET_CODEC, PeFiniteBounds::dimension, PacketCodecs.INTEGER, PeFiniteBounds::centerX, PacketCodecs.INTEGER, PeFiniteBounds::centerZ,
        PacketCodecs.INTEGER, PeFiniteBounds::width, PeFiniteBounds::new);

    static PeFiniteBounds from(ServerWorld world) {
        var border = PeOldWorldBorder.bounds(world);
        var id = world.getRegistryKey().getValue();
        return border == null ? new PeFiniteBounds(id, 0, 0, 0)
            : new PeFiniteBounds(id, border.centerX(), border.centerZ(), border.width());
    }

    public PeWorldBorderLocation location() { return width == 0 ? null : new PeWorldBorderLocation(centerX, centerZ, width); }

    @Override public Id<PeFiniteBounds> getId() { return ID; }
}
