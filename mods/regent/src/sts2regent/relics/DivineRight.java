package sts2regent.relics;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;
import sts2regent.util.Stars;

public class DivineRight extends RegentRelic {
    public static final String ID = RegentMod.makeID("DivineRight");

    public DivineRight() {
        super(ID, "divine_right", RelicTier.STARTER, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        this.flash();
        Stars.gain(3);
    }

    @Override
    public String getUpdatedDescription() {
        return this.CardStringsDesc();
    }

    private String CardStringsDesc() {
        return CardCrawlGame.languagePack.getRelicStrings(ID).DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new DivineRight();
    }
}
