package sts2regent.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import sts2regent.RegentMod;
import sts2regent.powers.PlatingPower;
import sts2regent.powers.RegentPowers;
import sts2regent.util.Forge;

public class MoreCardsB {
    private MoreCardsB() {
    }

    public static class Arsenal extends RegentCard {
        public static final String ID = RegentMod.makeID("Arsenal");

        public Arsenal() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "arsenal");
            this.setMagic(1, 0);
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                this.upgradeName();
                this.isInnate = true;
                this.greenInnate = true;
                this.syncKeywords();
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.CardGenStrengthPower(var1, 1), 1));
        }
    }

    public static class BlackHole extends RegentCard {
        public static final String ID = RegentMod.makeID("BlackHole");

        public BlackHole() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "black_hole");
            this.setMagic(3, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.StarTriggerDamagePower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Bombardment extends RegentCard {
        public static final String ID = RegentMod.makeID("Bombardment");

        public Bombardment() {
            super(ID, 3, CardType.ATTACK, CardTarget.ENEMY, CardRarity.RARE, "bombardment");
            this.setDamage(18, 6);
            this.exhaust = true;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }
        }
    }

    public static class ChildOfTheStars extends RegentCard {
        public static final String ID = RegentMod.makeID("ChildOfTheStars");

        public ChildOfTheStars() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "child_of_the_stars");
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.StarSpendBlockPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Furnace extends RegentCard {
        public static final String ID = RegentMod.makeID("Furnace");

        public Furnace() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "furnace");
            this.setMagic(5, 2);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.TurnStartPower(var1, "熔炉", "furnace", 0, 0, this.magicNumber, 0, 0), 1));
        }
    }

    public static class Genesis extends RegentCard {
        public static final String ID = RegentMod.makeID("Genesis");

        public Genesis() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "genesis");
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                super.upgrade();
                this.isInnate = true;
                this.greenInnate = true;
                this.syncKeywords();
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.TurnStartPower(var1, "创世纪", "genesis", 0, this.magicNumber, 0, 0, 0), 1));
        }
    }

    public static class IAmInvincible extends RegentCard {
        public static final String ID = RegentMod.makeID("IAmInvincible");

        public IAmInvincible() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.RARE, "i_am_invincible");
            this.setBlock(10, 3);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new GainBlockAction(var1, var1, this.block));
        }
    }

    public static class MonarchsGaze extends RegentCard {
        public static final String ID = RegentMod.makeID("MonarchsGaze");

        public MonarchsGaze() {
            super(ID, 2, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "monarchs_gaze");
            this.setMagic(1, 0);
            this.setCostUp(1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.AttackStrengthLossPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Monologue extends RegentCard {
        public static final String ID = RegentMod.makeID("Monologue");

        public Monologue() {
            super(ID, 0, CardType.SKILL, CardTarget.SELF, CardRarity.COMMON, "monologue");
            this.setMagic(1, 0);
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                this.upgradeName();
                this.selfRetain = true;
                this.greenRetain = true;
                CardStrings var1 = CardCrawlGame.languagePack.getCardStrings(ID);
                if (var1 != null && var1.UPGRADE_DESCRIPTION != null && !var1.UPGRADE_DESCRIPTION.isEmpty()) {
                    this.setBaseDescription(var1.UPGRADE_DESCRIPTION);
                }

                this.syncKeywords();
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.CardPlayedStrengthPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class NeutronAegis extends RegentCard {
        public static final String ID = RegentMod.makeID("NeutronAegis");

        public NeutronAegis() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "neutron_aegis");
            this.setMagic(8, 3);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            this.addToBot(new ApplyPowerAction(var1, var1, new PlatingPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Orbit extends RegentCard {
        public static final String ID = RegentMod.makeID("Orbit");

        public Orbit() {
            super(ID, 2, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "orbit");
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                this.upgradeName();
                this.upgradeBaseCost(1);
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.OrbitPower(var1), 1));
        }
    }

    public static class PaleBlueDot extends RegentCard {
        public static final String ID = RegentMod.makeID("PaleBlueDot");

        public PaleBlueDot() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "pale_blue_dot");
            this.setMagic(1, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.PaleBlueDotPower(var1, this.magicNumber, 5), 1));
        }
    }

    public static class Parry extends RegentCard {
        public static final String ID = RegentMod.makeID("Parry");

        public Parry() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "parry");
            this.setMagic(10, 4);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.ParryPower(var1, this.magicNumber), this.magicNumber));
            this.flash();
        }
    }

    public static class PillarOfCreation extends RegentCard {
        public static final String ID = RegentMod.makeID("PillarOfCreation");

        public PillarOfCreation() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "pillar_of_creation");
            this.setMagic(5, 2);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.CardGenBlockPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Reflect extends RegentCard {
        public static final String ID = RegentMod.makeID("Reflect");

        public Reflect() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON, "reflect");
            this.setBlock(17, 4);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            this.addToBot(new GainBlockAction(var1, var1, this.block));
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.ReflectPower(var1), 1));
        }
    }

    public static class Royalties extends RegentCard {
        public static final String ID = RegentMod.makeID("Royalties");

        public Royalties() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "royalties");
            this.setMagic(30, 10);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.RoyaltiesPower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class SeekingEdge extends RegentCard {
        public static final String ID = RegentMod.makeID("SeekingEdge");

        public SeekingEdge() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "seeking_edge");
            this.setMagic(7, 4);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.SeekingEdgePower(var1), 1));
            Forge.forge(this.magicNumber);
        }
    }

    public static class SpectrumShift extends RegentCard {
        public static final String ID = RegentMod.makeID("SpectrumShift");

        public SpectrumShift() {
            super(ID, 2, CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON, "spectrum_shift");
            this.setMagic(1, 0);
            this.setCostUp(1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.TurnStartPower(var1, "光谱偏移", "spectrum_shift", 0, 0, 0, 0, this.magicNumber), 1));
        }
    }

    public static class SwordSage extends RegentCard {
        public static final String ID = RegentMod.makeID("SwordSage");

        public SwordSage() {
            super(ID, 2, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "sword_sage");
            this.setMagic(1, 0);
            this.setCostUp(1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.SwordSagePower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class TheSealedThrone extends RegentCard {
        public static final String ID = RegentMod.makeID("TheSealedThrone");

        public TheSealedThrone() {
            super(ID, 0, CardType.POWER, CardTarget.SELF, CardRarity.SPECIAL, "the_sealed_throne");
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                this.upgradeName();
                this.isInnate = true;
                this.greenInnate = true;
                this.syncKeywords();
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.CardPlayedStarsPower(var1, 1), 1));
        }
    }

    public static class Tyranny extends RegentCard {
        public static final String ID = RegentMod.makeID("Tyranny");

        public Tyranny() {
            super(ID, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "tyranny");
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                this.upgradeName();
                this.isInnate = true;
                this.greenInnate = true;
                this.syncKeywords();
                this.initializeDescription();
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.TyrannyPower(var1), 1));
        }
    }

    public static class VoidForm extends RegentCard {
        public static final String ID = RegentMod.makeID("VoidForm");

        public VoidForm() {
            super(ID, 3, CardType.POWER, CardTarget.SELF, CardRarity.RARE, "void_form");
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.VoidFormPower(var1, this.magicNumber), this.magicNumber));
            this.addToBot(new PressEndTurnButtonAction());
        }
    }
}
