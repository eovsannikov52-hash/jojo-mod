package com.jojo.stands.client;

import com.jojo.stands.JoJoStandsMod;
import com.jojo.stands.network.StandNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = JoJoStandsMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    public static final KeyMapping.Category STAND_CATEGORY = KeyMapping.Category.register(
            ResourceLocation.fromNamespaceAndPath(JoJoStandsMod.MODID, "stands"));

    public static final KeyMapping SUMMON_KEY = new KeyMapping("key.jojostands.summon", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, STAND_CATEGORY);
    public static final KeyMapping ABILITY_1_KEY = new KeyMapping("key.jojostands.ability1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, STAND_CATEGORY);
    public static final KeyMapping ABILITY_2_KEY = new KeyMapping("key.jojostands.ability2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, STAND_CATEGORY);

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(STAND_CATEGORY);
        event.register(SUMMON_KEY);
        event.register(ABILITY_1_KEY);
        event.register(ABILITY_2_KEY);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (SUMMON_KEY.consumeClick()) {
            StandNetwork.CHANNEL.send(new StandNetwork.StandActionPacket(0), PacketDistributor.SERVER.noArg());
        }
        while (ABILITY_1_KEY.consumeClick()) {
            StandNetwork.CHANNEL.send(new StandNetwork.StandActionPacket(1), PacketDistributor.SERVER.noArg());
        }
        while (ABILITY_2_KEY.consumeClick()) {
            StandNetwork.CHANNEL.send(new StandNetwork.StandActionPacket(2), PacketDistributor.SERVER.noArg());
        }
    }
}
