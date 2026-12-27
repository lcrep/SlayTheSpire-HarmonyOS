package sts2regent.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTags;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.cards.DamageInfo.DamageType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase;
import java.util.ArrayList;
import sts2regent.powers.NextTurnPower;
import sts2regent.powers.RegentPowers;
import sts2regent.powers.RetainHandPower;
import sts2regent.relics.RelicHooks;
import sts2regent.relics.VitruvianMinion;
import sts2regent.util.BattleHooks;
import sts2regent.util.BladeState;
import sts2regent.util.Forge;
import sts2regent.util.Stars;

public class SpecCard extends RegentCard {
    public static final int T_ATTACK = 0;
    public static final int T_SKILL = 1;
    public static final int T_POWER = 2;
    public static final int R_BASIC = 0;
    public static final int R_COMMON = 1;
    public static final int R_UNCOMMON = 2;
    public static final int R_RARE = 3;
    public static final int R_SPECIAL = 4;
    public static final int G_ENEMY = 0;
    public static final int G_ALL_ENEMY = 1;
    public static final int G_SELF = 2;
    public static final int G_RANDOM_ENEMY = 3;
    public static final int F_VULN_ALL = 1;
    public static final int F_WEAK_ALL = 2;
    public static final int F_EXHAUST = 4;
    public static final int F_ETHEREAL = 8;
    public static final int F_INNATE = 16;
    public static final int F_RETAIN = 32;
    public static final int F_UNPLAYABLE = 64;
    public static final int F_ALLIES = 128;
    public static final int S_NONE = 0;
    public static final int S_BLADE_TO_HAND = 1;
    public static final int S_BLADE_DOUBLE = 2;
    public static final int S_PUT_ON_TOP = 3;
    public static final int S_RETURN_TO_HAND = 4;
    public static final int S_RANDOM_COLORLESS_1 = 5;
    public static final int S_PER_SKILL = 6;
    public static final int S_PER_STAR = 7;
    public static final int S_RANDOM_COLORLESS_3 = 8;
    public final SpecCard.Spec spec;
    private int lastShownCount = -1;

    public SpecCard(SpecCard.Spec var1) {
        super(var1.id, var1.cost, typeOf(var1.type), targetOf(var1.target), rarityOf(var1.rarity), snake(var1.id));
        this.spec = var1;
        if (var1.dmg > 0) {
            this.baseDamage = this.damage = var1.dmg;
            this.upDamage = var1.dmgUp;
        }

        if (var1.block > 0) {
            this.baseBlock = this.block = var1.block;
            this.upBlock = var1.blockUp;
        }

        if ((var1.flags & 4) != 0) {
            this.exhaust = true;
        }

        if ((var1.flags & 8) != 0) {
            this.isEthereal = true;
        }

        if ((var1.flags & 16) != 0) {
            this.isInnate = true;
        }

        if ((var1.flags & 32) != 0) {
            this.selfRetain = true;
        }

        if ((var1.flags & 64) != 0) {
            this.cost = -2;
        }

        if (var1.stars > 0 || var1.forge > 0 || var1.draw > 0 || var1.energy > 0) {
            this.baseMagicNumber = this.magicNumber = Math.max(
                1, var1.stars > 0 ? var1.stars : (var1.forge > 0 ? var1.forge : (var1.draw > 0 ? var1.draw : var1.energy))
            );
        }

        this.syncKeywords();
        this.seedExtraGreenMarks(var1.id);
        this.computeGreenFlags();
        if ("StrikeRegent".equals(var1.id)) {
            this.tags.add(CardTags.STRIKE);
            this.tags.add(CardTags.STARTER_STRIKE);
        } else if ("DefendRegent".equals(var1.id)) {
            this.tags.add(CardTags.STARTER_DEFEND);
        }

        this.initializeDescription();
    }

