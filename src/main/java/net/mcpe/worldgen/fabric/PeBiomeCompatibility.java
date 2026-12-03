package net.mcpe.worldgen.fabric;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PeBiomeCompatibility(boolean bop, boolean byg) {
    public static final PeBiomeCompatibility OFF = new PeBiomeCompatibility(false, false);
    public static final Codec<PeBiomeCompatibility> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.BOOL.optionalFieldOf("biomesoplenty", false).forGetter(PeBiomeCompatibility::bop),
        Codec.BOOL.optionalFieldOf("byg", false).forGetter(PeBiomeCompatibility::byg)
    ).apply(i, PeBiomeCompatibility::new));

    public boolean accepts(String namespace) {
        return switch (namespace) {
            case "biomesoplenty" -> bop;
            case "byg", "biomeswevegone" -> byg;
            default -> false;
        };
    }

    public JsonObject json() {
        var obj = new JsonObject();
        obj.addProperty("biomesoplenty", bop);
        obj.addProperty("byg", byg);
        return obj;
    }

    public static PeBiomeCompatibility parse(JsonObject obj) {
        for (var key : obj.keySet()) {
            var value = obj.get(key);
            if (!(key.equals("biomesoplenty") || key.equals("byg")) ||
                    !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
                throw new IllegalArgumentException("Invalid compatibility option: " + key);
        }
        return CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, obj).getOrThrow();
    }
}
