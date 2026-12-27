package sts2regent.relics;

import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;
import sts2regent.util.Forge;

public class FencingManual extends RegentRelic {
    public static final String ID = RegentMod.makeID("FencingManual");

    public FencingManual() {
        super(ID, "fencing_manual", RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        this.flash();
        Forge.forge(10);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new FencingManual();
    }
}
