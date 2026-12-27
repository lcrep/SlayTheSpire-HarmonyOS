package sts2regent.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction.ActionType;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import sts2regent.RegentMod;
import sts2regent.powers.RegentPowers;
import sts2regent.relics.RelicHooks;
import sts2regent.util.Select;

public class MoreCardsC {
    private static final String PICK_HAND = "选择一张牌";
    private static final String PICK_DRAW = "选择牌堆中的牌";

    private static void replaceCard(AbstractCard var0, AbstractCard var1) {
        AbstractPlayer var2 = AbstractDungeon.player;
        int var3 = var2.hand.group.indexOf(var0);
        var2.hand.group.remove(var0);
        if (var3 < 0 || var3 > var2.hand.group.size()) {
            var3 = var2.hand.group.size();
        }

        var2.hand.group.add(var3, var1);
        var2.hand.refreshHandLayout();
        RelicHooks.onCardGenerated();
    }

    private static AbstractCard randomColorless(boolean var0) {
        AbstractCard var1 = AbstractDungeon.returnTrulyRandomColorlessCardInCombat(AbstractDungeon.cardRandomRng).makeCopy();
        if (var0) {
            var1.upgrade();
            var1.initializeDescription();
        }

        return var1;
    }

    private MoreCardsC() {
    }

    public static class Begone extends RegentCard {
        public static final String ID = RegentMod.makeID("Begone");

        public Begone() {
            super(ID, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON, "begone");
            this.setDamage(4, 1);
            this.cardsToPreview = new Tokens.MinionDiveBomb();
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                super.upgrade();
                if (this.cardsToPreview != null) {
                    this.cardsToPreview.upgrade();
                }
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            final boolean var3 = this.upgraded;
            Select.hand(1, false, false, RegentCard.isZh() ? "选择一张牌" : "Choose a card", new Select.Pick() {
                @Override
                public void picked(ArrayList<AbstractCard> var1) {
                    for (AbstractCard var3x : var1) {
                        Tokens.MinionDiveBomb var4 = new Tokens.MinionDiveBomb();
                        if (var3) {
                            var4.upgrade();
                        }

                        MoreCardsC.replaceCard(var3x, var4);
                    }
                }
            });
        }
    }

    public static class Charge extends RegentCard {
        public static final String ID = RegentMod.makeID("Charge");

