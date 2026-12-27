package sts2regent.relics;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import sts2regent.RegentMod;
import sts2regent.util.Stars;

public class MiniRegent extends RegentRelic implements Stars.Listener {
    public static final String ID = RegentMod.makeID("MiniRegent");
    private boolean usedThisTurn = false;

    public MiniRegent() {
        super(ID, "mini_regent", RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void onStarsSpent(int var1) {
        if (!this.usedThisTurn) {
            this.usedThisTurn = true;
            this.flash();
            AbstractDungeon.actionManager
                .addToBottom(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, new StrengthPower(AbstractDungeon.player, 1), 1));
        }
    }

    @Override
    public void onStarsGained(int var1) {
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
        return new MiniRegent();
    }
}
