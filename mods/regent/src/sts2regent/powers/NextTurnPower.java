package sts2regent.powers;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.AbstractPower.PowerType;
import java.util.ArrayList;
import sts2regent.RegentMod;
import sts2regent.util.L;
import sts2regent.util.Stars;

public class NextTurnPower extends AbstractPower {
    public static final String POWER_ID = RegentMod.makeID("NextTurn");
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private static int SEQ = 0;
    private final int block;
    private final int draw;
    private final int energy;
    private final int stars;

    public NextTurnPower(AbstractCreature var1, int var2, int var3, int var4, int var5) {
        this.name = strings.NAME;
        this.ID = POWER_ID + "_" + ++SEQ;
        this.owner = var1;
        this.block = var2;
        this.draw = var3;
        this.energy = var4;
        this.stars = var5;
        this.amount = Math.max(1, var2 + var3 + var4 + var5);
        String var6 = var5 > 0 ? "next_turn_star" : (var3 > 0 ? "next_turn_draw" : (var4 > 0 ? "next_turn_energy" : "next_turn_block"));
        RegentPowers.applyIcon(this, strings.NAME, POWER_ID + "_" + ++SEQ, var1, Math.max(1, var2 + var3 + var4 + var5), var6);
        this.type = PowerType.BUFF;
        this.updateDescription();
    }

    @Override
    public void updateDescription() {
        boolean var1 = L.zh();
        ArrayList var2 = new ArrayList();
        if (this.block > 0) {
            var2.add(var1 ? "获得 " + this.block + " 点格挡" : "gain " + this.block + " Block");
        }

        if (this.draw > 0) {
            var2.add(var1 ? "抽 " + this.draw + " 张牌" : "draw " + this.draw + " cards");
        }

        if (this.energy > 0) {
            var2.add(var1 ? "获得 " + this.energy + " 点能量" : "gain " + this.energy + " Energy");
        }

        if (this.stars > 0) {
            var2.add(var1 ? "获得 " + this.stars + " 点辉星" : "gain " + this.stars + " Stars");
        }

        this.description = strings.DESCRIPTIONS[0] + String.join(var1 ? "，" : ", ", var2) + (var1 ? "。" : ".");
    }

    @Override
    public void atStartOfTurn() {
        this.flash();
        if (this.block > 0) {
            this.addToBot(new GainBlockAction(this.owner, this.owner, this.block));
        }

        if (this.draw > 0) {
            this.addToBot(new DrawCardAction(this.owner, this.draw));
        }

        if (this.energy > 0) {
            this.addToBot(new GainEnergyAction(this.energy));
        }

        if (this.stars > 0) {
            Stars.gain(this.stars);
        }

        this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, this.ID));
    }
}
