package com.example.xcparty;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(XcParty.MODID)
public class XcParty {
    public static final String MODID = "xcparty";
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<PartyMemberEntity>> PARTY_MEMBER =
        ENTITIES.register("party_member", () -> EntityType.Builder.of(PartyMemberEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.8f).clientTrackingRange(10).build("party_member"));
    public static final DeferredHolder<Item, PartyCrystalItem> PARTY_CRYSTAL =
        ITEMS.register("party_crystal", () -> new PartyCrystalItem(new Item.Properties().stacksTo(1)));

    public XcParty(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(XcParty::attributes);
        modBus.addListener(XcParty::tabs);
        NeoForge.EVENT_BUS.addListener(PartyCommands::register);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(PARTY_MEMBER.get(), PartyMemberEntity.createAttributes().build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(PARTY_CRYSTAL.get());
    }
}
