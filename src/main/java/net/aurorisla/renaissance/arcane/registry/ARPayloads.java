package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.network.AlembicViewPayload;
import net.aurorisla.renaissance.arcane.network.CastIntent;
import net.aurorisla.renaissance.arcane.network.CastView;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.aurorisla.renaissance.arcane.network.SpellbookStatePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ARPayloads {
    private ARPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("r2-2");
        registrar.playToServer(CastIntent.TYPE, CastIntent.CODEC, CastIntent::handle);
        registrar.playToClient(CastView.TYPE, CastView.CODEC, CastView::handle);
        registrar.playToClient(ManaStatePayload.TYPE, ManaStatePayload.CODEC,
                (payload, context) -> ClientManaState.update(payload.snapshot()));
        registrar.playToClient(AlembicViewPayload.TYPE, AlembicViewPayload.CODEC, AlembicViewPayload::handle);
        registrar.playToClient(SpellbookStatePayload.TYPE, SpellbookStatePayload.CODEC, SpellbookStatePayload::handle);
    }
}
