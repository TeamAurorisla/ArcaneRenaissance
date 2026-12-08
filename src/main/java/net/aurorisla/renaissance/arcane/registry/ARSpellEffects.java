package net.aurorisla.renaissance.arcane.registry;

import com.iafenvoy.saturn.data.action.BiEntityAction;
import com.iafenvoy.saturn.registry.SaturnRegistries;
import com.mojang.serialization.MapCodec;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spell.effect.BurnAction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Spell attribute types registered into Saturn's action tables.
 */
public final class ARSpellEffects {
    private static final DeferredRegister<MapCodec<? extends BiEntityAction>> ACTIONS =
            DeferredRegister.create(SaturnRegistries.BI_ENTITY_ACTION_TYPE, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends BiEntityAction>, MapCodec<BurnAction>> BURN =
            ACTIONS.register("burn", () -> BurnAction.CODEC);

    private ARSpellEffects() {
    }

    public static void register(IEventBus modBus) {
        ACTIONS.register(modBus);
    }
}
