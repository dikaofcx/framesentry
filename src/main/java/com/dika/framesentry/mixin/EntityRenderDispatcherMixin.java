package com.dika.framesentry.mixin;

import com.dika.framesentry.EntityShadowDistancePolicy;
import com.dika.framesentry.FrameSentryClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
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
