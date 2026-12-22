package com.jojo.stands.network;

import com.jojo.stands.JoJoStandsMod;
import com.jojo.stands.entity.AbstractStandEntity;
import com.jojo.stands.entity.AerosmithEntity;
import com.jojo.stands.entity.StarPlatinumEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

import java.util.List;

public class StandNetwork {
    public static final SimpleChannel CHANNEL = ChannelBuilder.named(
            ResourceLocation.fromNamespaceAndPath(JoJoStandsMod.MODID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(StandActionPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(StandActionPacket::encode)
                .decoder(StandActionPacket::new)
                .consumerMainThread(StandActionPacket::handle)
                .add();
    }

    public static class StandActionPacket {
        private final int actionId; // 0 = Призыв/Отзыв (R), 1 = Атака (Z), 2 = Спецспособность (X)

        public StandActionPacket(int actionId) {
            this.actionId = actionId;
        }

        public StandActionPacket(FriendlyByteBuf buf) {
            this.actionId = buf.readInt();
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeInt(this.actionId);
        }

        public static void handle(StandActionPacket msg, net.minecraftforge.event.network.CustomPayloadEvent.Context ctx) {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            AABB area = player.getBoundingBox().inflate(32.0);
            List<AbstractStandEntity> stands = player.level().getEntitiesOfClass(AbstractStandEntity.class, area, s -> s.getOwner() == player);
            AbstractStandEntity activeStand = stands.isEmpty() ? null : stands.get(0);

            if (msg.actionId == 0) {
                // Призыв или отзыв стенда
                if (activeStand != null) {
                    activeStand.startDespawn();
                } else {
                    String standType = player.getPersistentData().getString("jojo_stand");
                    if (standType.equals("star_platinum")) {
                        StarPlatinumEntity sp = new StarPlatinumEntity(JoJoStandsMod.STAR_PLATINUM.get(), player.level());
                        sp.setOwner(player);
                        sp.setPos(player.getX(), player.getY() + 0.5, player.getZ());
                        player.level().addFreshEntity(sp);
                    } else if (standType.equals("aerosmith")) {
                        AerosmithEntity aero = new AerosmithEntity(JoJoStandsMod.AEROSMITH.get(), player.level());
                        aero.setOwner(player);
                        aero.setPos(player.getX(), player.getY() + 1.2, player.getZ());
                        player.level().addFreshEntity(aero);
                    }
                }
            } else if (activeStand != null) {
                if (activeStand instanceof StarPlatinumEntity sp) {
                    if (msg.actionId == 1) sp.triggerBarrage();
                    if (msg.actionId == 2) sp.triggerTimeStop();
                } else if (activeStand instanceof AerosmithEntity aero) {
                    if (msg.actionId == 1) aero.triggerMachineGun();
                    if (msg.actionId == 2) aero.triggerBombDrop();
                }
            }
            ctx.setPacketHandled(true);
        }
    }
}
