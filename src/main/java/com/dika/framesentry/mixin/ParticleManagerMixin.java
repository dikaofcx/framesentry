package com.dika.framesentry.mixin;

import com.dika.framesentry.FrameSentryClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    private double framesentry$cameraX;
    private double framesentry$cameraY;
    private double framesentry$cameraZ;
    private double framesentry$particleCullDistanceSquared;

    @Inject(method = "renderParticles", at = @At("HEAD"))
    private void framesentry$cacheParticleCullContext(LightmapTextureManager lightmap,
                                                      Camera camera, float tickDelta,
                                                      CallbackInfo callbackInfo) {
        int maximumDistance = FrameSentryClient.particleRenderCullDistance();
        framesentry$particleCullDistanceSquared = (double) maximumDistance * maximumDistance;
        if (maximumDistance > 0) {
            Vec3d cameraPosition = camera.getPos();
            framesentry$cameraX = cameraPosition.x;
            framesentry$cameraY = cameraPosition.y;
            framesentry$cameraZ = cameraPosition.z;
        }
    }

    @Redirect(
            method = "renderParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;buildGeometry(Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/Camera;F)V"
            )
    )
    private void framesentry$skipDistantParticleGeometry(Particle particle, VertexConsumer vertices,
                                                         Camera camera, float tickDelta) {
        double maximumDistanceSquared = framesentry$particleCullDistanceSquared;
        if (maximumDistanceSquared > 0.0) {
            ParticlePositionAccessor position = (ParticlePositionAccessor) particle;
            double dx = position.framesentry$getX() - framesentry$cameraX;
            double dy = position.framesentry$getY() - framesentry$cameraY;
            double dz = position.framesentry$getZ() - framesentry$cameraZ;
            if (dx * dx + dy * dy + dz * dz > maximumDistanceSquared) {
                return;
            }
        }
        particle.buildGeometry(vertices, camera, tickDelta);
    }
}
