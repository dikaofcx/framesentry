package com.dika.framesentry.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface ParticlePositionAccessor {
    @Accessor("x")
    double framesentry$getX();

    @Accessor("y")
    double framesentry$getY();

    @Accessor("z")
    double framesentry$getZ();
}
