package net.aurorisla.renaissance.arcane.spell.cast;

import com.iafenvoy.saturn.util.formula.FormulaContext;
import net.aurorisla.renaissance.arcane.spell.SpellRelease;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record SpellTargeting(SpellReleaseType type, Vec3 position, Optional<LivingEntity> entity) {
    public static boolean hostile(ServerPlayer caster, LivingEntity target) {
        return target != caster && target.isAlive() && target.isPickable() && !target.isSpectator()
                && !caster.isAlliedTo(target) && target.level() == caster.level()
                && (!(target instanceof Player player) || (!player.isCreative() && caster.canHarmPlayer(player)));
    }

    public static Optional<SpellTargeting> resolve(ServerPlayer caster, SpellRelease release) {
        SpellReleaseType type = release.type();
        if (type.requiresTargetSelector()) {
            var target = release.targetSelector().orElseThrow().select(caster, FormulaContext.of(caster))
                    .filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast)
                    .filter(entity -> hostile(caster, entity) && caster.hasLineOfSight(entity)).findFirst();
            if (target.isPresent()) {
                return Optional.of(new SpellTargeting(type, target.get().position(), target));
            }
            type = type.fallback();
        }
        if (type == SpellReleaseType.SUMMON) {
            if (!(caster.pick(12, 1, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                    || !caster.level().getWorldBorder().isWithinBounds(hit.getBlockPos())) {
                return Optional.empty();
            }
            return Optional.of(new SpellTargeting(type, hit.getLocation(), Optional.empty()));
        }
        return Optional.of(new SpellTargeting(type, caster.position(), Optional.empty()));
    }
}
