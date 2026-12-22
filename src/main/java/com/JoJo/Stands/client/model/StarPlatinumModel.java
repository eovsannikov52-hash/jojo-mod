package com.jojo.stands.client.model;

import com.jojo.stands.entity.StarPlatinumEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class StarPlatinumModel extends EntityModel<StarPlatinumEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("jojostands", "star_platinum"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart scarf;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private float currentAlpha = 0.85f;

    public StarPlatinumModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.scarf = this.body.getChild("scarf");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Голова + густая шевелюра Star Platinum
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(32, 0).addBox(-4.5F, -10.5F, -4.5F, 9.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        // Мускулистый торс + шарф
        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 12.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("scarf", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 3.0F, 6.0F)
                .texOffs(0, 41).addBox(-2.0F, 1.0F, 2.5F, 4.0F, 8.0F, 1.5F), PartPose.offset(0.0F, 0.0F, 0.0F));

        // Руки с массивными наплечниками
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.5F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(40, 32).addBox(-4.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(-5.5F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 16).mirror().addBox(-0.5F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(40, 32).mirror().addBox(-0.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(5.5F, 2.0F, 0.0F));

        // Ноги с набедренными щитками
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.2F, 12.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.2F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void setAlpha(float alpha) {
        this.currentAlpha = alpha;
    }

    @Override
    public void setupAnim(StarPlatinumEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        Player owner = entity.getOwner();
        float ownerSpeed = owner != null ? (float) owner.getDeltaMovement().horizontalDistance() : 0.0f;

        // Плавный наклон корпуса при полёте за бегущим игроком и колыхание шарфа
        this.body.xRot = Mth.clamp(ownerSpeed * 1.4f, 0.05f, 0.35f);
        this.scarf.xRot = 0.15f + Mth.sin(ageInTicks * 0.25f) * 0.12f + ownerSpeed * 1.2f;

        // Синхронизация ног с движением игрока + парящая стойка
        float walkCycle = Mth.sin(ageInTicks * 0.15f) * 0.15f;
        this.rightLeg.xRot = 0.25f + walkCycle + ownerSpeed * 1.5f;
        this.leftLeg.xRot = 0.45f - walkCycle + ownerSpeed * 0.8f;

        int animState = entity.getAnimationState();
        if (animState == 1) {
            // Анимация шквала ударов ORA!
            this.rightArm.xRot = -1.6f + Mth.sin(ageInTicks * 2.5f) * 0.7f;
            this.leftArm.xRot = -1.6f - Mth.sin(ageInTicks * 2.5f) * 0.7f;
            this.rightArm.yRot = -0.2f;
            this.leftArm.yRot = 0.2f;
        } else if (animState == 2) {
            // Эпичная стойка при Остановке Времени (вскидывает руки в стороны)
            this.body.xRot = -0.15f;
            this.rightArm.xRot = -0.5f;
            this.leftArm.xRot = -0.5f;
            this.rightArm.zRot = 0.85f;
            this.leftArm.zRot = -0.85f;
        } else {
            // Боевая стойка по умолчанию (повторяет замах руки игрока при ударе)
            float swing = owner != null ? owner.getAttackAnim(0) : 0.0f;
            this.rightArm.xRot = -0.45f + Mth.cos(ageInTicks * 0.1f) * 0.08f - Mth.sin(swing * Mth.PI) * 1.8f;
            this.leftArm.xRot = -0.35f - Mth.cos(ageInTicks * 0.1f) * 0.08f;
            this.rightArm.zRot = 0.15f;
            this.leftArm.zRot = -0.15f;
            this.rightArm.yRot = 0.0f;
            this.leftArm.yRot = 0.0f;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        int alphaInt = (int) (this.currentAlpha * 255.0f) << 24;
        int tintedColor = (color & 0x00FFFFFF) | alphaInt;
        this.root.render(poseStack, buffer, packedLight, packedOverlay, tintedColor);
    }
}
