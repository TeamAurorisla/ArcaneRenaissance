package net.aurorisla.renaissance.arcane.mana;

import com.iafenvoy.saturn.attachment.ResourceHolderAttachment;
import com.iafenvoy.saturn.registry.SaturnAttachments;
import com.iafenvoy.saturn.registry.SaturnDatapackRegistries;
import com.iafenvoy.saturn.registry.SaturnResourceKeys;
import net.aurorisla.renaissance.arcane.registry.ARResources;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;

/**
 * Projects the authoritative mana attachment into Saturn's resource holder so the data-driven
 * resource bars can read current, minimum and maximum values from the synced attachment.
 */
public final class ManaResourceBridge {
    private static final String SOURCE = "arcane_renaissance:mana";
    private static final double OVERLOAD_MAX_SECONDS = ManaOverload.DURATION_TICKS / 20.0;

    private ManaResourceBridge() {
    }

    public static void mirror(ServerPlayer player, ManaSnapshot snapshot) {
        ResourceHolderAttachment resources = player.getData(SaturnAttachments.RESOURCE_HOLDER.get());
        RegistryAccess access = player.registryAccess();
        long tick = player.level().getGameTime();
        SaturnDatapackRegistries.holder(access, SaturnResourceKeys.RESOURCE, ARResources.STABLE_MANA)
                .ifPresent(resource -> resources.set(resource, snapshot.stable(), 0.0, snapshot.maxStable(),
                        tick, SOURCE));
        SaturnDatapackRegistries.holder(access, SaturnResourceKeys.RESOURCE, ARResources.DYNAMIC_MANA)
                .ifPresent(resource -> resources.set(resource, snapshot.dynamic(), 0.0, snapshot.maxDynamic(),
                        tick, SOURCE));
        SaturnDatapackRegistries.holder(access, SaturnResourceKeys.RESOURCE, ARResources.MANA_OVERLOAD)
                .ifPresent(resource -> resources.set(resource, snapshot.overloadSecondsRemaining(), 0.0,
                        OVERLOAD_MAX_SECONDS, tick, SOURCE));
    }
}