    private void seedExtraGreenMarks(String var1) {
        if (var1 != null) {
            if ("Resonance".equals(var1)) {
                this.addGreenMark("2");
            }

            if ("CelestialMight".equals(var1)) {
                this.addGreenMark("4");
            }

            if ("BundleOfJoy".equals(var1)) {
                this.addGreenMark("4");
            }

            if ("CrushUnder".equals(var1)) {
                this.addGreenMark("2");
            }

            if ("DyingStar".equals(var1)) {
                this.addGreenMark("11");
            }

            if ("Glitterstream".equals(var1)) {
                this.addGreenMark("7");
            }

            if ("GuidingStar".equals(var1)) {
                this.addGreenMark("3");
            }

            if ("Supermassive".equals(var1)) {
                this.addGreenMark("4");
            }

            if ("Convergence".equals(var1)) {
                if (this.extraGreenLines == null) {
                    this.extraGreenLines = new ArrayList<>();
                }

                if (!this.extraGreenLines.contains("并抽 1 张牌")) {
                    this.extraGreenLines.add("并抽 1 张牌");
                }

                if (!this.extraGreenLines.contains("Draw 1 card")) {
                    this.extraGreenLines.add("Draw 1 card");
                }
            }
        }
    }

    private void addGreenMark(String var1) {
        if (var1 != null && !var1.isEmpty()) {
            if (this.upgradeGreenMarks == null) {
                this.upgradeGreenMarks = new ArrayList<>();
            }

            if (!this.upgradeGreenMarks.contains(var1)) {
                this.upgradeGreenMarks.add(var1);
            }
        }
    }

    private void computeGreenFlags() {
        SpecCard.Spec var1 = this.spec;
        if (var1 != null) {
            boolean var2 = (var1.flags & 32) != 0;
            boolean var3 = (var1.flags & 16) != 0;
            boolean var4 = (var1.flags & 8) != 0;
            boolean var5 = (var1.flags & 4) != 0;
            boolean var6 = var2;
            boolean var7 = var3;
            boolean var9 = var5;
            if ("BigBang".equals(var1.id)) {
                var7 = true;
            }

            if ("KnowThyPlace".equals(var1.id)) {
                var9 = false;
            }

            if ("RoyalGamble".equals(var1.id)) {
                var6 = true;
            }

            this.greenRetain = !var2 && var6;
            this.greenInnate = !var3 && var7;
            this.greenEthereal = !var4 && var4;
            this.greenExhaust = !var5 && var9;
        }
    }

    private static String snake(String var0) {
        StringBuilder var1 = new StringBuilder();

        for (char var5 : var0.toCharArray()) {
            if (Character.isUpperCase(var5)) {
                if (var1.length() > 0) {
                    var1.append('_');
                }

                var1.append(Character.toLowerCase(var5));
            } else {
                var1.append(var5);
            }
        }

        return var1.toString();
    }

    private static CardType typeOf(int var0) {
        switch (var0) {
            case 0:
                return CardType.ATTACK;
            case 2:
                return CardType.POWER;
            default:
                return CardType.SKILL;
        }
    }

    private static CardRarity rarityOf(int var0) {
        switch (var0) {
            case 0:
                return CardRarity.BASIC;
            case 1:
                return CardRarity.COMMON;
            case 2:
                return CardRarity.UNCOMMON;
            case 3:
            default:
                return CardRarity.RARE;
            case 4:
                return CardRarity.SPECIAL;
        }
    }

    private static CardTarget targetOf(int var0) {
        switch (var0) {
            case 1:
                return CardTarget.ALL_ENEMY;
            case 2:
                return CardTarget.SELF;
            case 3:
                return CardTarget.ENEMY;
            default:
                return CardTarget.ENEMY;
        }
    }

    private int up(int var1, int var2) {
        return this.upgraded ? var1 + var2 : var1;
    }

    private int perCardValue() {
        return this.spec.perCard + (this.upgraded ? this.spec.special2up : 0);
    }

