package com.jojo.stands.client;

import com.jojo.stands.JoJoStandsMod;
import com.jojo.stands.client.model.AerosmithModel;
import com.jojo.stands.client.model.StarPlatinumModel;
import com.jojo.stands.entity.AbstractStandEntity;
import com.jojo.stands.entity.AerosmithEntity;
import com.jojo.stands.entity.StarPlatinumEntity;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = JoJoStandsMod.MODID, value = Dist.CLIENT)
public class StandRenderers {
    private static ResourceLocation SP_TEXTURE;
    private static ResourceLocation AERO_TEXTURE;

    public static class StandRenderState extends EntityRenderState {
        public float alpha;
        public float yRot;
        public float xRot;
        public int animationState;
        public float ownerSpeed;
        public float ownerSwing;
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(StarPlatinumModel.LAYER_LOCATION, StarPlatinumModel::createBodyLayer);
        event.registerLayerDefinition(AerosmithModel.LAYER_LOCATION, AerosmithModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(JoJoStandsMod.STAR_PLATINUM.get(), StarPlatinumRenderer::new);
        event.registerEntityRenderer(JoJoStandsMod.AEROSMITH.get(), AerosmithRenderer::new);
    }

    private static ResourceLocation getSpTexture() {
        if (SP_TEXTURE == null) {
            NativeImage img = new NativeImage(64, 64, false);
            for (int x = 0; x != 64; x++) {
                for (int y = 0; y != 64; y++) {
                    int color = (y >= 32) ? 0xFF28C8E8 : ((x + y) % 4 == 0 ? 0xFFA83279 : 0xFF8C2464);
                    img.setPixel(x, y, color);
                }
            }
            SP_TEXTURE = ResourceLocation.fromNamespaceAndPath(JoJoStandsMod.MODID, "sp_dynamic");
            Minecraft.getInstance().getTextureManager().register(SP_TEXTURE, new DynamicTexture(() -> "sp_dynamic", img));
        }
        return SP_TEXTURE;
    }

    private static ResourceLocation getAeroTexture() {
        if (AERO_TEXTURE == null) {
            NativeImage img = new NativeImage(64, 64, false);
            for (int x = 0; x != 64; x++) {
                for (int y = 0; y != 64; y++) {
                    int color = (x >= 32) ? 0xFF303030 : ((y >= 24) ? 0xFF3A44B8 : 0xFF2828D6);
                    img.setPixel(x, y, color);
                }
            }
            AERO_TEXTURE = ResourceLocation.fromNamespaceAndPath(JoJoStandsMod.MODID, "aero_dynamic");
            Minecraft.getInstance().getTextureManager().register(AERO_TEXTURE, new DynamicTexture(() -> "aero_dynamic", img));
        }
        return AERO_TEXTURE;
    }

    private static void extractBaseState(AbstractStandEntity entity, StandRenderState state, float partialTick) {
        state.alpha = entity.getStandAlpha(partialTick);
        state.yRot = entity.getYRot();
        state.xRot = entity.getXRot();
        state.animationState = entity.getAnimationState();
        Player owner = entity.getOwner();
        state.ownerSpeed = owner != null ? (float) owner.getDeltaMovement().horizontalDistance() : 0.0f;
        state.ownerSwing = owner != null ? owner.getAttackAnim(partialTick) : 0.0f;
    }

    public static class StarPlatinumRenderer extends EntityRenderer<StarPlatinumEntity, StandRenderState> {
        private final StarPlatinumModel model;

        public StarPlatinumRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new StarPlatinumModel(ctx.bakeLayer(StarPlatinumModel.LAYER_LOCATION));
        }

        @Override
        public StandRenderState createRenderState() {
            return new StandRenderState();
        }

        @Override
        public void extractRenderState(StarPlatinumEntity entity, StandRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            extractBaseState(entity, state, partialTick);
        }

        @Override
        public void submit(StandRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
            if (!(state.alpha > 0.01f)) return;

            poseStack.pushPose();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot));

            int alphaInt = (int) (state.alpha * 255.0f);
            int color = (alphaInt * 16777216) | 0x00FFFFFF;

            collector.submitModel(
                    this.model,
                    state,
                    poseStack,
                    RenderType.entityTranslucent(getSpTexture()),
                    15728880,
                    OverlayTexture.NO_OVERLAY,
                    color,
                    null,
                    0,
                    null
            );
            poseStack.popPose();
        }
    }

    public static class AerosmithRenderer extends EntityRenderer<AerosmithEntity, StandRenderState> {
        private final AerosmithModel model;

        public AerosmithRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new AerosmithModel(ctx.bakeLayer(AerosmithModel.LAYER_LOCATION));
        }

        @Override
        public StandRenderState createRenderState() {
            return new StandRenderState();
        }

        @Override
        public void extractRenderState(AerosmithEntity entity, StandRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            extractBaseState(entity, state, partialTick);
        }

        @Override
        public void submit(StandRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
            if (!(state.alpha > 0.01f)) return;

            poseStack.pushPose();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot));

            int alphaInt = (int) (state.alpha * 255.0f);
            int color = (alphaInt * 16777216) | 0x00FFFFFF;

            collector.submitModel(
                    this.model,
                    state,
                    poseStack,
                    RenderType.entityTranslucent(getAeroTexture()),
                    15728880,
                    OverlayTexture.NO_OVERLAY,
                    color,
                    null,
                    0,
                    null
            );
            poseStack.popPose();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(CustomizeGuiOverlayEvent.Chat event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        AABB area = player.getBoundingBox().inflate(30.0);
        List<StarPlatinumEntity> spList = mc.level.getEntitiesOfClass(StarPlatinumEntity.class, area, StarPlatinumEntity::isTimeStopped);

        if (!spList.isEmpty()) {
            GuiGraphics gui = event.getGuiGraphics();
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();

            gui.fill(0, 0, width, height, 0x452A1B3D);
            gui.fill(0, 0, width, 18, 0x7010081C);
            gui.fill(0, height - 18, width, height, 0x7010081C);
        }
    }
}
