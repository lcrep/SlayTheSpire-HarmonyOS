package sts2regent.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;

public class VitruvianMinion extends RegentRelic {
    public static final String ID = RegentMod.makeID("VitruvianMinion");

    public VitruvianMinion() {
        super(ID, "vitruvian_minion", RelicTier.SHOP, LandingSound.HEAVY);
    }

    public static boolean applies(AbstractCard var0) {
        if (var0 == null) {
            return false;
        } else if (AbstractDungeon.player == null) {
            return false;
        } else if (!AbstractDungeon.player.hasRelic(ID)) {
            return false;
        } else {
            String var1 = var0.cardID == null ? "" : var0.cardID;
            String var2 = var1.contains(":") ? var1.substring(var1.indexOf(58) + 1) : var1;
            return "MinionStrike".equals(var2) || "MinionDiveBomb".equals(var2) || "MinionSacrifice".equals(var2);
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new VitruvianMinion();
    }
}
