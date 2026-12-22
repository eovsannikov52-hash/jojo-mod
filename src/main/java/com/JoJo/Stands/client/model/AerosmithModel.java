package com.jojo.stands.client.model;

import com.jojo.stands.client.StandRenderers;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AerosmithModel extends EntityModel<StandRenderers.StandRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("jojostands", "aerosmith"), "main");

    private final ModelPart rootPart;
    private final ModelPart propeller;

    public AerosmithModel(ModelPart root) {
        super(root);
        this.rootPart = root;
        this.propeller = root.getChild("propeller");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("fuselage", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 14.0F)
                .texOffs(0, 18).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 20.0F, 0.0F));

        partdefinition.addOrReplaceChild("wings", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-10.0F, -0.5F, -3.0F, 20.0F, 1.0F, 5.0F)
                .texOffs(22, 0).addBox(-6.0F, 0.5F, -4.5F, 1.5F, 1.5F, 4.0F)
                .texOffs(22, 0).addBox(4.5F, 0.5F, -4.5F, 1.5F, 1.5F, 4.0F), PartPose.offset(0.0F, 19.5F, 0.0F));

        partdefinition.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4.0F, -0.5F, 5.0F, 8.0F, 1.0F, 3.0F)
                .texOffs(22, 6).addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 19.5F, 0.0F));

        partdefinition.addOrReplaceChild("propeller", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(32, 2).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 9.0F, 1.0F), PartPose.offset(0.0F, 20.0F, -7.5F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(StandRenderers.StandRenderState state) {
        super.setupAnim(state);
        this.propeller.zRot = state.ageInTicks * 1.4f;
        this.rootPart.zRot = Mth.sin(state.ageInTicks * 0.15f) * 0.1f;
    }
}
