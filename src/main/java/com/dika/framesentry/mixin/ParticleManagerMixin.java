package com.dika.framesentry.mixin;

import com.dika.framesentry.FrameSentryClient;
import com.dika.framesentry.ParticleRenderDistancePolicy;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Redirect(
            method = "renderParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;buildGeometry(Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/Camera;F)V"
            )
    )
    private void framesentry$skipDistantParticleGeometry(Particle particle, VertexConsumer vertices,
                                                         Camera camera, float tickDelta) {
        int maximumDistance = FrameSentryClient.particleRenderCullDistance();
        if (maximumDistance > 0) {
            ParticlePositionAccessor position = (ParticlePositionAccessor) particle;
            Vec3d cameraPosition = camera.getPos();
            double dx = position.framesentry$getX() - cameraPosition.x;
            double dy = position.framesentry$getY() - cameraPosition.y;
            double dz = position.framesentry$getZ() - cameraPosition.z;
            if (ParticleRenderDistancePolicy.shouldCull(
                    dx * dx + dy * dy + dz * dz, maximumDistance)) {
                return;
            }
        }
        particle.buildGeometry(vertices, camera, tickDelta);
    }
}
