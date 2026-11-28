package com.dika.framesentry.mixin;

import com.dika.framesentry.EntityRenderDistancePolicy;
import com.dika.framesentry.EntityShadowDistancePolicy;
import com.dika.framesentry.FrameSentryClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Shadow public Camera camera;
    @Shadow public Entity targetedEntity;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void framesentry$cullDistantMobRender(Entity entity, double x, double y, double z,
                                                  float yaw, float tickDelta, MatrixStack matrices,
                                                  VertexConsumerProvider vertexConsumers, int light,
                                                  CallbackInfo callbackInfo) {
        int maximumDistance = FrameSentryClient.entityRenderCullDistance();
        if (maximumDistance > 0 && camera != null && entity instanceof MobEntity
                && !entity.hasPassengers()
                && entity != targetedEntity && !entity.hasCustomName() && !entity.isGlowing()
                && EntityRenderDistancePolicy.shouldCull(
                        entity.squaredDistanceTo(camera.getPos()), maximumDistance)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void framesentry$cullDistantEntityShadow(MatrixStack matrices,
                                                            VertexConsumerProvider vertexConsumers,
                                                            Entity entity, float tickDelta, float x,
                                                            WorldView world, float opacity,
                                                            CallbackInfo callbackInfo) {
        int maximumDistance = FrameSentryClient.entityShadowCullDistance();
        if (maximumDistance <= 0) {
            return;
        }
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera != null && EntityShadowDistancePolicy.shouldCull(
                entity.getPos().squaredDistanceTo(camera.getPos()), maximumDistance)) {
            callbackInfo.cancel();
        }
    }
}
