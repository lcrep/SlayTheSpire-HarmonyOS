package sts2regent.cards;

import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import sts2regent.RegentMod;
import sts2regent.relics.VitruvianMinion;

public class Tokens {
    public static class Debris extends RegentCard {
        public static final String ID = RegentMod.makeID("Debris");

        public Debris() {
            super(ID, CardColor.COLORLESS, 1, CardType.STATUS, CardTarget.NONE, CardRarity.SPECIAL, "debris");
            this.exhaust = true;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
        }
    }

    public static class MinionDiveBomb extends RegentCard {
        public static final String ID = RegentMod.makeID("MinionDiveBomb");

        public MinionDiveBomb() {
            super(ID, CardColor.COLORLESS, 0, CardType.ATTACK, CardTarget.ENEMY, CardRarity.SPECIAL, "minion_dive_bomb");
            this.setDamage(13, 3);
            this.exhaust = true;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            int var3 = VitruvianMinion.applies(this) ? this.damage * 2 : this.damage;
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, var3, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class MinionSacrifice extends RegentCard {
        public static final String ID = RegentMod.makeID("MinionSacrifice");

        public MinionSacrifice() {
            super(ID, CardColor.COLORLESS, 0, CardType.SKILL, CardTarget.SELF, CardRarity.SPECIAL, "minion_sacrifice");
            this.setBlock(9, 3);
            this.exhaust = true;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            int var3 = VitruvianMinion.applies(this) ? this.block * 2 : this.block;
            this.addToBot(new GainBlockAction(var1, var1, var3));
        }
    }

    public static class MinionStrike extends RegentCard {
        public static final String ID = RegentMod.makeID("MinionStrike");

        public MinionStrike() {
            super(ID, CardColor.COLORLESS, 0, CardType.ATTACK, CardTarget.ENEMY, CardRarity.SPECIAL, "minion_strike");
            this.setDamage(7, 3);
            this.exhaust = true;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            int var3 = VitruvianMinion.applies(this) ? this.damage * 2 : this.damage;
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, var3, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            this.addToBot(new DrawCardAction(var1, 1));
        }
    }
}
