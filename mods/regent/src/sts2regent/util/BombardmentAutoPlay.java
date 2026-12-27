package sts2regent.util;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import sts2regent.cards.MoreCardsB;

@SpirePatch(
    clz = AbstractPlayer.class,
    method = "applyStartOfTurnCards"
)
public class BombardmentAutoPlay {
    public static void Postfix(AbstractPlayer var0) {
        if (var0 != null && var0 == AbstractDungeon.player) {
            if (AbstractDungeon.getCurrRoom() != null && !AbstractDungeon.getCurrRoom().isBattleOver) {
                if (AbstractDungeon.actionManager != null) {
                    int var1 = 0;

                    for (AbstractCard var3 : new ArrayList<>(var0.exhaustPile.group)) {
                        if (var3 instanceof MoreCardsB.Bombardment) {
                            if (var1 >= 3) {
                                break;
                            }

                            AbstractMonster var4 = AbstractDungeon.getRandomMonster();
                            if (var4 == null) {
                                break;
                            }

                            var3.calculateCardDamage(var4);
                            var3.flash();
                            AbstractDungeon.actionManager
                                .addToBottom(new DamageAction(var4, new DamageInfo(var0, var3.damage, var3.damageTypeForTurn), AttackEffect.SLASH_DIAGONAL));
                            var1++;
                        }
                    }
                }
            }
        }
    }
}
