package sts2regent.util;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.CardGroup.CardGroupType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon.CurrentScreen;
import java.util.ArrayList;

public class Select {
    public static void hand(final int var0, final boolean var1, final boolean var2, final String var3, final Select.Pick var4) {
        if (AbstractDungeon.player == null) {
            if (var1) {
                var4.picked(new ArrayList<>());
            }
        } else {
            AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
                private boolean opened = false;
                private boolean done = false;
                private int waited = 0;

                @Override
                public void update() {
                    if (this.done) {
                        this.isDone = true;
                    } else {
                        AbstractPlayer var1x = AbstractDungeon.player;
                        if (var1x == null) {
                            this.done = true;
                            this.isDone = true;
                            if (var1) {
                                var4.picked(new ArrayList<>());
                            }
                        } else if (!this.opened) {
                            boolean var4x = !AbstractDungeon.actionManager.cardQueue.isEmpty();
                            if (var4x && this.waited < 300) {
                                this.waited++;
                            } else {
                                this.opened = true;
                                if (var1x.hand.isEmpty()) {
                                    this.done = true;
                                    this.isDone = true;
                                    if (var1) {
                                        var4.picked(new ArrayList<>());
                                    }
                                } else {
                                    AbstractDungeon.handCardSelectScreen.open(var3, var0, var2, var1, false);
                                }
                            }
                        } else {
                            CardGroup var2x = AbstractDungeon.handCardSelectScreen.selectedCards;
                            if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
                                if (var2x.group.size() > 0) {
                                    ArrayList var3x = new ArrayList<>(var2x.group);
                                    AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
                                    var2x.group.clear();
                                    this.done = true;
                                    var4.picked(var3x);
                                    this.isDone = true;
                                } else if (AbstractDungeon.screen != CurrentScreen.HAND_SELECT) {
                                    AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
                                    this.done = true;
                                    var4.picked(new ArrayList<>());
                                    this.isDone = true;
                                }
                            }
                        }
                    }
                }
            });
        }
    }

    public static void grid(final CardGroup var0, int var1, boolean var2, final String var3, final Select.Pick var4) {
        if (var0 != null && !var0.isEmpty()) {
            final int var5 = Math.min(var1, var0.size());
            AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
                private boolean opened = false;
                private boolean done = false;

                @Override
                public void update() {
                    if (this.done) {
                        this.isDone = true;
                    } else if (!this.opened) {
                        this.opened = true;
                        AbstractDungeon.gridSelectScreen.open(var0, var5, var3, false);
                    } else {
                        ArrayList var1x = AbstractDungeon.gridSelectScreen.selectedCards;
                        if (!var1x.isEmpty()) {
                            ArrayList var2x = new ArrayList(var1x);
                            var1x.clear();
                            this.done = true;
                            var4.picked(var2x);
                            this.isDone = true;
                        } else if (AbstractDungeon.screen != CurrentScreen.GRID) {
                            this.done = true;
                            var4.picked(new ArrayList<>());
                            this.isDone = true;
                        }
                    }
                }
            });
        }
    }

    public static void chooseOne(ArrayList<AbstractCard> var0, final String var1, final Select.Pick var2) {
        if (!var0.isEmpty()) {
            final CardGroup var3 = new CardGroup(CardGroupType.UNSPECIFIED);

            for (AbstractCard var5 : var0) {
                var3.addToBottom(var5);
            }

            AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
                private boolean opened = false;
                private boolean done = false;

                @Override
                public void update() {
                    if (this.done) {
                        this.isDone = true;
                    } else if (!this.opened) {
                        this.opened = true;
                        AbstractDungeon.gridSelectScreen.open(var3, 1, var1, false);
                    } else {
                        ArrayList var1x = AbstractDungeon.gridSelectScreen.selectedCards;
                        if (!var1x.isEmpty()) {
                            ArrayList var2x = new ArrayList(var1x);
                            var1x.clear();
                            this.done = true;
                            var2.picked(var2x);
                            this.isDone = true;
                        } else if (AbstractDungeon.screen != CurrentScreen.GRID) {
                            this.done = true;
                            this.isDone = true;
                        }
                    }
                }
            });
        }
    }

    public interface Pick {
        void picked(ArrayList<AbstractCard> var1);
    }
}
