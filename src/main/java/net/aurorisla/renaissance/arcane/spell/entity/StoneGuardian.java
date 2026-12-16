package net.aurorisla.renaissance.arcane.spell.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;

/** Short-lived, player-created guardian. Uses vanilla golem AI and rendering for the prototype. */
public final class StoneGuardian extends IronGolem {
    public StoneGuardian(EntityType<? extends IronGolem> type, Level level) {
        super(type, level);
        setPlayerCreated(true);
        xpReward = 0;
    }

    @Override
    public void tick() {
        if (!level().isClientSide && tickCount >= 300) {
            discard();
            return;
        }
        super.tick();
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
