package sts2regent.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import sts2regent.cards.SpecCard;

public class PlayedCardMovePatch {
    @SpirePatch(
        clz = AbstractPlayer.class,
        method = "useCard",
        paramtypez = {AbstractCard.class, AbstractMonster.class, int.class}
    )
    public static class PostUseCard {
        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer var0, AbstractCard var1, AbstractMonster var2, int var3) {
            if (var1 instanceof SpecCard) {
                SpecCard var4 = (SpecCard)var1;
                if (var4.spec != null) {
                    if (var4.spec.special == 3) {
                        AbstractDungeon.actionManager.addToBottom(new SpecCard.PlayedCardMoveAction(var1, true));
                    }
                }
            }
        }
    }
}
