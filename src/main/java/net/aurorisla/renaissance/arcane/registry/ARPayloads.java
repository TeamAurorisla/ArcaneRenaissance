package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.network.AlembicViewPayload;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ARPayloads {
    private ARPayloads() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToClient(ManaStatePayload.TYPE, ManaStatePayload.CODEC,
                (payload, context) -> ClientManaState.update(payload.snapshot()));
        registrar.playToClient(AlembicViewPayload.TYPE, AlembicViewPayload.CODEC, AlembicViewPayload::handle);
    }
}
