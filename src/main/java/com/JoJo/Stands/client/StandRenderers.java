package com.jojo.stands.client;

import com.jojo.stands.JoJoStandsMod;
import com.jojo.stands.client.model.AerosmithModel;
import com.jojo.stands.client.model.StarPlatinumModel;
import com.jojo.stands.entity.AerosmithEntity;
import com.jojo.stands.entity.StarPlatinumEntity;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderGuiLayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = JoJoStandsMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class StandRenderers {
    private static ResourceLocation SP_TEXTURE;
    private static ResourceLocation AERO_TEXTURE;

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
                    img.setPixelRGBA(x, y, color);
                }
            }
            SP_TEXTURE = Minecraft.getInstance().getTextureManager().register("sp_dynamic", new DynamicTexture(img));
        }
        return SP_TEXTURE;
    }

    private static ResourceLocation getAeroTexture() {
        if (AERO_TEXTURE == null) {
            NativeImage img = new NativeImage(64, 64, false);
            for (int x = 0; x != 64; x++) {
                for (int y = 0; y != 64; y++) {
                    int color = (x >= 32) ? 0xFF303030 : ((y >= 24) ? 0xFF3A44B8 : 0xFF2828D6);
                    img.setPixelRGBA(x, y, color);
                }
            }
            AERO_TEXTURE = Minecraft.getInstance().getTextureManager().register("aero_dynamic", new DynamicTexture(img));
        }
        return AERO_TEXTURE;
    }

    public static class StarPlatinumRenderer extends EntityRenderer<StarPlatinumEntity> {
        private final StarPlatinumModel model;

        public StarPlatinumRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new StarPlatinumModel(ctx.bakeLayer(StarPlatinumModel.LAYER_LOCATION));
        }

        @Override
        public void render(StarPlatinumEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
            float alpha = entity.getStandAlpha(partialTick);
            if (!(alpha > 0.01f)) return;

            poseStack.pushPose();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));

            this.model.setAlpha(alpha);
            this.model.setupAnim(entity, 0, 0, entity.tickCount + partialTick, 0, entity.getXRot());

            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
            this.model.renderToBuffer(poseStack, consumer, 15728880, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(StarPlatinumEntity entity) {
            return getSpTexture();
        }
    }

    public static class AerosmithRenderer extends EntityRenderer<AerosmithEntity> {
        private final AerosmithModel model;

        public AerosmithRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new AerosmithModel(ctx.bakeLayer(AerosmithModel.LAYER_LOCATION));
        }

        @Override
        public void render(AerosmithEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
            float alpha = entity.getStandAlpha(partialTick);
            if (!(alpha > 0.01f)) return;

            poseStack.pushPose();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));

            this.model.setAlpha(alpha);
            this.model.setupAnim(entity, 0, 0, entity.tickCount + partialTick, 0, entity.getXRot());

            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
            this.model.renderToBuffer(poseStack, consumer, 15728880, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(AerosmithEntity entity) {
            return getAeroTexture();
        }
    }

    @Mod.EventBusSubscriber(modid = JoJoStandsMod.MODID, value = Dist.CLIENT)
    public static class TimeStopOverlay {
        @SubscribeEvent
        public static void onRenderGui(RenderGuiLayerEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            if (player == null || mc.level == null) return;

            AABB area = player.getBoundingBox().inflate(30.0);
            List<StarPlatinumEntity> spList = mc.level.getEntitiesOfClass(StarPlatinumEntity.class, area, StarPlatinumEntity::isTimeStopped);

            if (!spList.isEmpty()) {
                GuiGraphics gui = event.getGuiGraphics();
                int width = mc.getWindow().getGuiScaledWidth();
                int height = mc.getWindow().getGuiScaledHeight();

                RenderSystem.enableBlend();
                gui.fill(0, 0, width, height, 0x452A1B3D);
                gui.fill(0, 0, width, 18, 0x7010081C);
                gui.fill(0, height - 18, width, height, 0x7010081C);
                RenderSystem.disableBlend();
            }
        }
    }
}
