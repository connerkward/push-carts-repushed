package io.github.connerkward.pushcarts.client;

import io.github.connerkward.pushcarts.PushCartRegistry;
import io.github.connerkward.pushcarts.PushCartsMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only mod-bus setup (value = CLIENT keeps it off dedicated servers). */
@EventBusSubscriber(modid = PushCartsMod.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions ev) {
        ev.registerLayerDefinition(PushCartModel.LAYER, PushCartModel::createLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers ev) {
        ev.registerEntityRenderer(PushCartRegistry.PUSH_CART.get(), PushCartRenderer::new);
    }
}