    private static int[] allEnemyMatrix(AbstractPlayer var0, int var1, DamageType var2) {
        ArrayList var3 = AbstractDungeon.getMonsters().monsters;
        int[] var4 = new int[var3.size()];

        for (int var5 = 0; var5 < var3.size(); var5++) {
            AbstractMonster var6 = (AbstractMonster)var3.get(var5);
            float var7 = var1;

            for (AbstractPower var9 : var6.powers) {
                var7 = var9.atDamageReceive(var7, var2);
            }

            for (AbstractPower var12 : var0.powers) {
                var7 = var12.atDamageFinalGive(var7, var2);
            }

            for (AbstractPower var13 : var6.powers) {
                var7 = var13.atDamageFinalReceive(var7, var2);
            }

            var4[var5] = Math.max(0, (int)var7);
        }

        return var4;
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        if (this.spec.perCard > 0) {
            int var1 = BattleHooks.CardsMadeThisCombat.count;
            if (var1 > 0) {
                this.damage = this.damage + this.perCardValue() * var1;
            }

            this.refreshCounterText();
        }
    }

    @Override
    public void calculateCardDamage(AbstractMonster var1) {
        super.calculateCardDamage(var1);
        if (this.spec.perCard > 0) {
            int var2 = BattleHooks.CardsMadeThisCombat.count;
            if (var2 > 0) {
                this.damage = this.damage + this.perCardValue() * var2;
            }
        }
    }

    private void refreshCounterText() {
        int var1 = BattleHooks.CardsMadeThisCombat.count;
        if (var1 != this.lastShownCount) {
            this.lastShownCount = var1;
            this.initializeDescription();
        }
    }

    private static boolean inCombat() {
        AbstractRoom var0 = AbstractDungeon.getCurrRoom();
        return var0 != null && var0.phase == RoomPhase.COMBAT;
    }

    @Override
    protected String extraDescription() {
        SpecCard.Spec var1 = this.spec;
        if (var1 != null && var1.perCard > 0 && inCombat()) {
            int var2 = BattleHooks.CardsMadeThisCombat.count;
            boolean var3 = RegentCard.isZh();
            if (var2 <= 0) {
                return var3 ? " NL 本场已累计 +0 伤害 。" : " NL +0 damage accumulated this combat.";
            } else {
                return var3
                    ? " NL 本场已生成 " + var2 + " 张牌，累计 +" + this.perCardValue() * var2 + " 伤害 。"
                    : " NL " + var2 + (var2 == 1 ? " card" : " cards") + " created this combat — +" + this.perCardValue() * var2 + " damage.";
            }
        } else {
            return "";
        }
    }

