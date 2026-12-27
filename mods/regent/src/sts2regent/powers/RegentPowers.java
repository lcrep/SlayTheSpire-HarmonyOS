package sts2regent.powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.ExhaustAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.DamageInfo.DamageType;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.AbstractPower.PowerType;
import java.util.ArrayList;
import sts2regent.RegentMod;
import sts2regent.relics.RelicHooks;
import sts2regent.util.BladeState;
import sts2regent.util.Forge;
import sts2regent.util.L;
import sts2regent.util.Select;
import sts2regent.util.Stars;

public final class RegentPowers {
    public static final String[] ICONS = new String[]{
        "arsenal",
        "black_hole",
        "child_of_the_stars",
        "conqueror",
        "foregone_conclusion",
        "furnace",
        "genesis",
        "monarchs_gaze",
        "monologue",
        "orbit",
        "pale_blue_dot",
        "parry",
        "pillar_of_creation",
        "reflect",
        "royalties",
        "seeking_edge",
        "spectrum_shift",
        "sword_sage",
        "the_sealed_throne",
        "tyranny",
        "void_form",
        "stars",
        "retain_hand",
        "next_turn_block",
        "next_turn_draw",
        "next_turn_energy",
        "next_turn_star"
    };

    private static String enName(String var0) {
        if (var0 == null) {
            return "";
        } else {
            switch (var0) {
                case "群星之子":
                    return "Child of the Stars";
                case "黑洞":
                    return "Black Hole";
                case "武器库":
                    return "Arsenal";
                case "创世之柱":
                    return "Pillar of Creation";
                case "王之凝视":
                    return "Monarch's Gaze";
                case "独白":
                    return "Monologue";
                case "封印王座":
                    return "The Sealed Throne";
                case "暗淡蓝点":
                    return "Pale Blue Dot";
                case "倒映":
                    return "Reflect";
                case "虚空形态":
                    return "Void Form";
                case "王国资产":
                    return "Royalties";
                case "征服":
                    return "Conqueror";
                case "环绕轨道":
                    return "Orbit";
                case "暴政":
                    return "Tyranny";
                case "既定事项":
                    return "Foregone Conclusion";
                case "招架":
                    return "Parry";
                case "追踪之刃":
                    return "Seeking Edge";
                case "剑圣":
                    return "Sword Sage";
                case "熔炉":
                    return "Furnace";
                case "创世纪":
                    return "Genesis";
                case "光谱偏移":
                    return "Spectrum Shift";
                case "覆甲":
                    return "Plating";
                case "辉星":
                    return "Stars";
                case "下回合":
                    return "Next Turn";
                default:
                    return var0;
            }
        }
    }

    private static void init(AbstractPower var0, String var1, String var2, AbstractCreature var3, int var4, String var5) {
        var0.name = L.s(var1, enName(var1));
        var0.ID = var2;
        var0.owner = var3;
        var0.amount = var4;
        Texture var6 = ImageMaster.loadImage(RegentMod.powerImage(var5));
        if (var6 != null) {
            var0.region48 = new AtlasRegion(var6, 0, 0, 32, 32);
        }

        Texture var7 = ImageMaster.loadImage(RegentMod.powerImage(var5 + "_large"));
        if (var7 != null) {
            var0.region128 = new AtlasRegion(var7, 0, 0, 128, 128);
        }

        var0.type = PowerType.BUFF;
    }

    public static void applyIcon(AbstractPower var0, String var1, String var2, AbstractCreature var3, int var4, String var5) {
        init(var0, var1, var2, var3, var4, var5);
    }

    public static void preload() {
        for (String var3 : ICONS) {
            ImageMaster.loadImage(RegentMod.powerImage(var3));
            ImageMaster.loadImage(RegentMod.powerImage(var3 + "_large"));
        }
    }

    private RegentPowers() {
    }

    public static class AttackStrengthLossPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("AttackStrengthLoss");

