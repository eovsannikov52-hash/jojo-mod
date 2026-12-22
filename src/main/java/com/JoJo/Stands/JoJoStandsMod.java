package com.jojo.stands;

import com.jojo.stands.entity.AerosmithEntity;
import com.jojo.stands.entity.StarPlatinumEntity;
import com.jojo.stands.item.StandArrowItem;
import com.jojo.stands.network.StandNetwork;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(JoJoStandsMod.MODID)
public class JoJoStandsMod {
    public static final String MODID = "jojostands";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    // Стрела Стенда
    public static final RegistryObject<Item> STAND_ARROW = ITEMS.register("stand_arrow",
            () -> new StandArrowItem(new Item.Properties().stacksTo(1)));

    // Сущность Star Platinum
    public static final RegistryObject<EntityType<StarPlatinumEntity>> STAR_PLATINUM = ENTITIES.register("star_platinum",
            () -> EntityType.Builder.<StarPlatinumEntity>of(StarPlatinumEntity::new, MobCategory.MISC)
                    .sized(0.7f, 2.1f)
                    .noSummon()
                    .fireImmune()
                    .build("star_platinum"));

    // Сущность Aerosmith
    public static final RegistryObject<EntityType<AerosmithEntity>> AEROSMITH = ENTITIES.register("aerosmith",
            () -> EntityType.Builder.<AerosmithEntity>of(AerosmithEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.5f)
                    .noSummon()
                    .fireImmune()
                    .build("aerosmith"));

    public JoJoStandsMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        ITEMS.register(modEventBus);
        ENTITIES.register(modEventBus);
        StandNetwork.register();
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(STAND_ARROW);
        }
    }
}