    @Override
    public void use(AbstractPlayer var1, AbstractMonster var2) {
        this.payStarCost();
        SpecCard.Spec var3 = this.spec;
        int var4 = VitruvianMinion.applies(this) ? this.damage * 2 : this.damage;
        int var5 = VitruvianMinion.applies(this) ? this.block * 2 : this.block;
        int var6 = this.up(var3.hits, var3.hitsUp);
        if (var3.special == 6) {
            var6 = Math.max(0, BattleHooks.SkillsPlayedThisTurn.count);
        } else if (var3.special == 7) {
            var6 = Math.max(0, BattleHooks.StarsGainedThisTurn.count);
        }

        if ("Stardust".equals(var3.id)) {
            int var7 = Stars.amount();
            if (var7 > 0 && !this.isStarFree(var1)) {
                Stars.spend(var7);
            }

            if (var1.hasRelic("Chemical X")) {
                var7 += 2;
                var1.getRelic("Chemical X").flash();
            }

            var6 = var7;
        }

        if (this.baseDamage > 0 && var6 > 0) {
            boolean var11 = var3.target == 1;

            for (int var8 = 0; var8 < var6; var8++) {
                if (var11) {
                    this.addToBot(
                        new DamageAllEnemiesAction(var1, allEnemyMatrix(var1, var4, this.damageTypeForTurn), this.damageTypeForTurn, RegentCard.fx(this))
                    );
                } else if (var3.target == 3) {
                    AbstractMonster var9 = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
                    if (var9 != null) {
                        this.addToBot(new DamageAction(var9, new DamageInfo(var1, var4, this.damageTypeForTurn), RegentCard.fx(this)));
                    }
                } else if (var2 != null) {
                    this.addToBot(new DamageAction(var2, new DamageInfo(var1, var4, this.damageTypeForTurn), RegentCard.fx(this)));
                }
            }
        }

        if (var3.block > 0) {
            this.addToBot(new GainBlockAction(var1, var1, var5));
        }

        if (var3.stars > 0) {
            Stars.gain(this.up(var3.stars, var3.starsUp));
        }

        if (var3.forge > 0) {
            Forge.forge(this.up(var3.forge, var3.forgeUp));
        }

        if (var3.draw > 0) {
            this.addToBot(new DrawCardAction(var1, this.up(var3.draw, var3.drawUp)));
        }

        if (var3.energy > 0) {
            this.addToBot(new GainEnergyAction(this.up(var3.energy, var3.energyUp)));
        }

        if (var3.vuln > 0) {
            if ((var3.flags & 1) != 0) {
                for (AbstractMonster var17 : AbstractDungeon.getMonsters().monsters) {
                    if (!var17.isDeadOrEscaped()) {
                        this.addToBot(
                            new ApplyPowerAction(
                                var17, var1, new VulnerablePower(var17, this.up(var3.vuln, var3.vulnUp), false), this.up(var3.vuln, var3.vulnUp)
                            )
                        );
                    }
                }
            } else if (var2 != null) {
                this.addToBot(
                    new ApplyPowerAction(var2, var1, new VulnerablePower(var2, this.up(var3.vuln, var3.vulnUp), false), this.up(var3.vuln, var3.vulnUp))
                );
            }
        }

        if (var3.weak > 0) {
            if ((var3.flags & 2) != 0) {
                for (AbstractMonster var18 : AbstractDungeon.getMonsters().monsters) {
                    if (!var18.isDeadOrEscaped()) {
                        this.addToBot(
                            new ApplyPowerAction(var18, var1, new WeakPower(var18, this.up(var3.weak, var3.weakUp), false), this.up(var3.weak, var3.weakUp))
                        );
                    }
                }
            } else if (var2 != null) {
                this.addToBot(new ApplyPowerAction(var2, var1, new WeakPower(var2, this.up(var3.weak, var3.weakUp), false), this.up(var3.weak, var3.weakUp)));
            }
        }

        if (var3.strength > 0) {
            this.addToBot(
                new ApplyPowerAction(var1, var1, new StrengthPower(var1, this.up(var3.strength, var3.strengthUp)), this.up(var3.strength, var3.strengthUp))
            );
        }

        if (var3.strLossAll > 0) {
            int var14 = this.up(var3.strLossAll, var3.strLossAllUp);
            boolean var19 = "Resonance".equals(var3.id);

            for (AbstractMonster var10 : AbstractDungeon.getMonsters().monsters) {
                if (!var10.isDeadOrEscaped()) {
                    this.addToBot(new ApplyPowerAction(var10, var1, new StrengthPower(var10, -var14), -var14));
                }
            }

            if (!var19) {
                for (AbstractMonster var26 : AbstractDungeon.getMonsters().monsters) {
                    if (!var26.isDeadOrEscaped() && !var26.hasPower("Artifact")) {
                        this.addToBot(new ApplyPowerAction(var26, var1, new GainStrengthPower(var26, var14), var14));
                    }
                }
            }
        }

        if (var3.ntBlock > 0 || var3.ntDraw > 0 || var3.ntEnergy > 0 || var3.ntStars > 0) {
            this.addToBot(
                new ApplyPowerAction(
                    var1,
                    var1,
                    new NextTurnPower(
                        var1,
                        this.up(var3.ntBlock, var3.ntBlockUp),
                        this.up(var3.ntDraw, var3.ntDrawUp),
                        this.up(var3.ntEnergy, var3.ntEnergyUp),
                        this.up(var3.ntStars, var3.ntStarsUp)
                    ),
                    1
                )
            );
        }

        if (var3.retainHand > 0) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RetainHandPower(var1), 1));
        }

        switch (var3.special) {
            case 1:
                ArrayList<SovereignBlade> var16 = BladeState.allBlades(true);
                AbstractPlayer var21 = AbstractDungeon.player;

                for (SovereignBlade var28 : var16) {
                    if (!var21.hand.contains(var28)) {
                        if (var21.drawPile.contains(var28)) {
                            var21.drawPile.moveToHand(var28);
                        } else if (var21.discardPile.contains(var28)) {
                            var21.discardPile.moveToHand(var28);
                        } else if (var21.exhaustPile.contains(var28)) {
                            var21.exhaustPile.moveToHand(var28);
                        } else if (var21.limbo.contains(var28)) {
                            var21.limbo.moveToHand(var28);
                        }
                    }
                }

                var21.hand.refreshHandLayout();
                break;
            case 2:
                if (var2 != null) {
                    this.addToBot(new ApplyPowerAction(var2, var1, new RegentPowers.ConquerorMarkPower(var2), 1));
                }
            case 3:
            case 6:
            case 7:
            default:
                break;
            case 4:
                this.returnToHand = true;
                break;
            case 5:
            case 8:
                int var15 = var3.special == 8 ? (this.upgraded ? 3 + var3.special2up : 3) : 1;
                boolean var20 = this.upgraded && var3.special == 5;

                for (int var24 = 0; var24 < var15; var24++) {
                    AbstractCard var27 = AbstractDungeon.returnTrulyRandomColorlessCardInCombat(AbstractDungeon.cardRandomRng).makeCopy();
                    if (var20) {
                        var27.upgrade();
                    }

                    this.addToBot(new MakeTempCardInHandAction(var27, 1));
                    RelicHooks.onCardGenerated();
                }
        }
    }

    @Override
    public void triggerOnEndOfPlayerTurn() {
        boolean var1 = this.isEthereal;
        super.triggerOnEndOfPlayerTurn();
        if (var1 && AbstractDungeon.player != null && AbstractDungeon.player.hand.contains(this)) {
            this.addToTop(new ExhaustSpecificCardAction(this, AbstractDungeon.player.hand));
        }
    }

    @Override
    public AbstractCard makeCopy() {
        SpecCard var1 = new SpecCard(this.spec);
        if (this.upgraded) {
            var1.upgrade();
        }

        return var1;
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            boolean var1 = this.selfRetain;
            boolean var2 = this.isInnate;
            boolean var3 = this.isEthereal;
            boolean var4 = this.exhaust;
            int var5 = this.baseDamage;
            int var6 = this.baseBlock;
            int var7 = this.baseMagicNumber;
            this.upgradeName();
            if (this.spec.dmg > 0 && this.spec.dmgUp != 0) {
                this.upgradeDamage(this.spec.dmgUp);
            }

            if (this.spec.block > 0) {
                this.upgradeBlock(this.spec.blockUp);
            }

            int var8 = 0;
            if (this.spec.stars > 0) {
                var8 = this.spec.starsUp;
            } else if (this.spec.forge > 0) {
                var8 = this.spec.forgeUp;
            } else if (this.spec.draw > 0) {
                var8 = this.spec.drawUp;
            } else if (this.spec.energy > 0) {
                var8 = this.spec.energyUp;
            }

            if (var8 != 0) {
                this.upgradeMagicNumber(var8);
            }

            if ("BigBang".equals(this.spec.id)) {
                this.isInnate = true;
            }

            if ("KnowThyPlace".equals(this.spec.id)) {
                this.exhaust = false;
            }

            if ("RoyalGamble".equals(this.spec.id)) {
                this.selfRetain = true;
            }

            if ("SevenStars".equals(this.spec.id)) {
                this.upgradeBaseCost(1);
            }

            this.greenRetain = !var1 && this.selfRetain;
            this.greenInnate = !var2 && this.isInnate;
            this.greenEthereal = !var3 && this.isEthereal;
            this.greenExhaust = !var4 && this.exhaust;
            this.computeGreenFlags();
            this.syncKeywords();
            CardStrings var9 = CardCrawlGame.languagePack.getCardStrings(this.cardID);
            String var10 = this.origDesc;
            boolean var11 = false;
            if (var9 != null && var9.UPGRADE_DESCRIPTION != null && !var9.UPGRADE_DESCRIPTION.isEmpty()) {
                var10 = var9.UPGRADE_DESCRIPTION;
                var11 = true;
            }

            if (this.upgradeGreenMarks == null) {
                this.upgradeGreenMarks = new ArrayList<>();
            }

            this.upgradeGreenMarks.clear();
            this.seedExtraGreenMarks(this.spec.id);
            var10 = markUpgrade(var10, var11, var5, this.baseDamage, var6, this.baseBlock, var7, this.baseMagicNumber, this.upgradeGreenMarks);
            if ("Quasar".equals(this.spec.id)) {
                this.upgradeGreenMarks.add("升级过的");
            }

            this.origDesc = var10;
            this.rawDescription = var10;
            this.initializeDescription();
            this.displayUpgrades();
        }
    }

    public static class PlayedCardMoveAction extends AbstractGameAction {
        private final AbstractCard card;
        private final boolean toDrawTop;

        public PlayedCardMoveAction(AbstractCard var1, boolean var2) {
            this.card = var1;
            this.toDrawTop = var2;
            this.duration = 0.1F;
        }

        @Override
        public void update() {
            AbstractPlayer var1 = AbstractDungeon.player;
            if (var1 != null && this.card != null) {
                var1.hand.group.remove(this.card);
                var1.discardPile.group.remove(this.card);
                var1.limbo.group.remove(this.card);
                var1.exhaustPile.group.remove(this.card);
                if (this.toDrawTop) {
                    var1.drawPile.addToTop(this.card);
                    var1.drawPile.refreshHandLayout();
                } else {
                    var1.hand.addToHand(this.card);
                    var1.hand.refreshHandLayout();
                }

                this.card.setAngle(0.0F);
                this.card.lighten(false);
                this.card.drawScale = 0.12F;
                this.card.targetDrawScale = 0.75F;
            }

            this.isDone = true;
        }
    }

    public static class Spec {
        public String id;
        public int cost;
        public int type;
        public int rarity;
        public int target;
        public int dmg;
        public int dmgUp;
        public int hits;
        public int hitsUp;
        public int block;
        public int blockUp;
        public int stars;
        public int starsUp;
        public int forge;
        public int forgeUp;
        public int draw;
        public int drawUp;
        public int energy;
        public int energyUp;
        public int vuln;
        public int vulnUp;
        public int weak;
        public int weakUp;
        public int strength;
        public int strengthUp;
        public int strLossAll;
        public int flags;
        public int special;
        public int special2up;
        public int strLossAllUp;
        public int ntBlock;
        public int ntBlockUp;
        public int ntDraw;
        public int ntDrawUp;
        public int ntEnergy;
        public int ntEnergyUp;
        public int ntStars;
        public int ntStarsUp;
        public int retainHand;
        public int perCard;

        public Spec(
            String var1,
            int var2,
            int var3,
            int var4,
            int var5,
            int var6,
            int var7,
            int var8,
            int var9,
            int var10,
            int var11,
            int var12,
            int var13,
            int var14,
            int var15,
            int var16,
            int var17,
            int var18,
            int var19,
            int var20,
            int var21,
            int var22,
            int var23,
            int var24,
            int var25,
            int var26,
            int var27,
            int var28,
            int var29,
            int var30,
            int var31,
            int var32,
            int var33,
            int var34,
            int var35,
            int var36,
            int var37,
            int var38,
            int var39,
            int var40
        ) {
            this.id = var1;
            this.cost = var2;
            this.type = var3;
            this.rarity = var4;
            this.target = var5;
            this.dmg = var6;
            this.dmgUp = var7;
            this.hits = var8;
            this.hitsUp = var9;
            this.block = var10;
            this.blockUp = var11;
            this.stars = var12;
            this.starsUp = var13;
            this.forge = var14;
            this.forgeUp = var15;
            this.draw = var16;
            this.drawUp = var17;
            this.energy = var18;
            this.energyUp = var19;
            this.vuln = var20;
            this.vulnUp = var21;
            this.weak = var22;
            this.weakUp = var23;
            this.strength = var24;
            this.strengthUp = var25;
            this.strLossAll = var26;
            this.flags = var27;
            this.special = var28;
            this.special2up = var29;
            this.strLossAllUp = var30;
            this.ntBlock = var31;
            this.ntBlockUp = var32;
            this.ntDraw = var33;
            this.ntDrawUp = var34;
            this.ntEnergy = var35;
            this.ntEnergyUp = var36;
            this.ntStars = var37;
            this.ntStarsUp = var38;
            this.retainHand = var39;
            this.perCard = var40;
        }
    }
}
