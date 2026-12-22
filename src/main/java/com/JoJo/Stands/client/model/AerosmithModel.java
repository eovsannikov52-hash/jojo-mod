package com.jojo.stands.client.model;

import com.jojo.stands.entity.AerosmithEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AerosmithModel extends EntityModel<AerosmithEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("jojostands", "aerosmith"), "main");

    private final ModelPart root;
    private final ModelPart propeller;
    private float currentAlpha = 0.85f;

    public AerosmithModel(ModelPart root) {
        this.root = root;
        this.propeller = root.getChild("propeller");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Фюзеляж самолёта + кабина пилота Смита
        partdefinition.addOrReplaceChild("fuselage", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 14.0F)
                .texOffs(0, 18).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 20.0F, 0.0F));

        // Крылья с пулемётами
        partdefinition.addOrReplaceChild("wings", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-10.0F, -0.5F, -3.0F, 20.0F, 1.0F, 5.0F)
                .texOffs(22, 0).addBox(-6.0F, 0.5F, -4.5F, 1.5F, 1.5F, 4.0F)
                .texOffs(22, 0).addBox(4.5F, 0.5F, -4.5F, 1.5F, 1.5F, 4.0F), PartPose.offset(0.0F, 19.5F, 0.0F));

        // Хвостовое оперение
        partdefinition.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4.0F, -0.5F, 5.0F, 8.0F, 1.0F, 3.0F)
                .texOffs(22, 6).addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 19.5F, 0.0F));

        // Вращающийся пропеллер на носу
        partdefinition.addOrReplaceChild("propeller", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(32, 2).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 9.0F, 1.0F), PartPose.offset(0.0F, 20.0F, -7.5F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void setAlpha(float alpha) {
        this.currentAlpha = alpha;
    }

    @Override
    public void setupAnim(AerosmithEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Быстрое вращение пропеллера и лёгкий крен при полёте
        this.propeller.zRot = ageInTicks * 1.4f;
        this.root.zRot = Mth.sin(ageInTicks * 0.15f) * 0.1f;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        int alphaInt = (int) (this.currentAlpha * 255.0f) << 24;
        int tintedColor = (color & 0x00FFFFFF) | alphaInt;
        this.root.render(poseStack, buffer, packedLight, packedOverlay, tintedColor);
    }
}
