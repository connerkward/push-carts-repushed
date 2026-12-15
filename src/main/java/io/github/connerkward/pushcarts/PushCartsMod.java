package io.github.connerkward.pushcarts;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/** Push Carts: Repushed. Standalone: needs only NeoForge. */
@Mod(PushCartsMod.MODID)
public final class PushCartsMod {
    public static final String MODID = "tradewind_push_carts";

    public PushCartsMod(IEventBus modBus, ModContainer container) {
        PushCartRegistry.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, PushCartConfig.SPEC);
    }
}
