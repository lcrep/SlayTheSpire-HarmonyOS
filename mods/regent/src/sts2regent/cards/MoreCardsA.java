package sts2regent.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.watcher.VigorPower;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import sts2regent.RegentMod;
import sts2regent.relics.RelicHooks;
import sts2regent.util.BattleHooks;
import sts2regent.util.Forge;
import sts2regent.util.StarCards;
import sts2regent.util.Stars;

public class MoreCardsA {
    private MoreCardsA() {
    }

    public static class BeatIntoShape extends RegentCard {
        public static final String ID = RegentMod.makeID("BeatIntoShape");
        private int shownHits = -1;

        public BeatIntoShape() {
            super(ID, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.RARE, "beat_into_shape");
            this.setDamage(5, 2);
            this.setMagic(5, 2);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            int var3 = var2 == null ? 0 : BattleHooks.HitCounts.get(var2);
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
                BattleHooks.HitCounts.inc(var2);
            }

            Forge.forge(this.magicNumber * (1 + var3));
            if (var1 != null) {
                for (AbstractCard var5 : var1.hand.group) {
                    if (var5 instanceof MoreCardsA.BeatIntoShape) {
                        var5.applyPowers();
                    }
                }
            }
        }

        @Override
        public void applyPowers() {
            super.applyPowers();
            this.syncForgeText(BattleHooks.HitCounts.max());
        }

        @Override
        public void calculateCardDamage(AbstractMonster var1) {
            super.calculateCardDamage(var1);
            this.syncForgeText(var1 == null ? BattleHooks.HitCounts.max() : BattleHooks.HitCounts.get(var1));
        }

        private void syncForgeText(int var1) {
            if (this.shownHits != var1) {
                this.shownHits = var1;
                this.initializeDescription();
            }
        }

        private static boolean inCombat() {
            AbstractRoom var0 = AbstractDungeon.getCurrRoom();
            return var0 != null && var0.phase == RoomPhase.COMBAT;
        }

        @Override
        protected String extraDescription() {
            if (!inCombat()) {
                return "";
            } else {
                int var1 = this.shownHits < 0 ? BattleHooks.HitCounts.max() : this.shownHits;
                return RegentCard.isZh()
                    ? " NL 本回合已击中 " + var1 + " 次，本次铸造 " + this.magicNumber * (1 + var1) + " 。"
                    : " NL Hit " + var1 + (var1 == 1 ? " time" : " times") + " this turn — Forges " + this.magicNumber * (1 + var1) + ".";
            }
        }
    }

    public static class CollisionCourse extends RegentCard {
        public static final String ID = RegentMod.makeID("CollisionCourse");

        public CollisionCourse() {
            super(ID, 0, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON, "collision_course");
            this.setDamage(10, 4);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            this.addToBot(new MakeTempCardInHandAction(new Tokens.Debris(), 1));
            RelicHooks.onCardGenerated();
        }
    }

    public static class CrescentSpear extends RegentCard {
        public static final String ID = RegentMod.makeID("CrescentSpear");

        public CrescentSpear() {
            super(ID, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON, "crescent_spear");
            this.setDamage(8, 0);
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void applyPowers() {
            super.applyPowers();
            int var1 = StarCards.countOwned();
            if (var1 > 0) {
                this.damage = this.damage + this.magicNumber * var1;
                this.isDamageModified = true;
            }

            this.initializeDescription();
        }

        @Override
        public void calculateCardDamage(AbstractMonster var1) {
            super.calculateCardDamage(var1);
            int var2 = StarCards.countOwned();
            if (var2 > 0) {
                this.damage = this.damage + this.magicNumber * var2;
                this.isDamageModified = true;
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class HeavenlyDrill extends RegentCard {
        public static final String ID = RegentMod.makeID("HeavenlyDrill");

        public HeavenlyDrill() {
            super(ID, -1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.RARE, "heavenly_drill");
            this.setDamage(8, 2);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            int var3 = Math.max(0, this.energyOnUse);
            if (var1.hasRelic("Chemical X")) {
                var3 += 2;
                var1.getRelic("Chemical X").flash();
            }

            if (!this.freeToPlayOnce && !this.isInAutoplay) {
                var1.energy.use(EnergyPanel.totalCount);
            }

            if (var3 >= 4) {
                var3 *= 2;
            }

            for (int var4 = 0; var4 < var3; var4++) {
                if (var2 != null) {
                    this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
                }
            }
        }
    }

    public static class KinglyKick extends RegentCard {
        public static final String ID = RegentMod.makeID("KinglyKick");

        public KinglyKick() {
            super(ID, 4, CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON, "kingly_kick");
            this.setDamage(27, 8);
            this.initializeDescription();
        }

        @Override
        public void triggerWhenDrawn() {
            super.triggerWhenDrawn();
            if (this.cost > 0) {
                this.cost--;
                this.isCostModified = true;
            }

            this.setCostForTurn(this.cost);
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class KinglyPunch extends RegentCard {
        public static final String ID = RegentMod.makeID("KinglyPunch");

        public KinglyPunch() {
            super(ID, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON, "kingly_punch");
            this.setDamage(8, 2);
            this.setMagic(4, 2);
            this.initializeDescription();
        }

        @Override
        public void triggerWhenDrawn() {
            super.triggerWhenDrawn();
            this.baseDamage = this.baseDamage + this.magicNumber;
            this.applyPowers();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class KnockoutBlow extends RegentCard {
        public static final String ID = RegentMod.makeID("KnockoutBlow");

        public KnockoutBlow() {
            super(ID, 3, CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON, "knockout_blow");
            this.setDamage(30, 8);
            this.setMagic(5, 0);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, final AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
                this.addToBot(new AbstractGameAction() {
                    @Override
                    public void update() {
                        if (var2.isDying || var2.currentHealth <= 0) {
                            Stars.gain(KnockoutBlow.this.magicNumber);
                        }

                        this.isDone = true;
                    }
                });
            }
        }
    }

    public static class MakeItSo extends RegentCard {
        public static final String ID = RegentMod.makeID("MakeItSo");

        public MakeItSo() {
            super(ID, 0, CardType.ATTACK, CardTarget.ENEMY, CardRarity.RARE, "make_it_so");
            this.setDamage(6, 3);
            this.setMagic(3, 0);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class Patter extends RegentCard {
        public static final String ID = RegentMod.makeID("Patter");

        public Patter() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.COMMON, "patter");
            this.setBlock(8, 2);
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new GainBlockAction(var1, var1, this.block));
            this.addToBot(new ApplyPowerAction(var1, var1, new VigorPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Terraforming extends RegentCard {
        public static final String ID = RegentMod.makeID("Terraforming");

        public Terraforming() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON, "terraforming");
            this.setMagic(7, 3);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new VigorPower(var1, this.magicNumber), this.magicNumber));
        }
    }
}
