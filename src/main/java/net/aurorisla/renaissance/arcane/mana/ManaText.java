package net.aurorisla.renaissance.arcane.mana;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ManaText {
    private ManaText() {
    }

    public static Component stable(ManaSnapshot snapshot) {
        return Component.translatable("hud.arcane_renaissance.mana.stable",
                formatAmount(snapshot.stable()), formatAmount(snapshot.maxStable()));
    }

    public static Component dynamic(ManaSnapshot snapshot) {
        return Component.translatable("hud.arcane_renaissance.mana.dynamic",
                formatAmount(snapshot.dynamic()), formatAmount(snapshot.maxDynamic()));
    }

    public static Component overload(ManaSnapshot snapshot) {
        return Component.translatable("hud.arcane_renaissance.mana.overload", snapshot.overloadSecondsRemaining());
    }

    public static String formatAmount(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
