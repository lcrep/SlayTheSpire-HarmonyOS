package sts2regent.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.AbstractPower.PowerType;
import sts2regent.RegentMod;

public class RetainHandPower extends AbstractPower {
    public static final String POWER_ID = RegentMod.makeID("RetainHand");
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);

    public RetainHandPower(AbstractCreature var1) {
        this.name = strings.NAME;
        this.ID = POWER_ID;
        this.owner = var1;
        this.amount = 1;
        RegentPowers.applyIcon(this, strings.NAME, POWER_ID, var1, 1, "retain_hand");
        this.type = PowerType.BUFF;
        this.updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = strings.DESCRIPTIONS[0];
    }

    @Override
    public void atEndOfTurn(boolean var1) {
        if (var1) {
            for (AbstractCard var3 : AbstractDungeon.player.hand.group) {
                var3.retain = true;
            }
        }
    }

    @Override
    public void atStartOfTurn() {
        this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
    }
}