        public AttackStrengthLossPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "王之凝视", POWER_ID, var1, var2, "monarchs_gaze");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "每当你攻击敌人，该敌人在本回合失去 " + this.amount + " 点力量。", "Whenever you attack an enemy, it loses " + this.amount + " #yStrength this turn."
            );
        }

        @Override
        public void onAttack(DamageInfo var1, int var2, AbstractCreature var3) {
            if (var3 != null && var3 != this.owner) {
                if (var1.type == DamageType.NORMAL) {
                    this.flash();
                    this.addToBot(new ApplyPowerAction(var3, this.owner, new StrengthPower(var3, -this.amount), -this.amount));
                    if (!var3.hasPower("Artifact")) {
                        this.addToBot(new ApplyPowerAction(var3, this.owner, new GainStrengthPower(var3, this.amount), this.amount));
                    }
                }
            }
        }
    }

    public static class CardGenBlockPower extends AbstractPower implements RegentPowers.CardGenListener {
        public static final String POWER_ID = RegentMod.makeID("CardGenBlock");

        public CardGenBlockPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "创世之柱", POWER_ID, var1, var2, "pillar_of_creation");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("每当你生成一张牌，获得 " + this.amount + " 点格挡。", "Whenever you create a card, gain " + this.amount + " #yBlock.");
        }

        @Override
        public void onCardGenerated() {
            this.flash();
            this.addToBot(new GainBlockAction(this.owner, this.owner, this.amount));
        }
    }

    public interface CardGenListener {
        void onCardGenerated();
    }

    public static class CardGenStrengthPower extends AbstractPower implements RegentPowers.CardGenListener {
        public static final String POWER_ID = RegentMod.makeID("CardGenStrength");

        public CardGenStrengthPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "武器库", POWER_ID, var1, var2, "arsenal");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("每当你生成一张牌，获得 " + this.amount + " 点力量。", "Whenever you create a card, gain " + this.amount + " #yStrength.");
        }

        @Override
        public void onCardGenerated() {
            this.flash();
            this.addToBot(new ApplyPowerAction(this.owner, this.owner, new StrengthPower(this.owner, this.amount), this.amount));
        }
    }

    public static class CardPlayedStarsPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("CardPlayedStars");

        public CardPlayedStarsPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "封印王座", POWER_ID, var1, var2, "the_sealed_throne");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("你每打出一张牌，获得 " + this.amount + " 点辉星。", "Whenever you play a card, gain " + this.amount + " #yStars.");
        }

        @Override
        public void onUseCard(AbstractCard var1, UseCardAction var2) {
            Stars.gain(this.amount);
        }
    }

    public static class CardPlayedStrengthPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("CardPlayedStrength");

        public CardPlayedStrengthPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "独白", POWER_ID, var1, var2, "monologue");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "每当你在本回合打出卡牌时，在本回合获得 " + this.amount + " 点力量。", "Whenever you play a card this turn, gain " + this.amount + " #yStrength this turn."
            );
        }

        @Override
        public void onUseCard(AbstractCard var1, UseCardAction var2) {
            this.addToBot(new ApplyPowerAction(this.owner, this.owner, new StrengthPower(this.owner, this.amount), this.amount));
            this.addToBot(new ApplyPowerAction(this.owner, this.owner, new LoseStrengthPower(this.owner, this.amount), this.amount));
        }

        @Override
        public void atEndOfRound() {
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, this.ID));
        }
    }

    public static class ConquerorMarkPower extends AbstractPower {
        private static int SEQ = 0;

        public static boolean has(AbstractCreature var0) {
            if (var0 == null) {
                return false;
            } else {
                for (AbstractPower var2 : var0.powers) {
                    if (var2 instanceof RegentPowers.ConquerorMarkPower) {
                        return true;
                    }
                }

                return false;
            }
        }

        public ConquerorMarkPower(AbstractCreature var1) {
            RegentPowers.init(this, "征服", RegentMod.makeID("ConquerorMark") + "_" + ++SEQ, var1, 1, "conqueror");
            this.type = PowerType.DEBUFF;
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("君王之剑在本回合对该敌人造成双倍伤害。", "Your #ySovereign Blade deals double damage to this enemy this turn.");
        }

        @Override
        public void atEndOfRound() {
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, this.ID));
        }
    }

    public static class ForegonePower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("Foregone");

        public ForegonePower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "既定事项", POWER_ID, var1, var2, "foregone_conclusion");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "在你的下个回合开始时，从抽牌堆中选择 " + this.amount + " 张牌放入手牌。",
                "At the start of your next turn, choose " + this.amount + " cards from your draw pile and put them into your hand."
            );
        }

        @Override
        public void atStartOfTurnPostDraw() {
            final int var1 = this.amount;
            this.addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    if (AbstractDungeon.player != null) {
                        Select.grid(AbstractDungeon.player.drawPile, var1, false, L.s("选择要加入手牌的牌", "Choose a card to add to your hand"), new Select.Pick() {
                            @Override
                            public void picked(ArrayList<AbstractCard> var1x) {
                                for (AbstractCard var3 : var1x) {
                                    if (AbstractDungeon.player.drawPile.group.remove(var3)) {
                                        AbstractDungeon.player.hand.addToHand(var3);
                                    }
                                }

                                AbstractDungeon.player.hand.refreshHandLayout();
                            }
                        });
                    }

                    this.isDone = true;
                }
            });
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
        }
    }

    public static class OrbitPower extends AbstractPower {
        public static final String BASE_ID = RegentMod.makeID("Orbit");
        private static int seq = 0;
        private final int slot;
        private int spent = 0;

        public OrbitPower(AbstractCreature var1) {
            this.slot = ++seq;
            RegentPowers.init(this, "环绕轨道", BASE_ID + "_" + this.slot, var1, 4, "orbit");
            this.updateDescription();
        }

        private int left() {
            int var1 = this.spent % 4;
            return var1 == 0 ? 4 : 4 - var1;
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "你每花费 4 点能量，就获得 1 点能量。还需花费 " + this.left() + " 点能量。", "Whenever you spend 4 Energy, gain 1 Energy. " + this.left() + " Energy left."
            );
        }

        @Override
        public void onUseCard(AbstractCard var1, UseCardAction var2) {
            int var3 = var1.costForTurn;
            if (var3 < 0) {
                var3 = var1.energyOnUse;
            }

            if (var3 > 0) {
                int var4 = this.spent / 4;
                this.spent += var3;
                int var5 = this.spent / 4 - var4;
                this.amount = this.left();
                this.updateDescription();
                if (var5 > 0) {
                    this.flash();
                    this.addToBot(new GainEnergyAction(var5));
                }
            }
        }
    }

    public static class PaleBlueDotPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("PaleBlueDot");
        private final int draw;
        private final int threshold;
        private int played = 0;

        public PaleBlueDotPower(AbstractCreature var1, int var2, int var3) {
            RegentPowers.init(this, "暗淡蓝点", POWER_ID, var1, 1, "pale_blue_dot");
            this.draw = var2;
            this.threshold = var3;
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "如果你在一回合内打出了 " + this.threshold + " 张或更多牌，下回合开始时抽 " + this.draw + " 张牌。",
                "If you play " + this.threshold + " or more cards in a turn, draw " + this.draw + " cards at the start of your next turn."
            );
        }

        @Override
        public void onUseCard(AbstractCard var1, UseCardAction var2) {
            this.played++;
        }

        @Override
        public void atStartOfTurn() {
            if (this.played >= this.threshold) {
                this.flash();
                this.addToBot(new DrawCardAction(this.owner, this.draw));
            }

            this.played = 0;
        }
    }

    public static class ParryPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("Parry");

        public ParryPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "招架", POWER_ID, var1, var2, "parry");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("每打出一张 君王之剑 ，获得 " + this.amount + " 点 格挡 。", "Whenever you play your #ySovereign Blade, gain " + this.amount + " #yBlock.");
        }

        @Override
        public void onInitialApplication() {
            BladeState.parry = this.amount;
            BladeState.refreshAllBlades();
        }

        @Override
        public void stackPower(int var1) {
            super.stackPower(var1);
            BladeState.parry = this.amount;
            BladeState.refreshAllBlades();
        }

        @Override
        public void onRemove() {
            BladeState.parry = 0;
            BladeState.refreshAllBlades();
        }
    }

    public static class ReflectPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("Reflect");

        public ReflectPower(AbstractCreature var1) {
            RegentPowers.init(this, "倒映", POWER_ID, var1, 1, "reflect");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("被格挡的伤害会反弹到攻击者身上。", "Damage you #yBlock is reflected back at the attacker.");
        }

        @Override
        public void atStartOfTurn() {
            if (this.owner == AbstractDungeon.player) {
                this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, this.ID));
            }
        }
    }

    public static class RoyaltiesPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("Royalties");

        public RoyaltiesPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "王国资产", POWER_ID, var1, var2, "royalties");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("在战斗结束时，获得 " + this.amount + " 金币。", "At the end of combat, gain " + this.amount + " #yGold.");
        }

        @Override
        public void onVictory() {
            if (AbstractDungeon.player != null) {
                this.flash();
                AbstractDungeon.player.gainGold(this.amount);
            }
        }
    }

    public static class SeekingEdgePower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("SeekingEdgePower");

        public SeekingEdgePower(AbstractCreature var1) {
            RegentPowers.init(this, "追踪之刃", POWER_ID, var1, 1, "seeking_edge");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("你的 君王之剑 会对所有敌人造成伤害。", "Your #ySovereign Blade deals damage to ALL enemies.");
        }

        @Override
        public void onInitialApplication() {
            BladeState.seekingEdge = true;
            BladeState.retargetBlades(true);
        }

        @Override
        public void onRemove() {
            BladeState.seekingEdge = false;
            BladeState.retargetBlades(false);
        }
    }

    public static class StarSpendBlockPower extends AbstractPower implements Stars.Listener {
        public static final String POWER_ID = RegentMod.makeID("StarSpendBlock");

        public StarSpendBlockPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "群星之子", POWER_ID, var1, var2, "child_of_the_stars");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("每当你花费 1 点辉星，获得 " + this.amount + " 点格挡。", "Whenever you spend a Star, gain " + this.amount + " #yBlock.");
        }

        @Override
        public void onStarsSpent(int var1) {
            if (var1 > 0) {
                this.flash();
                this.addToBot(new GainBlockAction(this.owner, this.owner, var1 * this.amount));
            }
        }

        @Override
        public void onStarsGained(int var1) {
        }
    }

    public static class StarTriggerDamagePower extends AbstractPower implements Stars.Listener {
        public static final String POWER_ID = RegentMod.makeID("StarTriggerDamage");

        public StarTriggerDamagePower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "黑洞", POWER_ID, var1, var2, "black_hole");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s(
                "每当你花费或获得辉星，对所有敌人造成 " + this.amount + " 点伤害。", "Whenever you spend or gain Stars, deal " + this.amount + " damage to ALL enemies."
            );
        }

        @Override
        public void onStarsSpent(int var1) {
            if (var1 > 0) {
                this.flash();
                this.addToBot(new DamageAllEnemiesAction(this.owner, DamageInfo.createDamageMatrix(this.amount, true), DamageType.THORNS, AttackEffect.FIRE));
            }
        }

        @Override
        public void onStarsGained(int var1) {
            if (var1 > 0) {
                this.flash();
                this.addToBot(new DamageAllEnemiesAction(this.owner, DamageInfo.createDamageMatrix(this.amount, true), DamageType.THORNS, AttackEffect.FIRE));
            }
        }
    }

    public static class SwordSagePower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("SwordSagePower");

        public SwordSagePower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "剑圣", POWER_ID, var1, var2, "sword_sage");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("君王之剑 重放 " + this.amount + " 次。", "Your #ySovereign Blade has #yReplay " + this.amount + ".");
        }

        @Override
        public void onInitialApplication() {
            BladeState.replay = this.amount;
        }

        @Override
        public void stackPower(int var1) {
            super.stackPower(var1);
            BladeState.replay = this.amount;
        }

        @Override
        public void onRemove() {
            BladeState.replay = 0;
        }
    }

    public static class TurnStartPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("TurnStart");
        private static int SEQ = 0;
        private final int block;
        private final int stars;
        private final int forge;
        private final int draw;
        private final int colorless;

        public TurnStartPower(AbstractCreature var1, String var2, String var3, int var4, int var5, int var6, int var7, int var8) {
            RegentPowers.init(this, var2, POWER_ID + "_" + ++SEQ, var1, 1, var3);
            this.block = var4;
            this.stars = var5;
            this.forge = var6;
            this.draw = var7;
            this.colorless = var8;
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            ArrayList var1 = new ArrayList();
            if (this.block > 0) {
                var1.add(L.s("获得 " + this.block + " 点格挡", "gain " + this.block + " #yBlock"));
            }

            if (this.stars > 0) {
                var1.add(L.s("获得 " + this.stars + " 点辉星", "gain " + this.stars + " #yStars"));
            }

            if (this.forge > 0) {
                var1.add(L.s("铸造 " + this.forge, "#yForge " + this.forge));
            }

            if (this.draw > 0) {
                var1.add(L.s("抽 " + this.draw + " 张牌", "draw " + this.draw + " cards"));
            }

            if (this.colorless > 0) {
                var1.add(L.s("将 " + this.colorless + " 张随机无色牌加入手牌", "add " + this.colorless + " random Colorless cards into your hand"));
            }

            this.description = L.s("在你的回合开始时，" + String.join("，", var1) + "。", "At the start of your turn, " + String.join(", ", var1) + ".");
        }

        @Override
        public void atStartOfTurn() {
            this.flash();
            if (this.block > 0) {
                this.addToBot(new GainBlockAction(this.owner, this.owner, this.block));
            }

            if (this.stars > 0) {
                Stars.gain(this.stars);
            }

            if (this.forge > 0) {
                Forge.forge(this.forge);
            }

            if (this.draw > 0) {
                this.addToBot(new DrawCardAction(this.owner, this.draw));
            }

            for (int var1 = 0; var1 < this.colorless; var1++) {
                AbstractCard var2 = AbstractDungeon.returnTrulyRandomColorlessCardInCombat(AbstractDungeon.cardRandomRng).makeCopy();
                this.addToBot(new MakeTempCardInHandAction(var2, 1));
                RelicHooks.onCardGenerated();
            }
        }
    }

    public static class TyrannyPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("Tyranny");

        public TyrannyPower(AbstractCreature var1) {
            RegentPowers.init(this, "暴政", POWER_ID, var1, 1, "tyranny");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("在你的回合开始时，抽一张牌然后消耗你的一张手牌。", "At the start of your turn, draw 1 card, then Exhaust 1 card from your hand.");
        }

        @Override
        public void atStartOfTurnPostDraw() {
            this.addToBot(new DrawCardAction(this.owner, 1));
            this.addToBot(new ExhaustAction(this.owner, this.owner, 1, false));
        }
    }

    public static class VoidFormPower extends AbstractPower {
        public static final String POWER_ID = RegentMod.makeID("VoidForm");
        private int used = 0;
        private int usedTurn = Integer.MIN_VALUE;

        public VoidFormPower(AbstractCreature var1, int var2) {
            RegentPowers.init(this, "虚空形态", POWER_ID, var1, var2, "void_form");
            this.updateDescription();
        }

        @Override
        public void updateDescription() {
            this.description = L.s("每回合你打出的前 " + this.amount + " 张牌会免费打出。", "The first " + this.amount + " cards you play each turn cost 0.");
        }

        private void syncTurn() {
            int var1 = GameActionManager.turn;
            if (var1 != this.usedTurn) {
                this.usedTurn = var1;
                this.used = 0;
                zeroHand();
            }
        }

        private static void zeroHand() {
            if (AbstractDungeon.player != null) {
                for (AbstractCard var1 : AbstractDungeon.player.hand.group) {
                    if (var1.cost >= 0) {
                        var1.setCostForTurn(0);
                    }
                }
            }
        }

        private static void restoreHand() {
            if (AbstractDungeon.player != null) {
                for (AbstractCard var1 : AbstractDungeon.player.hand.group) {
                    if (var1.cost >= 0) {
                        var1.setCostForTurn(var1.cost);
                    }
                }
            }
        }

        public boolean isFreeNow() {
            this.syncTurn();
            return this.used < this.amount;
        }

        public static boolean freeFor(AbstractCreature var0) {
            if (var0 == null) {
                return false;
            } else {
                for (AbstractPower var2 : var0.powers) {
                    if (var2 instanceof RegentPowers.VoidFormPower) {
                        RegentPowers.VoidFormPower var3 = (RegentPowers.VoidFormPower)var2;
                        if (var3.isFreeNow()) {
                            return true;
                        }
                    }
                }

                return false;
            }
        }

        @Override
        public void atStartOfTurnPostDraw() {
            this.syncTurn();
            this.used = 0;
            zeroHand();
        }

        @Override
        public void onCardDraw(AbstractCard var1) {
            this.syncTurn();
            if (this.used < this.amount && var1.cost >= 0) {
                var1.setCostForTurn(0);
            }
        }

        @Override
        public void onUseCard(AbstractCard var1, UseCardAction var2) {
            this.syncTurn();
            if (var1 != null) {
                if (this.used < this.amount) {
                    if (!var1.isInAutoplay) {
                        if (!POWER_ID.equals(var1.cardID)) {
                            this.used++;
                            if (this.used >= this.amount) {
                                restoreHand();
                            }
                        }
                    }
                }
            }
        }
    }
}