        public Charge() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON, "charge");
            this.cardsToPreview = new Tokens.MinionStrike();
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                super.upgrade();
                if (this.cardsToPreview != null) {
                    this.cardsToPreview.upgrade();
                }
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            final boolean var3 = this.upgraded;
            Select.grid(var1.drawPile, 2, false, RegentCard.isZh() ? "选择牌堆中的牌" : "Choose a card from your draw pile", new Select.Pick() {
                @Override
                public void picked(ArrayList<AbstractCard> var1) {
                    for (AbstractCard var3x : var1) {
                        if (AbstractDungeon.player.drawPile.group.remove(var3x)) {
                            Tokens.MinionStrike var4 = new Tokens.MinionStrike();
                            if (var3) {
                                var4.upgrade();
                            }

                            AbstractDungeon.player.drawPile.addToTop(var4);
                            RelicHooks.onCardGenerated();
                        }
                    }

                    AbstractDungeon.player.drawPile.refreshHandLayout();
                }
            });
        }
    }

    public static class CosmicIndifference extends RegentCard {
        public static final String ID = RegentMod.makeID("CosmicIndifference");

        public CosmicIndifference() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.COMMON, "cosmic_indifference");
            this.setBlock(6, 3);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new GainBlockAction(var1, var1, this.block));
            Select.grid(var1.discardPile, 1, false, RegentCard.isZh() ? "选择放入抽牌堆顶的牌" : "Choose a card to put on top of your draw pile", new Select.Pick() {
                @Override
                public void picked(ArrayList<AbstractCard> var1) {
                    for (AbstractCard var3 : var1) {
                        AbstractDungeon.player.discardPile.moveToDeck(var3, false);
                    }
                }
            });
        }
    }

    public static class CrashLanding extends RegentCard {
        public static final String ID = RegentMod.makeID("CrashLanding");

        public CrashLanding() {
            super(ID, 1, CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.RARE, "crash_landing");
            this.setDamage(21, 5);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new DamageAllEnemiesAction(var1, DamageInfo.createDamageMatrix(this.damage, true), this.damageTypeForTurn, RegentCard.fx(this)));
            int var3 = 10 - var1.hand.size();

            for (int var4 = 0; var4 < var3; var4++) {
                this.addToBot(new MakeTempCardInHandAction(new Tokens.Debris(), 1));
                RelicHooks.onCardGenerated();
            }
        }
    }

    public static class DecisionsDecisions extends RegentCard {
        public static final String ID = RegentMod.makeID("DecisionsDecisions");

        public DecisionsDecisions() {
            super(ID, 0, CardType.SKILL, CardTarget.SELF, CardRarity.RARE, "decisions_decisions");
            this.setMagic(3, 2);
            this.exhaust = false;
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            this.addToBot(new DrawCardAction(var1, this.magicNumber));
            this.addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    ArrayList var1x = new ArrayList();

                    for (AbstractCard var3 : AbstractDungeon.player.hand.group) {
                        if (var3.type == CardType.SKILL && var3.cost >= 0 && var3 != DecisionsDecisions.this) {
                            var1x.add(var3);
                        }
                    }

                    this.isDone = true;
                    if (!var1x.isEmpty()) {
                        if (var1x.size() == 1) {
                            DecisionsDecisions.this.playThreeTimes((AbstractCard)var1x.get(0));
                        } else {
                            Select.chooseOne(var1x, RegentCard.isZh() ? "选择要打出 3 次的技能牌" : "Choose a Skill to play 3 times", new Select.Pick() {
                                @Override
                                public void picked(ArrayList<AbstractCard> var1) {
                                    if (!var1.isEmpty()) {
                                        DecisionsDecisions.this.playThreeTimes((AbstractCard)var1.get(0));
                                    }
                                }
                            });
                        }
                    }
                }
            });
        }

        private void playThreeTimes(AbstractCard var1) {
            AbstractPlayer var2 = AbstractDungeon.player;
            if (var2 != null) {
                var2.hand.removeCard(var1);
                var2.hand.refreshHandLayout();
                this.enqueue(var1, var1.current_x, var1.current_y);

                for (int var3 = 0; var3 < 2; var3++) {
                    AbstractCard var4 = var1.makeStatEquivalentCopy();
                    var4.purgeOnUse = true;
                    var2.limbo.addToBottom(var4);
                    this.enqueue(var4, var1.current_x, var1.current_y);
                }
            }
        }

        private void enqueue(AbstractCard var1, float var2, float var3) {
            var1.freeToPlayOnce = true;
            var1.current_x = var2;
            var1.current_y = var3;
            var1.target_x = Settings.WIDTH / 2.0F;
            var1.target_y = Settings.HEIGHT / 2.0F;
            AbstractMonster var4 = null;
            if (var1.target == CardTarget.ENEMY || var1.target == CardTarget.SELF_AND_ENEMY) {
                var4 = AbstractDungeon.getRandomMonster();
            }

            AbstractDungeon.actionManager.cardQueue.add(new CardQueueItem(var1, var4));
        }
    }

    public static class ForegoneConclusion extends RegentCard {
        public static final String ID = RegentMod.makeID("ForegoneConclusion");

        public ForegoneConclusion() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.RARE, "foregone_conclusion");
            this.setMagic(2, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new ApplyPowerAction(var1, var1, new RegentPowers.ForegonePower(var1, this.magicNumber), this.magicNumber));
        }
    }

    public static class Glimmer extends RegentCard {
        public static final String ID = RegentMod.makeID("Glimmer");

        public Glimmer() {
            super(ID, 1, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON, "glimmer");
            this.setMagic(3, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.addToBot(new DrawCardAction(var1, this.magicNumber));
            this.addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    Select.hand(1, false, false, RegentCard.isZh() ? "选择放到抽牌堆顶的牌" : "Choose a card to put on top of your draw pile", new Select.Pick() {
                        @Override
                        public void picked(ArrayList<AbstractCard> var1) {
                            for (AbstractCard var3 : var1) {
                                AbstractDungeon.player.hand.moveToDeck(var3, false);
                            }

                            AbstractDungeon.player.hand.refreshHandLayout();
                        }
                    });
                    this.isDone = true;
                }
            });
        }
    }

    public static class Guards extends RegentCard {
        public static final String ID = RegentMod.makeID("Guards");

        public Guards() {
            super(ID, 2, CardType.SKILL, CardTarget.SELF, CardRarity.RARE, "guards");
            this.exhaust = true;
            this.cardsToPreview = new Tokens.MinionSacrifice();
            this.initializeDescription();
        }

        @Override
        public void upgrade() {
            if (!this.upgraded) {
                super.upgrade();
                if (this.cardsToPreview != null) {
                    this.cardsToPreview.upgrade();
                }
            }
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            final boolean var3 = this.upgraded;
            Select.hand(99, true, true, RegentCard.isZh() ? "选择一张牌" : "Choose a card", new Select.Pick() {
                @Override
                public void picked(ArrayList<AbstractCard> var1) {
                    for (AbstractCard var3x : var1) {
                        if (var3x != Guards.this) {
                            Tokens.MinionSacrifice var4 = new Tokens.MinionSacrifice();
                            if (var3) {
                                var4.upgrade();
                            }

                            MoreCardsC.replaceCard(var3x, var4);
                        }
                    }
                }
            });
        }
    }

    public static class HeirloomHammer extends RegentCard {
        public static final String ID = RegentMod.makeID("HeirloomHammer");

        public HeirloomHammer() {
            super(ID, 2, CardType.ATTACK, CardTarget.ENEMY, CardRarity.RARE, "heirloom_hammer");
            this.setDamage(20, 5);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            this.addToBot(new AbstractGameAction() {
                {
                    this.actionType = ActionType.DRAW;
                }

                @Override
                public void update() {
                    this.isDone = true;
                    AbstractPlayer var1x = AbstractDungeon.player;
                    if (var1x != null) {
                        ArrayList var2x = new ArrayList();

                        for (AbstractCard var4 : var1x.hand.group) {
                            if (var4.color == CardColor.COLORLESS) {
                                var2x.add(var4);
                            }
                        }

                        if (!var2x.isEmpty()) {
                            if (var2x.size() == 1) {
                                this.duplicate((AbstractCard)var2x.get(0));
                            } else {
                                Select.chooseOne(var2x, RegentCard.isZh() ? "选择 1 张无色牌复制" : "Choose a Colorless card to copy", new Select.Pick() {
                                    @Override
                                    public void picked(ArrayList<AbstractCard> var1) {
                                        if (!var1.isEmpty()) {
                                            duplicate((AbstractCard)var1.get(0));
                                        }
                                    }
                                });
                            }
                        }
                    }
                }

                private void duplicate(AbstractCard var1) {
                    AbstractDungeon.actionManager.addToTop(new MakeTempCardInHandAction(var1.makeStatEquivalentCopy()));
                    RelicHooks.onCardGenerated();
                }
            });
        }
    }

    public static class PhotonCut extends RegentCard {
        public static final String ID = RegentMod.makeID("PhotonCut");

        public PhotonCut() {
            super(ID, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON, "photon_cut");
            this.setDamage(10, 3);
            this.setMagic(1, 1);
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            if (var2 != null) {
                this.addToBot(new DamageAction(var2, new DamageInfo(var1, this.damage, this.damageTypeForTurn), RegentCard.fx(this)));
            }

            this.addToBot(new DrawCardAction(var1, this.magicNumber));
            this.addToBot(new AbstractGameAction() {
                @Override
                public void update() {
                    Select.hand(1, false, false, RegentCard.isZh() ? "选择放到抽牌堆顶的牌" : "Choose a card to put on top of your draw pile", new Select.Pick() {
                        @Override
                        public void picked(ArrayList<AbstractCard> var1) {
                            for (AbstractCard var3 : var1) {
                                AbstractDungeon.player.hand.moveToDeck(var3, false);
                            }

                            AbstractDungeon.player.hand.refreshHandLayout();
                        }
                    });
                    this.isDone = true;
                }
            });
        }
    }

    public static class Quasar extends RegentCard {
        public static final String ID = RegentMod.makeID("Quasar");

        public Quasar() {
            super(ID, 0, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON, "quasar");
            this.initializeDescription();
        }

        @Override
        public void use(AbstractPlayer var1, AbstractMonster var2) {
            this.payStarCost();
            ArrayList var3 = new ArrayList();

            for (int var4 = 0; var4 < 3; var4++) {
                var3.add(MoreCardsC.randomColorless(this.upgraded));
            }

            Select.chooseOne(var3, RegentCard.isZh() ? "选择 1 张加入手牌" : "Choose a card to add to your hand", new Select.Pick() {
                @Override
                public void picked(ArrayList<AbstractCard> var1) {
                    for (AbstractCard var3x : var1) {
                        if (Quasar.this.upgraded && !var3x.upgraded) {
                            var3x.upgrade();
                            var3x.initializeDescription();
                        }

                        AbstractDungeon.player.hand.addToHand(var3x);
                    }

                    AbstractDungeon.player.hand.refreshHandLayout();
                    RelicHooks.onCardGenerated();
                }
            });
        }
    }
}
