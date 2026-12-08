package com.claba.petsmod.client;

import com.claba.petsmod.PetsMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class CobbleGolemModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(PetsMod.MOD_ID, "cobblegolemmodel"), "main");
    
    private final ModelPart bb_main;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart rightArm;
    private final ModelPart rightItem;
    private final ModelPart leftArm;
    private final ModelPart leftItem;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public CobbleGolemModel(ModelPart root) {
        this.bb_main = root.getChild("bb_main");
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("body");
        this.head = this.body.getChild("head");
        this.hat = this.head.getChild("hat");
        this.rightArm = this.body.getChild("rightArm");
        this.rightItem = this.rightArm.getChild("rightItem");
        this.leftArm = this.body.getChild("leftArm");
        this.leftItem = this.leftArm.getChild("leftItem");
        this.rightLeg = this.body.getChild("rightLeg");
        this.leftLeg = this.body.getChild("leftLeg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bb_main = partdefinition.addOrReplaceChild("bb_main", CubeListBuilder.create()
                .texOffs(46, 27).addBox(-4.5618F, -16.9417F, -5.3099F, 1.5741F, 7.9804F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 47).addBox(2.9211F, -16.9189F, -5.3099F, 1.5741F, 8.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(46, 23).addBox(-3.05F, -11.0038F, -5.3194F, 5.9544F, 2.0F, 1.9392F, new CubeDeformation(0.0F))
                .texOffs(16, 31).addBox(-1.0849F, -14.4774F, -5.2865F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), 
                PartPose.offset(0.0F, 12.0F, 0.0F));
        
        PartDefinition body = waist.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(30, 15).addBox(-4.5F, 15.0F, -2.5F, 9.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(0.0F, -12.0F, 0.0F));
        
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5358F, 7.0F, -3.9858F, 9.0F, 8.0F, 7.3916F, new CubeDeformation(0.0F))
                .texOffs(32, 10).addBox(-2.9947F, 7.0822F, -5.2865F, 5.9469F, 2.5093F, 1.9151F, new CubeDeformation(0.0F)), 
                PartPose.offset(0.0F, 0.0F, 0.0F));
        
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create(), 
                PartPose.offset(0.0F, 0.0F, 0.0F));
        
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(30, 23).addBox(9.2639F, 9.6286F, -2.6366F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(24, 31).addBox(6.3349F, 8.9729F, -4.0449F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        
        PartDefinition rightArm_r1 = rightArm.addOrReplaceChild("rightArm_r1", CubeListBuilder.create()
                .texOffs(24, 33).addBox(-0.6366F, -1.3395F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), 
                PartPose.offsetAndRotation(3.0133F, 10.2706F, -3.0557F, -0.0175F, -0.0175F, 0.0175F));
        
        PartDefinition rightItem = rightArm.addOrReplaceChild("rightItem", CubeListBuilder.create(), 
                PartPose.offset(-1.0F, 7.0F, 1.0F));
        
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(0, 31).addBox(16.25F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(5.0F, 2.0F, 0.0F));
        
        PartDefinition leftItem = leftArm.addOrReplaceChild("leftItem", CubeListBuilder.create(), 
                PartPose.offset(1.0F, 7.0F, 1.0F));
        
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, 6.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(33, 39).addBox(-1.0F, 6.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), 
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Анимация добавляется сюда
    }

       @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.75D, 0.0D);
        bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        waist.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
