package com.dika.framesentry;

import com.dika.framesentry.nativebridge.NativeBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FrameSentryClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("framesentry");
    private static final int MIN_RENDER_DISTANCE = 4;
    private static final int LOW_FPS = 45;
    private static final int RECOVERY_FPS = 58;
    private static final int SAMPLE_TICKS = 40;

    private static boolean enabled = true;
    private static int originalRenderDistance = -1;
    private static int lastAppliedRenderDistance = -1;
    private static int ticksSinceSample;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(FrameSentryClient::onClientTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(FrameSentryClient::restoreOriginalRenderDistance);
        LOGGER.info("FrameSentry is active automatically. Rust JNI available: {}", NativeBridge.isNativeAvailable());
    }

    private static void onClientTick(MinecraftClient client) {
        if (!enabled) {
            return;
        }
        if (originalRenderDistance < 0) {
            originalRenderDistance = client.options.getViewDistance().getValue();
            lastAppliedRenderDistance = originalRenderDistance;
            LOGGER.info("FrameSentry active; initial render distance: {} chunks.", originalRenderDistance);
        }
        if (client.world == null || ++ticksSinceSample < SAMPLE_TICKS) {
            return;
        }
        ticksSinceSample = 0;

        int current = client.options.getViewDistance().getValue();
        if (current != lastAppliedRenderDistance) {
            // Respect an in-game manual change as the new ceiling and restore point.
            originalRenderDistance = current;
            lastAppliedRenderDistance = current;
        }

        int next = NativeBridge.nextDistance(
                current,
                MIN_RENDER_DISTANCE,
                originalRenderDistance,
                client.getCurrentFps(),
                LOW_FPS,
                RECOVERY_FPS
        );
        if (next != current) {
            client.options.getViewDistance().setValue(next);
            lastAppliedRenderDistance = next;
        }
    }

    private static void restoreOriginalRenderDistance(MinecraftClient client) {
        if (originalRenderDistance >= 0 && lastAppliedRenderDistance >= 0
                && client.options.getViewDistance().getValue() == lastAppliedRenderDistance) {
            client.options.getViewDistance().setValue(originalRenderDistance);
        }
    }
}
