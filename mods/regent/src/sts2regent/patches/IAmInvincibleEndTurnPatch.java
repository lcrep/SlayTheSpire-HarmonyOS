package sts2regent.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import sts2regent.cards.MoreCardsB;

@SpirePatch(
    clz = AbstractCreature.class,
    method = "applyEndOfTurnTriggers"
)
public class IAmInvincibleEndTurnPatch {
    public static void Postfix(AbstractCreature var0) {
        AbstractPlayer var1 = AbstractDungeon.player;
        if (var1 != null && var0 == var1) {
            if (AbstractDungeon.getCurrRoom() != null && !AbstractDungeon.getCurrRoom().isBattleOver) {
                if (var1.drawPile != null && !var1.drawPile.isEmpty()) {
                    final AbstractCard var2 = var1.drawPile.group.get(var1.drawPile.group.size() - 1);
                    if (var2 instanceof MoreCardsB.IAmInvincible) {
                        var1.drawPile.removeCard(var2);
                        var1.hand.addToTop(var2);
                        var2.isInAutoplay = true;
                        var2.freeToPlayOnce = true;
                        var2.costForTurn = 0;

                        try {
                            var1.useCard(var2, null, 0);
                            System.out.println("[Regent] iam_autoplay used, block=" + var2.block);
                        } catch (Throwable var4) {
                            System.out.println("[Regent] iam_autoplay FAILED");
                            var4.printStackTrace();
                        }

                        AbstractDungeon.actionManager
                            .addToBottom(
                                new AbstractGameAction() {
                                    @Override
                                    public void update() {
                                        AbstractPlayer var1x = AbstractDungeon.player;
                                        if (var1x != null) {
                                            boolean var2x = var1x.hand.group.contains(var2)
                                                || var1x.drawPile.group.contains(var2)
                                                || var1x.discardPile.group.contains(var2)
                                                || var1x.exhaustPile.group.contains(var2)
                                                || var1x.limbo.group.contains(var2);
                                            if (!var2x) {
                                                var1x.discardPile.addToTop(var2);
                                                System.out.println("[Regent] iam_autoplay rescued -> discardPile");
                                            }
                                        }

                                        this.isDone = true;
                                    }
                                }
                            );
                    }
                }
            }
        }
    }
}
