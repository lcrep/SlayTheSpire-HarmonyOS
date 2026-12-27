package sts2regent.cards;

import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import sts2regent.RegentMod;
import sts2regent.powers.RegentPowers;
import sts2regent.util.BladeState;

public class SovereignBlade extends RegentCard {
    public static final String ID = RegentMod.makeID("SovereignBlade");
    private int shownParry = -1;

    public SovereignBlade() {
        super(ID, CardColor.COLORLESS, 2, CardType.ATTACK, CardTarget.ENEMY, CardRarity.SPECIAL, "sovereign_blade");
        this.baseDamage = this.damage = 10;
        this.selfRetain = true;
        this.setCostUp(1);
        if (BladeState.seekingEdge) {
            this.target = CardTarget.ALL_ENEMY;
        }

        this.initializeDescription();
    }

    @Override
    public void update() {
        super.update();
        if (BladeState.seekingEdge) {
            if (this.target != CardTarget.ALL_ENEMY) {
                this.target = CardTarget.ALL_ENEMY;
            }
        } else if (this.target == CardTarget.ALL_ENEMY) {
            this.target = CardTarget.ENEMY;
        }
    }

    public void forgeBy(int amount) {
        this.baseDamage += amount;
        this.damage = this.baseDamage;
        this.flash();
        this.applyPowers();
    }

    @Override
    protected String extraDescription() {
        if (BladeState.parry <= 0) {
            return "";
        } else {
            return RegentCard.isZh() ? " NL 获得 " + BladeState.parry + " 点 格挡 。" : " NL Gain " + BladeState.parry + " Block.";
        }
    }

    public void refreshParryText() {
        if (BladeState.parry != this.shownParry) {
            this.shownParry = BladeState.parry;
            this.initializeDescription();
        }
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        this.refreshParryText();
    }

    @Override
    public void use(AbstractPlayer player, AbstractMonster enemy) {
        int hitDamage = this.damage;
        int hits = 1 + BladeState.replay;
        boolean attackAll = BladeState.seekingEdge;
        ArrayList<AbstractMonster> monsters = AbstractDungeon.getMonsters().monsters;

        for (int hit = 0; hit < hits; hit++) {
            if (attackAll) {
                for (AbstractMonster monster : monsters) {
                    if (monster != null && !monster.isDead && !monster.isDying && !monster.halfDead) {
                        int amount = RegentPowers.ConquerorMarkPower.has(monster) ? hitDamage * 2 : hitDamage;
                        this.addToBot(new DamageAction(monster, new DamageInfo(player, amount, this.damageTypeForTurn), RegentCard.fx(this)));
                    }
                }
            } else if (enemy != null) {
                int amount = RegentPowers.ConquerorMarkPower.has(enemy) ? hitDamage * 2 : hitDamage;
                this.addToBot(new DamageAction(enemy, new DamageInfo(player, amount, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            if (BladeState.parry > 0) {
                this.addToBot(new GainBlockAction(player, player, BladeState.parry));
            }
        }
    }

    @Override
    public AbstractCard makeCopy() {
        SovereignBlade copy = new SovereignBlade();
        if (this.upgraded) {
            copy.upgrade();
        }

        copy.baseDamage = this.baseDamage;
        copy.damage = this.damage;
        copy.cost = this.cost;
        copy.costForTurn = this.costForTurn;
        copy.isCostModified = this.isCostModified;
        return copy;
    }
}
