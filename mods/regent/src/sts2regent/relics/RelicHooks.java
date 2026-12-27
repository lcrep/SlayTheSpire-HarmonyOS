package sts2regent.relics;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase;
import sts2regent.powers.RegentPowers;
import sts2regent.util.BattleHooks;

public class RelicHooks {
    private static int pendingTransformPairs = 0;
    private static long pendingTransformAt = 0L;

    public static void onCardGenerated() {
        if (AbstractDungeon.player != null) {
            AbstractRoom var0 = AbstractDungeon.getCurrRoom();
            if (var0 != null && var0.phase == RoomPhase.COMBAT) {
                for (AbstractRelic var2 : AbstractDungeon.player.relics) {
                    if (var2 instanceof RelicHooks.CardGeneratedListener) {
                        ((RelicHooks.CardGeneratedListener)var2).onCardGenerated();
                    }
                }

                for (AbstractPower var4 : AbstractDungeon.player.powers) {
                    if (var4 instanceof RegentPowers.CardGenListener) {
                        ((RegentPowers.CardGenListener)var4).onCardGenerated();
                    }
                }

                BattleHooks.CardsMadeThisCombat.add();
            }
        }
    }

    public static void onCardTransformed() {
        long var0 = System.currentTimeMillis();
        if (var0 - pendingTransformAt > 3000L) {
            pendingTransformPairs = 0;
        }

        pendingTransformPairs++;
        pendingTransformAt = var0;
        onCardGenerated();
    }

    public static void onTransformApplied() {
        long var0 = System.currentTimeMillis();
        if (pendingTransformPairs > 0 && var0 - pendingTransformAt <= 3000L) {
            pendingTransformPairs--;
            pendingTransformAt = var0;
        } else {
            onCardGenerated();
        }
    }

    public interface CardGeneratedListener {
        void onCardGenerated();
    }
}
