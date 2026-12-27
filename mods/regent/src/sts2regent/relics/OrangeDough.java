package sts2regent.relics;

import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import java.util.HashSet;
import sts2regent.RegentMod;

public class OrangeDough extends RegentRelic {
    public static final String ID = RegentMod.makeID("OrangeDough");

    public OrangeDough() {
        super(ID, "orange_dough", RelicTier.RARE, LandingSound.SOLID);
    }

    @Override
    public void atBattleStart() {
        this.flash();
        HashSet var1 = new HashSet();

        for (int var2 = 0; var2 < 2; var2++) {
            AbstractCard var3 = null;

            for (int var4 = 0; var4 < 30; var4++) {
                AbstractCard var5 = AbstractDungeon.returnTrulyRandomColorlessCardInCombat(AbstractDungeon.cardRandomRng);
                if (var5 != null && var1.add(var5.cardID)) {
                    var3 = var5.makeCopy();
                    break;
                }
            }

            if (var3 != null) {
                AbstractDungeon.actionManager.addToBottom(new MakeTempCardInHandAction(var3, 1));
                RelicHooks.onCardGenerated();
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new OrangeDough();
    }
}
