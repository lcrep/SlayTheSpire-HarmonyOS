package sts2regent.relics;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;
import sts2regent.util.Stars;

public class GalacticDust extends RegentRelic implements Stars.Listener {
    public static final String ID = RegentMod.makeID("GalacticDust");

    public GalacticDust() {
        super(ID, "galactic_dust", RelicTier.UNCOMMON, LandingSound.MAGICAL);
        this.counter = 0;
    }

    @Override
    public void onStarsSpent(int var1) {
        if (this.counter < 0) {
            this.counter = 0;
        }

        this.counter += var1;
        if (this.counter >= 10) {
            int var2 = this.counter / 10;
            this.counter %= 10;
            this.flash();
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, var2 * 10));
        }
    }

    @Override
    public void onStarsGained(int var1) {
    }

    @Override
    public void onEquip() {
        this.counter = 0;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GalacticDust();
    }
}
