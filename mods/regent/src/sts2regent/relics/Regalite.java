package sts2regent.relics;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;

public class Regalite extends RegentRelic implements RelicHooks.CardGeneratedListener {
    public static final String ID = RegentMod.makeID("Regalite");
    private boolean usedThisTurn = false;

    public Regalite() {
        super(ID, "regalite", RelicTier.UNCOMMON, LandingSound.SOLID);
    }

    @Override
    public void onCardGenerated() {
        if (!this.usedThisTurn) {
            this.usedThisTurn = true;
            this.flash();
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 4));
        }
    }

    @Override
    public void atTurnStart() {
        this.usedThisTurn = false;
    }

    @Override
    public void atBattleStart() {
        this.usedThisTurn = false;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Regalite();
    }
}
