package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.network.AlembicViewPayload;
import net.aurorisla.renaissance.arcane.network.CastSelectPayload;
import net.aurorisla.renaissance.arcane.network.CastStatePayload;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.aurorisla.renaissance.arcane.network.MasteryUpgradePayload;
import net.aurorisla.renaissance.arcane.network.SpellbookEditPayload;
import net.aurorisla.renaissance.arcane.network.SpellbookStatePayload;
import net.aurorisla.renaissance.arcane.network.StaffMissilePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ARPayloads {
    private ARPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("7");
        registrar.playToClient(ManaStatePayload.TYPE, ManaStatePayload.CODEC,
                (payload, context) -> ClientManaState.update(payload.snapshot()));
        registrar.playToClient(AlembicViewPayload.TYPE, AlembicViewPayload.CODEC, AlembicViewPayload::handle);
        registrar.playToClient(SpellbookStatePayload.TYPE, SpellbookStatePayload.CODEC, SpellbookStatePayload::handle);
        registrar.playToClient(CastStatePayload.TYPE, CastStatePayload.CODEC, CastStatePayload::handle);
        registrar.playToServer(CastSelectPayload.TYPE, CastSelectPayload.CODEC, CastSelectPayload::handle);
        registrar.playToServer(SpellbookEditPayload.TYPE, SpellbookEditPayload.CODEC, SpellbookEditPayload::handle);
        registrar.playToServer(MasteryUpgradePayload.TYPE, MasteryUpgradePayload.CODEC, MasteryUpgradePayload::handle);
        registrar.playToServer(StaffMissilePayload.TYPE, StaffMissilePayload.CODEC, StaffMissilePayload::handle);
    }
}
