package net.aurorisla.renaissance.arcane.block.utility;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

public final class WorkshopExperience {
    public static final Codec<Double> CODEC = Codec.doubleRange(0.0, Integer.MAX_VALUE);
    private static final String PENDING = "PendingExperience";
    private double pending;

    public void add(double amount) {
        this.pending = Math.min(Integer.MAX_VALUE, this.pending + amount);
    }

    public boolean awardPending(ServerLevel level, Vec3 position) {
        if (this.pending <= 0.0) {
            return false;
        }
        double amount = this.pending;
        this.pending = 0.0;
        award(level, position, amount);
        return true;
    }

    public static void award(ServerLevel level, Vec3 position, double amount) {
        if (amount <= 0.0) {
            return;
        }
        int points = (int) amount;
        if (level.random.nextDouble() < amount - points) {
            points++;
        }
        ExperienceOrb.award(level, position, points);
    }

    public void save(CompoundTag tag) {
        if (this.pending > 0.0) {
            tag.putDouble(PENDING, this.pending);
        }
    }

    public void load(CompoundTag tag) {
        double saved = tag.getDouble(PENDING);
        this.pending = saved > 0.0 ? Math.min(Integer.MAX_VALUE, saved) : 0.0;
    }
}
