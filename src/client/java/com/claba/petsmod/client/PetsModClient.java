package com.claba.petsmod.client;

import com.claba.petsmod.PetsMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class PetsModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(
                CobbleGolemModel.LAYER_LOCATION,
                CobbleGolemModel::createBodyLayer
        );

        EntityRendererRegistry.register(PetsMod.COBBLE_GOLEM, CobbleGolemRenderer::new);
    }
}
