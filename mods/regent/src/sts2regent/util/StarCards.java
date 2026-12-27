package sts2regent.util;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import sts2regent.RegentMod;

public class StarCards {
    private static final Map<String, Integer> COST = new HashMap<>();

    private static void put(String var0, int var1) {
        COST.put(RegentMod.makeID(var0), var1);
    }

    public static boolean isStarCard(AbstractCard var0) {
        return var0 != null && COST.containsKey(var0.cardID);
    }

    public static int costOf(AbstractCard var0) {
        if (var0 == null) {
            return -1;
        } else {
            Integer var1 = COST.get(var0.cardID);
            return var1 == null ? -1 : var1;
        }
    }

    public static boolean canAfford(AbstractCard var0) {
        int var1 = costOf(var0);
        return var1 <= 0 ? true : Stars.amount() >= var1;
    }

    public static void pay(AbstractCard var0) {
        int var1 = costOf(var0);
        if (var1 > 0) {
            Stars.spend(var1);
        }
    }

    public static int countOwned() {
        if (AbstractDungeon.player == null) {
            return 0;
        } else {
            int var0 = 0;
            var0 += count(AbstractDungeon.player.hand.group);
            var0 += count(AbstractDungeon.player.drawPile.group);
            var0 += count(AbstractDungeon.player.discardPile.group);
            return var0 + count(AbstractDungeon.player.exhaustPile.group);
        }
    }

    private static int count(List<AbstractCard> var0) {
        int var1 = 0;

        for (AbstractCard var3 : var0) {
            if (isStarCard(var3)) {
                var1++;
            }
        }

        return var1;
    }

    private StarCards() {
    }

    static {
        put("Alignment", 2);
        put("AstralPulse", 3);
        put("CloakOfStars", 1);
        put("Comet", 5);
        put("CrescentSpear", 1);
        put("DecisionsDecisions", 5);
        put("Devastate", 3);
        put("DyingStar", 3);
        put("FallingStar", 2);
        put("GammaBlast", 3);
        put("GuidingStar", 1);
        put("MeteorShower", 2);
        put("NeutronAegis", 5);
        put("ParticleWall", 2);
        put("Quasar", 2);
        put("Reflect", 3);
        put("RoyalGamble", 5);
        put("SevenStars", 7);
        put("Stardust", 0);
        put("TheSealedThrone", 3);
        put("TheSmith", 4);
    }
}
