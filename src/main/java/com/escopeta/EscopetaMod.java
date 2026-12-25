package com.escopeta;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class EscopetaMod implements ModInitializer {
    public static final Item ESCOPETA = new EscopetaItem(new Item.Properties().stacksTo(1));
    public static final Item BALA = new Item(new Item.Properties());
    public static final EntityType<BalaEntity> BALA_DISPARADA = EntityType.Builder
            .<BalaEntity>of(BalaEntity::new, MobCategory.MISC)
            .sized(0.2f, 0.2f).clientTrackingRange(6).updateInterval(1)
            .build("bala");

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, id("escopeta"), ESCOPETA);
        Registry.register(BuiltInRegistries.ITEM, id("bala"), BALA);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("bala"), BALA_DISPARADA);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(ESCOPETA));
    }

    private static ResourceLocation id(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("escopeta", nombre);
    }
}
