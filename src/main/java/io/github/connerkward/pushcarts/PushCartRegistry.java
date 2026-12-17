package io.github.connerkward.pushcarts;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the push cart entity, its item and the spare wheel item. */
public final class PushCartRegistry {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, PushCartsMod.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PushCartsMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<PushCartEntity>> PUSH_CART = ENTITIES.register("push_cart",
            () -> EntityType.Builder.<PushCartEntity>of(PushCartEntity::new, MobCategory.MISC)
                    .sized(1.4f, 0.8f).clientTrackingRange(8).updateInterval(2)
                    .build(PushCartsMod.MODID + ":push_cart"));
    public static final DeferredHolder<Item, PushCartItem> PUSH_CART_ITEM = ITEMS.register("push_cart",
            () -> new PushCartItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CART_WHEEL = ITEMS.register("cart_wheel", () -> new Item(new Item.Properties()));

    /** Namespaces this cart used before it became its own mod: wagonwear 0.x/1.0 ({@code tradewind_wagons}) and the working title. */
    private static final String[] OLD_NAMESPACES = {"tradewind_wagons", "tradewind_wagons"};

    private PushCartRegistry() {}

    public static void register(IEventBus modBus) {
        for (String ns : OLD_NAMESPACES) {
            ResourceLocation from = ResourceLocation.fromNamespaceAndPath(ns, "push_cart");
            ResourceLocation to = ResourceLocation.fromNamespaceAndPath(PushCartsMod.MODID, "push_cart");
            ENTITIES.addAlias(from, to);
            ITEMS.addAlias(from, to);
        }
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent ev) -> {
            if (ev.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                ev.accept(PUSH_CART_ITEM.get());
                ev.accept(CART_WHEEL.get());
            }
        });
    }
}
