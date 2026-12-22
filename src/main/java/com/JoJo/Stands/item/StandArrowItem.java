package com.jojo.stands.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class StandArrowItem extends Item {
    public StandArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            String currentStand = player.getPersistentData().getString("jojo_stand").orElse("");
            String newStand = currentStand.equals("star_platinum") ? "aerosmith" : "star_platinum";
            player.getPersistentData().putString("jojo_stand", newStand);

            player.hurt(level.damageSources().magic(), 4.0f);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0f, 1.2f);

            String standName = newStand.equals("star_platinum") ? "Star Platinum" : "Aerosmith";
            player.displayClientMessage(Component.literal("§5Вы пробудили стенд: §l" + standName), true);
        }
        return InteractionResult.SUCCESS;
    }
}
