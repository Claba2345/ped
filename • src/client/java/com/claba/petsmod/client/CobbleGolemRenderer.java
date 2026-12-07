package com.claba.petsmod.client;

import com.claba.petsmod.PetsMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CobbleGolemRenderer extends MobRenderer<PetsMod.CobbleGolemEntity, CobbleGolemModel<PetsMod.CobbleGolemEntity>> {
    // Путь к твоей текстуре
    private static final ResourceLocation TEXTURE = new ResourceLocation(PetsMod.MOD_ID, "textures/entity/cobble_golem.png");

    public CobbleGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new CobbleGolemModel<>(context.bakeLayer(CobbleGolemModel.LAYER_LOCATION)), 0.5f); // 0.5f - размер тени
    }

    @Override
    public ResourceLocation getTextureLocation(PetsMod.CobbleGolemEntity entity) {
        return TEXTURE;
    }
}
