package sts2regent.relics;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;
import sts2regent.util.Stars;

public class LunarPastry extends RegentRelic {
    public static final String ID = RegentMod.makeID("LunarPastry");

    public LunarPastry() {
        super(ID, "lunar_pastry", RelicTier.RARE, LandingSound.SOLID);
    }

    @Override
    public void onPlayerEndTurn() {
        if (AbstractDungeon.player != null) {
            this.flash();
            Stars.gain(1);
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new LunarPastry();
    }
}
