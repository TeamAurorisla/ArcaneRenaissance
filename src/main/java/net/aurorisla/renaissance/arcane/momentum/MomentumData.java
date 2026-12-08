package net.aurorisla.renaissance.arcane.momentum;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Combat momentum: 0-20, gained by casting and decaying while idle. Epic spells spend it.
 */
public final class MomentumData {
    public static final int MAX = 20;
    public static final int IDLE_BEFORE_DECAY = 100;
    public static final int DECAY_INTERVAL = 40;

    public static final Codec<MomentumData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, MAX).optionalFieldOf("value", 0).forGetter(data -> data.value),
            Codec.intRange(0, IDLE_BEFORE_DECAY).optionalFieldOf("idle_ticks", 0).forGetter(data -> data.idleTicks),
            Codec.intRange(0, DECAY_INTERVAL).optionalFieldOf("decay_ticks", 0).forGetter(data -> data.decayTicks)
    ).apply(instance, MomentumData::new));

    int value;
    int idleTicks;
    int decayTicks;

    public MomentumData() {
        this(0, 0, 0);
    }

    private MomentumData(int value, int idleTicks, int decayTicks) {
        this.value = value;
        this.idleTicks = idleTicks;
        this.decayTicks = decayTicks;
    }
}
