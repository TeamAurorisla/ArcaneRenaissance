package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ARPayloads {
    private ARPayloads() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(ManaStatePayload.TYPE, ManaStatePayload.CODEC,
                (payload, context) -> ClientManaState.update(payload.snapshot()));
    }
}
